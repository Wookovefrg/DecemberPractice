package com.example.app.repository;

import com.example.app.entity.Equipment;
import com.example.app.entity.EquipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    List<Equipment> findByStatus(EquipmentStatus status);
    List<Equipment> findByType(String type);
    List<Equipment> findByNameContainingIgnoreCase(String name);
}

