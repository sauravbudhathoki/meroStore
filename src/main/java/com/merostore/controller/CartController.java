package com.merostore.controller;

import com.merostore.dto.AddToCart.AddToCartRequestDto;
import com.merostore.entity.Cart;
import com.merostore.entity.CartItem;
import com.merostore.entity.User;
import com.merostore.repository.UserRepository;
import com.merostore.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;
    private final UserRepository userRepository;

    public CartController(CartService cartService, UserRepository userRepository) { this.cartService = cartService;
        this.userRepository = userRepository;
    }

    @PostMapping("/items")
    public ResponseEntity<?> addItem(@AuthenticationPrincipal UserDetails userDetails, @RequestBody AddToCartRequestDto req) {
        String email = userDetails.getUsername(); //jwt subject is email
        User user =userRepository.findByEmail(email)
                .orElseThrow(()->new RuntimeException("User not found"));
        CartItem item = cartService.addToCart(user.getUserId(), req);
        return ResponseEntity.ok(item);
    }
    @GetMapping
    public ResponseEntity<?> getCart(@AuthenticationPrincipal UserDetails userDetails) {
        String email = userDetails.getUsername();
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new RuntimeException("User not found"));

        Cart cart = cartService.getOrCreateCartForUser(user.getUserId());
        List<CartItem> items = cartService.getCartItems(cart);

        // Fetch items in this cart
        return ResponseEntity.ok(items);
    }

}
