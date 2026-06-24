package com.example.Backend.ProductCatalog.service;

import com.example.Backend.ProductCatalog.model.Product;

import java.util.List;

public interface ProductService {
    public void createProduct(Product product);
    List<Product> getAll();
    Product getProductById(Long product_id);
    Product updateProduct(Long product_id, Product updatedProduct);
    String deleteProduct(Long product_id);
}
