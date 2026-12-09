/**
 * 公共 UI 工具：导航、提示、弹窗、格式化、分页
 */
const ORDER_STATUS = {
    0: { text: '待支付', cls: 'badge-orange' },
    1: { text: '待取车', cls: 'badge-blue' },
    2: { text: '租赁中', cls: 'badge-blue' },
    3: { text: '已完成', cls: 'badge-green' },
    4: { text: '已取消', cls: 'badge-gray' }
};

const CAR_STATUS = {
    1: { text: '可租', cls: 'badge-green' },
    2: { text: '已预定', cls: 'badge-orange' },
    3: { text: '租赁中', cls: 'badge-blue' },
    4: { text: '维护中', cls: 'badge-gray' }
};

const UI = {
    /* 渲染顶部导航 */
    renderHeader(active) {
        const box = document.getElementById('site-header');
        if (!box) return;
        const user = Api.user();
        const links = [
            { href: '/index.html', key: 'home', text: '首页' },
            { href: '/cars.html', key: 'cars', text: '租车' },
            { href: '/my-orders.html', key: 'orders', text: '我的订单' }
        ];
        const navHtml = links.map(link =>
            '<a href="' + link.href + '" class="' + (active === link.key ? 'active' : '') + '">' + link.text + '</a>'
        ).join('');

        const userHtml = user
            ? '<span class="avatar">' + this.escape((user.nickname || user.username).slice(0, 1)) + '</span>' +
              '<span>' + this.escape(user.nickname || user.username) + '</span>' +
              (user.role === 'admin' ? '<a class="btn btn-ghost btn-sm" href="/admin/index.html">管理后台</a>' : '') +
              '<button class="btn btn-ghost btn-sm" onclick="UI.logout()">退出</button>'
            : '<a class="btn btn-ghost btn-sm" href="/login.html">登录</a>' +
              '<a class="btn btn-primary btn-sm" href="/login.html?tab=register">注册</a>';

        box.className = 'site-header';
        box.innerHTML =
            '<div class="container">' +
                '<a class="logo" href="/index.html"><span class="logo-mark">🚗</span>驰行租车</a>' +
                '<nav class="site-nav">' + navHtml + '</nav>' +
                '<div class="header-user">' + userHtml + '</div>' +
            '</div>';
    },

    renderFooter() {
        const box = document.getElementById('site-footer');
        if (!box) return;
        box.className = 'site-footer';
        box.innerHTML =
            '<div class="container">' +
                '<div>© 2026 驰行汽车租赁管理系统 · 《Web架构技术》大作业</div>' +
                '<div>服务热线：400-888-8888 · 营业时间：08:00 - 22:00</div>' +
            '</div>';
    },

    async logout() {
        try {
            await Api.post('/api/auth/logout');
        } catch (e) {
            /* 忽略退出接口异常 */
        }
        Api.clearLogin();
        location.href = '/index.html';
    },

    /* 轻提示 */
    toast(message, type) {
        let box = document.querySelector('.toast-box');
        if (!box) {
            box = document.createElement('div');
            box.className = 'toast-box';
            document.body.appendChild(box);
        }
        const item = document.createElement('div');
        item.className = 'toast' + (type ? ' ' + type : '');
        item.textContent = message;
        box.appendChild(item);
        setTimeout(() => item.remove(), 2600);
    },

    /* 通用弹窗：返回弹窗 DOM */
    openModal(title, contentHtml, footHtml) {
        let mask = document.getElementById('global-modal');
        if (!mask) {
            mask = document.createElement('div');
            mask.id = 'global-modal';
            mask.className = 'modal-mask';
            mask.innerHTML =
                '<div class="modal">' +
                    '<div class="modal-head"><h3></h3><button class="modal-close" onclick="UI.closeModal()">✕</button></div>' +
                    '<div class="modal-body"></div>' +
                    '<div class="modal-foot"></div>' +
                '</div>';
            document.body.appendChild(mask);
            mask.addEventListener('click', e => {
                if (e.target === mask) UI.closeModal();
            });
        }
        mask.querySelector('.modal-head h3').textContent = title;
        mask.querySelector('.modal-body').innerHTML = contentHtml;
        mask.querySelector('.modal-foot').innerHTML = footHtml || '';
        mask.classList.add('show');
        return mask.querySelector('.modal');
    },

    closeModal() {
        const mask = document.getElementById('global-modal');
        if (mask) mask.classList.remove('show');
    },

    escape(str) {
        if (str === null || str === undefined) return '';
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    },

    money(value) {
        const num = Number(value || 0);
        return num.toFixed(2);
    },

    /* 订单状态徽章 */
    orderBadge(status) {
        const item = ORDER_STATUS[status] || { text: '未知', cls: 'badge-gray' };
        return '<span class="badge ' + item.cls + '">' + item.text + '</span>';
    },

    carBadge(status) {
        const item = CAR_STATUS[status] || { text: '未知', cls: 'badge-gray' };
        return '<span class="badge ' + item.cls + '">' + item.text + '</span>';
    },

    today() {
        const d = new Date();
        return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0');
    },

    addDays(dateStr, days) {
        const d = new Date(dateStr);
        d.setDate(d.getDate() + days);
        return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0');
    },

    /* 分页组件 */
    renderPager(container, page, onChange) {
        if (!container) return;
        const { pageNo, pages, total } = page;
        if (!total) {
            container.innerHTML = '';
            return;
        }
        let html = '<button ' + (pageNo <= 1 ? 'disabled' : '') + ' data-page="' + (pageNo - 1) + '">上一页</button>';
        for (let i = 1; i <= pages; i++) {
            if (pages > 7 && i > 2 && i < pages - 1 && Math.abs(i - pageNo) > 1) {
                if (i === 3 || i === pages - 2) html += '<button disabled>…</button>';
                continue;
            }
            html += '<button class="' + (i === pageNo ? 'active' : '') + '" data-page="' + i + '">' + i + '</button>';
        }
        html += '<button ' + (pageNo >= pages ? 'disabled' : '') + ' data-page="' + (pageNo + 1) + '">下一页</button>';
        container.innerHTML = html;
        container.querySelectorAll('button[data-page]').forEach(btn => {
            btn.addEventListener('click', () => {
                const target = Number(btn.dataset.page);
                if (target >= 1 && target <= pages && target !== pageNo) {
                    onChange(target);
                }
            });
        });
    },

    /* 未登录跳转登录页 */
    requireLogin() {
        if (!Api.isLogin()) {
            UI.toast('请先登录', 'error');
            const back = encodeURIComponent(location.pathname + location.search);
            setTimeout(() => location.href = '/login.html?redirect=' + back, 600);
            return false;
        }
        return true;
    },

    query(name) {
        return new URLSearchParams(location.search).get(name);
    }
};
