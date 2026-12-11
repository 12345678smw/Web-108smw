/* 我的订单 */
const orderState = { pageNo: 1, pageSize: 5, status: '' };
let currentUser = null;

/* 待支付订单建议支付时限（分钟） */
const PAY_LIMIT_MINUTES = 30;

function parseTime(str) {
    if (!str) return null;
    const date = new Date(String(str).replace(' ', 'T'));
    return isNaN(date.getTime()) ? null : date;
}

/* 待支付倒计时 */
function updateCountdowns() {
    document.querySelectorAll('.countdown[data-create]').forEach(el => {
        const created = parseTime(el.dataset.create);
        if (!created) return;
        const left = created.getTime() + PAY_LIMIT_MINUTES * 60000 - Date.now();
        if (left <= 0) {
            el.classList.add('expired');
            el.textContent = '支付已超时，建议取消后重新下单';
            return;
        }
        const totalSeconds = Math.floor(left / 1000);
        const mm = String(Math.floor(totalSeconds / 60)).padStart(2, '0');
        const ss = String(totalSeconds % 60).padStart(2, '0');
        el.textContent = '支付剩余 ' + mm + ':' + ss;
    });
}

async function loadProfile() {
    try {
        currentUser = await Api.get('/api/user/profile');
        const name = currentUser.nickname || currentUser.username;
        document.getElementById('profile-avatar').textContent = name.slice(0, 1);
        document.getElementById('profile-nickname').textContent = name;
        document.getElementById('profile-username').textContent = '@' + currentUser.username;
        document.getElementById('profile-phone').textContent = currentUser.phone || '未填写';
        document.getElementById('profile-email').textContent = currentUser.email || '未填写';
        document.getElementById('profile-time').textContent = currentUser.createTime || '-';
    } catch (e) {
        UI.toast(e.message, 'error');
    }
}

function actionButtons(order) {
    const buttons = [];
    if (order.status === 0) {
        buttons.push('<button class="btn btn-primary btn-sm" onclick="OrderPage.pay(' + order.id + ')">去支付</button>');
        buttons.push('<button class="btn btn-ghost btn-sm" onclick="OrderPage.cancel(' + order.id + ')">取消订单</button>');
    } else if (order.status === 1) {
        buttons.push('<button class="btn btn-ghost btn-sm" onclick="OrderPage.cancel(' + order.id + ')">取消订单</button>');
    } else if (order.status === 3) {
        if (Number(order.reviewed) === 0) {
            buttons.push('<button class="btn btn-primary btn-sm" onclick="OrderPage.openReview(' + order.id + ')">评价车辆</button>');
        } else {
            buttons.push('<button class="btn btn-ghost btn-sm" disabled>已评价</button>');
        }
    }
    buttons.push('<button class="btn btn-ghost btn-sm" onclick="OrderPage.openDetail(' + order.id + ')">订单详情</button>');
    buttons.push('<button class="btn btn-ghost btn-sm" onclick="location.href=\'/car-detail.html?id=' + order.carId + '\'">查看车辆</button>');
    return buttons.join('');
}

function renderOrders(list) {
    const box = document.getElementById('order-list');
    if (!list.length) {
        box.innerHTML = '<div class="empty"><div class="empty-icon">🧾</div>暂无相关订单，去挑一辆喜欢的车吧</div>';
        return;
    }
    box.innerHTML = list.map(order =>
        '<div class="order-card">' +
            '<div class="order-head">' +
                '<span>订单号：' + UI.escape(order.orderNo) + '</span>' +
                '<span>下单时间：' + UI.escape(order.createTime || '') + '</span>' +
                (order.status === 0
                    ? '<span class="countdown" data-create="' + UI.escape(order.createTime || '') + '">支付剩余 --:--</span>'
                    : '') +
                UI.orderBadge(order.status) +
            '</div>' +
            '<div class="order-body">' +
                '<img src="' + (order.coverImage || '/img/cars/car1.jpg') + '" alt="">' +
                '<div class="order-info">' +
                    '<h3>' + UI.escape(order.carName) + '</h3>' +
                    '<div class="meta">' + UI.escape(order.plateNumber || '') + ' · ' + order.days + ' 天 · ' +
                        order.startDate + ' 至 ' + order.endDate + '</div>' +
                    '<div class="meta">联系人：' + UI.escape(order.contactName) + '　' + UI.escape(order.contactPhone) + '</div>' +
                    (order.remark ? '<div class="meta">备注：' + UI.escape(order.remark) + '</div>' : '') +
                    (order.reviewed && order.reviewContent
                        ? '<div class="review-echo"><span class="stars">' + '★'.repeat(order.reviewRating || 0) + '</span>' +
                            UI.escape(order.reviewContent) + '</div>'
                        : '') +
                '</div>' +
                '<div class="order-amount">' +
                    '<strong>¥' + UI.money(order.totalAmount) + '</strong>' +
                    '<span>押金 ¥' + UI.money(order.deposit) + '</span>' +
                '</div>' +
            '</div>' +
            '<div class="order-actions">' + actionButtons(order) + '</div>' +
        '</div>'
    ).join('');
}

async function loadOrders() {
    const box = document.getElementById('order-list');
    box.innerHTML = '<div class="empty">正在加载订单...</div>';
    try {
        const page = await Api.get('/api/user/orders/page', {
            pageNo: orderState.pageNo,
            pageSize: orderState.pageSize,
            status: orderState.status
        });
        renderOrders(page.list);
        updateCountdowns();
        UI.renderPager(document.getElementById('pager'), page, pageNo => {
            orderState.pageNo = pageNo;
            loadOrders();
        });
    } catch (e) {
        box.innerHTML = '<div class="empty">订单加载失败：' + UI.escape(e.message) + '</div>';
    }
}

const OrderPage = {
    async pay(id) {
        if (!confirm('确认支付该订单？')) return;
        try {
            await Api.put('/api/user/orders/' + id + '/pay');
            UI.toast('支付成功', 'success');
            loadOrders();
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    async cancel(id) {
        if (!confirm('确认取消该订单？')) return;
        try {
            await Api.put('/api/user/orders/' + id + '/cancel');
            UI.toast('订单已取消', 'success');
            loadOrders();
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    openDetail(orderId) {
        Api.get('/api/user/orders/' + orderId).then(order => {
            const rent = Number(order.totalAmount || 0);
            const deposit = Number(order.deposit || 0);
            const statusText = (ORDER_STATUS[order.status] || {}).text || '-';
            const rows = list => list.map(row =>
                '<div class="detail-row"><span>' + row[0] + '</span><strong>' + UI.escape(String(row[1])) + '</strong></div>'
            ).join('');
            const html =
                '<div class="detail-section"><h4>车辆信息</h4>' +
                    '<div class="detail-row"><span>车辆</span><strong>' + UI.escape(order.carName) + '</strong></div>' +
                    rows([
                        ['车牌号', order.plateNumber || '-'],
                        ['租期', order.startDate + ' 至 ' + order.endDate],
                        ['租赁天数', order.days + ' 天']
                    ]) +
                '</div>' +
                '<div class="detail-section"><h4>费用明细</h4>' +
                    rows([
                        ['日租金', '¥' + UI.money(order.dailyPrice)],
                        ['租金小计', '¥' + UI.money(rent)],
                        ['押金（可退）', '¥' + UI.money(deposit)],
                        ['合计', '¥' + UI.money(rent + deposit)]
                    ]) +
                '</div>' +
                '<div class="detail-section"><h4>取还车信息</h4>' +
                    rows([
                        ['联系人', order.contactName || '-'],
                        ['联系电话', order.contactPhone || '-'],
                        ['备注', order.remark || '无']
                    ]) +
                '</div>' +
                '<div class="detail-section"><h4>订单信息</h4>' +
                    rows([
                        ['订单号', order.orderNo],
                        ['下单时间', order.createTime || '-'],
                        ['订单状态', statusText]
                    ]) +
                '</div>' +
                (order.reviewed && order.reviewContent
                    ? '<div class="review-echo"><span class="stars">' + '★'.repeat(order.reviewRating || 0) + '</span>' +
                        UI.escape(order.reviewContent) + '</div>'
                    : '');
            UI.openModal('订单详情', html, '<button class="btn btn-ghost" onclick="UI.closeModal()">关闭</button>');
        }).catch(e => UI.toast(e.message, 'error'));
    },

    openReview(orderId) {
        UI.openModal('评价车辆',
            '<div class="stars-picker" id="stars-picker">' +
                [1, 2, 3, 4, 5].map(i => '<span data-value="' + i + '" class="' + (i <= 5 ? 'active' : '') + '">★</span>').join('') +
            '</div>' +
            '<div class="field"><label>评价内容</label>' +
                '<textarea class="textarea" id="review-content" maxlength="500" placeholder="说说这次用车的感受（最多 500 字）"></textarea>' +
            '</div>',
            '<button class="btn btn-ghost" onclick="UI.closeModal()">取消</button>' +
            '<button class="btn btn-primary" id="review-submit">提交评价</button>');

        let rating = 5;
        const picker = document.getElementById('stars-picker');
        const applyStars = value => {
            picker.querySelectorAll('span').forEach(star => {
                star.classList.toggle('active', Number(star.dataset.value) <= value);
            });
        };
        picker.querySelectorAll('span').forEach(star => {
            star.addEventListener('click', () => {
                rating = Number(star.dataset.value);
                applyStars(rating);
            });
        });

        document.getElementById('review-submit').addEventListener('click', async () => {
            const content = document.getElementById('review-content').value.trim();
            if (content.length < 5) return UI.toast('评价内容至少 5 个字', 'error');
            try {
                await Api.post('/api/user/reviews', { orderId, rating, content });
                UI.toast('评价成功，感谢你的反馈', 'success');
                UI.closeModal();
                loadOrders();
            } catch (e) {
                UI.toast(e.message, 'error');
            }
        });
    },

    openProfile() {
        if (!currentUser) return;
        UI.openModal('编辑个人资料',
            '<div class="field"><label>昵称</label><input class="input" id="edit-nickname" value="' + UI.escape(currentUser.nickname || '') + '"></div>' +
            '<div class="field"><label>手机号</label><input class="input" id="edit-phone" maxlength="11" value="' + UI.escape(currentUser.phone || '') + '"></div>' +
            '<div class="field"><label>邮箱</label><input class="input" id="edit-email" value="' + UI.escape(currentUser.email || '') + '"></div>',
            '<button class="btn btn-ghost" onclick="UI.closeModal()">取消</button>' +
            '<button class="btn btn-primary" id="profile-submit">保存</button>');

        document.getElementById('profile-submit').addEventListener('click', async () => {
            const nickname = document.getElementById('edit-nickname').value.trim();
            const phone = document.getElementById('edit-phone').value.trim();
            const email = document.getElementById('edit-email').value.trim();
            if (!nickname) return UI.toast('昵称不能为空', 'error');
            if (phone && !/^1[3-9]\d{9}$/.test(phone)) return UI.toast('手机号格式不正确', 'error');
            try {
                currentUser = await Api.put('/api/user/profile', { nickname, phone, email });
                const saved = Api.user();
                saved.nickname = currentUser.nickname;
                Api.saveLogin(Object.assign({ token: Api.token() }, saved));
                UI.toast('资料已更新', 'success');
                UI.closeModal();
                loadProfile();
                UI.renderHeader('orders');
            } catch (e) {
                UI.toast(e.message, 'error');
            }
        });
    }
};

document.addEventListener('DOMContentLoaded', () => {
    UI.renderHeader('orders');
    UI.renderFooter();
    if (!UI.requireLogin()) return;

    document.getElementById('order-tabs').querySelectorAll('.order-tab').forEach(tab => {
        tab.addEventListener('click', () => {
            document.querySelectorAll('.order-tab').forEach(t => t.classList.remove('active'));
            tab.classList.add('active');
            orderState.status = tab.dataset.status;
            orderState.pageNo = 1;
            loadOrders();
        });
    });

    document.getElementById('edit-profile').addEventListener('click', OrderPage.openProfile);

    loadProfile();
    loadOrders();
    setInterval(updateCountdowns, 1000);
});
