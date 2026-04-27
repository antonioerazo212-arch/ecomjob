import http from 'k6/http';
import { check, fail, sleep } from 'k6';
import { Counter, Rate } from 'k6/metrics';

const AUTH_BASE_URL = __ENV.AUTH_BASE_URL || 'http://localhost:8080/api/v1/auth';
const NOTIFICATION_URL = __ENV.NOTIFICATION_URL || 'http://localhost:8080/api/v1/notification/test';
const DEFAULT_PASSWORD = __ENV.DEFAULT_PASSWORD || '123456';
const PREPARE_USERS = Number(__ENV.PREPARE_USERS || 120);
const SLEEP_SECONDS = Number(__ENV.SLEEP_SECONDS || 0.5);
const TEST_MODE = (__ENV.TEST_MODE || 'security').toLowerCase();
const IS_SECURITY_MODE = TEST_MODE === 'security';

const auth200Rate = new Rate('auth_200_rate');
const refresh200Rate = new Rate('refresh_200_rate');
const logout200Rate = new Rate('logout_200_rate');
const revokedRejectedRate = new Rate('revoked_rejected_rate');
const auth429Count = new Counter('auth_429_count');
const authExpectedRate = new Rate('auth_expected_rate');
const refreshExpectedRate = new Rate('refresh_expected_rate');

http.setResponseCallback(
    IS_SECURITY_MODE
        ? http.expectedStatuses({ min: 200, max: 201 }, 401, 403, 409, 429)
        : http.expectedStatuses({ min: 200, max: 201 })
);

export const options = {
    scenarios: {
        login_refresh_logout_mix: {
            executor: 'constant-vus',
            vus: Number(__ENV.MIX_VUS || 4),
            duration: __ENV.MIX_DURATION || '45s',
            exec: 'mixedFlowScenario',
        },
        register_and_auth: {
            executor: 'constant-vus',
            vus: Number(__ENV.REGISTER_VUS || 2),
            duration: __ENV.REGISTER_DURATION || '30s',
            exec: 'registerScenario',
            startTime: __ENV.REGISTER_START || '5s',
        },
    },
};

const jsonHeaders = { 'Content-Type': 'application/json' };

function parseJsonBody(res) {
    try {
        return JSON.parse(res.body || '{}');
    } catch (e) {
        return {};
    }
}

function pickUser(data) {
    const users = data.users || [];
    if (users.length === 0) {
        fail('No hay usuarios preparados en setup()');
    }
    return users[Math.floor(Math.random() * users.length)];
}

function authenticate(username, password) {
    const payload = JSON.stringify({ username, password });
    const res = http.post(`${AUTH_BASE_URL}/authenticate`, payload, { headers: jsonHeaders });

    if (res.status === 429) {
        auth429Count.add(1);
        auth200Rate.add(false);
        authExpectedRate.add(IS_SECURITY_MODE);
        if (IS_SECURITY_MODE) {
            check(res, { 'authenticate status 429 expected (security mode)': (r) => r.status === 429 });
        }
        return { res, body: {} };
    }

    const body = parseJsonBody(res);
    const ok = check(res, {
        'authenticate status 200': (r) => r.status === 200,
        'authenticate accessToken': () => !!body.accessToken,
        'authenticate refreshToken': () => !!body.refreshToken,
    });

    auth200Rate.add(ok);
    authExpectedRate.add(ok);
    return { res, body };
}

function callNotification(accessToken, expectedStatusList = [200]) {
    const res = http.get(NOTIFICATION_URL, {
        headers: { Authorization: `Bearer ${accessToken}` },
    });

    check(res, {
        [`notification status ${expectedStatusList.join('/')}`]: (r) => expectedStatusList.includes(r.status),
    });

    return res;
}

function refresh(refreshToken) {
    const payload = JSON.stringify({ refreshToken });
    const res = http.post(`${AUTH_BASE_URL}/refresh`, payload, { headers: jsonHeaders });

    if (res.status === 429) {
        refresh200Rate.add(false);
        refreshExpectedRate.add(IS_SECURITY_MODE);
        if (IS_SECURITY_MODE) {
            check(res, { 'refresh status 429 expected (security mode)': (r) => r.status === 429 });
        }
        return { res, body: {} };
    }

    const body = parseJsonBody(res);

    const ok = check(res, {
        'refresh status 200': (r) => r.status === 200,
        'refresh accessToken': () => !!body.accessToken,
        'refresh refreshToken': () => !!body.refreshToken,
    });

    refresh200Rate.add(ok);
    refreshExpectedRate.add(ok);
    return { res, body };
}

function logout(accessToken, refreshToken) {
    const payload = JSON.stringify({ refreshToken });
    const res = http.post(`${AUTH_BASE_URL}/logout`, payload, {
        headers: {
            ...jsonHeaders,
            Authorization: `Bearer ${accessToken}`,
        },
    });

    const ok = check(res, { 'logout status 200': (r) => r.status === 200 });
    logout200Rate.add(ok);
    return res;
}

export function setup() {
    const users = [];

    for (let i = 0; i < PREPARE_USERS; i++) {
        const username = `seed_user_${i}_${Math.random().toString(36).slice(2, 8)}`;
        const payload = JSON.stringify({
            username,
            password: DEFAULT_PASSWORD,
            roles: ['ROLE_CUSTOMER'],
        });

        const res = http.post(`${AUTH_BASE_URL}/register`, payload, { headers: jsonHeaders });
        if (res.status === 201) {
            users.push({ username, password: DEFAULT_PASSWORD });
        }
    }

    if (users.length === 0) {
        fail('setup(): no se pudo registrar ningun usuario');
    }

    return { users };
}

export function registerScenario() {
    const username = `reg_user_${Math.random().toString(36).slice(2, 10)}`;

    const registerRes = http.post(
        `${AUTH_BASE_URL}/register`,
        JSON.stringify({ username, password: DEFAULT_PASSWORD, roles: ['ROLE_CUSTOMER'] }),
        { headers: jsonHeaders }
    );

    const registerOk = check(registerRes, { 'register status 201': (r) => r.status === 201 });
    if (!registerOk) {
        sleep(SLEEP_SECONDS);
        return;
    }

    const login = authenticate(username, DEFAULT_PASSWORD);
    if (login.res.status !== 200) {
        sleep(SLEEP_SECONDS);
        return;
    }

    callNotification(login.body.accessToken, [200]);
    sleep(SLEEP_SECONDS);
}

export function mixedFlowScenario(data) {
    const user = pickUser(data);

    const login = authenticate(user.username, user.password);
    if (login.res.status !== 200) {
        sleep(SLEEP_SECONDS);
        return;
    }

    let accessToken = login.body.accessToken;
    let refreshToken = login.body.refreshToken;

    callNotification(accessToken, [200]);

    if (Math.random() < 0.5) {
        const refreshed = refresh(refreshToken);
        if (refreshed.res.status === 200) {
            accessToken = refreshed.body.accessToken;
            refreshToken = refreshed.body.refreshToken;
            callNotification(accessToken, [200]);
        }
    }

    if (Math.random() < 0.35) {
        const out = logout(accessToken, refreshToken);
        if (out.status === 200) {
            const revokedRes = callNotification(accessToken, [401, 403]);
            revokedRejectedRate.add([401, 403].includes(revokedRes.status));
        }
    }

    sleep(SLEEP_SECONDS);
}
