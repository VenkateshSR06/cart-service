package com.cart_service.service;

import com.cart_service.dto.CartDto;
import com.cart_service.dto.CartItemDto;

import java.util.Optional;

public interface CartService {
    public CartDto addToCart(Optional<String> uuid, CartItemDto cartItemDto);
}
