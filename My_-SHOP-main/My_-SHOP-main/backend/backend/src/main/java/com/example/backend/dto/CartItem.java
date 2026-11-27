package com.example.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CartItem {

    private Long itemId;
    private Long sizeId;
    private String item;
    private String size;
    private double price;
    private int qty;
    private double total;

    // ✅ Default constructor (IMPORTANT)
    public CartItem() {
    }

    // ✅ Parameterized constructor
    public CartItem(Long itemId, Long sizeId, String item, String size, double price, int qty, double total) {
        this.itemId = itemId;
        this.sizeId = sizeId;
        this.item = item;
        this.size = size;
        this.price = price;
        this.qty = qty;
        this.total = total;
    }

    // ✅ Getters & Setters

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public Long getSizeId() {
        return sizeId;
    }

    public void setSizeId(Long sizeId) {
        this.sizeId = sizeId;
    }

    public String getItem() {
        return item;
    }

    public void setItem(String item) {
        this.item = item;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }
}