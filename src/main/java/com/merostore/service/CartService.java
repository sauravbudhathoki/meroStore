package com.merostore.service;

import com.merostore.dto.AddToCart.AddToCartRequestDto;
import com.merostore.entity.*;
import com.merostore.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CartService {
    private final CartRepository cartRepo;
    private final CartItemRepository itemRepo;
    private final UserRepository userRepo;
    private final ProductRepository productRepo;

    public CartService(CartRepository cartRepo, CartItemRepository itemRepo,
                       UserRepository userRepo, ProductRepository productRepo) {
        this.cartRepo = cartRepo;
        this.itemRepo = itemRepo;
        this.userRepo = userRepo;
        this.productRepo = productRepo;
    }

    @Transactional
    public Cart getOrCreateCartForUser(Long userId) {
        User u = userRepo.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Optional<Cart> opt = cartRepo.findByUser(u);
        if (opt.isPresent()) return opt.get();
        Cart c = new Cart();
        c.setUser(u);
        return cartRepo.save(c);
    }
    @Transactional(readOnly = true)
    public List<CartItem> getCartItems(Cart cart) {
        return itemRepo.findAll().stream()
                .filter(i -> i.getCart().getId().equals(cart.getId()))
                .toList();
    }

    @Transactional
    public CartItem addToCart(Long userId, AddToCartRequestDto req) {
        Cart cart = getOrCreateCartForUser(userId);
        Product p = productRepo.findById(req.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Check if the product is already in the cart
        Optional<CartItem> existingItemOpt = itemRepo.findByCartAndProduct(cart, p);

        CartItem item;
        if (existingItemOpt.isPresent()) {
            item = existingItemOpt.get();
            item.setQty(item.getQty() + req.getQty()); // increment quantity
        } else {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(p);
            item.setQty(req.getQty());
            item.setPrice(p.getPrice());
        }

        return itemRepo.save(item);
    }

}
