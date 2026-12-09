/* 车辆详情与在线下单 */
let car = null;

function renderDetail(data) {
    document.title = data.carName + ' - 驰行租车';
    document.getElementById('crumb-name').textContent = data.carName;
    document.getElementById('car-cover').src = data.coverImage || '/img/cars/car1.jpg';
    document.getElementById('car-name').textContent = data.carName;
    document.getElementById('car-desc').textContent = data.description || '暂无更多介绍。';
    document.getElementById('booking-price').textContent = '¥' + UI.money(data.dailyPrice);
    document.getElementById('booking-deposit').textContent = '¥' + UI.money(data.deposit);
    document.getElementById('sum-deposit').textContent = '¥' + UI.money(data.deposit);

    const score = Number(data.avgScore || 0);
    document.getElementById('car-tags').innerHTML = [
        data.categoryName, data.brand + ' ' + (data.model || ''), data.seats + ' 座',
        data.gearbox, data.fuelType, (score > 0 ? '★ ' + score.toFixed(1) : '暂无评分')
    ].filter(Boolean).map(t => '<span class="tag">' + UI.escape(t) + '</span>').join('');

    document.getElementById('car-params').innerHTML = [
        ['车牌号', data.plateNumber],
        ['品牌', data.brand],
        ['年款', data.model || '-'],
        ['座位数', data.seats + ' 座'],
        ['变速箱', data.gearbox || '-'],
        ['能源类型', data.fuelType || '-'],
        ['行驶里程', data.mileage + ' 万公里'],
        ['累计租赁', data.rentCount + ' 次'],
        ['日租金', '¥' + UI.money(data.dailyPrice)],
        ['押金', '¥' + UI.money(data.deposit)],
        ['车辆状态', { 1: '可租', 2: '已预定', 3: '租赁中', 4: '维护中' }[data.status] || '-']
    ].map(item => '<div class="param"><span>' + item[0] + '</span><strong>' + UI.escape(String(item[1])) + '</strong></div>').join('');

    document.getElementById('review-count').textContent = '(' + (data.reviewCount || 0) + ' 条)';

    if (data.status !== 1) {
        const btn = document.getElementById('submit-btn');
        btn.disabled = true;
        btn.textContent = '该车辆当前不可租赁';
    }
}

async function loadReviews(carId) {
    const box = document.getElementById('review-list');
    try {
        const list = await Api.get('/api/cars/' + carId + '/reviews');
        if (!list.length) {
            box.innerHTML = '<div class="empty" style="padding:36px 0"><div class="empty-icon">💬</div>暂无评价，快来成为第一个评价的用户</div>';
            return;
        }
        box.innerHTML = list.map(item =>
            '<div class="review">' +
                '<span class="avatar">' + UI.escape((item.nickname || '游').slice(0, 1)) + '</span>' +
                '<div style="flex:1">' +
                    '<div class="review-head">' +
                        '<strong>' + UI.escape(item.nickname || '匿名用户') + '</strong>' +
                        '<span class="stars">' + '★'.repeat(item.rating) + '☆'.repeat(5 - item.rating) + '</span>' +
                        '<span class="review-date">' + UI.escape(item.createTime || '') + '</span>' +
                    '</div>' +
                    '<div style="font-size:14px;color:#475569">' + UI.escape(item.content || '') + '</div>' +
                '</div>' +
            '</div>'
        ).join('');
    } catch (e) {
        box.innerHTML = '<div class="empty">评价加载失败</div>';
    }
}

function calcPrice() {
    if (!car) return;
    const start = document.getElementById('start-date').value;
    const end = document.getElementById('end-date').value;
    if (!start || !end) return;
    const days = Math.round((new Date(end) - new Date(start)) / 86400000);
    const validDays = days > 0 ? days : 0;
    document.getElementById('sum-days').textContent = validDays + ' 天';
    document.getElementById('sum-rent').textContent = '¥' + UI.money(Number(car.dailyPrice) * validDays);
}

function bindBooking() {
    const start = document.getElementById('start-date');
    const end = document.getElementById('end-date');
    const fromQueryStart = UI.query('startDate');
    const fromQueryEnd = UI.query('endDate');

    start.value = fromQueryStart || UI.today();
    end.value = fromQueryEnd || UI.addDays(start.value, 1);
    start.min = UI.today();
    end.min = UI.addDays(start.value, 1);

    start.addEventListener('change', () => {
        end.min = UI.addDays(start.value, 1);
        if (end.value <= start.value) {
            end.value = UI.addDays(start.value, 1);
        }
        calcPrice();
    });
    end.addEventListener('change', calcPrice);

    const user = Api.user();
    if (user) {
        document.getElementById('contact-name').value = user.nickname || '';
    }

    document.getElementById('submit-btn').addEventListener('click', async () => {
        if (!UI.requireLogin()) return;
        const startDate = start.value;
        const endDate = end.value;
        const contactName = document.getElementById('contact-name').value.trim();
        const contactPhone = document.getElementById('contact-phone').value.trim();
        const remark = document.getElementById('remark').value.trim();

        if (!startDate || !endDate) return UI.toast('请选择租车日期', 'error');
        if (endDate <= startDate) return UI.toast('还车日期必须晚于取车日期', 'error');
        if (!contactName) return UI.toast('请输入联系人姓名', 'error');
        if (!/^1[3-9]\d{9}$/.test(contactPhone)) return UI.toast('请输入正确的手机号', 'error');

        const btn = document.getElementById('submit-btn');
        btn.disabled = true;
        try {
            await Api.post('/api/user/orders', {
                carId: car.id,
                startDate: startDate,
                endDate: endDate,
                contactName: contactName,
                contactPhone: contactPhone,
                remark: remark
            });
            UI.toast('下单成功，正在跳转到我的订单', 'success');
            setTimeout(() => location.href = '/my-orders.html', 800);
        } catch (e) {
            UI.toast(e.message, 'error');
            btn.disabled = false;
        }
    });
}

document.addEventListener('DOMContentLoaded', async () => {
    UI.renderHeader('cars');
    UI.renderFooter();

    const id = UI.query('id');
    if (!id) {
        location.href = '/cars.html';
        return;
    }
    try {
        car = await Api.get('/api/cars/' + id);
        renderDetail(car);
        calcPrice();
        loadReviews(id);
        bindBooking();
    } catch (e) {
        UI.toast(e.message, 'error');
        document.getElementById('car-name').textContent = '车辆不存在';
    }
});
