package com.example.Backend.ProductCatalog.service;

import com.example.Backend.ProductCatalog.model.Category;
import com.example.Backend.ProductCatalog.model.Product;
import com.example.Backend.ProductCatalog.repository.CategoryRepository;
import com.example.Backend.ProductCatalog.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    ProductRepository prod;

    @Autowired
    CategoryRepository categoryRepository;

    private Category fetchCategory(Long categoryId) {
        if (categoryId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "categoryId is required");
        }
        return categoryRepository.findById(categoryId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Category not found with id: " + categoryId));
    }

    @Override
    public void createProduct(Product product) {
        // product.getCategory() should carry the id; if caller sends only id via DTO,
        // resolve it here. Support both: embedded category object OR a wrapper with categoryId.
        if (product.getCategory() == null || product.getCategory().getCategoryId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "category.categoryId is required");
        }
        Category cat = fetchCategory(product.getCategory().getCategoryId());
        product.setCategory(cat);
        prod.save(product);
    }

    @Override
    public List<Product> getAll() {
        return prod.findAll();
    }

    @Override
    public Product getProductById(Long product_id) {
        return prod.findById(product_id).orElse(null);
    }

    @Override
    public Product updateProduct(Long product_id, Product updatedProduct) {
        Product existing = prod.findById(product_id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Product not found with id: " + product_id));

        if (updatedProduct.getName() != null)
            existing.setName(updatedProduct.getName());

        if (updatedProduct.getCategory() != null && updatedProduct.getCategory().getCategoryId() != null) {
            Category cat = fetchCategory(updatedProduct.getCategory().getCategoryId());
            existing.setCategory(cat);
        }

        if (updatedProduct.getBrand() != null)
            existing.setBrand(updatedProduct.getBrand());

        if (updatedProduct.getDescription() != null)
            existing.setDescription(updatedProduct.getDescription());

        if (updatedProduct.getBasePrice() != null)
            existing.setBasePrice(updatedProduct.getBasePrice());

        if (updatedProduct.getSKU() != null)
            existing.setSKU(updatedProduct.getSKU());

        if (updatedProduct.getStatus() != null)
            existing.setStatus(updatedProduct.getStatus());

        return prod.save(existing);
    }

    @Override
    public String deleteProduct(Long product_id) {
        if (!prod.existsById(product_id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Product not found with id: " + product_id);
        }
        prod.deleteById(product_id);
        return "Successfully Deleted";
    }
}
