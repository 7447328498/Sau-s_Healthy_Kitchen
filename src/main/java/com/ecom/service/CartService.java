
package com.ecom.service;

import java.util.List;

import com.ecom.model.Cart;

import jakarta.servlet.http.HttpSession;

public interface CartService {

	public Cart saveCart(Integer productId, Integer userId);

	public List<Cart> getCartsByUser(Integer userId);
	
	public Integer getCountCart(Integer userId);

	public void updateQuantity(String sy, Integer cid);

	public Object getTotalPrice(HttpSession session);

	public Object getCartItems(HttpSession session);

	public boolean removeCartById(Integer cartId);

	public boolean updateQuantity(Integer cartId, Integer quantity);

	public double getCartTotal();

}
