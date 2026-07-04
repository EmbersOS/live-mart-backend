package com.spring.livemart.config;

import com.spring.livemart.model.Product;
import com.spring.livemart.repo.ProductRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(ProductRepo productRepo) {
        return args -> {
            if (productRepo.count() == 0) {
                Product p1 = new Product();
                p1.setName("Smartphone X");
                p1.setDescription("Latest smartphone with amazing features");
                // p1.setBrand("BrandX");
                p1.setPrice(new BigDecimal("999.99"));
                // p1.setCategory("Electronics");
                // p1.setReleaseDate(LocalDate.now());
                p1.setProductAvailable(true);
                p1.setStockQuantity(50);
                p1.setImageUrl("https://placehold.co/400?text=Phone");
                
                Product p2 = new Product();
                p2.setName("Laptop Pro");
                p2.setDescription("High performance laptop for professionals");
                // p2.setBrand("BrandY");
                p2.setPrice(new BigDecimal("1499.99"));
                // p2.setCategory("Electronics");
                // p2.setReleaseDate(LocalDate.now());
                p2.setProductAvailable(true);
                p2.setStockQuantity(30);
                p2.setImageUrl("https://placehold.co/400?text=Laptop");

                Product p3 = new Product();
                p3.setName("Running Shoes");
                p3.setDescription("Comfortable running shoes");
                // p3.setBrand("SportZ");
                p3.setPrice(new BigDecimal("89.99"));
                // p3.setCategory("Fashion");
                // p3.setReleaseDate(LocalDate.now());
                p3.setProductAvailable(true);
                p3.setStockQuantity(100);
                p3.setImageUrl("https://placehold.co/400?text=Shoes");

                productRepo.save(p1);
                productRepo.save(p2);
                productRepo.save(p3);
                
                System.out.println("Seeded " + productRepo.count() + " products");
            }
        };
    }
}
