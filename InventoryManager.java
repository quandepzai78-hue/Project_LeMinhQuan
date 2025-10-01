/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class InventoryManager {
    private ArrayList<Product> products;

    public InventoryManager() {
        products = new ArrayList<>();
    }

    // Add product (no duplicate id)
    public boolean addProduct(Product p) {
        if (findById(p.getId()) != null) return false;
        products.add(p);
        return true;
    }

    // Update product by id (replace fields)
    public boolean updateProduct(String id, Product updated) {
        Product p = findById(id);
        if (p == null) return false;
        p.setName(updated.getName());
        p.setCategory(updated.getCategory());
        p.setSupplier(updated.getSupplier());
        p.setQuantity(updated.getQuantity());
        p.setReorderLevel(updated.getReorderLevel());
        p.setPrice(updated.getPrice());
        return true;
    }

    public boolean removeProduct(String id) {
        return products.removeIf(p -> p.getId().equalsIgnoreCase(id));
    }

    public Product findById(String id) {
        for (Product p : products) {
            if (p.getId().equalsIgnoreCase(id)) return p;
        }
        return null;
    }

    public List<Product> searchByName(String key) {
        String k = key.toLowerCase();
        return products.stream()
                .filter(p -> p.getName().toLowerCase().contains(k))
                .collect(Collectors.toList());
    }

    public List<Product> listAll() {
        return new ArrayList<>(products);
    }

    public List<Product> lowStockProducts() {
        return products.stream()
                .filter(Product::isLowStock)
                .collect(Collectors.toList());
    }

    // Sell: decrease quantity if possible; returns total price or -1 if cannot sell
    public double sellProduct(String id, int amount) {
        Product p = findById(id);
        if (p == null) return -1;
        if (!p.sell(amount)) return -1;
        return amount * p.getPrice();
    }

    public boolean restockProduct(String id, int add) {
        Product p = findById(id);
        if (p == null) return false;
        p.restock(add);
        return true;
    }

    // Export helpers: return CSV lines
    public List<String> toCSVLines() {
        ArrayList<String> lines = new ArrayList<>();
        lines.add("id,name,category,supplier,quantity,reorderLevel,price");
        for (Product p : products) lines.add(p.toCSV());
        return lines;
    }

    // import can be added later
}
