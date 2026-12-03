import http from 'k6/http';
import { check } from 'k6';

export const options = {
    scenarios: {
        benchmark: {
            executor: 'shared-iterations',
            vus: 200,
            iterations: 2000,
            maxDuration: '5m',
        },
    },
    summaryTrendStats: ['avg', 'min', 'med', 'max', 'p(90)', 'p(95)', 'p(99)'],
};

export default function () {
    const res = http.get('http://localhost:8082/api/perf/elastic', {
        redirects: 0,
    });
    check(res, {
        'status is 200': (r) => r.status === 200,
    });
}





