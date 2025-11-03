package com.merostore.service;

import com.merostore.entity.*;
import com.merostore.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class OrderService {
    private final OrderRepository orderRepo;
    private final OrderItemRepository orderItemRepo;
    private final CartItemRepository cartItemRepo;
    private final CartRepository cartRepo;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepo,
                        OrderItemRepository orderItemRepo,
                        CartItemRepository cartItemRepo,
                        CartRepository cartRepo,
                        ProductService productService) {
        this.orderRepo = orderRepo;
        this.orderItemRepo = orderItemRepo;
        this.cartItemRepo = cartItemRepo;
        this.cartRepo = cartRepo;
        this.productService = productService;
    }

    @Transactional
    public Order createOrderFromCart(Long cartId, Map<String, Object> shippingAddressJson) {
        Cart cart = cartRepo.findById(cartId).orElseThrow(() -> new RuntimeException("Cart not found"));
        List<CartItem> items = cartItemRepo.findAll().stream().filter(i -> i.getCart().getId().equals(cartId)).toList();

        long total = 0;
        Order order = new Order();
        order.setUser(cart.getUser());
        order.setStatus("PENDING");
        order.setCurrency("USD");
        order.setShippingAddress(shippingAddressJson);
        order = orderRepo.save(order);

        for (CartItem ci : items) {
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(ci.getProduct());
            oi.setQty(ci.getQty());
            oi.setPrice(ci.getPrice());
            orderItemRepo.save(oi);
            total += ci.getPrice() * ci.getQty();
        }

        order.setTotalCents(total);
        orderRepo.save(order);

        return order;
    }

    @Transactional
    public void finalizeOrderPayment(Long orderId, String providerPaymentId, String status, Long amountCents) {
        Order order = orderRepo.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        if ("PAID".equals(order.getStatus())) return; // idempotent

        // decrement stock for each item
        List<OrderItem> items = orderItemRepo.findAll().stream().filter(i -> i.getOrder().getId().equals(orderId)).toList();
        for (OrderItem oi : items) {
            productService.decrementStock(oi.getProduct().getId(), oi.getQty());
        }

        // update order
        order.setStatus("PAID");
        order.setPaymentIntentId(providerPaymentId);
        order.setPaymentStatus(status);
        orderRepo.save(order);
    }
}
