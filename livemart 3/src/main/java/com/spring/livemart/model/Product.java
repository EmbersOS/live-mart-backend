package com.spring.livemart.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(name = "retailer_id")
    @com.fasterxml.jackson.annotation.JsonProperty("retailer_id")
    private Long retailerId; 

    private String name;
    private String description;
    
    private String brand; 
    
    private BigDecimal price;
    
    private String category;
    
    @Column(name = "release_date")
    @com.fasterxml.jackson.annotation.JsonProperty("release_date")
    private LocalDate releaseDate;
    
    @Column(name = "product_available")
    @com.fasterxml.jackson.annotation.JsonProperty("product_available")
    private boolean productAvailable;
    
    @Column(name = "stock_qty")
    @com.fasterxml.jackson.annotation.JsonProperty("stock_qty")
    private int stockQuantity;

    @Column(name = "image_url")
    @com.fasterxml.jackson.annotation.JsonProperty("image_url")
    private String imageUrl;

    public Product() {}

    public Product(int id, Long retailerId, String name, String description, String brand, BigDecimal price, String category, LocalDate releaseDate, boolean productAvailable, int stockQuantity, String imageUrl) {
        this.id = id;
        this.retailerId = retailerId;
        this.name = name;
        this.description = description;
        this.brand = brand;
        this.price = price;
        this.category = category;
        this.releaseDate = releaseDate;
        this.productAvailable = productAvailable;
        this.stockQuantity = stockQuantity;
        this.imageUrl = imageUrl;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Long getRetailerId() { return retailerId; }
    public void setRetailerId(Long retailerId) { this.retailerId = retailerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }

    public boolean isProductAvailable() { return productAvailable; }
    public void setProductAvailable(boolean productAvailable) { this.productAvailable = productAvailable; }

    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

    @com.fasterxml.jackson.annotation.JsonProperty("image_url")
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
