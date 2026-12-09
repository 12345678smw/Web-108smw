/**
 * 统一请求封装：自动携带 token、统一处理业务错误码
 */
const TOKEN_KEY = 'rc_token';
const USER_KEY = 'rc_user';

const Api = {
    token() {
        return localStorage.getItem(TOKEN_KEY) || '';
    },

    user() {
        try {
            return JSON.parse(localStorage.getItem(USER_KEY) || 'null');
        } catch (e) {
            return null;
        }
    },

    isLogin() {
        return !!this.token();
    },

    isAdmin() {
        const user = this.user();
        return !!user && user.role === 'admin';
    },

    saveLogin(data) {
        localStorage.setItem(TOKEN_KEY, data.token);
        localStorage.setItem(USER_KEY, JSON.stringify({
            id: data.id,
            username: data.username,
            nickname: data.nickname,
            avatar: data.avatar,
            role: data.role
        }));
    },

    clearLogin() {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
    },

    async request(url, options = {}) {
        const headers = Object.assign({ 'Content-Type': 'application/json' }, options.headers || {});
        const token = this.token();
        if (token) {
            headers.token = token;
        }

        let response;
        try {
            response = await fetch(url, Object.assign({}, options, { headers }));
        } catch (e) {
            throw new Error('网络连接失败，请确认后端服务已启动');
        }

        if (!response.ok) {
            throw new Error('请求失败（HTTP ' + response.status + '）');
        }
        const result = await response.json();

        if (result.code === 401) {
            this.clearLogin();
            const back = encodeURIComponent(location.pathname + location.search);
            location.href = '/login.html?redirect=' + back;
            throw new Error(result.msg || '请先登录');
        }
        if (result.code !== 200) {
            throw new Error(result.msg || '操作失败');
        }
        return result.data;
    },

    get(url, params) {
        let query = '';
        if (params) {
            const search = new URLSearchParams();
            Object.keys(params).forEach(key => {
                const value = params[key];
                if (value !== undefined && value !== null && value !== '') {
                    search.append(key, value);
                }
            });
            const str = search.toString();
            if (str) {
                query = (url.indexOf('?') >= 0 ? '&' : '?') + str;
            }
        }
        return this.request(url + query);
    },

    post(url, data) {
        return this.request(url, { method: 'POST', body: JSON.stringify(data || {}) });
    },

    put(url, data) {
        return this.request(url, { method: 'PUT', body: JSON.stringify(data || {}) });
    },

    del(url) {
        return this.request(url, { method: 'DELETE' });
    }
};
