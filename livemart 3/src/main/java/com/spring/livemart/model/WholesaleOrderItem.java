package com.spring.livemart.model;

import jakarta.persistence.*;


import java.math.BigDecimal;

@Entity
@Table(name = "wholesale_order_items")
public class WholesaleOrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "wholesale_order_id")
    private WholesaleOrder wholesaleOrder;

    @ManyToOne
    @JoinColumn(name = "wholesale_product_id")
    private WholesaleProduct wholesaleProduct;

    private int quantity;
    private BigDecimal price;

    public WholesaleOrderItem() {}

    public WholesaleOrderItem(Long id, WholesaleOrder wholesaleOrder, WholesaleProduct wholesaleProduct, int quantity, BigDecimal price) {
        this.id = id;
        this.wholesaleOrder = wholesaleOrder;
        this.wholesaleProduct = wholesaleProduct;
        this.quantity = quantity;
        this.price = price;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public WholesaleOrder getWholesaleOrder() { return wholesaleOrder; }
    public void setWholesaleOrder(WholesaleOrder wholesaleOrder) { this.wholesaleOrder = wholesaleOrder; }

    public WholesaleProduct getWholesaleProduct() { return wholesaleProduct; }
    public void setWholesaleProduct(WholesaleProduct wholesaleProduct) { this.wholesaleProduct = wholesaleProduct; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}
