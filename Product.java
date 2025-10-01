/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package inventory;

public class Product {
    private String id;
    private String name;
    private String category;
    private String supplier;
    private int quantity;
    private int reorderLevel; // reorder when quantity <= reorderLevel
    private double price; // unit price

    public Product(String id, String name, String category, String supplier,
                   int quantity, int reorderLevel, double price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.supplier = supplier;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
        this.price = price;
    }

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { this.supplier = supplier; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public boolean isLowStock() {
        return quantity <= reorderLevel;
    }

    public void restock(int add) {
        if (add > 0) this.quantity += add;
    }

    public boolean sell(int amount) {
        if (amount <= 0 || amount > quantity) return false;
        quantity -= amount;
        return true;
    }

    public String toCSV() {
        return String.join(",",
                escapeComma(id),
                escapeComma(name),
                escapeComma(category),
                escapeComma(supplier),
                String.valueOf(quantity),
                String.valueOf(reorderLevel),
                String.valueOf(price)
        );
    }

    private String escapeComma(String s) {
        if (s == null) return "";
        return s.replace(",", ";"); // simple escape for CSV
    }

    @Override
    public String toString() {
        return id + " | " + name + " | " + category + " | qty: " + quantity + " | price: " + price;
    }
}
