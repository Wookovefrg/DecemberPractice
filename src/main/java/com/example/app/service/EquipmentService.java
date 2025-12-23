package com.example.app.service;

import com.example.app.dto.EquipmentDTO;
import com.example.app.entity.Equipment;
import com.example.app.entity.EquipmentStatus;
import com.example.app.repository.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class EquipmentService {
    @Autowired
    private EquipmentRepository equipmentRepository;

    public List<EquipmentDTO> findAll() {
        return equipmentRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<EquipmentDTO> findByStatus(EquipmentStatus status) {
        return equipmentRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<EquipmentDTO> findById(Long id) {
        return equipmentRepository.findById(id)
                .map(this::convertToDTO);
    }

    public EquipmentDTO create(EquipmentDTO equipmentDTO) {
        Equipment equipment = new Equipment();
        equipment.setName(equipmentDTO.getName());
        equipment.setType(equipmentDTO.getType());
        equipment.setStatus(equipmentDTO.getStatus() != null ? equipmentDTO.getStatus() : EquipmentStatus.AVAILABLE);
        equipment.setRentalPrice(equipmentDTO.getRentalPrice());
        equipment.setPurchaseDate(equipmentDTO.getPurchaseDate());
        equipment.setWear(equipmentDTO.getWear() != null ? equipmentDTO.getWear() : 0);
        equipment.setDescription(equipmentDTO.getDescription());
        equipment.setSerialNumber(equipmentDTO.getSerialNumber());

        Equipment saved = equipmentRepository.save(equipment);
        return convertToDTO(saved);
    }

    public EquipmentDTO update(Long id, EquipmentDTO equipmentDTO) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipment not found"));

        if (equipmentDTO.getName() != null) {
            equipment.setName(equipmentDTO.getName());
        }
        if (equipmentDTO.getType() != null) {
            equipment.setType(equipmentDTO.getType());
        }
        if (equipmentDTO.getStatus() != null) {
            equipment.setStatus(equipmentDTO.getStatus());
        }
        if (equipmentDTO.getRentalPrice() != null) {
            equipment.setRentalPrice(equipmentDTO.getRentalPrice());
        }
        if (equipmentDTO.getPurchaseDate() != null) {
            equipment.setPurchaseDate(equipmentDTO.getPurchaseDate());
        }
        if (equipmentDTO.getWear() != null) {
            equipment.setWear(equipmentDTO.getWear());
        }
        if (equipmentDTO.getDescription() != null) {
            equipment.setDescription(equipmentDTO.getDescription());
        }
        if (equipmentDTO.getSerialNumber() != null) {
            equipment.setSerialNumber(equipmentDTO.getSerialNumber());
        }

        Equipment saved = equipmentRepository.save(equipment);
        return convertToDTO(saved);
    }

    public void delete(Long id) {
        equipmentRepository.deleteById(id);
    }

    private EquipmentDTO convertToDTO(Equipment equipment) {
        EquipmentDTO dto = new EquipmentDTO();
        dto.setId(equipment.getId());
        dto.setName(equipment.getName());
        dto.setType(equipment.getType());
        dto.setStatus(equipment.getStatus());
        dto.setRentalPrice(equipment.getRentalPrice());
        dto.setPurchaseDate(equipment.getPurchaseDate());
        dto.setWear(equipment.getWear());
        dto.setDescription(equipment.getDescription());
        dto.setSerialNumber(equipment.getSerialNumber());
        dto.setCreatedAt(equipment.getCreatedAt());
        return dto;
    }
}

