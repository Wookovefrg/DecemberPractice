package com.example.app.repository;

import com.example.app.entity.Rental;
import com.example.app.entity.RentalStatus;
import com.example.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {
    List<Rental> findByUser(User user);
    List<Rental> findByUserAndStatus(User user, RentalStatus status);
    List<Rental> findByStatus(RentalStatus status);
    List<Rental> findByStartDateBetween(LocalDate start, LocalDate end);
    List<Rental> findByUserAndStartDateBetween(User user, LocalDate start, LocalDate end);
}

