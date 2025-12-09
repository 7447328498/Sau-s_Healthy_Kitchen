package com.ecom.repository;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.ecom.model.ProductOrder;

public interface ProductOrderRepository extends JpaRepository<ProductOrder, Integer> {

    @EntityGraph(attributePaths = {"product", "product.category"})
    List<ProductOrder> findByUser_IdOrderByOrderDateDesc(Integer userId);

    ProductOrder findByOrderId(String orderId);
}