const API = {
    async request(endpoint, options = {}) {
        const url = `${CONFIG.API_BASE_URL}${endpoint}`;
        const defaultOptions = {
            headers: {
                'Content-Type': 'application/json',
            },
            cache: 'no-cache',
            ...options
        };

        try {
            const response = await fetch(url, defaultOptions);
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('API Request Error:', error);
            return { success: false, message: '网络错误: ' + error.message };
        }
    },

    get(endpoint) {
        return this.request(endpoint, { method: 'GET' });
    },

    post(endpoint, data) {
        return this.request(endpoint, {
            method: 'POST',
            body: JSON.stringify(data)
        });
    },

    put(endpoint, data) {
        return this.request(endpoint, {
            method: 'PUT',
            body: data ? JSON.stringify(data) : undefined
        });
    },

    delete(endpoint) {
        return this.request(endpoint, { method: 'DELETE' });
    },

    resources: {
        getAll() {
            return API.get('/resources');
        },
        getAllAdmin() {
            return API.get('/resources/admin/all');
        },
        getById(id) {
            return API.get(`/resources/${id}`);
        },
        suspend(id) {
            return API.put(`/resources/${id}/suspend`);
        },
        activate(id) {
            return API.put(`/resources/${id}/activate`);
        }
    },

    users: {
        login(credentials) {
            return API.post('/users/login', credentials);
        },
        getById(id) {
            return API.get(`/users/${id}`);
        },
        create(user) {
            return API.post('/users', user);
        },
        getAll() {
            return API.get('/users');
        },
        getSubAccounts(enterpriseId) {
            return API.get(`/users/${enterpriseId}/sub-accounts`);
        },
        createSubAccount(enterpriseId, data) {
            return API.post(`/users/${enterpriseId}/sub-accounts`, data);
        }
    },

    orders: {
        create(data) {
            return API.post('/orders', data);
        },
        pay(orderId, paymentMethod) {
            return API.post(`/orders/${orderId}/pay`, { paymentMethod });
        },
        getById(orderId) {
            return API.get(`/orders/${orderId}`);
        },
        getByUser(userId) {
            return API.get(`/orders/user/${userId}`);
        },
        getAll() {
            return API.get('/orders');
        },
        refund(orderId) {
            return API.post(`/orders/${orderId}/refund`);
        }
    },

    authorizations: {
        getById(id) {
            return API.get(`/authorizations/${id}`);
        },
        getByUser(userId) {
            return API.get(`/authorizations/user/${userId}`);
        },
        getByEnterprise(enterpriseId) {
            return API.get(`/authorizations/enterprise/${enterpriseId}`);
        },
        getShared(subAccountId) {
            return API.get(`/authorizations/sub-account/${subAccountId}/shared`);
        },
        refund(id) {
            return API.post(`/authorizations/${id}/refund`);
        },
        canRefund(id) {
            return API.get(`/authorizations/${id}/can-refund`);
        },
        getAll() {
            return API.get('/authorizations');
        }
    },

    download: {
        generateToken(data) {
            return API.post('/download/token', data);
        },
        downloadFile(token) {
            return API.get(`/download/file?token=${token}`);
        },
        getLogsByUser(userId) {
            return API.get(`/download/logs/user/${userId}`);
        },
        getLogsByAuthorization(authId) {
            return API.get(`/download/logs/authorization/${authId}`);
        },
        getAllLogs() {
            return API.get('/download/logs');
        }
    },

    admin: {
        triggerExpiration() {
            return API.post('/admin/tasks/expire-authorizations');
        },
        triggerStatistics() {
            return API.post('/admin/tasks/generate-statistics');
        },
        getStatistics() {
            return API.get('/admin/statistics');
        },
        getAllRisks() {
            return API.get('/admin/risks');
        },
        getUserRisks(userId) {
            return API.get(`/admin/risks/user/${userId}`);
        },
        resolveRisk(riskId, isFalsePositive) {
            return API.post(`/admin/risks/${riskId}/resolve`, { isFalsePositive });
        },
        getOverview() {
            return API.get('/admin/overview');
        }
    }
};
