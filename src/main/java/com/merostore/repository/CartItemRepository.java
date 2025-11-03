package com.merostore.repository;

import com.merostore.entity.Cart;
import com.merostore.entity.CartItem;
import com.merostore.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);
}
