import http from 'k6/http';
import { check } from 'k6';
import { Counter, Rate } from 'k6/metrics';

const AUTH_BASE_URL = __ENV.AUTH_BASE_URL || 'http://localhost:8080/api/v1/auth';
const STAGES = (__ENV.RPS_STAGES || '30:30,60:30,120:30,200:30')
    .split(',')
    .map((stage) => {
        const [target, duration] = stage.split(':');
        return { target: Number(target), duration: `${Number(duration)}s` };
    });

const PRE_ALLOCATED_VUS = Number(__ENV.PRE_ALLOCATED_VUS || 100);
const MAX_VUS = Number(__ENV.MAX_VUS || 600);

const auth200Rate = new Rate('rps_auth_200_rate');
const auth429Rate = new Rate('rps_auth_429_rate');
const auth5xxRate = new Rate('rps_auth_5xx_rate');
const auth429Count = new Counter('rps_auth_429_count');

export const options = {
    scenarios: {
        auth_rps_ramp: {
            executor: 'ramping-arrival-rate',
            startRate: Number(__ENV.START_RPS || 10),
            timeUnit: '1s',
            preAllocatedVUs: PRE_ALLOCATED_VUS,
            maxVUs: MAX_VUS,
            stages: STAGES,
            exec: 'authRequest',
        },
    },
    thresholds: {
        http_req_duration: ['p(95)<2000', 'avg<1200'],
        http_req_failed: ['rate<0.20'],
    },
};

const headers = { 'Content-Type': 'application/json' };

function randomCredentials() {
    const seed = Math.random().toString(36).slice(2, 10);
    return {
        username: `load_user_${seed}`,
        password: '123456',
    };
}

export function authRequest() {
    const creds = randomCredentials();

    const res = http.post(
        `${AUTH_BASE_URL}/authenticate`,
        JSON.stringify({ username: creds.username, password: creds.password }),
        { headers }
    );

    if (res.status === 200) {
        auth200Rate.add(true);
        auth429Rate.add(false);
        auth5xxRate.add(false);
        return;
    }

    auth200Rate.add(false);

    if (res.status === 429) {
        auth429Count.add(1);
        auth429Rate.add(true);
        auth5xxRate.add(false);
        return;
    }

    auth429Rate.add(false);
    auth5xxRate.add(res.status >= 500);

    check(res, {
        'unexpected status handled': (r) => [400, 401, 403, 404, 409, 422, 500, 502, 503, 504].includes(r.status),
    });
}
