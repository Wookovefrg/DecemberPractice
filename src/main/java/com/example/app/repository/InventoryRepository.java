package com.example.app.repository;

import com.example.app.entity.Equipment;
import com.example.app.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    List<Inventory> findByEquipment(Equipment equipment);
    List<Inventory> findByInventoryDateBetween(LocalDate start, LocalDate end);
    Optional<Inventory> findFirstByEquipmentOrderByInventoryDateDesc(Equipment equipment);
}

