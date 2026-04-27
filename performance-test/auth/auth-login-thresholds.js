import http from 'k6/http';
import { check, fail, sleep } from 'k6';
import { Rate, Counter } from 'k6/metrics';

const AUTH_BASE_URL = __ENV.AUTH_BASE_URL || 'http://localhost:8080/api/v1/auth';
const DEFAULT_PASSWORD = __ENV.DEFAULT_PASSWORD || '123456';
const PREPARE_USERS = Number(__ENV.PREPARE_USERS || 120);
const TARGET_VUS = Number(__ENV.TARGET_VUS || 4);
const RAMP_UP = __ENV.RAMP_UP || '20s';
const STEADY = __ENV.STEADY || '60s';
const RAMP_DOWN = __ENV.RAMP_DOWN || '20s';
const SLEEP_SECONDS = Number(__ENV.SLEEP_SECONDS || 0.5);
const REFRESH_RATIO = Number(__ENV.REFRESH_RATIO || 0.5);
const TEST_MODE = (__ENV.TEST_MODE || 'security').toLowerCase();
const IS_SECURITY_MODE = TEST_MODE === 'security';

const authSuccessRate = new Rate('auth_success_rate');
const refreshSuccessRate = new Rate('refresh_success_rate');
const auth429Rate = new Rate('auth_429_rate');
const auth429Count = new Counter('auth_429_count');
const authExpectedRate = new Rate('auth_expected_rate');
const refreshExpectedRate = new Rate('refresh_expected_rate');

export const options = {
    scenarios: {
        login_with_optional_refresh: {
            executor: 'ramping-vus',
            stages: [
                { duration: RAMP_UP, target: TARGET_VUS },
                { duration: STEADY, target: TARGET_VUS },
                { duration: RAMP_DOWN, target: 0 },
            ],
            exec: 'loginScenario',
        },
    },
    thresholds: {
        http_req_failed: IS_SECURITY_MODE ? ['rate<0.35'] : ['rate<0.05'],
        http_req_duration: ['p(95)<1500', 'avg<900'],
        auth_success_rate: IS_SECURITY_MODE ? ['rate>0.40'] : ['rate>0.85'],
        refresh_success_rate: IS_SECURITY_MODE ? ['rate>0.30'] : ['rate>0.80'],
        auth_expected_rate: ['rate>0.90'],
        refresh_expected_rate: ['rate>0.85'],
    },
};

const headers = { 'Content-Type': 'application/json' };
http.setResponseCallback(
    IS_SECURITY_MODE
        ? http.expectedStatuses({ min: 200, max: 201 }, 401, 403, 409, 429)
        : http.expectedStatuses({ min: 200, max: 201 })
);

function parseBody(res) {
    try {
        return JSON.parse(res.body || '{}');
    } catch (_) {
        return {};
    }
}

export function setup() {
    const users = [];

    for (let i = 0; i < PREPARE_USERS; i++) {
        const username = `thr_user_${i}_${Math.random().toString(36).slice(2, 8)}`;
        const payload = JSON.stringify({
            username,
            password: DEFAULT_PASSWORD,
            roles: ['ROLE_CUSTOMER'],
        });

        const res = http.post(`${AUTH_BASE_URL}/register`, payload, { headers });
        if (res.status === 201) {
            users.push({ username, password: DEFAULT_PASSWORD });
        }
    }

    if (!users.length) {
        fail('setup(): no se registro ningun usuario');
    }

    return { users };
}

function pickUser(data) {
    const users = data.users || [];
    if (!users.length) {
        fail('No hay usuarios disponibles para login');
    }
    return users[Math.floor(Math.random() * users.length)];
}

function authAndMaybeRefresh(user) {
    const authRes = http.post(
        `${AUTH_BASE_URL}/authenticate`,
        JSON.stringify({ username: user.username, password: user.password }),
        { headers }
    );

    if (authRes.status === 429) {
        auth429Count.add(1);
        auth429Rate.add(true);
        authSuccessRate.add(false);
        authExpectedRate.add(IS_SECURITY_MODE);
        if (IS_SECURITY_MODE) {
            check(authRes, { 'authenticate 429 expected (security mode)': (r) => r.status === 429 });
        }
        return;
    }

    auth429Rate.add(false);
    const authBody = parseBody(authRes);
    const authOk = check(authRes, {
        'authenticate 200': (r) => r.status === 200,
        'authenticate has accessToken': () => !!authBody.accessToken,
        'authenticate has refreshToken': () => !!authBody.refreshToken,
    });
    authSuccessRate.add(authOk);
    authExpectedRate.add(authOk);

    if (!authOk) {
        return;
    }

    if (Math.random() < REFRESH_RATIO) {
        const refreshRes = http.post(
            `${AUTH_BASE_URL}/refresh`,
            JSON.stringify({ refreshToken: authBody.refreshToken }),
            { headers }
        );

        if (refreshRes.status === 429) {
            refreshSuccessRate.add(false);
            refreshExpectedRate.add(IS_SECURITY_MODE);
            if (IS_SECURITY_MODE) {
                check(refreshRes, { 'refresh 429 expected (security mode)': (r) => r.status === 429 });
            }
            return;
        }

        const refreshBody = parseBody(refreshRes);
        const refreshOk = check(refreshRes, {
            'refresh 200': (r) => r.status === 200,
            'refresh has accessToken': () => !!refreshBody.accessToken,
            'refresh has refreshToken': () => !!refreshBody.refreshToken,
        });
        refreshSuccessRate.add(refreshOk);
        refreshExpectedRate.add(refreshOk);
    }
}

export function loginScenario(data) {
    const user = pickUser(data);
    authAndMaybeRefresh(user);

    if (SLEEP_SECONDS > 0) {
        sleep(SLEEP_SECONDS);
    }
}

export function handleSummary(data) {
    return {
        stdout: `\nAuth 429 count: ${data.metrics.auth_429_count ? data.metrics.auth_429_count.values.count : 0}\n`,
    };
}
