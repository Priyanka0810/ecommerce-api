package com.priyanka.ecommerce_api.service.impl;

import com.priyanka.ecommerce_api.exception.ResourceNotFoundException;
import com.priyanka.ecommerce_api.exception.UnauthorizedException;
import com.priyanka.ecommerce_api.model.Product;
import com.priyanka.ecommerce_api.model.User;
import com.priyanka.ecommerce_api.model.dto.request.ProductRequest;
import com.priyanka.ecommerce_api.model.dto.response.ProductResponse;
import com.priyanka.ecommerce_api.model.enums.UserRole;
import com.priyanka.ecommerce_api.repository.ProductRepository;
import com.priyanka.ecommerce_api.service.inf.IProductService;
import com.priyanka.ecommerce_api.service.inf.IUserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements IProductService {

    private final ProductRepository productRepository;
    private final IUserService userService;


    @Override
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream().map(this::mapToProductResponse).collect(Collectors.toList());
    }

    @Override
    public ProductResponse getProductById(Long id) {
        return mapToProductResponse(productRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Product not found with the id "+id)));
    }

    @Override
    public List<ProductResponse> getProductByCategory(String category) {
        return productRepository.findByCategory(category).stream().map(this::mapToProductResponse).collect(Collectors.toList());
    }

    @Override
    public List<ProductResponse> getProductByPriceRange(Double minPrice, Double maxPrice) {
        return productRepository.findByPriceRange(minPrice, maxPrice).stream().map(this::mapToProductResponse).collect(Collectors.toList());
    }

    @Override
    public List<ProductResponse> searchProducts(String keyword) {
        return productRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword)
                .stream().map(this::mapToProductResponse).collect(Collectors.toList());
    }

    @Override
    public String createProduct(ProductRequest request) {
        User currentUser = userService.getCurrentUser();
        if(currentUser.getRole() != UserRole.SELLER)
            throw new UnauthorizedException("Only Sellers can create Products");

        Product product = Product.builder()
                .title(request.getTitle())
                .model(request.getModel())
                .brand(request.getBrand())
                .category(request.getCategory())
                .description(request.getDescription())
                .price(request.getPrice())
                .imageUrl(request.getImageUrl())
                .stockQuantity(request.getStockQuantity())
                .seller(currentUser)
                .build();
        productRepository.save(product);

        return "Product created Successfully!";
    }

    @Override
    @Transactional
    public String updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Product not found with id "+id));
        User currentUser = userService.getCurrentUser();
        if(!product.getSeller().getId().equals(currentUser.getId()) && currentUser.getRole() != UserRole.ADMIN)
            throw new UnauthorizedException("Only Seller of this Product Or Admin can update!");

        product.setBrand(request.getBrand());
        product.setCategory(request.getCategory());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setTitle(request.getTitle());
        product.setModel(request.getModel());
        productRepository.save(product);

        return "Product updated Successfully!";
    }


    @Override
    @Transactional
    public String deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Product not found with id "+id));
        User currentUser = userService.getCurrentUser();
        if(!product.getSeller().getId().equals(currentUser.getId()) && currentUser.getRole() != UserRole.ADMIN)
            throw new UnauthorizedException("Only Seller of this Product Or Admin can delete!");

        productRepository.delete(product);
        return "Product deleted successfully!";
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
