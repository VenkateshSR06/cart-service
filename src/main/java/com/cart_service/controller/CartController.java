package com.cart_service.controller;

import com.cart_service.dto.APIResponseDto;
import com.cart_service.dto.CartDto;
import com.cart_service.dto.CartItemDto;
import com.cart_service.entity.Cart;
import com.cart_service.repository.CartRepository;
import com.cart_service.service.CartServiceImpl;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {
    private CartServiceImpl cartService;
    private CartRepository cartRepository;
    private ModelMapper modelMapper;

    public CartController(CartServiceImpl cartService, CartRepository cartRepository, ModelMapper modelMapper) {
        this.cartService = cartService;
        this.cartRepository = cartRepository;
        this.modelMapper = modelMapper;
    }

    @PostMapping("/add")
    public ResponseEntity<APIResponseDto<?>> addToCart(@RequestHeader(name = "X_Cart_ID") Optional<String> uuid,
                                                       @RequestBody CartItemDto cartItemDto){

        CartDto dto = cartService.addToCart(uuid,cartItemDto);
        HttpHeaders headers = new HttpHeaders();
        APIResponseDto<CartDto> responseDto = new APIResponseDto<>();
        if(dto!=null) {
            headers.add("X_Cart_ID", dto.getUuid());
            responseDto.setMessage("Product added successfully");
            responseDto.setStatus(200);
            responseDto.setData(dto);
            return new ResponseEntity<>(responseDto, headers,HttpStatus.OK);
        }
        responseDto.setMessage("Internal error");
        responseDto.setStatus(500);
        return  new ResponseEntity<>(responseDto,HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @GetMapping("/getCart")
    public CartDto getCart(@RequestHeader(name = "X_Cart_Id") String uuid){
        Optional<Cart> cart = cartRepository.findByUuid(uuid);
        if(cart.isPresent()){
            Cart fetchedCart = cart.get();
            CartDto cartDto = new CartDto();
            modelMapper.map(fetchedCart,cartDto);
            return cartDto;
        }
        return null;
    }

    @GetMapping("/health")
    public String healthCheck(){
        return "Cart service running successfully";
    }
}
