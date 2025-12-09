package com.ecom.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ecom.model.Cart;

@Repository
public interface CartRepository extends JpaRepository<Cart, Integer> {

    // Find specific cart item by product and user
    Cart findByProductIdAndUserId(Integer productId, Integer userId);

    // Count total cart items for a specific user
    Integer countByUserId(Integer userId);

    // Get all cart items for a specific user
    List<Cart> findByUserId(Integer userId);

    // Delete a specific product from the user's cart
    void deleteByProductId(Integer productId);
}
