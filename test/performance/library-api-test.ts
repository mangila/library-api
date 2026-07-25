import {check, sleep} from 'k6';
import {LibraryApiAPIClient} from "./dist/library-api.ts";

export const options = {
    vus: 10,
    duration: '30s',
};

const baseUrl = __ENV.BASE_URL || 'http://localhost:8080';
const libraryApiAPIClient = new LibraryApiAPIClient({baseUrl});

export default async function _test() {
    const res = await libraryApiAPIClient.postApiV1AccountsLogin({
        body: {
            username: 'admin12345',
            password: 'admin12345'
        }
    })
    check(res, {"status is 200": (res) => res.status === 200});
    sleep(1);
}
