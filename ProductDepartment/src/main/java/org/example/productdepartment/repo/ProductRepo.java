package org.example.productdepartment.repo;

import org.example.productdepartment.model.ProductModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProductRepo extends JpaRepository<ProductModel,Integer> {
    @Query(value = "SELECT * FROM product_model WHERE product_id=?1 ",nativeQuery = true)
    ProductModel getProductById(Integer productId);
}
