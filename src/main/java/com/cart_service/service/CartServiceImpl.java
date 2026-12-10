package com.cart_service.service;

import com.cart_service.dto.CartDto;
import com.cart_service.dto.CartItemDto;
import com.cart_service.entity.Cart;
import com.cart_service.entity.CartItem;
import com.cart_service.repository.CartItemRepository;
import com.cart_service.repository.CartRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Service
public class CartServiceImpl implements CartService{
    private CartRepository cartRepository;
    private CartItemRepository cartItemRepository;
    private ModelMapper modelMapper;

    public CartServiceImpl(CartRepository cartRepository, CartItemRepository cartItemRepository, ModelMapper modelMapper) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public CartDto addToCart(Optional<String> uuidFromHeader, CartItemDto cartItemDto) {
        Cart cart;
        String uuid = uuidFromHeader.isPresent()? uuidFromHeader.get() : null;


        if(uuid == null || uuid.isEmpty()){
            uuid = UUID.randomUUID().toString();
            cart = new Cart();
            cart.setUuid(uuid);
        }else{
            String finalUuid = uuid;
            cart = cartRepository.findByUuid(uuid).
                   orElseGet(() -> {
                       Cart newCart = new Cart();
                       newCart.setUuid(finalUuid);
                       return newCart;
                   });
        }
        cartRepository.save(cart);
        List<CartItem> cartItems = cart.getCartItems();
        if(cartItems!=null){
            boolean itemExists = false;
            for(CartItem item:cartItems){
                if(item.getProductId() == cartItemDto.getProductId()){
                    item.setQuantity(item.getQuantity() + cartItemDto.getQuantity());
                    cartItemRepository.save(item);
                    itemExists = true;
                    break;
                }
            }
            if(!itemExists) {
                CartItem cartItem = new CartItem();
                BeanUtils.copyProperties(cartItemDto, cartItem);
                cartItem.setCart(cart);
                cart.getCartItems().add(cartItem);
                cartItemRepository.save(cartItem);
                cartRepository.save(cart);
            }
        }else{
            CartItem cartItem = new CartItem();
            BeanUtils.copyProperties(cartItemDto,cartItem);
            cartItem.setCart(cart);
            cart.setCartItems(new ArrayList<>(List.of(cartItem)));
            cartRepository.save(cart);
        }
        CartDto cartDto = new CartDto();
       modelMapper.map(cart,cartDto);
       modelMapper.map(cart.getCartItems(),cartDto.getCartItems());
        return cartDto;
    }
}
