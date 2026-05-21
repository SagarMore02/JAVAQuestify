// auth-helper.js — JWT token management and fetch interceptor

const AUTH_TOKEN_KEY = 'questify_jwt';

const PUBLIC_PATHS = [
    '/register', '/verify-otp', '/login-packet',
    '/forgot-password', '/reset-password', '/api/admin/login'
];

function saveToken(token) {
    localStorage.setItem(AUTH_TOKEN_KEY, token);
}

function getToken() {
    return localStorage.getItem(AUTH_TOKEN_KEY);
}

function clearToken() {
    localStorage.removeItem(AUTH_TOKEN_KEY);
}

function isPublicPath(url) {
    try {
        const path = new URL(url, window.location.origin).pathname;
        return PUBLIC_PATHS.some(p => path === p || path.startsWith(p + '?'));
    } catch (e) {
        return false;
    }
}

// Override window.fetch to inject Authorization header automatically
const _originalFetch = window.fetch.bind(window);
window.fetch = function (url, options = {}) {
    const token = getToken();
    if (token && !isPublicPath(url)) {
        options.headers = options.headers || {};
        if (options.headers instanceof Headers) {
            options.headers.set('Authorization', 'Bearer ' + token);
        } else {
            options.headers['Authorization'] = 'Bearer ' + token;
        }
    }
    return _originalFetch(url, options).then(response => {
        if (response.status === 401) {
            clearToken();
            window.location.href = '/login.html';
        }
        return response;
    });
};
