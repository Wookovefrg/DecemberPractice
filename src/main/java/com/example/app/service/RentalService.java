package com.example.app.service;

import com.example.app.dto.RentalDTO;
import com.example.app.entity.*;
import com.example.app.repository.RentalRepository;
import com.example.app.repository.EquipmentRepository;
import com.example.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class RentalService {
    @Autowired
    private RentalRepository rentalRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private UserRepository userRepository;

    public List<RentalDTO> findAll() {
        return rentalRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<RentalDTO> findByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return rentalRepository.findByUser(user).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<RentalDTO> findByUserAndStatus(Long userId, RentalStatus status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return rentalRepository.findByUserAndStatus(user, status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<RentalDTO> findById(Long id) {
        return rentalRepository.findById(id)
                .map(this::convertToDTO);
    }

    public RentalDTO create(RentalDTO rentalDTO) {
        User user = userRepository.findById(rentalDTO.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Equipment equipment = equipmentRepository.findById(rentalDTO.getEquipmentId())
                .orElseThrow(() -> new RuntimeException("Equipment not found"));

        if (equipment.getStatus() != EquipmentStatus.AVAILABLE) {
            throw new RuntimeException("Equipment is not available for rent");
        }

        Rental rental = new Rental();
        rental.setUser(user);
        rental.setEquipment(equipment);
        rental.setStartDate(rentalDTO.getStartDate());
        rental.setEndDate(rentalDTO.getEndDate());
        rental.setStatus(RentalStatus.ACTIVE);
        rental.setNotes(rentalDTO.getNotes());

        // Calculate total revenue based on rental price, duration and wear
        if (rentalDTO.getStartDate() != null && rentalDTO.getEndDate() != null) {
            long days = ChronoUnit.DAYS.between(rentalDTO.getStartDate(), rentalDTO.getEndDate());
            if (days > 0) {
                BigDecimal baseRevenue = equipment.getRentalPrice().multiply(BigDecimal.valueOf(days));
                BigDecimal totalRevenue = calculateRevenueWithWear(baseRevenue, equipment.getWear());
                rental.setTotalRevenue(totalRevenue);
                rental.setRentalPrice(equipment.getRentalPrice());
            }
        }

        equipment.setStatus(EquipmentStatus.RENTED);
        equipmentRepository.save(equipment);

        Rental saved = rentalRepository.save(rental);
        return convertToDTO(saved);
    }

    public RentalDTO complete(Long id, BigDecimal losses, String notes) {
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rental not found"));

        if (rental.getEndDate() == null) {
            rental.setEndDate(LocalDate.now());
        }

        if (losses != null) {
            rental.setLosses(losses);
        }

        if (notes != null) {
            rental.setNotes(notes);
        }

        rental.setStatus(RentalStatus.COMPLETED);

        // Update equipment wear based on rental duration
        Equipment equipment = rental.getEquipment();
        int currentWear = equipment.getWear();
        
        // Calculate months of rental
        LocalDate startDate = rental.getStartDate();
        LocalDate endDate = rental.getEndDate() != null ? rental.getEndDate() : LocalDate.now();
        
        // Calculate approximate months (using days to be more precise)
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        double months = days / 30.0; // Approximate months
        
        // Minimum 1 month if there was any rental period
        if (months < 1.0 && days > 0) {
            months = 1.0;
        }
        
        // Increase wear by 3-4% per month (random between 3-4%)
        if (months > 0) {
            double wearIncreasePerMonth = 3.0 + Math.random(); // 3.0 to 4.0
            int totalWearIncrease = (int) Math.round(months * wearIncreasePerMonth);
            int newWear = Math.min(100, currentWear + totalWearIncrease);
            equipment.setWear(newWear);
        }
        
        // Return equipment to available status
        equipment.setStatus(EquipmentStatus.AVAILABLE);
        equipmentRepository.save(equipment);

        Rental saved = rentalRepository.save(rental);
        return convertToDTO(saved);
    }

    public RentalDTO update(Long id, RentalDTO rentalDTO) {
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rental not found"));

        if (rentalDTO.getStartDate() != null) {
            rental.setStartDate(rentalDTO.getStartDate());
        }
        if (rentalDTO.getEndDate() != null) {
            rental.setEndDate(rentalDTO.getEndDate());
            // Recalculate revenue if both dates are present
            if (rental.getStartDate() != null && rental.getEndDate() != null) {
                long days = ChronoUnit.DAYS.between(rental.getStartDate(), rental.getEndDate());
                if (days > 0) {
                    Equipment equipment = rental.getEquipment();
                    BigDecimal baseRevenue = equipment.getRentalPrice().multiply(BigDecimal.valueOf(days));
                    BigDecimal totalRevenue = calculateRevenueWithWear(baseRevenue, equipment.getWear());
                    rental.setTotalRevenue(totalRevenue);
                }
            }
        }
        if (rentalDTO.getLosses() != null) {
            rental.setLosses(rentalDTO.getLosses());
        }
        if (rentalDTO.getNotes() != null) {
            rental.setNotes(rentalDTO.getNotes());
        }

        Rental saved = rentalRepository.save(rental);
        return convertToDTO(saved);
    }

    public void delete(Long id) {
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rental not found"));

        // Return equipment to available if rental is active
        if (rental.getStatus() == RentalStatus.ACTIVE) {
            Equipment equipment = rental.getEquipment();
            equipment.setStatus(EquipmentStatus.AVAILABLE);
            equipmentRepository.save(equipment);
        }

        rentalRepository.deleteById(id);
    }

    private RentalDTO convertToDTO(Rental rental) {
        RentalDTO dto = new RentalDTO();
        dto.setId(rental.getId());
        dto.setUserId(rental.getUser().getId());
        dto.setUsername(rental.getUser().getUsername());
        dto.setEquipmentId(rental.getEquipment().getId());
        dto.setEquipmentName(rental.getEquipment().getName());
        dto.setStartDate(rental.getStartDate());
        dto.setEndDate(rental.getEndDate());
        dto.setRentalPrice(rental.getRentalPrice());
        dto.setLosses(rental.getLosses());
        dto.setTotalRevenue(rental.getTotalRevenue());
        dto.setStatus(rental.getStatus());
        dto.setNotes(rental.getNotes());
        return dto;
    }

    /**
     * Calculate revenue based on equipment wear.
     * - If wear <= 60%: revenue decreases linearly from 100% to 0%
     * - If wear > 60%: revenue becomes negative, decreasing to -100% at 100% wear
     * 
     * @param baseRevenue Base revenue without wear consideration
     * @param wear Current equipment wear percentage (0-100)
     * @return Calculated revenue considering wear
     */
    private BigDecimal calculateRevenueWithWear(BigDecimal baseRevenue, Integer wear) {
        if (wear == null || wear < 0) {
            wear = 0;
        }
        if (wear > 100) {
            wear = 100;
        }

        double coefficient;
        if (wear <= 60) {
            // Linear decrease from 100% to 0% when wear goes from 0% to 60%
            coefficient = 1.0 - (wear / 60.0);
        } else {
            // Negative coefficient when wear > 60%
            // At 60% wear: coefficient = 0
            // At 100% wear: coefficient = -1.0
            coefficient = -(wear - 60) / 40.0;
        }

        return baseRevenue.multiply(BigDecimal.valueOf(coefficient));
    }
}

