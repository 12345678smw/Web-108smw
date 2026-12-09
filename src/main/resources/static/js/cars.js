/* 车辆列表页 */
const state = {
    pageNo: 1,
    pageSize: 9,
    keyword: '',
    categoryId: '',
    minPrice: '',
    maxPrice: '',
    sort: 'default',
    startDate: '',
    endDate: ''
};

function cardHtml(car) {
    const score = Number(car.avgScore || 0);
    const statusText = { 1: '可租', 2: '已预定', 3: '租赁中', 4: '维护中' }[car.status] || '--';
    const query = new URLSearchParams();
    query.set('id', car.id);
    if (state.startDate) query.set('startDate', state.startDate);
    if (state.endDate) query.set('endDate', state.endDate);
    return '' +
        '<a class="car-card" href="/car-detail.html?' + query.toString() + '">' +
            '<div class="car-cover">' +
                '<img src="' + (car.coverImage || '/img/cars/car1.jpg') + '" alt="' + UI.escape(car.carName) + '">' +
                '<span class="car-status">' + statusText + '</span>' +
            '</div>' +
            '<div class="car-body">' +
                '<div class="car-title">' + UI.escape(car.carName) + '</div>' +
                '<div class="car-meta">' +
                    '<span class="tag">' + UI.escape(car.categoryName || '-') + '</span>' +
                    '<span class="tag">' + car.seats + '座</span>' +
                    '<span class="tag">' + UI.escape(car.gearbox || '自动') + '</span>' +
                    '<span class="tag">' + UI.escape(car.fuelType || '汽油') + '</span>' +
                '</div>' +
                '<div class="car-foot">' +
                    '<div class="price"><strong>¥' + UI.money(car.dailyPrice) + '</strong><span> /天</span></div>' +
                    '<div class="score">' + (score > 0 ? '★ ' + score.toFixed(1) : '暂无评价') + '</div>' +
                '</div>' +
            '</div>' +
        '</a>';
}

async function loadCars() {
    const box = document.getElementById('car-list');
    box.innerHTML = '<div class="empty">正在加载车辆...</div>';
    try {
        const page = await Api.get('/api/cars/page', {
            pageNo: state.pageNo,
            pageSize: state.pageSize,
            keyword: state.keyword,
            categoryId: state.categoryId,
            minPrice: state.minPrice,
            maxPrice: state.maxPrice,
            sort: state.sort
        });
        document.getElementById('result-text').textContent = '共找到 ' + page.total + ' 辆车';
        box.innerHTML = page.list.length
            ? page.list.map(cardHtml).join('')
            : '<div class="empty"><div class="empty-icon">🔍</div>没有符合条件的车辆，试试调整筛选条件</div>';
        UI.renderPager(document.getElementById('pager'), page, pageNo => {
            state.pageNo = pageNo;
            loadCars();
            window.scrollTo({ top: 240, behavior: 'smooth' });
        });
    } catch (e) {
        box.innerHTML = '<div class="empty">加载失败：' + UI.escape(e.message) + '</div>';
        UI.toast(e.message, 'error');
    }
}

async function loadCategories() {
    try {
        const categories = await Api.get('/api/categories');
        const line = document.getElementById('category-line');
        line.innerHTML = '<span class="label">车型</span>' +
            ['<span class="chip' + (!state.categoryId ? ' active' : '') + '" data-id="">全部</span>']
                .concat(categories.map(c =>
                    '<span class="chip' + (String(c.id) === String(state.categoryId) ? ' active' : '') + '" data-id="' + c.id + '">' +
                    UI.escape(c.name) + '</span>'))
                .join('');
        line.querySelectorAll('.chip').forEach(chip => {
            chip.addEventListener('click', () => {
                state.categoryId = chip.dataset.id;
                state.pageNo = 1;
                loadCategories();
                loadCars();
            });
        });
    } catch (e) {
        UI.toast(e.message, 'error');
    }
}

function bindEvents() {
    document.getElementById('search-btn').addEventListener('click', () => {
        state.keyword = document.getElementById('keyword').value.trim();
        const price = document.getElementById('price-select').value;
        if (price) {
            const parts = price.split('-');
            state.minPrice = parts[0];
            state.maxPrice = parts[1];
        } else {
            state.minPrice = '';
            state.maxPrice = '';
        }
        state.sort = document.getElementById('sort-select').value;
        state.pageNo = 1;
        loadCars();
    });

    document.getElementById('keyword').addEventListener('keydown', e => {
        if (e.key === 'Enter') {
            document.getElementById('search-btn').click();
        }
    });

    document.getElementById('sort-select').addEventListener('change', e => {
        state.sort = e.target.value;
        state.pageNo = 1;
        loadCars();
    });

    document.getElementById('reset-btn').addEventListener('click', () => {
        state.keyword = '';
        state.categoryId = '';
        state.minPrice = '';
        state.maxPrice = '';
        state.sort = 'default';
        state.pageNo = 1;
        document.getElementById('keyword').value = '';
        document.getElementById('price-select').value = '';
        document.getElementById('sort-select').value = 'default';
        loadCategories();
        loadCars();
    });
}

document.addEventListener('DOMContentLoaded', () => {
    UI.renderHeader('cars');
    UI.renderFooter();

    state.categoryId = UI.query('categoryId') || '';
    state.startDate = UI.query('startDate') || '';
    state.endDate = UI.query('endDate') || '';
    if (state.startDate && state.endDate) {
        document.getElementById('date-text').textContent = '租期：' + state.startDate + ' 至 ' + state.endDate;
    }

    bindEvents();
    loadCategories();
    loadCars();
});
