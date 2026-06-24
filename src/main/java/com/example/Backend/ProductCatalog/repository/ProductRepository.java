package com.example.Backend.ProductCatalog.repository;

import com.example.Backend.ProductCatalog.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product,Long> {

    List<Product> findByCategory_CategoryId(Long categoryId);
}
