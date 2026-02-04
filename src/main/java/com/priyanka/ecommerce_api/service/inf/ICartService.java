package com.priyanka.ecommerce_api.service.inf;

import com.priyanka.ecommerce_api.model.dto.request.CartItemRequest;
import com.priyanka.ecommerce_api.model.dto.response.CartResponse;

public interface ICartService {

    String addToCart(CartItemRequest request);

    CartResponse updateCart(CartItemRequest request);

    CartResponse removeFromCart(Long id);

    CartResponse getCart();



}
