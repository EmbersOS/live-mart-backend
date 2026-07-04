package com.spring.livemart.model;

import jakarta.persistence.*;


@Entity
@Table(name = "wholesale_cart_items")
public class WholesaleCartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "retailer_id")
    private Retailer retailer;

    @ManyToOne
    @JoinColumn(name = "wholesale_product_id")
    private WholesaleProduct wholesaleProduct;

    private int quantity;

    public WholesaleCartItem() {}

    public WholesaleCartItem(Long id, Retailer retailer, WholesaleProduct wholesaleProduct, int quantity) {
        this.id = id;
        this.retailer = retailer;
        this.wholesaleProduct = wholesaleProduct;
        this.quantity = quantity;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Retailer getRetailer() { return retailer; }
    public void setRetailer(Retailer retailer) { this.retailer = retailer; }

    public WholesaleProduct getWholesaleProduct() { return wholesaleProduct; }
    public void setWholesaleProduct(WholesaleProduct wholesaleProduct) { this.wholesaleProduct = wholesaleProduct; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
