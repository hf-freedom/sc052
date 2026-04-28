const App = {
    currentUser: null,
    currentPage: 'login',

    init() {
        this.bindEvents();
        this.checkSession();
    },

    bindEvents() {
        const modal = document.getElementById('modal');
        const closeBtn = modal.querySelector('.close');

        closeBtn.onclick = () => this.hideModal();
        modal.onclick = (e) => {
            if (e.target === modal) this.hideModal();
        };
    },

    checkSession() {
        const savedUser = localStorage.getItem('currentUser');
        if (savedUser) {
            this.currentUser = JSON.parse(savedUser);
            this.showPage('resources');
        } else {
            this.showPage('login');
        }
    },

    login(username, password) {
        API.users.login({ username, password }).then(result => {
            if (result.success) {
                this.currentUser = result.data;
                localStorage.setItem('currentUser', JSON.stringify(this.currentUser));
                this.showToast('登录成功！', 'success');
                this.showPage('resources');
            } else {
                this.showToast(result.message, 'error');
            }
        });
    },

    logout() {
        this.currentUser = null;
        localStorage.removeItem('currentUser');
        this.showPage('login');
        this.showToast('已退出登录', 'info');
    },

    showPage(pageName) {
        this.currentPage = pageName;
        this.renderNav();

        switch (pageName) {
            case 'login':
                this.renderLoginPage();
                break;
            case 'resources':
                this.renderResourcesPage();
                break;
            case 'my-orders':
                this.renderMyOrdersPage();
                break;
            case 'my-authorizations':
                this.renderMyAuthorizationsPage();
                break;
            case 'admin':
                this.renderAdminPage();
                break;
        }
    },

    renderNav() {
        const nav = document.getElementById('nav');
        let navHtml = '';

        if (this.currentUser) {
            navHtml += `
                <a href="#" onclick="App.showPage('resources'); return false;" class="${this.currentPage === 'resources' ? 'active' : ''}">资源市场</a>
                <a href="#" onclick="App.showPage('my-orders'); return false;" class="${this.currentPage === 'my-orders' ? 'active' : ''}">我的订单</a>
                <a href="#" onclick="App.showPage('my-authorizations'); return false;" class="${this.currentPage === 'my-authorizations' ? 'active' : ''}">我的授权</a>
                <a href="#" onclick="App.showPage('admin'); return false;" class="${this.currentPage === 'admin' ? 'active' : ''}">管理中心</a>
            `;
            navHtml += `
                <span class="user-info">
                    <span>${this.currentUser.username} (${this.currentUser.type})</span>
                    <a href="#" onclick="App.logout(); return false;">退出</a>
                </span>
            `;
        }

        nav.innerHTML = navHtml;
    },

    renderLoginPage() {
        const content = document.getElementById('content');
        content.innerHTML = `
            <div class="login-container">
                <div class="card">
                    <h2 class="card-title">用户登录</h2>
                    <p style="margin-bottom: 1rem; color: #718096; font-size: 0.9rem;">
                        已预设测试账号：<br>
                        - 个人用户: individual_user / 123456<br>
                        - 企业管理员: enterprise_admin / 123456<br>
                        - 子账号1: sub_account_1 / 123456<br>
                        - 子账号2: sub_account_2 / 123456
                    </p>
                    <form id="loginForm">
                        <div class="form-group">
                            <label>用户名</label>
                            <input type="text" id="username" placeholder="请输入用户名" required>
                        </div>
                        <div class="form-group">
                            <label>密码</label>
                            <input type="password" id="password" placeholder="请输入密码" required>
                        </div>
                        <button type="submit" class="btn btn-primary" style="width: 100%;">登录</button>
                    </form>
                    <div style="margin-top: 1rem; padding-top: 1rem; border-top: 1px solid #e2e8f0;">
                        <h4 style="margin-bottom: 0.5rem;">注册新用户</h4>
                        <form id="registerForm">
                            <div class="form-group">
                                <label>用户名</label>
                                <input type="text" id="regUsername" placeholder="请输入用户名" required>
                            </div>
                            <div class="form-group">
                                <label>邮箱</label>
                                <input type="email" id="regEmail" placeholder="请输入邮箱" required>
                            </div>
                            <div class="form-group">
                                <label>密码</label>
                                <input type="password" id="regPassword" placeholder="请输入密码" required>
                            </div>
                            <div class="form-group">
                                <label>用户类型</label>
                                <select id="regType">
                                    <option value="INDIVIDUAL">个人用户</option>
                                    <option value="ENTERPRISE">企业用户</option>
                                </select>
                            </div>
                            <button type="submit" class="btn btn-secondary" style="width: 100%;">注册</button>
                        </form>
                    </div>
                </div>
            </div>
        `;

        document.getElementById('loginForm').onsubmit = (e) => {
            e.preventDefault();
            const username = document.getElementById('username').value;
            const password = document.getElementById('password').value;
            this.login(username, password);
        };

        document.getElementById('registerForm').onsubmit = (e) => {
            e.preventDefault();
            const user = {
                username: document.getElementById('regUsername').value,
                email: document.getElementById('regEmail').value,
                password: document.getElementById('regPassword').value,
                type: document.getElementById('regType').value
            };

            API.users.create(user).then(result => {
                if (result.success) {
                    this.showToast('注册成功！请使用新账号登录', 'success');
                    document.getElementById('username').value = user.username;
                    document.getElementById('password').value = user.password;
                } else {
                    this.showToast(result.message, 'error');
                }
            });
        };
    },

    renderResourcesPage() {
        const content = document.getElementById('content');
        content.innerHTML = '<div class="loading">加载中...</div>';

        API.resources.getAll().then(result => {
            if (result.success) {
                this.renderResourcesList(result.data);
            } else {
                content.innerHTML = `<div class="card"><p>加载失败: ${result.message}</p></div>`;
            }
        });
    },

    renderResourcesList(resources) {
        const content = document.getElementById('content');

        if (resources.length === 0) {
            content.innerHTML = `
                <div class="card">
                    <h2 class="card-title">资源市场</h2>
                    <div class="empty-state">
                        <p>暂无可用资源</p>
                    </div>
                </div>
            `;
            return;
        }

        content.innerHTML = `
            <div class="card">
                <h2 class="card-title">资源市场</h2>
                <div class="grid">
                    ${resources.map(r => `
                        <div class="resource-card">
                            <h3>${r.name}</h3>
                            <p class="description">${r.description}</p>
                            <p class="price">¥${r.price}</p>
                            <div class="meta">
                                类型: ${r.type} | 
                                下载次数: ${r.maxDownloadCount}次 | 
                                有效期: ${r.validityDays}天
                            </div>
                            <div class="watermark-info">
                                每次下载将生成带您用户名标识的水印版本
                            </div>
                            <button class="btn btn-primary" onclick="App.buyResource('${r.id}')">立即购买</button>
                        </div>
                    `).join('')}
                </div>
            </div>
        `;
    },

    buyResource(resourceId) {
        if (!this.currentUser) {
            this.showToast('请先登录', 'error');
            return;
        }

        API.orders.create({
            userId: this.currentUser.id,
            resourceId: resourceId
        }).then(result => {
            if (result.success) {
                this.showModal('确认支付', `
                    <p>订单创建成功！</p>
                    <p>订单号: ${result.data.id}</p>
                    <p>金额: ¥${result.data.price}</p>
                    <p style="margin-top: 1rem;">
                        <button class="btn btn-success" onclick="App.payOrder('${result.data.id}')">确认支付</button>
                        <button class="btn btn-secondary" onclick="App.hideModal()">取消</button>
                    </p>
                `);
            } else {
                this.showToast(result.message, 'error');
            }
        });
    },

    payOrder(orderId) {
        API.orders.pay(orderId, 'ALIPAY').then(result => {
            if (result.success) {
                this.hideModal();
                this.showToast('支付成功！授权已生成', 'success');
                this.showPage('my-authorizations');
            } else {
                this.showToast(result.message, 'error');
            }
        });
    },

    renderMyOrdersPage() {
        const content = document.getElementById('content');
        content.innerHTML = '<div class="loading">加载中...</div>';

        API.orders.getByUser(this.currentUser.id).then(result => {
            if (result.success) {
                this.renderOrdersList(result.data);
            } else {
                content.innerHTML = `<div class="card"><p>加载失败: ${result.message}</p></div>`;
            }
        });
    },

    renderOrdersList(orders) {
        const content = document.getElementById('content');

        if (orders.length === 0) {
            content.innerHTML = `
                <div class="card">
                    <h2 class="card-title">我的订单</h2>
                    <div class="empty-state">
                        <p>暂无订单</p>
                        <button class="btn btn-primary" onclick="App.showPage('resources')">去资源市场看看</button>
                    </div>
                </div>
            `;
            return;
        }

        content.innerHTML = `
            <div class="card">
                <h2 class="card-title">我的订单</h2>
                <table>
                    <thead>
                        <tr>
                            <th>订单号</th>
                            <th>资源ID</th>
                            <th>金额</th>
                            <th>状态</th>
                            <th>创建时间</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${orders.map(o => `
                            <tr>
                                <td>${o.id.substring(0, 8)}...</td>
                                <td>${o.resourceId.substring(0, 8)}...</td>
                                <td>¥${o.price}</td>
                                <td><span class="status-badge status-${o.status.toLowerCase()}">${o.status}</span></td>
                                <td>${new Date(o.createdAt).toLocaleString()}</td>
                                <td>
                                    ${o.status === 'COMPLETED' ? 
                                        `<button class="btn btn-danger btn-small" onclick="App.refundOrder('${o.id}')">申请退款</button>` : 
                                        ''}
                                </td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            </div>
        `;
    },

    refundOrder(orderId) {
        this.showModal('确认退款', `
            <p>确定要申请退款吗？</p>
            <p style="color: #718096; font-size: 0.9rem; margin-top: 0.5rem;">
                退款后授权将立即失效，无法继续下载资源
            </p>
            <p style="margin-top: 1rem;">
                <button class="btn btn-danger" onclick="App.confirmRefund('${orderId}')">确认退款</button>
                <button class="btn btn-secondary" onclick="App.hideModal()">取消</button>
            </p>
        `);
    },

    confirmRefund(orderId) {
        API.orders.refund(orderId).then(result => {
            if (result.success) {
                this.hideModal();
                this.showToast('退款成功', 'success');
                this.showPage('my-orders');
            } else {
                this.showToast(result.message, 'error');
            }
        });
    },

    renderMyAuthorizationsPage() {
        const content = document.getElementById('content');
        content.innerHTML = '<div class="loading">加载中...</div>';

        API.authorizations.getByUser(this.currentUser.id).then(result => {
            if (result.success) {
                this.renderAuthorizationsList(result.data);
            } else {
                content.innerHTML = `<div class="card"><p>加载失败: ${result.message}</p></div>`;
            }
        });
    },

    renderAuthorizationsList(authorizations) {
        const content = document.getElementById('content');

        if (authorizations.length === 0) {
            content.innerHTML = `
                <div class="card">
                    <h2 class="card-title">我的授权</h2>
                    <div class="empty-state">
                        <p>暂无授权</p>
                        <button class="btn btn-primary" onclick="App.showPage('resources')">去资源市场购买</button>
                    </div>
                </div>
            `;
            return;
        }

        content.innerHTML = `
            <div class="card">
                <h2 class="card-title">我的授权</h2>
                <div class="grid">
                    ${authorizations.map(a => `
                        <div class="resource-card">
                            <h3>授权ID: ${a.id.substring(0, 12)}...</h3>
                            <p><strong>资源ID:</strong> ${a.resourceId.substring(0, 12)}...</p>
                            <p><strong>授权范围:</strong> ${a.authorizationScope}</p>
                            <p><strong>下载次数:</strong> ${a.usedDownloadCount}/${a.maxDownloadCount}</p>
                            <p><strong>有效期:</strong><br>${new Date(a.startDate).toLocaleString()}<br>至<br>${new Date(a.endDate).toLocaleString()}</p>
                            <p><strong>状态:</strong> <span class="status-badge status-${a.status.toLowerCase()}">${a.status}</span></p>
                            ${a.watermarkText ? `<p class="watermark-info">水印内容: ${a.watermarkText}</p>` : ''}
                            <div style="margin-top: 1rem;">
                                ${a.status === 'ACTIVE' && a.usedDownloadCount < a.maxDownloadCount ? 
                                    `<button class="btn btn-success" onclick="App.downloadResource('${a.id}')">下载资源</button>
                                     <button class="btn btn-danger btn-small" style="margin-left: 0.5rem;" onclick="App.refundAuthorization('${a.id}')">退款</button>` : 
                                    ''}
                            </div>
                        </div>
                    `).join('')}
                </div>
            </div>
        `;
    },

    downloadResource(authorizationId) {
        API.download.generateToken({
            userId: this.currentUser.id,
            authorizationId: authorizationId
        }).then(result => {
            if (result.success) {
                const token = result.data.token;
                this.showModal('下载准备', `
                    <p>下载令牌已生成！</p>
                    <p>令牌: ${token}</p>
                    <p style="color: #718096; font-size: 0.9rem; margin-top: 0.5rem;">
                        令牌有效期30分钟，请尽快使用
                    </p>
                    <p style="margin-top: 1rem;">
                        <button class="btn btn-success" onclick="App.confirmDownload('${token}')">确认下载</button>
                        <button class="btn btn-secondary" onclick="App.hideModal()">取消</button>
                    </p>
                `);
            } else {
                this.showToast(result.message, 'error');
            }
        });
    },

    confirmDownload(token) {
        API.download.downloadFile(token).then(result => {
            if (result.success) {
                this.hideModal();
                this.showToast(`下载成功！水印文件路径: ${result.watermarkFilePath}`, 'success');
                this.showPage('my-authorizations');
            } else {
                this.showToast(result.message, 'error');
            }
        });
    },

    refundAuthorization(authorizationId) {
        this.showModal('确认退款', `
            <p>确定要对该授权申请退款吗？</p>
            <p style="color: #718096; font-size: 0.9rem; margin-top: 0.5rem;">
                退款后授权将立即失效，无法继续下载资源
            </p>
            <p style="margin-top: 1rem;">
                <button class="btn btn-danger" onclick="App.confirmRefundAuth('${authorizationId}')">确认退款</button>
                <button class="btn btn-secondary" onclick="App.hideModal()">取消</button>
            </p>
        `);
    },

    confirmRefundAuth(authorizationId) {
        API.authorizations.refund(authorizationId).then(result => {
            if (result.success) {
                this.hideModal();
                this.showToast('退款成功', 'success');
                this.showPage('my-authorizations');
            } else {
                this.showToast(result.message, 'error');
            }
        });
    },

    renderAdminPage() {
        const content = document.getElementById('content');
        content.innerHTML = `
            <div class="card">
                <h2 class="card-title">管理中心</h2>
                <div class="tabs">
                    <div class="tab active" data-tab="overview" onclick="App.showAdminTab('overview')">概览</div>
                    <div class="tab" data-tab="resources" onclick="App.showAdminTab('resources')">资源管理</div>
                    <div class="tab" data-tab="users" onclick="App.showAdminTab('users')">用户管理</div>
                    <div class="tab" data-tab="orders" onclick="App.showAdminTab('orders')">订单管理</div>
                    <div class="tab" data-tab="authorizations" onclick="App.showAdminTab('authorizations')">授权管理</div>
                    <div class="tab" data-tab="downloads" onclick="App.showAdminTab('downloads')">下载日志</div>
                    <div class="tab" data-tab="risks" onclick="App.showAdminTab('risks')">风险记录</div>
                    <div class="tab" data-tab="tasks" onclick="App.showAdminTab('tasks')">定时任务</div>
                </div>
                <div id="admin-content">
                    <div class="loading">加载中...</div>
                </div>
            </div>
        `;

        this.showAdminTab('overview');
    },

    showAdminTab(tabName) {
        const tabs = document.querySelectorAll('.tab');
        tabs.forEach(t => t.classList.remove('active'));

        const activeTab = document.querySelector(`.tab[data-tab="${tabName}"]`);
        if (activeTab) {
            activeTab.classList.add('active');
        }

        const adminContent = document.getElementById('admin-content');

        switch (tabName) {
            case 'overview':
                this.renderAdminOverview(adminContent);
                break;
            case 'resources':
                this.renderAdminResources(adminContent);
                break;
            case 'users':
                this.renderAdminUsers(adminContent);
                break;
            case 'orders':
                this.renderAdminOrders(adminContent);
                break;
            case 'authorizations':
                this.renderAdminAuthorizations(adminContent);
                break;
            case 'downloads':
                this.renderAdminDownloads(adminContent);
                break;
            case 'risks':
                this.renderAdminRisks(adminContent);
                break;
            case 'tasks':
                this.renderAdminTasks(adminContent);
                break;
        }
    },

    renderAdminOverview(container) {
        container.innerHTML = '<div class="loading">加载中...</div>';

        Promise.all([
            API.admin.getOverview(),
            API.resources.getAll(),
            API.users.getAll(),
            API.orders.getAll()
        ]).then(results => {
            const overview = results[0].success ? results[0].data : {};
            const resources = results[1].success ? results[1].data : [];
            const users = results[2].success ? results[2].data : [];
            const orders = results[3].success ? results[3].data : [];

            container.innerHTML = `
                <div class="stats-grid">
                    <div class="stat-card">
                        <div class="number">${resources.length}</div>
                        <div class="label">资源总数</div>
                    </div>
                    <div class="stat-card">
                        <div class="number">${users.length}</div>
                        <div class="label">用户总数</div>
                    </div>
                    <div class="stat-card">
                        <div class="number">${orders.length}</div>
                        <div class="label">订单总数</div>
                    </div>
                    <div class="stat-card">
                        <div class="number">${overview.pendingRisks || 0}</div>
                        <div class="label">待处理风险</div>
                    </div>
                </div>
            `;
        });
    },

    renderAdminResources(container) {
        container.innerHTML = '<div class="loading">加载中...</div>';

        API.resources.getAllAdmin().then(result => {
            if (result.success) {
                const resources = result.data;
                container.innerHTML = `
                    <table>
                        <thead>
                            <tr>
                                <th>资源ID</th>
                                <th>名称</th>
                                <th>类型</th>
                                <th>价格</th>
                                <th>下载次数</th>
                                <th>有效期</th>
                                <th>状态</th>
                                <th>操作</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${resources.map(r => `
                                <tr>
                                    <td>${r.id.substring(0, 12)}...</td>
                                    <td>${r.name}</td>
                                    <td>${r.type}</td>
                                    <td>¥${r.price}</td>
                                    <td>${r.maxDownloadCount}</td>
                                    <td>${r.validityDays}天</td>
                                    <td><span class="status-badge ${(r.isSuspended || r.suspended) ? 'status-suspended' : 'status-active'}">${(r.isSuspended || r.suspended) ? '已下架' : '上架中'}</span></td>
                                    <td>
                                        ${(r.isSuspended || r.suspended) ? 
                                            `<button class="btn btn-success btn-small" onclick="App.activateResource('${r.id}')">上架</button>` :
                                            `<button class="btn btn-danger btn-small" onclick="App.suspendResource('${r.id}')">下架</button>`
                                        }
                                    </td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                `;
            } else {
                container.innerHTML = `<p>加载失败: ${result.message}</p>`;
            }
        });
    },

    suspendResource(id) {
        API.resources.suspend(id).then(result => {
            if (result.success) {
                this.showToast('资源已下架', 'success');
                this.showAdminTab('resources');
            } else {
                this.showToast(result.message, 'error');
            }
        });
    },

    activateResource(id) {
        API.resources.activate(id).then(result => {
            if (result.success) {
                this.showToast('资源已上架', 'success');
                this.showAdminTab('resources');
            } else {
                this.showToast(result.message, 'error');
            }
        });
    },

    renderAdminUsers(container) {
        container.innerHTML = '<div class="loading">加载中...</div>';

        API.users.getAll().then(result => {
            if (result.success) {
                const users = result.data;
                container.innerHTML = `
                    <table>
                        <thead>
                            <tr>
                                <th>用户ID</th>
                                <th>用户名</th>
                                <th>邮箱</th>
                                <th>类型</th>
                                <th>企业名称</th>
                                <th>状态</th>
                                <th>创建时间</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${users.map(u => `
                                <tr>
                                    <td>${u.id.substring(0, 12)}...</td>
                                    <td>${u.username}</td>
                                    <td>${u.email || '-'}</td>
                                    <td>${u.type}</td>
                                    <td>${u.companyName || '-'}</td>
                                    <td><span class="status-badge ${(u.isActive || u.active) ? 'status-active' : 'status-suspended'}">${(u.isActive || u.active) ? '活跃' : '禁用'}</span></td>
                                    <td>${new Date(u.createdAt).toLocaleString()}</td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                `;
            } else {
                container.innerHTML = `<p>加载失败: ${result.message}</p>`;
            }
        });
    },

    renderAdminOrders(container) {
        container.innerHTML = '<div class="loading">加载中...</div>';

        API.orders.getAll().then(result => {
            if (result.success) {
                const orders = result.data;
                container.innerHTML = `
                    <table>
                        <thead>
                            <tr>
                                <th>订单ID</th>
                                <th>用户ID</th>
                                <th>资源ID</th>
                                <th>金额</th>
                                <th>状态</th>
                                <th>支付方式</th>
                                <th>创建时间</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${orders.map(o => `
                                <tr>
                                    <td>${o.id.substring(0, 12)}...</td>
                                    <td>${o.userId.substring(0, 8)}...</td>
                                    <td>${o.resourceId.substring(0, 8)}...</td>
                                    <td>¥${o.price}</td>
                                    <td><span class="status-badge status-${o.status.toLowerCase()}">${o.status}</span></td>
                                    <td>${o.paymentMethod || '-'}</td>
                                    <td>${new Date(o.createdAt).toLocaleString()}</td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                `;
            } else {
                container.innerHTML = `<p>加载失败: ${result.message}</p>`;
            }
        });
    },

    renderAdminAuthorizations(container) {
        container.innerHTML = '<div class="loading">加载中...</div>';

        API.authorizations.getAll().then(result => {
            if (result.success) {
                const auths = result.data;
                container.innerHTML = `
                    <table>
                        <thead>
                            <tr>
                                <th>授权ID</th>
                                <th>用户ID</th>
                                <th>资源ID</th>
                                <th>下载次数</th>
                                <th>有效期</th>
                                <th>状态</th>
                                <th>创建时间</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${auths.map(a => `
                                <tr>
                                    <td>${a.id.substring(0, 12)}...</td>
                                    <td>${a.userId.substring(0, 8)}...</td>
                                    <td>${a.resourceId.substring(0, 8)}...</td>
                                    <td>${a.usedDownloadCount}/${a.maxDownloadCount}</td>
                                    <td>${new Date(a.startDate).toLocaleDateString()}<br>${new Date(a.endDate).toLocaleDateString()}</td>
                                    <td><span class="status-badge status-${a.status.toLowerCase()}">${a.status}</span></td>
                                    <td>${new Date(a.createdAt).toLocaleString()}</td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                `;
            } else {
                container.innerHTML = `<p>加载失败: ${result.message}</p>`;
            }
        });
    },

    renderAdminDownloads(container) {
        container.innerHTML = '<div class="loading">加载中...</div>';

        API.download.getAllLogs().then(result => {
            if (result.success) {
                const logs = result.data;
                container.innerHTML = `
                    <table>
                        <thead>
                            <tr>
                                <th>日志ID</th>
                                <th>授权ID</th>
                                <th>用户ID</th>
                                <th>资源ID</th>
                                <th>IP地址</th>
                                <th>状态</th>
                                <th>创建时间</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${logs.map(l => `
                                <tr>
                                    <td>${l.id.substring(0, 12)}...</td>
                                    <td>${l.authorizationId.substring(0, 8)}...</td>
                                    <td>${l.userId.substring(0, 8)}...</td>
                                    <td>${l.resourceId.substring(0, 8)}...</td>
                                    <td>${l.ipAddress || '-'}</td>
                                    <td><span class="status-badge ${l.status === 'SUCCESS' ? 'status-active' : 'status-expired'}">${l.status}</span></td>
                                    <td>${new Date(l.createdAt).toLocaleString()}</td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                `;
            } else {
                container.innerHTML = `<p>加载失败: ${result.message}</p>`;
            }
        });
    },

    renderAdminRisks(container) {
        container.innerHTML = '<div class="loading">加载中...</div>';

        API.admin.getAllRisks().then(result => {
            if (result.success) {
                const risks = result.data;
                container.innerHTML = `
                    <table>
                        <thead>
                            <tr>
                                <th>风险ID</th>
                                <th>类型</th>
                                <th>授权ID</th>
                                <th>用户ID</th>
                                <th>IP地址</th>
                                <th>描述</th>
                                <th>状态</th>
                                <th>创建时间</th>
                                <th>操作</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${risks.map(r => `
                                <tr>
                                    <td>${r.id.substring(0, 12)}...</td>
                                    <td>${r.riskType}</td>
                                    <td>${r.authorizationId.substring(0, 8)}...</td>
                                    <td>${r.userId.substring(0, 8)}...</td>
                                    <td>${r.ipAddress || '-'}</td>
                                    <td>${r.description}</td>
                                    <td><span class="status-badge ${r.status === 'DETECTED' ? 'status-pending' : r.status === 'RESOLVED' ? 'status-active' : 'status-suspended'}">${r.status}</span></td>
                                    <td>${new Date(r.createdAt).toLocaleString()}</td>
                                    <td>
                                        ${r.status === 'DETECTED' ? `
                                            <button class="btn btn-success btn-small" onclick="App.resolveRisk('${r.id}', false)">标记处理</button>
                                            <button class="btn btn-secondary btn-small" onclick="App.resolveRisk('${r.id}', true)">标记误报</button>
                                        ` : '-'}
                                    </td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                `;
            } else {
                container.innerHTML = `<p>加载失败: ${result.message}</p>`;
            }
        });
    },

    resolveRisk(riskId, isFalsePositive) {
        API.admin.resolveRisk(riskId, isFalsePositive).then(result => {
            if (result.success) {
                this.showToast(result.message, 'success');
                this.showAdminTab('risks');
            } else {
                this.showToast(result.message, 'error');
            }
        });
    },

    renderAdminTasks(container) {
        container.innerHTML = `
            <div class="card">
                <h3>定时任务</h3>
                <p style="margin-bottom: 1rem; color: #718096;">
                    系统定时任务每天凌晨自动执行。您也可以手动触发以下任务进行测试。
                </p>
                <div style="display: flex; gap: 1rem;">
                    <button class="btn btn-primary" onclick="App.triggerExpirationTask()">执行授权过期检查</button>
                    <button class="btn btn-primary" onclick="App.triggerStatisticsTask()">生成每日统计</button>
                </div>
            </div>
        `;
    },

    triggerExpirationTask() {
        API.admin.triggerExpiration().then(result => {
            if (result.success) {
                this.showToast('授权过期检查任务已执行', 'success');
            } else {
                this.showToast(result.message, 'error');
            }
        });
    },

    triggerStatisticsTask() {
        API.admin.triggerStatistics().then(result => {
            if (result.success) {
                this.showToast('每日统计任务已执行', 'success');
            } else {
                this.showToast(result.message, 'error');
            }
        });
    },

    showModal(title, content) {
        const modal = document.getElementById('modal');
        const modalBody = document.getElementById('modal-body');

        modalBody.innerHTML = `<h3>${title}</h3><div style="margin-top: 1rem;">${content}</div>`;
        modal.classList.remove('hidden');
    },

    hideModal() {
        const modal = document.getElementById('modal');
        modal.classList.add('hidden');
    },

    showToast(message, type) {
        const toast = document.getElementById('toast');
        toast.textContent = message;
        toast.className = `toast ${type}`;

        setTimeout(() => {
            toast.classList.add('hidden');
        }, 3000);
    }
};

document.addEventListener('DOMContentLoaded', () => {
    App.init();
});
