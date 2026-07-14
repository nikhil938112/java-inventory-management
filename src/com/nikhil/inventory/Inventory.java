package com.nikhil.inventory;

import java.io.*;
import java.util.*;
import java.util.stream.*;

/**
 * Inventory Manager — file persistence, low-stock alerts, reporting.
 * Demonstrates: HashMap, file I/O (CSV), Streams, exception handling.
 */
public class Inventory {

    private static final String DATA_FILE = "inventory_data.csv";

    private final Map<String, Product> products = new HashMap<>();
    private final List<String>         auditLog  = new ArrayList<>();

    public Inventory() {
        loadFromFile();
        if (products.isEmpty()) seedData();
    }

    // ── CRUD ─────────────────────────────────────────────────────────────────

    public Product addProduct(String sku, String name, Product.Category cat,
                              double price, int qty, int threshold, String supplier) {
        if (products.containsKey(sku.toUpperCase()))
            throw new IllegalArgumentException("SKU already exists: " + sku);
        Product p = new Product(sku, name, cat, price, qty, threshold, supplier);
        products.put(p.getSku(), p);
        log("ADD", sku, "Added " + name + " qty=" + qty);
        saveToFile();
        return p;
    }

    public void restock(String sku, int qty) {
        Product p = getOrThrow(sku);
        p.restock(qty);
        log("RESTOCK", sku, "+" + qty + " → " + p.getQuantity());
        saveToFile();
    }

    public void sell(String sku, int qty) {
        Product p = getOrThrow(sku);
        p.sell(qty);
        log("SELL", sku, "-" + qty + " → " + p.getQuantity());
        if (p.isLowStock())
            System.out.printf("  ⚠️  LOW STOCK ALERT: %s (%s) — only %d left!%n",
                    p.getName(), p.getSku(), p.getQuantity());
        saveToFile();
    }

    public boolean removeProduct(String sku) {
        Product p = products.remove(sku.toUpperCase());
        if (p == null) return false;
        log("REMOVE", sku, "Removed " + p.getName());
        saveToFile();
        return true;
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public List<Product> getAll()           { return new ArrayList<>(products.values()).stream().sorted(Comparator.comparing(Product::getName)).collect(Collectors.toList()); }
    public List<Product> getLowStock()      { return products.values().stream().filter(Product::isLowStock).collect(Collectors.toList()); }
    public List<Product> getOutOfStock()    { return products.values().stream().filter(Product::isOutOfStock).collect(Collectors.toList()); }
    public List<Product> byCategory(Product.Category c){ return products.values().stream().filter(p->p.getCategory()==c).sorted(Comparator.comparing(Product::getName)).collect(Collectors.toList()); }
    public Product       getById(String sku){ return products.get(sku.toUpperCase()); }
    public int           totalProducts()    { return products.size(); }

    public double totalInventoryValue() {
        return products.values().stream().mapToDouble(Product::totalValue).sum();
    }

    private Product getOrThrow(String sku) {
        Product p = products.get(sku.toUpperCase());
        if (p == null) throw new NoSuchElementException("Product not found: " + sku);
        return p;
    }

    // ── Persistence ───────────────────────────────────────────────────────────

    private void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))) {
            pw.println("SKU,Name,Category,Price,Qty,Threshold,Supplier");
            for (Product p : products.values())
                pw.printf("%s,%s,%s,%.2f,%d,%d,%s%n",
                        p.getSku(), p.getName(), p.getCategory(),
                        p.getPrice(), p.getQuantity(), p.getLowStockThreshold(), p.getSupplier());
        } catch (IOException e) { System.err.println("Save failed: " + e.getMessage()); }
    }

    private void loadFromFile() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                String[] t = line.split(",", 7);
                if (t.length < 7) continue;
                products.put(t[0], new Product(t[0], t[1],
                        Product.Category.valueOf(t[2]),
                        Double.parseDouble(t[3]), Integer.parseInt(t[4]),
                        Integer.parseInt(t[5]), t[6]));
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Load warning: " + e.getMessage());
        }
    }

    private void log(String action, String sku, String detail) {
        auditLog.add(String.format("[%s] %s | %s | %s",
                new java.util.Date(), action, sku, detail));
    }

    public List<String> getAuditLog() { return Collections.unmodifiableList(auditLog); }

    private void seedData() {
        addProduct("LAP001","Dell Inspiron 15",      Product.Category.ELECTRONICS, 55000, 10, 2, "Dell India");
        addProduct("PHN002","Samsung Galaxy S24",    Product.Category.ELECTRONICS, 79999, 15, 3, "Samsung");
        addProduct("PEN003","Parker Classic Pen",    Product.Category.STATIONERY,    299,  100, 20, "Parker");
        addProduct("SHT004","Men's Cotton Shirt",    Product.Category.CLOTHING,     1299, 50, 10, "Myntra");
        addProduct("RIC005","Basmati Rice 5kg",      Product.Category.FOOD,          450, 200, 30, "Daawat");
        addProduct("DRL006","Bosch Power Drill",     Product.Category.TOOLS,        3499,  5,  2, "Bosch");
    }
}
