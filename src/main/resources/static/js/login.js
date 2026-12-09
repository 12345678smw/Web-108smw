/* 登录 / 注册 */
function switchTab(tab) {
    const isRegister = tab === 'register';
    document.getElementById('tab-login').classList.toggle('active', !isRegister);
    document.getElementById('tab-register').classList.toggle('active', isRegister);
    document.getElementById('login-form').classList.toggle('active', !isRegister);
    document.getElementById('register-form').classList.toggle('active', isRegister);
    document.getElementById('form-title').textContent = isRegister ? '创建你的账号' : '欢迎回来';
    document.getElementById('form-sub').textContent = isRegister
        ? '注册后即可在线选车、下单与评价'
        : '登录后即可在线选车与查看订单';
    history.replaceState(null, '', isRegister ? '?tab=register' : location.pathname);
}

function afterLogin(data) {
    Api.saveLogin(data);
    UI.toast('登录成功，欢迎 ' + (data.nickname || data.username), 'success');
    const redirect = UI.query('redirect');
    let target = redirect ? decodeURIComponent(redirect) : '/index.html';
    if (!redirect && data.role === 'admin') {
        target = '/admin/index.html';
    }
    setTimeout(() => location.href = target, 600);
}

function bindLogin() {
    document.getElementById('login-form').addEventListener('submit', async e => {
        e.preventDefault();
        const username = document.getElementById('login-username').value.trim();
        const password = document.getElementById('login-password').value;
        if (!username || !password) return UI.toast('请输入账号和密码', 'error');
        try {
            const data = await Api.post('/api/auth/login', { username, password });
            afterLogin(data);
        } catch (err) {
            UI.toast(err.message, 'error');
        }
    });
}

function bindRegister() {
    document.getElementById('register-form').addEventListener('submit', async e => {
        e.preventDefault();
        const username = document.getElementById('reg-username').value.trim();
        const password = document.getElementById('reg-password').value;
        const nickname = document.getElementById('reg-nickname').value.trim();
        const phone = document.getElementById('reg-phone').value.trim();
        const email = document.getElementById('reg-email').value.trim();

        if (!/^[a-zA-Z][a-zA-Z0-9_]{3,19}$/.test(username)) return UI.toast('账号需以字母开头，长度 4-20 位', 'error');
        if (password.length < 6 || password.length > 20) return UI.toast('密码长度需为 6-20 位', 'error');
        if (!nickname) return UI.toast('请输入昵称', 'error');
        if (!/^1[3-9]\d{9}$/.test(phone)) return UI.toast('请输入正确的手机号', 'error');
        if (email && !/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(email)) return UI.toast('邮箱格式不正确', 'error');

        try {
            const data = await Api.post('/api/auth/register', { username, password, nickname, phone, email });
            afterLogin(data);
        } catch (err) {
            UI.toast(err.message, 'error');
        }
    });
}

document.addEventListener('DOMContentLoaded', () => {
    UI.renderHeader('');
    UI.renderFooter();

    if (Api.isLogin()) {
        UI.toast('你已登录，正在返回首页');
        setTimeout(() => location.href = '/index.html', 500);
        return;
    }

    document.getElementById('tab-login').addEventListener('click', () => switchTab('login'));
    document.getElementById('tab-register').addEventListener('click', () => switchTab('register'));

    if (UI.query('tab') === 'register') {
        switchTab('register');
    }
    bindLogin();
    bindRegister();
});
