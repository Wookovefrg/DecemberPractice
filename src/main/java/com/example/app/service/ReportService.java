package com.example.app.service;

import com.example.app.dto.ReportDTO;
import com.example.app.entity.Rental;
import com.example.app.entity.RentalStatus;
import com.example.app.entity.User;
import com.example.app.repository.RentalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReportService {
    @Autowired
    private RentalRepository rentalRepository;

    public List<ReportDTO> generateUserReports(LocalDate startDate, LocalDate endDate) {
        List<Rental> rentals;

        if (startDate != null && endDate != null) {
            rentals = rentalRepository.findByStartDateBetween(startDate, endDate);
        } else {
            rentals = rentalRepository.findAll();
        }

        // Group rentals by user and calculate statistics
        Map<User, List<Rental>> rentalsByUser = rentals.stream()
                .collect(Collectors.groupingBy(Rental::getUser));

        return rentalsByUser.entrySet().stream()
                .map(entry -> {
                    User user = entry.getKey();
                    List<Rental> userRentals = entry.getValue();

                    long rentalCount = userRentals.size();
                    BigDecimal totalRevenue = userRentals.stream()
                            .map(r -> r.getTotalRevenue() != null ? r.getTotalRevenue() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal totalLosses = userRentals.stream()
                            .map(r -> r.getLosses() != null ? r.getLosses() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    return new ReportDTO(
                            user.getId(),
                            user.getUsername(),
                            rentalCount,
                            totalRevenue,
                            totalLosses
                    );
                })
                .collect(Collectors.toList());
    }

    public List<ReportDTO> generateCompletedUserReports(LocalDate startDate, LocalDate endDate) {
        List<Rental> rentals = rentalRepository.findByStatus(RentalStatus.COMPLETED);

        if (startDate != null && endDate != null) {
            rentals = rentals.stream()
                    .filter(r -> {
                        LocalDate rentalDate = r.getStartDate();
                        return rentalDate != null && 
                               !rentalDate.isBefore(startDate) && 
                               !rentalDate.isAfter(endDate);
                    })
                    .collect(Collectors.toList());
        }

        // Group rentals by user and calculate statistics
        Map<User, List<Rental>> rentalsByUser = rentals.stream()
                .collect(Collectors.groupingBy(Rental::getUser));

        return rentalsByUser.entrySet().stream()
                .map(entry -> {
                    User user = entry.getKey();
                    List<Rental> userRentals = entry.getValue();

                    long rentalCount = userRentals.size();
                    BigDecimal totalRevenue = userRentals.stream()
                            .map(r -> r.getTotalRevenue() != null ? r.getTotalRevenue() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal totalLosses = userRentals.stream()
                            .map(r -> r.getLosses() != null ? r.getLosses() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    return new ReportDTO(
                            user.getId(),
                            user.getUsername(),
                            rentalCount,
                            totalRevenue,
                            totalLosses
                    );
                })
                .collect(Collectors.toList());
    }
}

