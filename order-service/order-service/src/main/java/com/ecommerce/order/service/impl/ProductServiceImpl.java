package com.ecommerce.order.service.impl;

import com.ecommerce.order.dto.request.ProductRequest;
import com.ecommerce.order.dto.response.ProductResponse;
import com.ecommerce.order.entity.Product;
import com.ecommerce.order.exception.DuplicateProductSkuException;
import com.ecommerce.order.exception.ProductNotFoundException;
import com.ecommerce.order.repository.ProductRepository;
import com.ecommerce.order.service.ProductService;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public ProductResponse createProduct(ProductRequest request) {
        //checking the stock then
        if(productRepository.existsBySku(request.getSku()))
        {
            throw new DuplicateProductSkuException("Product SKU already exists");
        }
       //getting product then passing in entity then storing in DB
        Product product = Product.builder()
                .name(request.getName())
                .sku(request.getSku())
                .description(request.getDescription())
                .price(request.getPrice())
                .availableQuantity(request.getAvailableQuantity())
                .build();
        Product saveProduct=productRepository.save(product);
        return mapToResponse(saveProduct);
    }

    @Override
    @Transactional(readOnly=true)
    public ProductResponse getProductById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(()-> new ProductNotFoundException(" Product not Found with ID: "+ id));
        return mapToResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this:: mapToResponse)
                .toList();
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request) {

        Product product=productRepository.findById(id)
                .orElseThrow(()-> new ProductNotFoundException("Product not found with ID: "+ id));

        if(!product.getSku().equals(request.getSku()) && productRepository.existsBySku(request.getSku()))
        {
            throw new DuplicateProductSkuException("Product SKU already exists With SKU: "+ request.getSku());
        }

        product.setName(request.getName());
        product.setSku(request.getSku());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setAvailableQuantity(request.getAvailableQuantity());

        Product updatedProduct = productRepository.save(product);

        return mapToResponse(updatedProduct);
    }

    @Override
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found With ID: "+ id));
        productRepository.delete(product);

    }

    private ProductResponse mapToResponse(Product product) {

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .sku(product.getSku())
                .description(product.getDescription())
                .price(product.getPrice())
                .availableQuantity(product.getAvailableQuantity())
                .createdAt(product.getCreatedAt())
                .build();
    }
}
