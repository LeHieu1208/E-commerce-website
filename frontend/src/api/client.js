export async function apiRequest(url, init = {}) {
    const response = await fetch(url, {
        credentials: 'same-origin',
        ...init,
        headers: { 'Content-Type': 'application/json', ...init.headers },
    });
    if (response.status === 401 && !url.startsWith('/api/auth/')) {
        window.location.hash = '/auth?mode=login';
    }
    const text = await response.text();
    const data = text ? JSON.parse(text) : null;
    if (!response.ok) {
        throw new Error(data && 'message' in data ? data.message || 'Yêu cầu không thành công.' : 'Yêu cầu không thành công.');
    }
    const method = (init.method || 'GET').toUpperCase();
    if (method !== 'GET') {
        let count = null;
        if (url.startsWith('/api/cart') && data && typeof data.count === 'number')
            count = data.count;
        else if (url.startsWith('/api/checkout'))
            count = 0;
        if (count !== null)
            window.dispatchEvent(new CustomEvent('cart:changed', { detail: { count } }));
    }
    return data;
}