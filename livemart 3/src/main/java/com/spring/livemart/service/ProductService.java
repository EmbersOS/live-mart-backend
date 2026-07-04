package com.spring.livemart.service;

import com.spring.livemart.model.Product;
import com.spring.livemart.repo.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProductService {
    @Autowired
    private ProductRepo repo;


    public List<Product> getAllProducts(){
        return repo.findAll();
    }

    public Product getProductById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public Product addProduct(Product product, MultipartFile imageFile) throws IOException {
        // Simple local storage simulation or just using filename as URL for now
        // In a real app, upload to S3/Cloudinary and get URL
        String fileName = imageFile.getOriginalFilename();
        product.setImageUrl("/uploads/" + fileName);
        return repo.save(product);
    }

    public Product updateProduct(int id, Product product, MultipartFile imageFile) throws IOException {
        String fileName = imageFile.getOriginalFilename();
        product.setImageUrl("/uploads/" + fileName);
        return repo.save(product);
    }

    public void deleteProduct(int id) {
        repo.deleteById(id);
    }
}
