package com.ecom.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.ecom.model.Cart;
import com.ecom.model.OrderAddress;
import com.ecom.model.OrderRequest;
import com.ecom.model.ProductOrder;
import com.ecom.repository.CartRepository;
import com.ecom.repository.ProductOrderRepository;
import com.ecom.service.OrderService;
import com.ecom.util.CommonUtil;
import com.ecom.util.OrderStatus;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private ProductOrderRepository orderRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CommonUtil commonUtil;

    @Override
    public void saveOrder(Integer userId, OrderRequest orderRequest) throws Exception {
        List<Cart> carts = cartRepository.findByUserId(userId);
        if (carts == null || carts.isEmpty()) return;

        for (Cart cart : carts) {
            ProductOrder order = new ProductOrder();
            order.setOrderId(UUID.randomUUID().toString());
            order.setOrderDate(LocalDate.now());
            order.setProduct(cart.getProduct());
            order.setUser(cart.getUser());

            BigDecimal price = BigDecimal.valueOf(
                    cart.getProduct().getDiscountPrice() != null
                            ? cart.getProduct().getDiscountPrice()
                            : cart.getProduct().getPrice()
            );
            order.setPrice(price);
            order.setQuantity(cart.getQuantity());
            order.setStatus(OrderStatus.IN_PROGRESS);

            try {
                order.setPaymentType(ProductOrder.PaymentType.valueOf(orderRequest.getPaymentType().toUpperCase()));
            } catch (Exception e) {
                order.setPaymentType(ProductOrder.PaymentType.COD);
            }

            OrderAddress address = new OrderAddress();
            address.setFirstName(orderRequest.getFirstName());
            address.setLastName(orderRequest.getLastName());
            address.setEmail(orderRequest.getEmail());
            address.setMobileNo(orderRequest.getMobileNo());
            address.setAddress(orderRequest.getAddress());
            address.setCity(orderRequest.getCity());
            address.setState(orderRequest.getState());
            address.setPincode(orderRequest.getPincode());
            order.setOrderAddress(address);

            ProductOrder savedOrder = orderRepository.save(order);

            try {
                commonUtil.sendMailForProductOrder(savedOrder, "success");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        cartRepository.deleteAll(carts);
    }

    @Override
    public List<ProductOrder> getOrdersByUser(Integer userId) {
        return orderRepository.findByUser_IdOrderByOrderDateDesc(userId);
    }

    @Override
    public ProductOrder updateOrderStatus(Integer id, String status) {
        Optional<ProductOrder> findById = orderRepository.findById(id);
        if (findById.isPresent()) {
            ProductOrder order = findById.get();
            try {
                // Use fromName to convert display name (e.g., "In Progress") to enum constant
                OrderStatus newStatus = OrderStatus.fromName(status);
                order.setStatus(newStatus);
            } catch (Exception e) {
                // fallback to a safe default
                order.setStatus(OrderStatus.IN_PROGRESS);
            }
            return orderRepository.save(order);
        }
        return null;
    }

    @Override
    public List<ProductOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    @Override
    public Page<ProductOrder> getAllOrdersPagination(Integer pageNo, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        return orderRepository.findAll(pageable);
    }

    @Override
    public ProductOrder getOrdersByOrderId(String orderId) {
        return orderRepository.findByOrderId(orderId);
    }
}
