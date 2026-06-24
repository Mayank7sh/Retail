package com.example.Backend.ProductCatalog.controller;

import com.example.Backend.ProductCatalog.model.Product;
import com.example.Backend.ProductCatalog.service.ProductService;
import com.example.Backend.ProductCatalog.service.ProductServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Provider;
import java.util.List;

@RestController
@RequestMapping("/api")
public class productController {

    @Autowired
    ProductService productservice;
    @PostMapping("/product")
    @PreAuthorize("hasRole('Admin')")
    public void createProduct(@RequestBody Product product){
        productservice.createProduct(product);
    }
    @GetMapping("/product")
    public List<Product> findProduct(){
        return productservice.getAll();
    }

    @GetMapping("/product/{product_id}")
    public ResponseEntity<Product> getById(@PathVariable Long product_id){
        Product pro = productservice.getProductById(product_id);
        if(pro==null){
            return ResponseEntity.notFound().build();
        }
        else{
            return ResponseEntity.ok(pro);
        }
    }
    @PatchMapping("/product/{product_id}")
    @PreAuthorize("hasRole('Admin')")
    public Product updateProduct(@RequestBody Product product, @PathVariable Long product_id){

        return productservice.updateProduct(product_id,product);
    }
    @DeleteMapping("/product/{product_id}")
    @PreAuthorize("hasRole('Admin')")
    public String deleteProduct(@PathVariable Long product_id){
        return productservice.deleteProduct(product_id);
    }
}
