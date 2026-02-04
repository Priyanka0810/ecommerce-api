package com.priyanka.ecommerce_api.service.inf;

import com.priyanka.ecommerce_api.model.dto.request.ProductRequest;
import com.priyanka.ecommerce_api.model.dto.response.ProductResponse;

import java.util.List;

public interface IProductService {

    List<ProductResponse> getAllProducts();

    ProductResponse getProductById(Long id);

    List<ProductResponse> getProductByCategory(String category);

    List<ProductResponse> getProductByPriceRange(Double minPrice, Double maxPrice);

    List<ProductResponse> searchProducts(String keyword);

    String createProduct(ProductRequest request);

    String updateProduct(Long id, ProductRequest request);

    String deleteProduct(Long id);
}
