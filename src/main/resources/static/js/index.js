/* 首页：轮播图、分类、热门车辆 */
let sliderTimer = null;

function renderCarCards(cars) {
    if (!cars || cars.length === 0) {
        return '<div class="empty"><div class="empty-icon">🚗</div>暂无车辆</div>';
    }
    return cars.map(car => {
        const score = Number(car.avgScore || 0);
        const stars = score > 0 ? '★ ' + score.toFixed(1) : '暂无评价';
        return '' +
            '<a class="car-card" href="/car-detail.html?id=' + car.id + '">' +
                '<div class="car-cover">' +
                    '<img src="' + (car.coverImage || '/img/cars/car1.jpg') + '" alt="' + UI.escape(car.carName) + '">' +
                    '<span class="car-status">' + (car.status === 1 ? '可租' : '已预定') + '</span>' +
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
                        '<div class="score">' + stars + '</div>' +
                    '</div>' +
                '</div>' +
            '</a>';
    }).join('');
}

async function loadBanners() {
    try {
        const banners = await Api.get('/api/banners');
        const slider = document.getElementById('hero-slider');
        const dots = document.getElementById('hero-dots');
        if (!banners.length) {
            slider.innerHTML = '<div class="hero-slide active"><img src="/img/banners/banner1.jpg" alt=""></div>';
            return;
        }
        slider.innerHTML = banners.map((item, index) =>
            '<div class="hero-slide ' + (index === 0 ? 'active' : '') + '"><img src="' + item.imageUrl + '" alt="' + UI.escape(item.title) + '"></div>'
        ).join('');
        dots.innerHTML = banners.map((item, index) =>
            '<span class="' + (index === 0 ? 'active' : '') + '" data-index="' + index + '"></span>'
        ).join('');

        let current = 0;
        const go = index => {
            const slides = slider.querySelectorAll('.hero-slide');
            const dotItems = dots.querySelectorAll('span');
            slides[current].classList.remove('active');
            dotItems[current].classList.remove('active');
            current = index;
            slides[current].classList.add('active');
            dotItems[current].classList.add('active');
        };
        dots.querySelectorAll('span').forEach(dot => {
            dot.addEventListener('click', () => go(Number(dot.dataset.index)));
        });
        sliderTimer = setInterval(() => go((current + 1) % banners.length), 5000);
    } catch (e) {
        UI.toast(e.message, 'error');
    }
}

async function loadCategories() {
    try {
        const categories = await Api.get('/api/categories');
        const select = document.getElementById('category-select');
        select.innerHTML = '<option value="">全部车型</option>' + categories.map(c =>
            '<option value="' + c.id + '">' + UI.escape(c.name) + '</option>').join('');

        const row = document.getElementById('cat-row');
        row.innerHTML = '<span class="cat-chip active" data-id="">全部</span>' + categories.map(c =>
            '<span class="cat-chip" data-id="' + c.id + '">' + UI.escape(c.icon || '') + ' ' + UI.escape(c.name) + '</span>').join('');

        row.querySelectorAll('.cat-chip').forEach(chip => {
            chip.addEventListener('click', () => {
                row.querySelectorAll('.cat-chip').forEach(c => c.classList.remove('active'));
                chip.classList.add('active');
                loadHotCars(chip.dataset.id);
            });
        });
    } catch (e) {
        UI.toast(e.message, 'error');
    }
}

async function loadHotCars(categoryId) {
    const box = document.getElementById('hot-cars');
    try {
        const page = await Api.get('/api/cars/page', { pageNo: 1, pageSize: 6, categoryId: categoryId || null, sort: 'hot' });
        box.innerHTML = renderCarCards(page.list);
    } catch (e) {
        box.innerHTML = '<div class="empty">车辆加载失败：' + UI.escape(e.message) + '</div>';
    }
}

function bindSearch() {
    const start = document.getElementById('start-date');
    const end = document.getElementById('end-date');
    start.value = UI.today();
    end.value = UI.addDays(UI.today(), 1);
    start.min = UI.today();
    end.min = UI.today();

    start.addEventListener('change', () => {
        if (start.value >= end.value) {
            end.value = UI.addDays(start.value, 1);
        }
        end.min = UI.addDays(start.value, 1);
    });

    document.getElementById('search-form').addEventListener('submit', e => {
        e.preventDefault();
        const params = new URLSearchParams();
        params.set('startDate', start.value);
        params.set('endDate', end.value);
        const categoryId = document.getElementById('category-select').value;
        if (categoryId) params.set('categoryId', categoryId);
        location.href = '/cars.html?' + params.toString();
    });
}

document.addEventListener('DOMContentLoaded', () => {
    UI.renderHeader('home');
    UI.renderFooter();
    loadBanners();
    loadCategories();
    loadHotCars();
    bindSearch();
});
