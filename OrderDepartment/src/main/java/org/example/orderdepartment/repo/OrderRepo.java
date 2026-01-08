package org.example.orderdepartment.repo;

import org.example.orderdepartment.model.OrderModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepo extends JpaRepository<OrderModel,Integer> {
    @Query(value = "SELECT * FROM  order_model WHERE item_id=?1", nativeQuery = true)
    OrderModel orderfindbyId(Integer orderId);
}
