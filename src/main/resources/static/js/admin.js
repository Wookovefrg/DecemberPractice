// Загрузка статистики для дашборда
async function loadDashboardStats() {
    try {
        const equipment = await apiRequest('/equipment');
        if (equipment) {
            document.getElementById('totalEquipment').textContent = equipment.length;
            document.getElementById('availableEquipment').textContent = 
                equipment.filter(e => e.status === 'AVAILABLE').length;
            document.getElementById('rentedEquipment').textContent = 
                equipment.filter(e => e.status === 'RENTED').length;
            document.getElementById('maintenanceEquipment').textContent = 
                equipment.filter(e => e.status === 'MAINTENANCE').length;
        }
    } catch (error) {
        console.error('Error loading dashboard stats:', error);
    }
}

// Загрузка пользователей
async function loadUsers() {
    try {
        const users = await apiRequest('/users');
        const tbody = document.querySelector('#usersTable tbody');
        tbody.innerHTML = '';
        
        users.forEach(user => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${user.id}</td>
                <td>${user.username}</td>
                <td>${user.email || '-'}</td>
                <td>${user.role}</td>
                <td>${user.enabled ? 'Да' : 'Нет'}</td>
                <td>${new Date(user.createdDate).toLocaleDateString('ru-RU')}</td>
                <td>
                    <button onclick="editUser(${user.id})" class="btn btn-small">Редактировать</button>
                    <button onclick="deleteUser(${user.id})" class="btn btn-small btn-danger">Удалить</button>
                </td>
            `;
            tbody.appendChild(row);
        });
    } catch (error) {
        console.error('Error loading users:', error);
        alert('Ошибка загрузки пользователей');
    }
}

// Показать модальное окно для добавления пользователя
function showAddUserModal() {
    document.getElementById('modalTitle').textContent = 'Добавить пользователя';
    document.getElementById('userForm').reset();
    document.getElementById('userId').value = '';
    document.getElementById('modalPassword').required = true;
    document.getElementById('userModal').style.display = 'block';
}

// Закрыть модальное окно пользователя
function closeUserModal() {
    document.getElementById('userModal').style.display = 'none';
}

// Редактировать пользователя
async function editUser(id) {
    try {
        const user = await apiRequest(`/users/${id}`);
        if (user) {
            document.getElementById('modalTitle').textContent = 'Редактировать пользователя';
            document.getElementById('userId').value = user.id;
            document.getElementById('modalUsername').value = user.username;
            document.getElementById('modalPassword').value = '';
            document.getElementById('modalPassword').required = false;
            document.getElementById('modalEmail').value = user.email || '';
            document.getElementById('modalRole').value = user.role;
            document.getElementById('modalEnabled').checked = user.enabled;
            document.getElementById('userModal').style.display = 'block';
        }
    } catch (error) {
        console.error('Error loading user:', error);
        alert('Ошибка загрузки пользователя');
    }
}

// Сохранить пользователя
async function saveUser(e) {
    e.preventDefault();
    const errorDiv = document.getElementById('modalErrorMessage');
    errorDiv.textContent = '';
    errorDiv.style.display = 'none';

    const userId = document.getElementById('userId').value;
    const userData = {
        username: document.getElementById('modalUsername').value,
        email: document.getElementById('modalEmail').value,
        role: document.getElementById('modalRole').value,
        enabled: document.getElementById('modalEnabled').checked
    };

    const password = document.getElementById('modalPassword').value;
    if (password) {
        userData.password = password;
    }

    try {
        if (userId) {
            await apiRequest(`/users/${userId}`, {
                method: 'PUT',
                body: JSON.stringify(userData)
            });
        } else {
            await apiRequest('/users', {
                method: 'POST',
                body: JSON.stringify(userData)
            });
        }
        closeUserModal();
        loadUsers();
    } catch (error) {
        errorDiv.textContent = error.message || 'Ошибка сохранения пользователя';
        errorDiv.style.display = 'block';
    }
}

// Удалить пользователя
async function deleteUser(id) {
    if (!confirm('Вы уверены, что хотите удалить этого пользователя?')) {
        return;
    }
    try {
        await apiRequest(`/users/${id}`, { method: 'DELETE' });
        loadUsers();
    } catch (error) {
        console.error('Error deleting user:', error);
        alert('Ошибка удаления пользователя');
    }
}

// Загрузка оборудования
async function loadEquipment() {
    try {
        const equipment = await apiRequest('/equipment');
        const tbody = document.querySelector('#equipmentTable tbody');
        tbody.innerHTML = '';
        
        equipment.forEach(eq => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${eq.id}</td>
                <td>${eq.name}</td>
                <td>${eq.type || '-'}</td>
                <td>${getStatusLabel(eq.status)}</td>
                <td>${eq.rentalPrice ? eq.rentalPrice.toFixed(2) : '-'}</td>
                <td>${eq.wear || 0}%</td>
                <td>${eq.serialNumber || '-'}</td>
                <td>
                    <button onclick="editEquipment(${eq.id})" class="btn btn-small">Редактировать</button>
                    <button onclick="deleteEquipment(${eq.id})" class="btn btn-small btn-danger">Удалить</button>
                </td>
            `;
            tbody.appendChild(row);
        });
    } catch (error) {
        console.error('Error loading equipment:', error);
        alert('Ошибка загрузки оборудования');
    }
}

function getStatusLabel(status) {
    const labels = {
        'AVAILABLE': 'Доступно',
        'RENTED': 'В аренде',
        'MAINTENANCE': 'На ремонте'
    };
    return labels[status] || status;
}

// Показать модальное окно для добавления оборудования
function showAddEquipmentModal() {
    document.getElementById('equipmentModalTitle').textContent = 'Добавить оборудование';
    document.getElementById('equipmentForm').reset();
    document.getElementById('equipmentId').value = '';
    document.getElementById('equipmentModal').style.display = 'block';
}

// Закрыть модальное окно оборудования
function closeEquipmentModal() {
    document.getElementById('equipmentModal').style.display = 'none';
}

// Редактировать оборудование
async function editEquipment(id) {
    try {
        const equipment = await apiRequest(`/equipment/${id}`);
        if (equipment) {
            document.getElementById('equipmentModalTitle').textContent = 'Редактировать оборудование';
            document.getElementById('equipmentId').value = equipment.id;
            document.getElementById('equipmentName').value = equipment.name;
            document.getElementById('equipmentType').value = equipment.type || '';
            document.getElementById('equipmentStatus').value = equipment.status;
            document.getElementById('equipmentRentalPrice').value = equipment.rentalPrice || '';
            document.getElementById('equipmentPurchaseDate').value = equipment.purchaseDate || '';
            document.getElementById('equipmentWear').value = equipment.wear || 0;
            document.getElementById('equipmentSerialNumber').value = equipment.serialNumber || '';
            document.getElementById('equipmentDescription').value = equipment.description || '';
            document.getElementById('equipmentModal').style.display = 'block';
        }
    } catch (error) {
        console.error('Error loading equipment:', error);
        alert('Ошибка загрузки оборудования');
    }
}

// Сохранить оборудование
async function saveEquipment(e) {
    e.preventDefault();
    const errorDiv = document.getElementById('equipmentModalErrorMessage');
    errorDiv.textContent = '';
    errorDiv.style.display = 'none';

    const equipmentId = document.getElementById('equipmentId').value;
    const equipmentData = {
        name: document.getElementById('equipmentName').value,
        type: document.getElementById('equipmentType').value,
        status: document.getElementById('equipmentStatus').value,
        rentalPrice: parseFloat(document.getElementById('equipmentRentalPrice').value),
        purchaseDate: document.getElementById('equipmentPurchaseDate').value || null,
        wear: parseInt(document.getElementById('equipmentWear').value) || 0,
        serialNumber: document.getElementById('equipmentSerialNumber').value || null,
        description: document.getElementById('equipmentDescription').value || null
    };

    try {
        if (equipmentId) {
            await apiRequest(`/equipment/${equipmentId}`, {
                method: 'PUT',
                body: JSON.stringify(equipmentData)
            });
        } else {
            await apiRequest('/equipment', {
                method: 'POST',
                body: JSON.stringify(equipmentData)
            });
        }
        closeEquipmentModal();
        loadEquipment();
    } catch (error) {
        errorDiv.textContent = error.message || 'Ошибка сохранения оборудования';
        errorDiv.style.display = 'block';
    }
}

// Удалить оборудование
async function deleteEquipment(id) {
    if (!confirm('Вы уверены, что хотите удалить это оборудование?')) {
        return;
    }
    try {
        await apiRequest(`/equipment/${id}`, { method: 'DELETE' });
        loadEquipment();
    } catch (error) {
        console.error('Error deleting equipment:', error);
        alert('Ошибка удаления оборудования');
    }
}

// Загрузка отчетов
async function loadReports(completed = false) {
    try {
        const startDate = document.getElementById('startDate')?.value || null;
        const endDate = document.getElementById('endDate')?.value || null;
        
        let endpoint = completed ? '/reports/users/completed' : '/reports/users';
        if (startDate || endDate) {
            const params = new URLSearchParams();
            if (startDate) params.append('startDate', startDate);
            if (endDate) params.append('endDate', endDate);
            endpoint += '?' + params.toString();
        }
        
        const reports = await apiRequest(endpoint);
        const tbody = document.querySelector('#reportsTable tbody');
        tbody.innerHTML = '';
        
        if (reports && reports.length > 0) {
            reports.forEach(report => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${report.username}</td>
                    <td>${report.rentalCount}</td>
                    <td>${report.totalRevenue.toFixed(2)}</td>
                    <td>${report.totalLosses.toFixed(2)}</td>
                    <td class="${report.netIncome < 0 ? 'negative' : 'positive'}">${report.netIncome.toFixed(2)}</td>
                `;
                tbody.appendChild(row);
            });
        } else {
            tbody.innerHTML = '<tr><td colspan="5">Нет данных</td></tr>';
        }
    } catch (error) {
        console.error('Error loading reports:', error);
        alert('Ошибка загрузки отчетов');
    }
}

async function loadCompletedReports() {
    await loadReports(true);
}

// Закрытие модальных окон при клике вне их
window.onclick = function(event) {
    const userModal = document.getElementById('userModal');
    const equipmentModal = document.getElementById('equipmentModal');
    if (event.target == userModal) {
        userModal.style.display = 'none';
    }
    if (event.target == equipmentModal) {
        equipmentModal.style.display = 'none';
    }
}

