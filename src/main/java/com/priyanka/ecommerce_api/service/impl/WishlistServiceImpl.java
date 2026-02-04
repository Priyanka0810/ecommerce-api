package com.priyanka.ecommerce_api.service.impl;


import com.priyanka.ecommerce_api.exception.BadRequestException;
import com.priyanka.ecommerce_api.exception.ResourceNotFoundException;
import com.priyanka.ecommerce_api.model.Product;
import com.priyanka.ecommerce_api.model.User;
import com.priyanka.ecommerce_api.model.Wishlist;
import com.priyanka.ecommerce_api.model.WishlistItem;
import com.priyanka.ecommerce_api.model.dto.request.WishlistItemRequest;
import com.priyanka.ecommerce_api.model.dto.response.ProductResponse;
import com.priyanka.ecommerce_api.model.dto.response.WishlistItemResponse;
import com.priyanka.ecommerce_api.model.dto.response.WishlistResponse;
import com.priyanka.ecommerce_api.repository.ProductRepository;
import com.priyanka.ecommerce_api.repository.WishlistItemRepository;
import com.priyanka.ecommerce_api.repository.WishlistRepository;
import com.priyanka.ecommerce_api.service.inf.IUserService;
import com.priyanka.ecommerce_api.service.inf.IWishlistService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class WishlistServiceImpl implements IWishlistService {

    private final IUserService userService;
    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final WishlistItemRepository wishlistItemRepository;


    @Override
    @Transactional
    public String addToWishlist(WishlistItemRequest request) {
        User currentUser = userService.getCurrentUser();
        Wishlist wishlist = wishlistRepository.findByUserId(currentUser.getId())
                .orElseGet(()->createWishlistForUser(currentUser));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(()->new ResourceNotFoundException("Product not found with the id "+request.getProductId()));

        boolean isAlreadyExists = wishlist.getWishlistItems().stream()
                .anyMatch(item->item.getProduct().getId().equals(request.getProductId()));

        if(isAlreadyExists)
            throw new BadRequestException("Product already in wishlist!");

        WishlistItem wishlistItem = WishlistItem.builder()
                .wishlist(wishlist)
                .product(product)
                .build();
        wishlist.getWishlistItems().add(wishlistItem);
        wishlistRepository.save(wishlist);
        return "Product Added into Wishlist Successfully!";
    }

    @Override
    @Transactional
    public WishlistResponse removeFromWishlist(Long id) {
        User currentUser = userService.getCurrentUser();
        Wishlist wishlist = wishlistRepository.findByUserId(currentUser.getId())
                .orElseThrow(()->new ResourceNotFoundException("Wishlist not found!"));

        WishlistItem wishlistItem = wishlistItemRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Wishlist item not found!"));
        wishlist.getWishlistItems().remove(wishlistItem);

        wishlistItemRepository.delete(wishlistItem);
        wishlistRepository.save(wishlist);
        return mapToWishlistresponse(wishlist);
    }

    @Override
    public WishlistResponse getWishlist() {
        User currentUser = userService.getCurrentUser();
        Wishlist wishlist = wishlistRepository.findByUserId(currentUser.getId())
                .orElseGet(()->createWishlistForUser(currentUser));
        return mapToWishlistresponse(wishlist);

    }

    private Wishlist createWishlistForUser(User currentUser) {
        Wishlist wishlist = Wishlist.builder()
                .user(currentUser)
                .build();
        wishlistRepository.save(wishlist);
        return wishlist;
    }

    private WishlistResponse mapToWishlistresponse(Wishlist wishlist){
        List<WishlistItemResponse> wishlistItems = wishlist.getWishlistItems().stream()
                .map(this::mapToWishlistItemResponse).toList();

        return WishlistResponse.builder()
                .items(wishlistItems)
                .build();

    }

    private WishlistItemResponse mapToWishlistItemResponse(WishlistItem wishlistItem){
        return WishlistItemResponse.builder()
                .id(wishlistItem.getId())
                .product(mapToProductResponse(wishlistItem.getProduct()))
                .build();
    }

    private ProductResponse mapToProductResponse(Product product ){
        return ProductResponse.builder()
                .id(product.getId())
                .title(product.getTitle())
                .brand(product.getBrand())
                .model(product.getModel())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .category(product.getCategory())
                .imageURl(product.getImageUrl())
                .sellerId(product.getSeller().getId())
                .sellerName(product.getSeller().getFirstName()+" "+product.getSeller().getId())
                .build();
    }
}

