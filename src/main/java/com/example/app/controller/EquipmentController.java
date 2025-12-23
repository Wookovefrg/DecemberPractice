package com.example.app.controller;

import com.example.app.dto.EquipmentDTO;
import com.example.app.entity.EquipmentStatus;
import com.example.app.entity.Role;
import com.example.app.entity.User;
import com.example.app.service.EquipmentService;
import com.example.app.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
@CrossOrigin
public class EquipmentController {

    @Autowired
    private EquipmentService equipmentService;

    private void checkAdmin() {
        User currentUser = SecurityUtil.getCurrentUser();
        if (currentUser == null || currentUser.getRole() != Role.ADMIN) {
            throw new RuntimeException("Access denied. Admin role required.");
        }
    }

    @GetMapping
    public ResponseEntity<List<EquipmentDTO>> getAllEquipment() {
        User currentUser = SecurityUtil.getCurrentUser();
        if (currentUser != null && currentUser.getRole() == Role.ADMIN) {
            return ResponseEntity.ok(equipmentService.findAll());
        } else {
            return ResponseEntity.ok(equipmentService.findByStatus(EquipmentStatus.AVAILABLE));
        }
    }

    @GetMapping("/available")
    public ResponseEntity<List<EquipmentDTO>> getAvailableEquipment() {
        return ResponseEntity.ok(equipmentService.findByStatus(EquipmentStatus.AVAILABLE));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipmentDTO> getEquipment(@PathVariable Long id) {
        return equipmentService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<EquipmentDTO> createEquipment(@Valid @RequestBody EquipmentDTO equipmentDTO) {
        checkAdmin();
        try {
            EquipmentDTO created = equipmentService.create(equipmentDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipmentDTO> updateEquipment(@PathVariable Long id, @Valid @RequestBody EquipmentDTO equipmentDTO) {
        checkAdmin();
        try {
            EquipmentDTO updated = equipmentService.update(id, equipmentDTO);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEquipment(@PathVariable Long id) {
        checkAdmin();
        try {
            equipmentService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

