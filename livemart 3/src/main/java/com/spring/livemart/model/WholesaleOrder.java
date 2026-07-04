package com.spring.livemart.model;

import jakarta.persistence.*;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "wholesale_orders")
public class WholesaleOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "retailer_id")
    private Retailer retailer;

    @ManyToOne
    @JoinColumn(name = "wholesaler_id")
    private Wholesaler wholesaler;

    private BigDecimal totalAmount;
    private String status; // PENDING, CONFIRMED, SHIPPED, DELIVERED
    private LocalDateTime createdAt;
    private String deliveryAddress;

    @OneToMany(mappedBy = "wholesaleOrder", cascade = CascadeType.ALL)
    private List<WholesaleOrderItem> items;

    public WholesaleOrder() {}

    public WholesaleOrder(Long id, Retailer retailer, Wholesaler wholesaler, BigDecimal totalAmount, String status, LocalDateTime createdAt, String deliveryAddress, List<WholesaleOrderItem> items) {
        this.id = id;
        this.retailer = retailer;
        this.wholesaler = wholesaler;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
        this.deliveryAddress = deliveryAddress;
        this.items = items;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Retailer getRetailer() { return retailer; }
    public void setRetailer(Retailer retailer) { this.retailer = retailer; }

    public Wholesaler getWholesaler() { return wholesaler; }
    public void setWholesaler(Wholesaler wholesaler) { this.wholesaler = wholesaler; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public List<WholesaleOrderItem> getItems() { return items; }
    public void setItems(List<WholesaleOrderItem> items) { this.items = items; }
}
