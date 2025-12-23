package com.example.app.integration;

import com.example.app.dto.RentalDTO;
import com.example.app.entity.Equipment;
import com.example.app.entity.EquipmentStatus;
import com.example.app.entity.Role;
import com.example.app.entity.User;
import com.example.app.repository.EquipmentRepository;
import com.example.app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Пример интеграционного теста REST‑API.
 * Цель — продемонстрировать структуру тестирования,
 * а не обеспечить полноту покрытия.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    private User testUser;
    private Equipment testEquipment;

    @BeforeEach
    void setUp() {
        // Подготовка минимального набора данных для интеграционного вызова
        testUser = new User();
        testUser.setUsername("test-user");
        testUser.setPassword("$2a$10$dummyhashdummyhashdummyhashdummyhashdummyhashdu"); // псевдо‑хеш
        testUser.setRole(Role.USER);
        testUser.setEnabled(true);
        testUser = userRepository.save(testUser);

        testEquipment = new Equipment();
        testEquipment.setName("Test equipment");
        testEquipment.setStatus(EquipmentStatus.AVAILABLE);
        testEquipment.setRentalPrice(new BigDecimal("500.00"));
        testEquipment.setWear(10);
        testEquipment = equipmentRepository.save(testEquipment);
    }

    @Test
    @DisplayName("Интеграционный сценарий: попытка создать аренду через REST‑API")
    void createRental_viaRestApi_example() throws Exception {
        RentalDTO dto = new RentalDTO();
        dto.setUserId(testUser.getId());
        dto.setEquipmentId(testEquipment.getId());
        dto.setStartDate(LocalDate.now());
        dto.setEndDate(LocalDate.now().plusDays(3));

        String json = """
                {
                  "userId": %d,
                  "equipmentId": %d,
                  "startDate": "%s",
                  "endDate": "%s"
                }
                """.formatted(
                dto.getUserId(),
                dto.getEquipmentId(),
                dto.getStartDate(),
                dto.getEndDate()
        );

        // Для демонстрации достаточно проверить, что эндпоинт отвечает
        // валидным HTTP‑статусом (201 или 400 при ошибке бизнес‑логики).
        mockMvc.perform(post("/api/rentals")
                        .header("X-Username", testUser.getUsername())
                        .header("X-Password", "not-checked-in-test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }
}


