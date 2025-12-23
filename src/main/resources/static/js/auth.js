const API_BASE = '/api';

// Получить сохраненные учетные данные
function getStoredCredentials() {
    const username = sessionStorage.getItem('username');
    const password = sessionStorage.getItem('password');
    return { username, password };
}

// Сохранить учетные данные
function storeCredentials(username, password) {
    sessionStorage.setItem('username', username);
    sessionStorage.setItem('password', password);
}

// Очистить сохраненные учетные данные
function clearCredentials() {
    sessionStorage.removeItem('username');
    sessionStorage.removeItem('password');
    sessionStorage.removeItem('userRole');
    sessionStorage.removeItem('userId');
}

// Создать заголовки для запросов
function createAuthHeaders() {
    const creds = getStoredCredentials();
    const headers = {
        'Content-Type': 'application/json'
    };
    if (creds.username && creds.password) {
        headers['X-Username'] = creds.username;
        headers['X-Password'] = creds.password;
    }
    return headers;
}

// Функция для выполнения API запросов
async function apiRequest(endpoint, options = {}) {
    const headers = createAuthHeaders();
    if (options.headers) {
        Object.assign(headers, options.headers);
    }

    const response = await fetch(`${API_BASE}${endpoint}`, {
        ...options,
        headers
    });

    if (response.status === 401) {
        clearCredentials();
        window.location.href = '/';
        return null;
    }

    if (!response.ok) {
        const error = await response.text();
        throw new Error(error || `HTTP error! status: ${response.status}`);
    }

    if (response.status === 204) {
        return null;
    }

    return await response.json();
}

// Вход в систему
async function login(username, password) {
    try {
        const response = await fetch(`${API_BASE}/auth/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ username, password })
        });

        const data = await response.json();

        if (data.success) {
            storeCredentials(username, password);
            sessionStorage.setItem('userRole', data.role);
            sessionStorage.setItem('userId', data.id);
            return data;
        } else {
            throw new Error(data.message || 'Ошибка входа');
        }
    } catch (error) {
        throw error;
    }
}

// Проверка авторизации
function isAuthenticated() {
    return sessionStorage.getItem('username') !== null;
}

// Получить роль пользователя
function getUserRole() {
    return sessionStorage.getItem('userRole');
}

// Проверка роли админа
function isAdmin() {
    return getUserRole() === 'ADMIN';
}

// Перенаправление на правильную страницу
function redirectByRole() {
    const role = getUserRole();
    if (role === 'ADMIN') {
        window.location.href = '/admin/dashboard.html';
    } else if (role === 'USER') {
        window.location.href = '/user/dashboard.html';
    } else {
        window.location.href = '/';
    }
}

// Инициализация страницы входа
if (document.getElementById('loginForm')) {
    document.getElementById('loginForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const username = document.getElementById('username').value;
        const password = document.getElementById('password').value;
        const errorDiv = document.getElementById('errorMessage');

        errorDiv.textContent = '';
        errorDiv.style.display = 'none';

        try {
            const result = await login(username, password);
            if (result.success) {
                redirectByRole();
            }
        } catch (error) {
            errorDiv.textContent = error.message || 'Ошибка входа в систему';
            errorDiv.style.display = 'block';
        }
    });
}

// Проверка авторизации при загрузке страницы (для защищенных страниц)
function checkAuth() {
    if (!isAuthenticated()) {
        window.location.href = '/';
    }
}

// Выход из системы
function logout() {
    clearCredentials();
    window.location.href = '/';
}

