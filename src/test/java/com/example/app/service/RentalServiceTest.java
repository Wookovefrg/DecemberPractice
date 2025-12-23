package com.example.app.service;

import com.example.app.dto.RentalDTO;
import com.example.app.entity.Equipment;
import com.example.app.entity.EquipmentStatus;
import com.example.app.entity.Rental;
import com.example.app.entity.User;
import com.example.app.repository.EquipmentRepository;
import com.example.app.repository.RentalRepository;
import com.example.app.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Пример модульного (unit) тестирования бизнес‑логики сервиса аренды.
 * Тесты демонстрационные и используются в первую очередь
 * как иллюстрация подхода к тестированию.
 */
@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private EquipmentRepository equipmentRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RentalService rentalService;

    @Test
    @DisplayName("Расчет дохода с учетом износа при создании аренды (пример unit‑теста)")
    void createRental_shouldCalculateRevenueWithWear() {
        // Подготовка тестовых данных
        User user = new User();
        user.setId(1L);

        Equipment equipment = new Equipment();
        equipment.setId(10L);
        equipment.setStatus(EquipmentStatus.AVAILABLE);
        equipment.setRentalPrice(new BigDecimal("1000.00"));
        equipment.setWear(30); // 30% износ

        RentalDTO dto = new RentalDTO();
        dto.setUserId(1L);
        dto.setEquipmentId(10L);
        dto.setStartDate(LocalDate.of(2024, 1, 1));
        dto.setEndDate(LocalDate.of(2024, 1, 11)); // 10 дней аренды

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(equipmentRepository.findById(10L)).thenReturn(Optional.of(equipment));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Вызов тестируемого метода
        RentalDTO result = rentalService.create(dto);

        // Базовый доход: 1000 * 10 = 10000
        // При износе 30% коэффициент = 1 - 30/60 = 0.5 => ожидаемый доход 5000
        assertEquals(new BigDecimal("5000.00"), result.getTotalRevenue().setScale(2));
    }
}


