package com.example.Backend.ProductCatalog.repository;

import com.example.Backend.ProductCatalog.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
