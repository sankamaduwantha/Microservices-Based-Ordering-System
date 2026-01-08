package org.example.inventorydepartment.repo;

import org.example.inventorydepartment.model.InventoryModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface InventoryRepo extends JpaRepository<InventoryModel,Integer> {
    @Query(value = "SELECT * FROM inventory_model WHERE item_id=?1", nativeQuery = true)
    InventoryModel getItemById(Integer itemId);
}
