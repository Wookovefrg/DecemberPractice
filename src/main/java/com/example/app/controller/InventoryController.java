package com.example.app.controller;

import com.example.app.dto.InventoryDTO;
import com.example.app.entity.Role;
import com.example.app.entity.User;
import com.example.app.service.InventoryService;
import com.example.app.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    private void checkAdmin() {
        User currentUser = SecurityUtil.getCurrentUser();
        if (currentUser == null || currentUser.getRole() != Role.ADMIN) {
            throw new RuntimeException("Access denied. Admin role required.");
        }
    }

    @GetMapping
    public ResponseEntity<List<InventoryDTO>> getAllInventory() {
        checkAdmin();
        return ResponseEntity.ok(inventoryService.findAll());
    }

    @GetMapping("/equipment/{equipmentId}")
    public ResponseEntity<List<InventoryDTO>> getInventoryByEquipment(@PathVariable Long equipmentId) {
        checkAdmin();
        return ResponseEntity.ok(inventoryService.findByEquipment(equipmentId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InventoryDTO> getInventory(@PathVariable Long id) {
        checkAdmin();
        return inventoryService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<InventoryDTO> createInventory(@Valid @RequestBody InventoryDTO inventoryDTO) {
        checkAdmin();
        User currentUser = SecurityUtil.getCurrentUser();
        if (inventoryDTO.getInspectorId() == null && currentUser != null) {
            inventoryDTO.setInspectorId(currentUser.getId());
        }

        try {
            InventoryDTO created = inventoryService.create(inventoryDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<InventoryDTO> updateInventory(@PathVariable Long id, @Valid @RequestBody InventoryDTO inventoryDTO) {
        checkAdmin();
        try {
            InventoryDTO updated = inventoryService.update(id, inventoryDTO);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInventory(@PathVariable Long id) {
        checkAdmin();
        try {
            inventoryService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

