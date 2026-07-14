package com.nikhil.inventory;

import java.util.List;
import java.util.Scanner;

/**
 * CLI entry point — Inventory Management System.
 */
public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final Inventory inv = new Inventory();

    public static void main(String[] args) {
        System.out.println("""
                ╔════════════════════════════════════════════╗
                ║  INVENTORY MANAGEMENT SYSTEM  📦  v1.0    ║
                ╚════════════════════════════════════════════╝""");

        checkAlerts();
        boolean running = true;
        while (running) {
            printMenu();
            running = switch (sc.nextLine().trim()) {
                case "1" -> { addProduct();   yield true; }
                case "2" -> { listAll();      yield true; }
                case "3" -> { restockItem();  yield true; }
                case "4" -> { sellItem();     yield true; }
                case "5" -> { showAlerts();   yield true; }
                case "6" -> { showReport();   yield true; }
                case "7" -> { removeProduct();yield true; }
                case "8" -> { showAuditLog(); yield true; }
                case "0" -> { System.out.println("  Goodbye! 📦"); yield false; }
                default  -> { System.out.println("  Invalid choice."); yield true; }
            };
        }
    }

    private static void printMenu() {
        System.out.printf("%n  Products: %d | Value: ₹%.2f%n", inv.totalProducts(), inv.totalInventoryValue());
        System.out.println("  1. Add Product   5. Low-Stock Alerts");
        System.out.println("  2. List All      6. Inventory Report");
        System.out.println("  3. Restock       7. Remove Product");
        System.out.println("  4. Sell / Issue  8. Audit Log");
        System.out.println("  0. Exit");
        System.out.print("  Choice: ");
    }

    private static void addProduct() {
        try {
            System.out.print("  SKU: ");       String sku = sc.nextLine().trim();
            System.out.print("  Name: ");      String name = sc.nextLine().trim();
            System.out.println("  Category (ELECTRONICS/CLOTHING/FOOD/TOOLS/STATIONERY/OTHER): ");
            String catStr = sc.nextLine().trim().toUpperCase();
            Product.Category cat;
            try { cat = Product.Category.valueOf(catStr); } catch (Exception e) { cat = Product.Category.OTHER; }
            System.out.print("  Price: ₹");   double price = Double.parseDouble(sc.nextLine().trim());
            System.out.print("  Qty: ");       int qty = Integer.parseInt(sc.nextLine().trim());
            System.out.print("  Low-stock threshold: "); int thresh = Integer.parseInt(sc.nextLine().trim());
            System.out.print("  Supplier: "); String sup = sc.nextLine().trim();
            inv.addProduct(sku, name, cat, price, qty, thresh, sup);
            System.out.println("  ✓ Product added!");
        } catch (Exception e) { System.out.println("  ✗ Error: " + e.getMessage()); }
    }

    private static void listAll() {
        List<Product> all = inv.getAll();
        if (all.isEmpty()) { System.out.println("  No products."); return; }
        System.out.printf("  %-10s %-30s %-14s %8s  %-6s  Status%n", "SKU","Name","Category","Price","Qty");
        System.out.println("  " + "-".repeat(90));
        all.forEach(System.out::println);
    }

    private static void restockItem() {
        System.out.print("  SKU: "); String sku = sc.nextLine().trim().toUpperCase();
        System.out.print("  Qty to add: ");
        try { inv.restock(sku, Integer.parseInt(sc.nextLine().trim())); System.out.println("  ✓ Restocked!"); }
        catch (Exception e) { System.out.println("  ✗ " + e.getMessage()); }
    }

    private static void sellItem() {
        System.out.print("  SKU: "); String sku = sc.nextLine().trim().toUpperCase();
        System.out.print("  Qty to sell: ");
        try { inv.sell(sku, Integer.parseInt(sc.nextLine().trim())); System.out.println("  ✓ Sold!"); }
        catch (Exception e) { System.out.println("  ✗ " + e.getMessage()); }
    }

    private static void showAlerts() {
        List<Product> low = inv.getLowStock();
        if (low.isEmpty()) { System.out.println("  All stock levels OK ✅"); return; }
        System.out.println("  ⚠️  LOW STOCK ALERTS:");
        low.forEach(p -> System.out.printf("    %-10s %-30s Qty: %d (threshold: %d)%n",
                p.getSku(), p.getName(), p.getQuantity(), p.getLowStockThreshold()));
    }

    private static void showReport() {
        System.out.printf("%n  INVENTORY REPORT%n  %s%n", "=".repeat(50));
        System.out.printf("  Total Products:  %d%n", inv.totalProducts());
        System.out.printf("  Total Value:     ₹%.2f%n", inv.totalInventoryValue());
        System.out.printf("  Low-stock items: %d%n", inv.getLowStock().size());
        System.out.printf("  Out-of-stock:    %d%n", inv.getOutOfStock().size());
        System.out.println("  " + "=".repeat(50));
    }

    private static void removeProduct() {
        System.out.print("  SKU to remove: ");
        boolean removed = inv.removeProduct(sc.nextLine().trim());
        System.out.println(removed ? "  ✓ Removed." : "  ✗ Not found.");
    }

    private static void showAuditLog() {
        List<String> log = inv.getAuditLog();
        if (log.isEmpty()) { System.out.println("  No log entries."); return; }
        log.forEach(l -> System.out.println("  " + l));
    }

    private static void checkAlerts() {
        List<Product> low = inv.getLowStock();
        if (!low.isEmpty())
            System.out.printf("  ⚠️  %d low-stock alert(s) on startup!%n", low.size());
    }
}
