//package com.merostore.controller;
//
//import com.merostore.dto.*;
//import com.merostore.dto.Order.OrderItemRequest;
//import com.merostore.dto.Order.OrderRequest;
//import com.merostore.entity.*;
//import com.merostore.repository.*;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.*;
//
//import java.security.Principal;
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/orders")
//@RequiredArgsConstructor
//public class OrderController {
//
//    private final OrderRepository orderRepository;
//    private final OrderItemRepository orderItemRepository;
//    private final UserRepository userRepository;
//    private final ProductRepository productRepository;
//
//    @PreAuthorize("hasRole('USER')")
//    @PostMapping
//    public ResponseEntity<Order> createOrder(@RequestBody OrderRequest request, Principal principal) {
//        String email=principal.getName();
//        User user = userRepository.findByEmail(email)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        // 1️⃣ Create order
//        Order order = new Order();
//        order.setUser(user);
//        order.setTotalCents(request.getTotalCents());
//        order.setCurrency(request.getCurrency());
//        order.setStatus("PENDING");
//        order.setShippingAddress(request.getShippingAddressJson());
//
//        orderRepository.save(order);
//
//        // 2️⃣ Save order items
//        for (OrderItemRequest itemReq : request.getItems()) {
//            Product product = productRepository.findById(itemReq.getProductId())
//                    .orElseThrow(() -> new RuntimeException("Product not found"));
//
//            OrderItem item = new OrderItem();
//            item.setOrder(order);
//            item.setProduct(product);
//            item.setQty(itemReq.getQty());
//            item.setUnitPriceCents(itemReq.getUnitPriceCents());
//
//            orderItemRepository.save(item);
//        }
//
//        return ResponseEntity.ok(order);
//    }
//}
