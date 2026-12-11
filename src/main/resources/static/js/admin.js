/* 管理后台：概览、车辆、分类、轮播图、订单、用户、评价、日志 */
const Admin = {
    categories: [],
    carState: { pageNo: 1, pageSize: 10, keyword: '', categoryId: '', status: '' },
    orderState: { pageNo: 1, pageSize: 10, keyword: '', status: '' },
    userState: { pageNo: 1, pageSize: 10, keyword: '', status: '' },
    reviewState: { pageNo: 1, pageSize: 10 },
    logState: { pageNo: 1, pageSize: 10, module: '' },

    async init() {
        if (!Api.isLogin() || !Api.isAdmin()) {
            UI.toast('请先使用管理员账号登录', 'error');
            setTimeout(() => location.href = '/login.html?redirect=' + encodeURIComponent('/admin/index.html'), 800);
            return;
        }
        const user = Api.user();
        document.getElementById('admin-who').textContent = '管理员：' + (user.nickname || user.username);

        document.querySelectorAll('.admin-nav-item[data-page]').forEach(item => {
            item.addEventListener('click', () => Admin.switchPage(item.dataset.page));
        });

        this.bindCarEvents();
        this.bindOrderEvents();
        this.bindUserEvents();
        this.bindReviewEvents();
        this.bindLogEvents();

        await this.loadCategoryCache();
        this.switchPage('dashboard');
    },

    switchPage(page) {
        const titles = {
            dashboard: '数据概览', cars: '车辆管理', categories: '分类管理', banners: '轮播图管理',
            orders: '订单管理', users: '用户管理', reviews: '评价管理', logs: '操作日志'
        };
        document.querySelectorAll('.admin-nav-item[data-page]').forEach(item => {
            item.classList.toggle('active', item.dataset.page === page);
        });
        document.querySelectorAll('.admin-section').forEach(section => section.classList.remove('active'));
        document.getElementById('sec-' + page).classList.add('active');
        document.getElementById('page-title').textContent = titles[page] || '';

        if (page === 'dashboard') this.loadDashboard();
        if (page === 'cars') this.loadCars(1);
        if (page === 'categories') this.loadCategories();
        if (page === 'banners') this.loadBanners();
        if (page === 'orders') this.loadOrders(1);
        if (page === 'users') this.loadUsers(1);
        if (page === 'reviews') this.loadReviews(1);
        if (page === 'logs') this.loadLogs(1);
    },

    logout() {
        UI.logout();
    },

    /* ==================== 数据概览 ==================== */
    async loadDashboard() {
        try {
            const data = await Api.get('/api/admin/stats/overview');
            document.getElementById('stat-users').textContent = data.userCount;
            document.getElementById('stat-cars').textContent = data.carCount + '（' + data.availableCarCount + '）';
            document.getElementById('stat-orders').textContent = data.orderCount + '（' + data.unpaidOrderCount + '）';
            document.getElementById('stat-revenue').textContent = '¥' + UI.money(data.revenue);

            const trend = data.weekTrend || [];
            const max = Math.max(1, ...trend.map(item => Number(item.value)));
            document.getElementById('trend-chart').innerHTML = trend.length
                ? trend.map(item =>
                    '<div class="chart-bar">' +
                        '<span class="num">' + item.value + '</span>' +
                        '<div class="bar" style="height:' + Math.max(6, Number(item.value) / max * 100) + '%"></div>' +
                        '<span class="cap">' + item.label + '</span>' +
                    '</div>').join('')
                : '<div class="empty" style="height:120px">暂无数据</div>';

            const dist = data.categoryStat || [];
            const distMax = Math.max(1, ...dist.map(item => Number(item.value)));
            document.getElementById('cat-dist').innerHTML = dist.map(item =>
                '<div class="dist-row">' +
                    '<span class="name">' + UI.escape(item.label) + '</span>' +
                    '<span class="track"><span class="fill" style="width:' + (Number(item.value) / distMax * 100) + '%"></span></span>' +
                    '<span class="value">' + item.value + '</span>' +
                '</div>').join('') || '<div class="empty">暂无数据</div>';

            document.getElementById('recent-orders').innerHTML = (data.recentOrders || []).map(order =>
                '<tr>' +
                    '<td>' + UI.escape(order.orderNo) + '</td>' +
                    '<td>' + UI.escape(order.carName) + '</td>' +
                    '<td>' + UI.escape(order.userNickname || order.username || '') + '</td>' +
                    '<td>' + order.startDate + ' ~ ' + order.endDate + '</td>' +
                    '<td class="txt-strong">¥' + UI.money(order.totalAmount) + '</td>' +
                    '<td>' + UI.orderBadge(order.status) + '</td>' +
                    '<td class="txt-muted">' + UI.escape(order.createTime) + '</td>' +
                '</tr>').join('') || '<tr><td colspan="7" class="txt-muted">暂无订单</td></tr>';
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    /* ==================== 分类 ==================== */
    async loadCategoryCache() {
        this.categories = await Api.get('/api/admin/categories');
        const filter = document.getElementById('car-category-filter');
        filter.innerHTML = '<option value="">全部分类</option>' + this.categories.map(c =>
            '<option value="' + c.id + '">' + UI.escape(c.name) + '</option>').join('');
    },

    categoryOptions(selected) {
        return '<option value="">请选择分类</option>' + this.categories.map(c =>
            '<option value="' + c.id + '" ' + (Number(selected) === c.id ? 'selected' : '') + '>' +
            UI.escape(c.name) + '</option>').join('');
    },

    async loadCategories() {
        await this.loadCategoryCache();
        document.getElementById('category-tbody').innerHTML = this.categories.map(c =>
            '<tr>' +
                '<td>' + c.id + '</td>' +
                '<td class="txt-strong">' + UI.escape(c.name) + '</td>' +
                '<td>' + UI.escape(c.icon || '') + '</td>' +
                '<td>' + (c.sort == null ? 0 : c.sort) + '</td>' +
                '<td>' + (c.status === 1 ? '<span class="badge badge-green">启用</span>' : '<span class="badge badge-gray">停用</span>') + '</td>' +
                '<td><div class="row-actions">' +
                    '<button class="link-btn" onclick="Admin.openCategoryForm(' + c.id + ')">编辑</button>' +
                    '<button class="link-btn danger" onclick="Admin.deleteCategory(' + c.id + ')">删除</button>' +
                '</div></td>' +
            '</tr>').join('') || '<tr><td colspan="6" class="txt-muted">暂无分类</td></tr>';
        this.bindCategoryAdd();
    },

    bindCategoryAdd() {
        document.getElementById('category-add').onclick = () => Admin.openCategoryForm(null);
    },

    openCategoryForm(id) {
        const item = id ? this.categories.find(c => c.id === id) : { name: '', icon: '', sort: 0, status: 1 };
        UI.openModal(id ? '编辑分类' : '新增分类',
            '<div class="field"><label>分类名称</label><input class="input" id="cat-name" value="' + UI.escape(item.name) + '"></div>' +
            '<div class="field"><label>图标（emoji）</label><input class="input" id="cat-icon" value="' + UI.escape(item.icon || '') + '" placeholder="如 🚗"></div>' +
            '<div class="field"><label>排序号（越小越靠前）</label><input class="input" type="number" id="cat-sort" value="' + (item.sort || 0) + '"></div>' +
            '<div class="field"><label>状态</label><select class="select" id="cat-status">' +
                '<option value="1" ' + (item.status === 1 ? 'selected' : '') + '>启用</option>' +
                '<option value="0" ' + (item.status === 0 ? 'selected' : '') + '>停用</option>' +
            '</select></div>',
            '<button class="btn btn-ghost" onclick="UI.closeModal()">取消</button>' +
            '<button class="btn btn-primary" id="cat-save">保存</button>');

        document.getElementById('cat-save').onclick = async () => {
            const body = {
                name: document.getElementById('cat-name').value.trim(),
                icon: document.getElementById('cat-icon').value.trim(),
                sort: Number(document.getElementById('cat-sort').value || 0),
                status: Number(document.getElementById('cat-status').value)
            };
            if (!body.name) return UI.toast('请输入分类名称', 'error');
            try {
                if (id) {
                    await Api.put('/api/admin/categories/' + id, body);
                } else {
                    await Api.post('/api/admin/categories', body);
                }
                UI.toast('保存成功', 'success');
                UI.closeModal();
                this.loadCategories();
            } catch (e) {
                UI.toast(e.message, 'error');
            }
        };
    },

    async deleteCategory(id) {
        if (!confirm('确认删除该分类？')) return;
        try {
            await Api.del('/api/admin/categories/' + id);
            UI.toast('删除成功', 'success');
            this.loadCategories();
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    /* ==================== 车辆 ==================== */
    bindCarEvents() {
        document.getElementById('car-search').onclick = () => {
            this.carState.keyword = document.getElementById('car-keyword').value.trim();
            this.carState.categoryId = document.getElementById('car-category-filter').value;
            this.carState.status = document.getElementById('car-status-filter').value;
            this.loadCars(1);
        };
        document.getElementById('car-keyword').addEventListener('keydown', e => {
            if (e.key === 'Enter') document.getElementById('car-search').click();
        });
        document.getElementById('car-add').onclick = () => this.openCarForm(null);
    },

    async loadCars(pageNo) {
        this.carState.pageNo = pageNo || this.carState.pageNo;
        try {
            const page = await Api.get('/api/admin/cars/page', {
                pageNo: this.carState.pageNo,
                pageSize: this.carState.pageSize,
                keyword: this.carState.keyword,
                categoryId: this.carState.categoryId,
                status: this.carState.status
            });
            document.getElementById('car-tbody').innerHTML = page.list.map(car =>
                '<tr>' +
                    '<td><img class="thumb" src="' + (car.coverImage || '/img/cars/car1.jpg') + '" alt=""></td>' +
                    '<td><div class="txt-strong">' + UI.escape(car.carName) + '</div><div class="txt-muted">' + UI.escape(car.brand) + ' ' + UI.escape(car.model || '') + '</div></td>' +
                    '<td>' + UI.escape(car.plateNumber) + '</td>' +
                    '<td>' + UI.escape(car.categoryName || '-') + '</td>' +
                    '<td class="txt-strong">¥' + UI.money(car.dailyPrice) + '</td>' +
                    '<td>' + (car.rentCount || 0) + '</td>' +
                    '<td>' + UI.carBadge(car.status) + '</td>' +
                    '<td><div class="row-actions">' +
                        '<button class="link-btn" onclick="Admin.openCarForm(' + car.id + ')">编辑</button>' +
                        '<select class="select" style="width:96px;padding:4px 6px;font-size:12px" onchange="Admin.changeCarStatus(' + car.id + ', this.value)">' +
                            [1, 2, 3, 4].map(s => '<option value="' + s + '" ' + (car.status === s ? 'selected' : '') + '>' +
                                ({ 1: '可租', 2: '已预定', 3: '租赁中', 4: '维护中' }[s]) + '</option>').join('') +
                        '</select>' +
                        '<button class="link-btn danger" onclick="Admin.deleteCar(' + car.id + ')">删除</button>' +
                    '</div></td>' +
                '</tr>').join('') || '<tr><td colspan="8" class="txt-muted">暂无车辆</td></tr>';
            UI.renderPager(document.getElementById('car-pager'), page, p => this.loadCars(p));
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    async openCarForm(id) {
        let car = {
            carName: '', brand: '', model: '', plateNumber: '', categoryId: '', coverImage: '/img/cars/car1.jpg',
            seats: 5, gearbox: '自动', fuelType: '汽油', dailyPrice: 200, deposit: 2000,
            status: 1, mileage: 0, description: ''
        };
        if (id) {
            car = await Api.get('/api/admin/cars/' + id);
        }
        UI.openModal(id ? '编辑车辆' : '新增车辆',
            '<div class="form-grid">' +
                '<div class="field"><label>车辆名称</label><input class="input" id="f-carName" value="' + UI.escape(car.carName) + '"></div>' +
                '<div class="field"><label>品牌</label><input class="input" id="f-brand" value="' + UI.escape(car.brand) + '"></div>' +
                '<div class="field"><label>车型年款</label><input class="input" id="f-model" value="' + UI.escape(car.model || '') + '"></div>' +
                '<div class="field"><label>车牌号</label><input class="input" id="f-plateNumber" value="' + UI.escape(car.plateNumber) + '"></div>' +
                '<div class="field"><label>车型分类</label><select class="select" id="f-categoryId">' + this.categoryOptions(car.categoryId) + '</select></div>' +
                '<div class="field"><label>座位数</label><input class="input" type="number" id="f-seats" value="' + car.seats + '"></div>' +
                '<div class="field"><label>变速箱</label><select class="select" id="f-gearbox">' +
                    ['自动', '手动'].map(v => '<option ' + (car.gearbox === v ? 'selected' : '') + '>' + v + '</option>').join('') + '</select></div>' +
                '<div class="field"><label>能源类型</label><select class="select" id="f-fuelType">' +
                    ['汽油', '柴油', '纯电', '混动'].map(v => '<option ' + (car.fuelType === v ? 'selected' : '') + '>' + v + '</option>').join('') + '</select></div>' +
                '<div class="field"><label>日租金（元）</label><input class="input" type="number" id="f-dailyPrice" value="' + car.dailyPrice + '"></div>' +
                '<div class="field"><label>押金（元）</label><input class="input" type="number" id="f-deposit" value="' + (car.deposit || 0) + '"></div>' +
                '<div class="field"><label>行驶里程（万公里）</label><input class="input" type="number" step="0.1" id="f-mileage" value="' + (car.mileage || 0) + '"></div>' +
                '<div class="field"><label>状态</label><select class="select" id="f-status">' +
                    [[1, '可租'], [2, '已预定'], [3, '租赁中'], [4, '维护中']].map(s =>
                        '<option value="' + s[0] + '" ' + (car.status === s[0] ? 'selected' : '') + '>' + s[1] + '</option>').join('') + '</select></div>' +
                '<div class="field full"><label>车辆图片</label><div class="upload-line">' +
                    '<input class="input" id="f-coverImage" value="' + UI.escape(car.coverImage || '') + '" placeholder="/img/cars/car1.jpg 或上传地址">' +
                    '<button class="btn btn-ghost btn-sm" id="f-upload">上传图片</button>' +
                    '<input type="file" id="f-file" accept="image/*" style="display:none">' +
                '</div></div>' +
                '<div class="field full"><label>车辆图集（详情页多图）</label>' +
                    (id
                        ? '<div id="f-gallery" style="display:flex;flex-wrap:wrap;gap:10px;margin-bottom:10px"></div>' +
                          '<div class="upload-line">' +
                              '<input class="input" id="f-galleryUrl" placeholder="图片地址，或点击右侧上传">' +
                              '<button class="btn btn-ghost btn-sm" id="f-gallery-add">添加地址</button>' +
                              '<button class="btn btn-ghost btn-sm" id="f-gallery-upload">上传图片</button>' +
                              '<input type="file" id="f-gallery-file" accept="image/*" style="display:none">' +
                          '</div>'
                        : '<span style="color:#94a3b8;font-size:13px">车辆保存后，可在编辑弹窗中维护图集</span>') +
                '</div>' +
                '<div class="field full"><label>车辆介绍</label><textarea class="textarea" id="f-description">' + UI.escape(car.description || '') + '</textarea></div>' +
            '</div>',
            '<button class="btn btn-ghost" onclick="UI.closeModal()">取消</button>' +
            '<button class="btn btn-primary" id="car-save">保存</button>');

        document.getElementById('f-upload').onclick = () => document.getElementById('f-file').click();
        document.getElementById('f-file').onchange = async e => {
            const file = e.target.files[0];
            if (!file) return;
            try {
                UI.toast('正在上传...');
                const url = await this.upload(file);
                document.getElementById('f-coverImage').value = url;
                UI.toast('上传成功', 'success');
            } catch (err) {
                UI.toast(err.message, 'error');
            }
        };

        if (id) this.bindCarGallery(id);

        document.getElementById('car-save').onclick = async () => {
            const body = {
                carName: document.getElementById('f-carName').value.trim(),
                brand: document.getElementById('f-brand').value.trim(),
                model: document.getElementById('f-model').value.trim(),
                plateNumber: document.getElementById('f-plateNumber').value.trim(),
                categoryId: Number(document.getElementById('f-categoryId').value || 0),
                seats: Number(document.getElementById('f-seats').value || 0),
                gearbox: document.getElementById('f-gearbox').value,
                fuelType: document.getElementById('f-fuelType').value,
                dailyPrice: Number(document.getElementById('f-dailyPrice').value || 0),
                deposit: Number(document.getElementById('f-deposit').value || 0),
                mileage: Number(document.getElementById('f-mileage').value || 0),
                status: Number(document.getElementById('f-status').value),
                coverImage: document.getElementById('f-coverImage').value.trim(),
                description: document.getElementById('f-description').value.trim()
            };
            if (!body.carName || !body.brand || !body.plateNumber) return UI.toast('车辆名称、品牌、车牌号不能为空', 'error');
            if (!body.categoryId) return UI.toast('请选择车型分类', 'error');
            if (body.dailyPrice <= 0) return UI.toast('日租金必须大于 0', 'error');
            try {
                if (id) {
                    await Api.put('/api/admin/cars/' + id, body);
                } else {
                    await Api.post('/api/admin/cars', body);
                }
                UI.toast('保存成功', 'success');
                UI.closeModal();
                this.loadCars(id ? this.carState.pageNo : 1);
            } catch (e) {
                UI.toast(e.message, 'error');
            }
        };
    },

    /* 车辆图集维护：加载缩略图、追加、删除 */
    bindCarGallery(carId) {
        const box = document.getElementById('f-gallery');
        const render = async () => {
            try {
                const list = await Api.get('/api/admin/cars/' + carId + '/images');
                box.innerHTML = list.length
                    ? list.map(img =>
                        '<div style="position:relative;width:112px;height:70px;border-radius:10px;overflow:hidden;border:1px solid #e2e8f0;background:#f1f5f9">' +
                            '<img src="' + UI.escape(img.imageUrl) + '" style="width:100%;height:100%;object-fit:cover">' +
                            '<button class="link-btn danger" style="position:absolute;right:4px;bottom:3px;background:rgba(255,255,255,.92);border-radius:6px;padding:0 6px" ' +
                                'onclick="Admin.removeCarImage(' + carId + ',' + img.id + ')">删除</button>' +
                        '</div>').join('')
                    : '<span style="color:#94a3b8;font-size:13px">暂无图集图片</span>';
            } catch (e) {
                box.innerHTML = '<span style="color:#dc2626;font-size:13px">图集加载失败</span>';
            }
        };
        this._reloadCarGallery = render;
        render();

        document.getElementById('f-gallery-add').onclick = () => {
            const input = document.getElementById('f-galleryUrl');
            const url = input.value.trim();
            if (!url) return UI.toast('请输入图片地址', 'error');
            this.addCarImage(carId, url).then(() => { input.value = ''; });
        };
        document.getElementById('f-gallery-upload').onclick = () => document.getElementById('f-gallery-file').click();
        document.getElementById('f-gallery-file').onchange = async e => {
            const file = e.target.files[0];
            if (!file) return;
            try {
                UI.toast('正在上传...');
                const url = await this.upload(file);
                await this.addCarImage(carId, url);
                e.target.value = '';
            } catch (err) {
                UI.toast(err.message, 'error');
            }
        };
    },

    async addCarImage(carId, imageUrl) {
        try {
            await Api.post('/api/admin/cars/' + carId + '/images?imageUrl=' + encodeURIComponent(imageUrl), {});
            UI.toast('已添加图集图片', 'success');
            if (this._reloadCarGallery) this._reloadCarGallery();
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    async removeCarImage(carId, imageId) {
        if (!confirm('确认删除这张图集图片？')) return;
        try {
            await Api.del('/api/admin/cars/' + carId + '/images/' + imageId);
            UI.toast('已删除', 'success');
            if (this._reloadCarGallery) this._reloadCarGallery();
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    async changeCarStatus(id, status) {
        try {
            await Api.request('/api/admin/cars/' + id + '/status?status=' + status, { method: 'PUT' });
            UI.toast('车辆状态已更新', 'success');
        } catch (e) {
            UI.toast(e.message, 'error');
            this.loadCars(this.carState.pageNo);
        }
    },

    async deleteCar(id) {
        if (!confirm('确认删除该车辆？')) return;
        try {
            await Api.del('/api/admin/cars/' + id);
            UI.toast('删除成功', 'success');
            this.loadCars(this.carState.pageNo);
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    async upload(file) {
        if (!file.type || !file.type.startsWith('image/')) throw new Error('请选择图片文件');
        if (file.size > 2 * 1024 * 1024) throw new Error('图片不能超过 2MB，请压缩后再上传');
        const form = new FormData();
        form.append('file', file);
        const response = await fetch('/api/admin/upload', {
            method: 'POST',
            headers: { token: Api.token() },
            body: form
        });
        const result = await response.json();
        if (result.code !== 200) throw new Error(result.msg || '上传失败');
        return result.data;
    },

    /* ==================== 轮播图 ==================== */
    async loadBanners() {
        try {
            const list = await Api.get('/api/admin/banners');
            document.getElementById('banner-tbody').innerHTML = list.map(item =>
                '<tr>' +
                    '<td><img class="thumb wide" src="' + item.imageUrl + '" alt=""></td>' +
                    '<td class="txt-strong">' + UI.escape(item.title) + '</td>' +
                    '<td class="txt-muted">' + UI.escape(item.linkUrl || '-') + '</td>' +
                    '<td>' + (item.sort || 0) + '</td>' +
                    '<td>' + (item.status === 1 ? '<span class="badge badge-green">显示</span>' : '<span class="badge badge-gray">隐藏</span>') + '</td>' +
                    '<td><div class="row-actions">' +
                        '<button class="link-btn" onclick="Admin.openBannerForm(' + item.id + ')">编辑</button>' +
                        '<button class="link-btn danger" onclick="Admin.deleteBanner(' + item.id + ')">删除</button>' +
                    '</div></td>' +
                '</tr>').join('') || '<tr><td colspan="6" class="txt-muted">暂无轮播图</td></tr>';
            this.banners = list;
            document.getElementById('banner-add').onclick = () => this.openBannerForm(null);
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    openBannerForm(id) {
        const item = id ? (this.banners || []).find(b => b.id === id) : { title: '', imageUrl: '/img/banners/banner1.jpg', linkUrl: '/cars.html', sort: 0, status: 1 };
        UI.openModal(id ? '编辑轮播图' : '新增轮播图',
            '<div class="field"><label>标题</label><input class="input" id="b-title" value="' + UI.escape(item.title) + '"></div>' +
            '<div class="field"><label>图片地址</label><div class="upload-line">' +
                '<input class="input" id="b-imageUrl" value="' + UI.escape(item.imageUrl) + '">' +
                '<button class="btn btn-ghost btn-sm" id="b-upload">上传</button>' +
                '<input type="file" id="b-file" accept="image/*" style="display:none">' +
            '</div></div>' +
            '<div class="field"><label>跳转地址</label><input class="input" id="b-linkUrl" value="' + UI.escape(item.linkUrl || '') + '"></div>' +
            '<div class="field"><label>排序号</label><input class="input" type="number" id="b-sort" value="' + (item.sort || 0) + '"></div>' +
            '<div class="field"><label>状态</label><select class="select" id="b-status">' +
                '<option value="1" ' + (item.status === 1 ? 'selected' : '') + '>显示</option>' +
                '<option value="0" ' + (item.status === 0 ? 'selected' : '') + '>隐藏</option>' +
            '</select></div>',
            '<button class="btn btn-ghost" onclick="UI.closeModal()">取消</button>' +
            '<button class="btn btn-primary" id="b-save">保存</button>');

        document.getElementById('b-upload').onclick = () => document.getElementById('b-file').click();
        document.getElementById('b-file').onchange = async e => {
            const file = e.target.files[0];
            if (!file) return;
            try {
                const url = await this.upload(file);
                document.getElementById('b-imageUrl').value = url;
                UI.toast('上传成功', 'success');
            } catch (err) {
                UI.toast(err.message, 'error');
            }
        };

        document.getElementById('b-save').onclick = async () => {
            const body = {
                title: document.getElementById('b-title').value.trim(),
                imageUrl: document.getElementById('b-imageUrl').value.trim(),
                linkUrl: document.getElementById('b-linkUrl').value.trim(),
                sort: Number(document.getElementById('b-sort').value || 0),
                status: Number(document.getElementById('b-status').value)
            };
            if (!body.title || !body.imageUrl) return UI.toast('标题和图片不能为空', 'error');
            try {
                if (id) {
                    await Api.put('/api/admin/banners/' + id, body);
                } else {
                    await Api.post('/api/admin/banners', body);
                }
                UI.toast('保存成功', 'success');
                UI.closeModal();
                this.loadBanners();
            } catch (e) {
                UI.toast(e.message, 'error');
            }
        };
    },

    async deleteBanner(id) {
        if (!confirm('确认删除该轮播图？')) return;
        try {
            await Api.del('/api/admin/banners/' + id);
            UI.toast('删除成功', 'success');
            this.loadBanners();
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    /* ==================== 订单 ==================== */
    bindOrderEvents() {
        document.getElementById('order-search').onclick = () => {
            this.orderState.keyword = document.getElementById('order-keyword').value.trim();
            this.orderState.status = document.getElementById('order-status-filter').value;
            this.loadOrders(1);
        };
        document.getElementById('order-keyword').addEventListener('keydown', e => {
            if (e.key === 'Enter') document.getElementById('order-search').click();
        });
    },

    async loadOrders(pageNo) {
        this.orderState.pageNo = pageNo || this.orderState.pageNo;
        try {
            const page = await Api.get('/api/admin/orders/page', {
                pageNo: this.orderState.pageNo,
                pageSize: this.orderState.pageSize,
                status: this.orderState.status,
                keyword: this.orderState.keyword
            });
            document.getElementById('order-tbody').innerHTML = page.list.map(order => {
                const actions = [];
                if (order.status === 1) actions.push('<button class="link-btn" onclick="Admin.orderAction(' + order.id + ',\'pickup\',\'确认取车\')">确认取车</button>');
                if (order.status === 2) actions.push('<button class="link-btn" onclick="Admin.orderAction(' + order.id + ',\'return\',\'确认还车\')">确认还车</button>');
                if (order.status === 0 || order.status === 1 || order.status === 2) {
                    actions.push('<button class="link-btn danger" onclick="Admin.orderAction(' + order.id + ',\'cancel\',\'取消订单\')">取消</button>');
                }
                actions.push('<button class="link-btn" onclick="Admin.showOrder(' + order.id + ')">详情</button>');
                return '<tr>' +
                    '<td>' + UI.escape(order.orderNo) + '</td>' +
                    '<td><div class="txt-strong">' + UI.escape(order.carName) + '</div><div class="txt-muted">' + UI.escape(order.plateNumber || '') + '</div></td>' +
                    '<td>' + UI.escape(order.userNickname || '') + '<div class="txt-muted">' + UI.escape(order.username || '') + '</div></td>' +
                    '<td>' + order.startDate + ' ~ ' + order.endDate + '<div class="txt-muted">' + order.days + ' 天</div></td>' +
                    '<td class="txt-strong">¥' + UI.money(order.totalAmount) + '</td>' +
                    '<td>' + UI.orderBadge(order.status) + '</td>' +
                    '<td class="txt-muted">' + UI.escape(order.createTime) + '</td>' +
                    '<td><div class="row-actions">' + actions.join('') + '</div></td>' +
                '</tr>';
            }).join('') || '<tr><td colspan="8" class="txt-muted">暂无订单</td></tr>';
            UI.renderPager(document.getElementById('order-pager'), page, p => this.loadOrders(p));
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    async orderAction(id, action, label) {
        if (!confirm('确认执行【' + label + '】操作？')) return;
        try {
            await Api.put('/api/admin/orders/' + id + '/' + action);
            UI.toast(label + '成功', 'success');
            this.loadOrders(this.orderState.pageNo);
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    async showOrder(id) {
        try {
            const order = await Api.get('/api/admin/orders/' + id);
            UI.openModal('订单详情',
                '<div class="form-grid">' +
                    [['订单号', order.orderNo], ['订单状态', ({ 0: '待支付', 1: '待取车', 2: '租赁中', 3: '已完成', 4: '已取消' }[order.status])],
                     ['车辆', order.carName], ['车牌号', order.plateNumber],
                     ['租期', order.startDate + ' 至 ' + order.endDate], ['天数', order.days + ' 天'],
                     ['日租金', '¥' + UI.money(order.dailyPrice)], ['押金', '¥' + UI.money(order.deposit)],
                     ['订单金额', '¥' + UI.money(order.totalAmount)], ['联系人', order.contactName],
                     ['联系电话', order.contactPhone], ['下单时间', order.createTime]
                    ].map(item => '<div class="field"><label>' + item[0] + '</label><div class="txt-strong">' + UI.escape(String(item[1] == null ? '-' : item[1])) + '</div></div>').join('') +
                    '<div class="field full"><label>备注</label><div>' + UI.escape(order.remark || '无') + '</div></div>' +
                '</div>',
                '<button class="btn btn-primary" onclick="UI.closeModal()">关闭</button>');
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    /* ==================== 用户 ==================== */
    bindUserEvents() {
        document.getElementById('user-search').onclick = () => {
            this.userState.keyword = document.getElementById('user-keyword').value.trim();
            this.userState.status = document.getElementById('user-status-filter').value;
            this.loadUsers(1);
        };
    },

    async loadUsers(pageNo) {
        this.userState.pageNo = pageNo || this.userState.pageNo;
        try {
            const page = await Api.get('/api/admin/users/page', {
                pageNo: this.userState.pageNo,
                pageSize: this.userState.pageSize,
                keyword: this.userState.keyword,
                status: this.userState.status
            });
            document.getElementById('user-tbody').innerHTML = page.list.map(user =>
                '<tr>' +
                    '<td>' + user.id + '</td>' +
                    '<td class="txt-strong">' + UI.escape(user.username) + '</td>' +
                    '<td>' + UI.escape(user.nickname || '-') + '</td>' +
                    '<td>' + UI.escape(user.phone || '-') + '</td>' +
                    '<td>' + UI.escape(user.email || '-') + '</td>' +
                    '<td>' + (user.status === 1 ? '<span class="badge badge-green">正常</span>' : '<span class="badge badge-red">已禁用</span>') + '</td>' +
                    '<td class="txt-muted">' + UI.escape(user.createTime) + '</td>' +
                    '<td><button class="link-btn' + (user.status === 1 ? ' danger' : '') + '" onclick="Admin.toggleUser(' + user.id + ',' + user.status + ')">' +
                        (user.status === 1 ? '禁用' : '启用') + '</button></td>' +
                '</tr>').join('') || '<tr><td colspan="8" class="txt-muted">暂无用户</td></tr>';
            UI.renderPager(document.getElementById('user-pager'), page, p => this.loadUsers(p));
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    async toggleUser(id, status) {
        const target = status === 1 ? 0 : 1;
        if (!confirm('确认' + (target === 1 ? '启用' : '禁用') + '该用户？')) return;
        try {
            await Api.request('/api/admin/users/' + id + '/status?status=' + target, { method: 'PUT' });
            UI.toast('操作成功', 'success');
            this.loadUsers(this.userState.pageNo);
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    /* ==================== 评价 ==================== */
    bindReviewEvents() {
    },

    async loadReviews(pageNo) {
        this.reviewState.pageNo = pageNo || this.reviewState.pageNo;
        try {
            const page = await Api.get('/api/admin/reviews/page', {
                pageNo: this.reviewState.pageNo,
                pageSize: this.reviewState.pageSize
            });
            document.getElementById('review-tbody').innerHTML = page.list.map(item =>
                '<tr>' +
                    '<td>' + item.id + '</td>' +
                    '<td>' + UI.escape(item.carName || '-') + '</td>' +
                    '<td>' + UI.escape(item.nickname || '-') + '</td>' +
                    '<td style="color:#f59e0b">' + '★'.repeat(item.rating || 0) + '</td>' +
                    '<td style="max-width:320px">' + UI.escape(item.content || '') + '</td>' +
                    '<td class="txt-muted">' + UI.escape(item.createTime) + '</td>' +
                    '<td><button class="link-btn danger" onclick="Admin.deleteReview(' + item.id + ')">删除</button></td>' +
                '</tr>').join('') || '<tr><td colspan="7" class="txt-muted">暂无评价</td></tr>';
            UI.renderPager(document.getElementById('review-pager'), page, p => this.loadReviews(p));
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    async deleteReview(id) {
        if (!confirm('确认删除该评价？')) return;
        try {
            await Api.del('/api/admin/reviews/' + id);
            UI.toast('删除成功', 'success');
            this.loadReviews(this.reviewState.pageNo);
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    },

    /* ==================== 操作日志 ==================== */
    bindLogEvents() {
        document.getElementById('log-search').onclick = () => {
            this.logState.module = document.getElementById('log-module').value.trim();
            this.loadLogs(1);
        };
    },

    async loadLogs(pageNo) {
        this.logState.pageNo = pageNo || this.logState.pageNo;
        try {
            const page = await Api.get('/api/admin/logs/page', {
                pageNo: this.logState.pageNo,
                pageSize: this.logState.pageSize,
                module: this.logState.module
            });
            document.getElementById('log-tbody').innerHTML = page.list.map(log =>
                '<tr>' +
                    '<td>' + log.id + '</td>' +
                    '<td>' + UI.escape(log.username || '-') + '</td>' +
                    '<td>' + UI.escape(log.module || '-') + '</td>' +
                    '<td>' + UI.escape(log.operation || '-') + '</td>' +
                    '<td>' + UI.escape(log.requestMethod || '-') + '</td>' +
                    '<td>' + UI.escape(log.ip || '-') + '</td>' +
                    '<td>' + (log.costTime == null ? '-' : log.costTime + ' ms') + '</td>' +
                    '<td>' + (log.success === 1 ? '<span class="badge badge-green">成功</span>' : '<span class="badge badge-red">失败</span>') + '</td>' +
                    '<td class="txt-muted">' + UI.escape(log.createTime) + '</td>' +
                '</tr>').join('') || '<tr><td colspan="9" class="txt-muted">暂无日志</td></tr>';
            UI.renderPager(document.getElementById('log-pager'), page, p => this.loadLogs(p));
        } catch (e) {
            UI.toast(e.message, 'error');
        }
    }
};

document.addEventListener('DOMContentLoaded', () => Admin.init());
