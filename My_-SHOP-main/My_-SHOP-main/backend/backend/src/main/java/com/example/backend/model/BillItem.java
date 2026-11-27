package com.example.backend.model;

import java.math.BigDecimal;

import jakarta.persistence.*;

@Entity
@Table(name = "bill_items")
public class BillItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Bill relation
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bill_id", nullable = false)
    private Bill bill;

    // Normal item (optional)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = true)
    private Item item;

    // Normal size (optional)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "size_id", nullable = true)
    private UniformSize size;

    // Quantity
    @Column(nullable = false)
    private Integer quantity;

    // Price per unit
    @Column(precision = 12, scale = 2)
    private BigDecimal unitPrice;

    // Total for this row
    @Column(precision = 12, scale = 2)
    private BigDecimal subtotal;

    // Custom item name (for manual entry)
    @Column(name = "custom_item")
    private String customItem;

    // Constructor
    public BillItem() {
    }

    public BillItem(Bill bill, Item item, UniformSize size,
                    Integer quantity, BigDecimal unitPrice, BigDecimal subtotal) {
        this.bill = bill;
        this.item = item;
        this.size = size;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
    }

    // Getters & Setters

    public Long getId() {
        return id;
    }

    public Bill getBill() {
        return bill;
    }

    public void setBill(Bill bill) {
        this.bill = bill;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public UniformSize getSize() {
        return size;
    }

    public void setSize(UniformSize size) {
        this.size = size;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public String getCustomItem() {
        return customItem;
    }

    public void setCustomItem(String customItem) {
        this.customItem = customItem;
    }
}