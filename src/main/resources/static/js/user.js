// Загрузка статистики пользователя
async function loadUserStats() {
    try {
        const rentals = await apiRequest('/rentals/my-rentals');
        if (rentals) {
            const activeRentals = rentals.filter(r => r.status === 'ACTIVE').length;
            document.getElementById('activeRentals').textContent = activeRentals;
            document.getElementById('totalRentals').textContent = rentals.length;
        }
    } catch (error) {
        console.error('Error loading user stats:', error);
    }
}

// Загрузка доступного оборудования
async function loadAvailableEquipment() {
    try {
        const equipment = await apiRequest('/equipment/available');
        const tbody = document.querySelector('#equipmentTable tbody');
        tbody.innerHTML = '';
        
        if (equipment && equipment.length > 0) {
            equipment.forEach(eq => {
                const row = document.createElement('tr');
                const wearColor = eq.wear > 60 ? '#e74c3c' : eq.wear > 40 ? '#f39c12' : '#27ae60';
                row.innerHTML = `
                    <td>${eq.name}</td>
                    <td>${eq.type || '-'}</td>
                    <td>${eq.rentalPrice ? eq.rentalPrice.toFixed(2) : '-'}</td>
                    <td><span style="color: ${wearColor}; font-weight: bold;">${eq.wear || 0}%</span></td>
                    <td>${eq.description || '-'}</td>
                    <td>
                        <button onclick="showRentModal(${eq.id}, '${eq.name}', ${eq.wear || 0})" class="btn btn-primary btn-small">Арендовать</button>
                    </td>
                `;
                tbody.appendChild(row);
            });
        } else {
            tbody.innerHTML = '<tr><td colspan="6">Нет доступного оборудования</td></tr>';
        }
    } catch (error) {
        console.error('Error loading equipment:', error);
        alert('Ошибка загрузки оборудования');
    }
}

// Показать модальное окно аренды
function showRentModal(equipmentId, equipmentName, equipmentWear) {
    document.getElementById('rentEquipmentId').value = equipmentId;
    document.getElementById('rentEquipmentName').textContent = equipmentName;
    const wearColor = equipmentWear > 60 ? '#e74c3c' : equipmentWear > 40 ? '#f39c12' : '#27ae60';
    document.getElementById('rentEquipmentWear').innerHTML = `<span style="color: ${wearColor}; font-weight: bold;">${equipmentWear}%</span>`;
    
    // Установить минимальную дату - сегодня
    const today = new Date().toISOString().split('T')[0];
    document.getElementById('rentStartDate').min = today;
    document.getElementById('rentEndDate').min = today;
    
    document.getElementById('rentForm').reset();
    document.getElementById('rentEquipmentId').value = equipmentId;
    document.getElementById('rentEquipmentName').textContent = equipmentName;
    const wearDisplay = document.getElementById('rentEquipmentWear');
    wearDisplay.innerHTML = `<span style="color: ${wearColor}; font-weight: bold;">${equipmentWear}%</span>`;
    document.getElementById('rentModal').style.display = 'block';
}

// Закрыть модальное окно аренды
function closeRentModal() {
    document.getElementById('rentModal').style.display = 'none';
}

// Обновление минимальной даты окончания при выборе даты начала
document.addEventListener('DOMContentLoaded', function() {
    const startDateInput = document.getElementById('rentStartDate');
    const endDateInput = document.getElementById('rentEndDate');
    
    if (startDateInput && endDateInput) {
        startDateInput.addEventListener('change', function() {
            endDateInput.min = this.value;
            if (endDateInput.value && endDateInput.value < this.value) {
                endDateInput.value = this.value;
            }
        });
    }
});

// Арендовать оборудование
async function rentEquipment(e) {
    e.preventDefault();
    const errorDiv = document.getElementById('rentModalErrorMessage');
    errorDiv.textContent = '';
    errorDiv.style.display = 'none';

    const userId = sessionStorage.getItem('userId');
    const equipmentId = document.getElementById('rentEquipmentId').value;
    const startDate = document.getElementById('rentStartDate').value;
    const endDate = document.getElementById('rentEndDate').value;
    const notes = document.getElementById('rentNotes').value;

    if (new Date(endDate) <= new Date(startDate)) {
        errorDiv.textContent = 'Дата окончания должна быть позже даты начала';
        errorDiv.style.display = 'block';
        return;
    }

    const rentalData = {
        userId: parseInt(userId),
        equipmentId: parseInt(equipmentId),
        startDate: startDate,
        endDate: endDate,
        notes: notes
    };

    try {
        await apiRequest('/rentals', {
            method: 'POST',
            body: JSON.stringify(rentalData)
        });
        closeRentModal();
        loadAvailableEquipment();
        alert('Оборудование успешно арендовано!');
    } catch (error) {
        errorDiv.textContent = error.message || 'Ошибка аренды оборудования';
        errorDiv.style.display = 'block';
    }
}

// Загрузка моих аренд
async function loadMyRentals() {
    try {
        const rentals = await apiRequest('/rentals/my-rentals');
        const tbody = document.querySelector('#rentalsTable tbody');
        tbody.innerHTML = '';
        
        if (rentals && rentals.length > 0) {
            rentals.forEach(rental => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${rental.equipmentName}</td>
                    <td>${new Date(rental.startDate).toLocaleDateString('ru-RU')}</td>
                    <td>${rental.endDate ? new Date(rental.endDate).toLocaleDateString('ru-RU') : '-'}</td>
                    <td>${rental.status === 'ACTIVE' ? 'Активна' : 'Завершена'}</td>
                    <td>${rental.totalRevenue ? rental.totalRevenue.toFixed(2) : '-'}</td>
                    <td>${rental.losses ? rental.losses.toFixed(2) : '-'}</td>
                    <td>${rental.notes || '-'}</td>
                `;
                tbody.appendChild(row);
            });
        } else {
            tbody.innerHTML = '<tr><td colspan="7">У вас нет аренд</td></tr>';
        }
    } catch (error) {
        console.error('Error loading rentals:', error);
        alert('Ошибка загрузки аренд');
    }
}

// Закрытие модальных окон при клике вне их
window.onclick = function(event) {
    const rentModal = document.getElementById('rentModal');
    if (event.target == rentModal) {
        rentModal.style.display = 'none';
    }
}

