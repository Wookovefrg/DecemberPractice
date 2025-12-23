package com.example.app.controller;

import com.example.app.dto.RentalDTO;
import com.example.app.entity.Role;
import com.example.app.entity.User;
import com.example.app.service.RentalService;
import com.example.app.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/rentals")
@CrossOrigin
public class RentalController {

    @Autowired
    private RentalService rentalService;

    private void checkAdmin() {
        User currentUser = SecurityUtil.getCurrentUser();
        if (currentUser == null || currentUser.getRole() != Role.ADMIN) {
            throw new RuntimeException("Access denied. Admin role required.");
        }
    }

    @GetMapping
    public ResponseEntity<List<RentalDTO>> getAllRentals() {
        User currentUser = SecurityUtil.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (currentUser.getRole() == Role.ADMIN) {
            return ResponseEntity.ok(rentalService.findAll());
        } else {
            return ResponseEntity.ok(rentalService.findByUser(currentUser.getId()));
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<RentalDTO>> getUserRentals(@PathVariable Long userId) {
        checkAdmin();
        return ResponseEntity.ok(rentalService.findByUser(userId));
    }

    @GetMapping("/my-rentals")
    public ResponseEntity<List<RentalDTO>> getMyRentals() {
        User currentUser = SecurityUtil.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(rentalService.findByUser(currentUser.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRental(@PathVariable Long id) {
        User currentUser = SecurityUtil.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Optional<RentalDTO> rentalOpt = rentalService.findById(id);
        if (rentalOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        RentalDTO rentalDTO = rentalOpt.get();
        // Users can only see their own rentals
        if (currentUser.getRole() != Role.ADMIN && !rentalDTO.getUserId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(rentalDTO);
    }

    @PostMapping
    public ResponseEntity<RentalDTO> createRental(@Valid @RequestBody RentalDTO rentalDTO) {
        User currentUser = SecurityUtil.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // Users can only rent for themselves
        if (currentUser.getRole() != Role.ADMIN) {
            rentalDTO.setUserId(currentUser.getId());
        }

        try {
            RentalDTO created = rentalService.create(rentalDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<RentalDTO> completeRental(
            @PathVariable Long id,
            @RequestBody(required = false) RentalDTO rentalDTO) {
        checkAdmin();
        try {
            BigDecimal losses = rentalDTO != null ? rentalDTO.getLosses() : BigDecimal.ZERO;
            String notes = rentalDTO != null ? rentalDTO.getNotes() : null;
            RentalDTO completed = rentalService.complete(id, losses, notes);
            return ResponseEntity.ok(completed);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<RentalDTO> updateRental(@PathVariable Long id, @Valid @RequestBody RentalDTO rentalDTO) {
        checkAdmin();
        try {
            RentalDTO updated = rentalService.update(id, rentalDTO);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRental(@PathVariable Long id) {
        checkAdmin();
        try {
            rentalService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

