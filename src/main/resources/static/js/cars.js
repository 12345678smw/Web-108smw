/* 车辆列表页 */
const state = {
    pageNo: 1,
    pageSize: 9,
    keyword: '',
    categoryId: '',
    price: '',
    sort: 'default',
    onlyAvailable: false,
    seats: '',
    gearbox: '',
    startDate: '',
    endDate: ''
};

const SEAT_OPTIONS = [
    { value: '', text: '全部' },
    { value: '4', text: '4 座' },
    { value: '5', text: '5 座' },
    { value: '7', text: '7 座' }
];

const GEARBOX_OPTIONS = [
    { value: '', text: '全部' },
    { value: '自动', text: '自动挡' },
    { value: '手动', text: '手动挡' }
];

const SKELETON_HTML =
    '<div class="skeleton-card">' +
        '<div class="sk-cover"></div>' +
        '<div class="sk-line"></div>' +
        '<div class="sk-line short"></div>' +
    '</div>';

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
                '<img src="' + (car.coverImage || '/img/cars/car1.jpg') + '" alt="' + UI.escape(car.carName) + '" loading="lazy">' +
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

function hasFilter() {
    return !!(state.keyword || state.categoryId || state.price || state.onlyAvailable || state.seats || state.gearbox);
}

/* 把当前筛选条件写回地址栏，刷新或分享链接不丢筛选 */
function syncUrl() {
    const params = new URLSearchParams();
    if (state.keyword) params.set('kw', state.keyword);
    if (state.categoryId) params.set('categoryId', state.categoryId);
    if (state.price) params.set('price', state.price);
    if (state.sort && state.sort !== 'default') params.set('sort', state.sort);
    if (state.onlyAvailable) params.set('available', '1');
    if (state.seats) params.set('seats', state.seats);
    if (state.gearbox) params.set('gearbox', state.gearbox);
    if (state.pageNo > 1) params.set('pageNo', state.pageNo);
    if (state.startDate) params.set('startDate', state.startDate);
    if (state.endDate) params.set('endDate', state.endDate);
    const query = params.toString();
    history.replaceState(null, '', location.pathname + (query ? '?' + query : ''));
}

async function loadCars() {
    const box = document.getElementById('car-list');
    box.innerHTML = new Array(6).fill(SKELETON_HTML).join('');
    document.getElementById('pager').innerHTML = '';

    const priceParts = state.price ? state.price.split('-') : ['', ''];
    try {
        const page = await Api.get('/api/cars/page', {
            pageNo: state.pageNo,
            pageSize: state.pageSize,
            keyword: state.keyword,
            categoryId: state.categoryId,
            minPrice: priceParts[0],
            maxPrice: priceParts[1],
            status: state.onlyAvailable ? 1 : '',
            seats: state.seats,
            gearbox: state.gearbox,
            sort: state.sort
        });
        document.getElementById('result-text').textContent = '共找到 ' + page.total + ' 辆车';
        if (!page.list.length) {
            box.innerHTML =
                '<div class="empty" style="grid-column:1/-1"><div class="empty-icon">🔍</div>' +
                    (hasFilter() ? '没有符合条件的车辆，试试放宽筛选条件' : '暂无在售车辆，请稍后再来') +
                    (hasFilter() ? '<br><button class="btn btn-ghost btn-sm" onclick="resetFilters()">清空筛选条件</button>' : '') +
                '</div>';
        } else {
            box.innerHTML = page.list.map(cardHtml).join('');
        }
        UI.renderPager(document.getElementById('pager'), page, pageNo => {
            state.pageNo = pageNo;
            syncUrl();
            loadCars();
            window.scrollTo({ top: 240, behavior: 'smooth' });
        });
    } catch (e) {
        box.innerHTML = '<div class="empty" style="grid-column:1/-1">加载失败：' + UI.escape(e.message) + '</div>';
        UI.toast(e.message, 'error');
    }
}

/* 通用胶囊筛选组 */
function renderChips(containerId, options, activeValue, onPick) {
    const line = document.getElementById(containerId);
    const label = line.querySelector('.label');
    line.innerHTML = '';
    if (label) line.appendChild(label);
    options.forEach(item => {
        const chip = document.createElement('span');
        chip.className = 'chip' + (String(item.value) === String(activeValue) ? ' active' : '');
        chip.textContent = item.text;
        chip.addEventListener('click', () => onPick(item.value));
        line.appendChild(chip);
    });
}

function renderSeats() {
    renderChips('seats-line', SEAT_OPTIONS, state.seats, value => {
        state.seats = value;
        state.pageNo = 1;
        renderSeats();
        syncUrl();
        loadCars();
    });
}

function renderGearbox() {
    renderChips('gearbox-line', GEARBOX_OPTIONS, state.gearbox, value => {
        state.gearbox = value;
        state.pageNo = 1;
        renderGearbox();
        syncUrl();
        loadCars();
    });
}

async function loadCategories() {
    try {
        const categories = await Api.get('/api/categories');
        renderChips('category-line',
            [{ value: '', text: '全部' }].concat(categories.map(c => ({ value: c.id, text: c.name }))),
            state.categoryId,
            value => {
                state.categoryId = value;
                state.pageNo = 1;
                loadCategories();
                syncUrl();
                loadCars();
            });
    } catch (e) {
        UI.toast(e.message, 'error');
    }
}

function applyFilterForm() {
    state.keyword = document.getElementById('keyword').value.trim();
    state.price = document.getElementById('price-select').value;
    state.sort = document.getElementById('sort-select').value;
    state.onlyAvailable = document.getElementById('only-available').checked;
    state.pageNo = 1;
    syncUrl();
    loadCars();
}

function resetFilters() {
    state.keyword = '';
    state.categoryId = '';
    state.price = '';
    state.sort = 'default';
    state.onlyAvailable = false;
    state.seats = '';
    state.gearbox = '';
    state.pageNo = 1;
    document.getElementById('keyword').value = '';
    document.getElementById('price-select').value = '';
    document.getElementById('sort-select').value = 'default';
    document.getElementById('only-available').checked = false;
    renderSeats();
    renderGearbox();
    loadCategories();
    syncUrl();
    loadCars();
}

/* 供空状态按钮调用 */
window.resetFilters = resetFilters;

function bindEvents() {
    document.getElementById('search-btn').addEventListener('click', applyFilterForm);

    document.getElementById('keyword').addEventListener('keydown', e => {
        if (e.key === 'Enter') applyFilterForm();
    });

    document.getElementById('price-select').addEventListener('change', applyFilterForm);
    document.getElementById('sort-select').addEventListener('change', applyFilterForm);

    document.getElementById('only-available').addEventListener('change', e => {
        state.onlyAvailable = e.target.checked;
        state.pageNo = 1;
        syncUrl();
        loadCars();
    });

    document.getElementById('reset-btn').addEventListener('click', resetFilters);
}

/* 从地址栏恢复筛选条件 */
function restoreFromUrl() {
    const params = new URLSearchParams(location.search);
    state.keyword = params.get('kw') || '';
    state.categoryId = params.get('categoryId') || '';
    state.price = params.get('price') || '';
    state.sort = params.get('sort') || 'default';
    state.onlyAvailable = params.get('available') === '1';
    state.seats = params.get('seats') || '';
    state.gearbox = params.get('gearbox') || '';
    state.pageNo = Number(params.get('pageNo') || 1) || 1;
    state.startDate = params.get('startDate') || '';
    state.endDate = params.get('endDate') || '';

    document.getElementById('keyword').value = state.keyword;
    document.getElementById('price-select').value = state.price;
    document.getElementById('sort-select').value = state.sort;
    document.getElementById('only-available').checked = state.onlyAvailable;

    if (state.startDate && state.endDate) {
        document.getElementById('date-text').textContent = '租期：' + state.startDate + ' 至 ' + state.endDate;
    }
}

document.addEventListener('DOMContentLoaded', () => {
    UI.renderHeader('cars');
    UI.renderFooter();

    restoreFromUrl();
    bindEvents();
    renderSeats();
    renderGearbox();
    loadCategories();
    loadCars();
});
