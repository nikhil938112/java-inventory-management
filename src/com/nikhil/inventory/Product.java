package com.nikhil.inventory;

import java.util.Objects;

/**
 * Product entity for the Inventory Management System.
 */
public class Product {

    public enum Category { ELECTRONICS, CLOTHING, FOOD, TOOLS, STATIONERY, OTHER }

    private final String   sku;
    private String         name;
    private Category       category;
    private double         price;
    private int            quantity;
    private int            lowStockThreshold;
    private String         supplier;

    public Product(String sku, String name, Category category, double price, int qty, int threshold, String supplier) {
        this.sku               = Objects.requireNonNull(sku).toUpperCase();
        this.name              = name;
        this.category          = category;
        this.price             = price;
        this.quantity          = qty;
        this.lowStockThreshold = threshold;
        this.supplier          = supplier;
    }

    // ── Business logic ────────────────────────────────────────────────────────

    public void restock(int qty) {
        if (qty <= 0) throw new IllegalArgumentException("Restock qty must be positive.");
        quantity += qty;
    }

    public void sell(int qty) {
        if (qty <= 0)       throw new IllegalArgumentException("Sell qty must be positive.");
        if (qty > quantity) throw new IllegalStateException("Insufficient stock for " + name);
        quantity -= qty;
    }

    public boolean isLowStock()  { return quantity <= lowStockThreshold; }
    public boolean isOutOfStock(){ return quantity == 0; }

    public double totalValue()   { return price * quantity; }

    // ── Getters / setters ─────────────────────────────────────────────────────

    public String   getSku()               { return sku; }
    public String   getName()              { return name; }
    public void     setName(String n)      { this.name = n; }
    public Category getCategory()          { return category; }
    public void     setCategory(Category c){ this.category = c; }
    public double   getPrice()             { return price; }
    public void     setPrice(double p)     { if(p<0) throw new IllegalArgumentException("Price cannot be negative."); this.price = p; }
    public int      getQuantity()          { return quantity; }
    public int      getLowStockThreshold() { return lowStockThreshold; }
    public void     setLowStockThreshold(int t){ this.lowStockThreshold = t; }
    public String   getSupplier()          { return supplier; }
    public void     setSupplier(String s)  { this.supplier = s; }

    @Override
    public String toString() {
        String flag = isOutOfStock() ? "❌" : isLowStock() ? "⚠️" : "✅";
        return String.format("  [%-10s] %-30s %-14s ₹%8.2f  Qty:%-5d  %s",
                sku, name, category, price, quantity, flag);
    }
}
