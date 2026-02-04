package com.priyanka.ecommerce_api.service.inf;

import com.priyanka.ecommerce_api.model.dto.request.WishlistItemRequest;
import com.priyanka.ecommerce_api.model.dto.response.WishlistItemResponse;
import com.priyanka.ecommerce_api.model.dto.response.WishlistResponse;

public interface IWishlistService {

    String addToWishlist(WishlistItemRequest request);

    WishlistResponse removeFromWishlist(Long id);

    WishlistResponse getWishlist();

}
