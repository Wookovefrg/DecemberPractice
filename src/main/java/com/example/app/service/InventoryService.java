package com.example.app.service;

import com.example.app.dto.InventoryDTO;
import com.example.app.entity.Equipment;
import com.example.app.entity.Inventory;
import com.example.app.entity.User;
import com.example.app.repository.InventoryRepository;
import com.example.app.repository.EquipmentRepository;
import com.example.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class InventoryService {
    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private UserRepository userRepository;

    public List<InventoryDTO> findAll() {
        return inventoryRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<InventoryDTO> findByEquipment(Long equipmentId) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new RuntimeException("Equipment not found"));
        return inventoryRepository.findByEquipment(equipment).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<InventoryDTO> findById(Long id) {
        return inventoryRepository.findById(id)
                .map(this::convertToDTO);
    }

    public InventoryDTO create(InventoryDTO inventoryDTO) {
        Equipment equipment = equipmentRepository.findById(inventoryDTO.getEquipmentId())
                .orElseThrow(() -> new RuntimeException("Equipment not found"));
        User inspector = userRepository.findById(inventoryDTO.getInspectorId())
                .orElseThrow(() -> new RuntimeException("Inspector not found"));

        Inventory inventory = new Inventory();
        inventory.setEquipment(equipment);
        inventory.setInventoryDate(inventoryDTO.getInventoryDate() != null 
                ? inventoryDTO.getInventoryDate() 
                : java.time.LocalDate.now());
        inventory.setInspector(inspector);
        inventory.setEquipmentCondition(inventoryDTO.getEquipmentCondition());
        inventory.setNotes(inventoryDTO.getNotes());

        Inventory saved = inventoryRepository.save(inventory);
        return convertToDTO(saved);
    }

    public InventoryDTO update(Long id, InventoryDTO inventoryDTO) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory record not found"));

        if (inventoryDTO.getInventoryDate() != null) {
            inventory.setInventoryDate(inventoryDTO.getInventoryDate());
        }
        if (inventoryDTO.getEquipmentCondition() != null) {
            inventory.setEquipmentCondition(inventoryDTO.getEquipmentCondition());
        }
        if (inventoryDTO.getNotes() != null) {
            inventory.setNotes(inventoryDTO.getNotes());
        }

        Inventory saved = inventoryRepository.save(inventory);
        return convertToDTO(saved);
    }

    public void delete(Long id) {
        inventoryRepository.deleteById(id);
    }

    private InventoryDTO convertToDTO(Inventory inventory) {
        InventoryDTO dto = new InventoryDTO();
        dto.setId(inventory.getId());
        dto.setEquipmentId(inventory.getEquipment().getId());
        dto.setEquipmentName(inventory.getEquipment().getName());
        dto.setInventoryDate(inventory.getInventoryDate());
        dto.setInspectorId(inventory.getInspector().getId());
        dto.setInspectorName(inventory.getInspector().getUsername());
        dto.setEquipmentCondition(inventory.getEquipmentCondition());
        dto.setNotes(inventory.getNotes());
        return dto;
    }
}

