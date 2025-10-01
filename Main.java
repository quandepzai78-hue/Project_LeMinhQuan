/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package inventory;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        InventoryManager mgr = new InventoryManager();
        Scanner sc = new Scanner(System.in);

        // Sample data
        mgr.addProduct(new Product("P001", "USB-C Cable", "Accessories", "Vention", 50, 10, 120000));
        mgr.addProduct(new Product("P002", "Wireless Mouse", "Peripheral", "Logi", 20, 5, 350000));
        mgr.addProduct(new Product("P003", "Laptop 15\"", "Laptop", "Lenovo", 5, 2, 25000000));

        while (true) {
            System.out.println("\n=== INVENTORY SYSTEM ===");
            System.out.println("1. List all products");
            System.out.println("2. Add product");
            System.out.println("3. Update product");
            System.out.println("4. Remove product");
            System.out.println("5. Search by name");
            System.out.println("6. Sell product");
            System.out.println("7. Restock");
            System.out.println("8. Show low-stock products");
            System.out.println("9. Export CSV");
            System.out.println("0. Exit");
            System.out.print("Choice: ");
            int c = sc.nextInt();
            sc.nextLine();
            switch (c) {
                case 1:
                    for (Product p : mgr.listAll()) System.out.println(p);
                    break;
                case 2:
                    System.out.print("ID: "); String id = sc.nextLine();
                    System.out.print("Name: "); String name = sc.nextLine();
                    System.out.print("Category: "); String cat = sc.nextLine();
                    System.out.print("Supplier: "); String sup = sc.nextLine();
                    System.out.print("Quantity: "); int q = sc.nextInt();
                    System.out.print("ReorderLevel: "); int r = sc.nextInt();
                    System.out.print("Price: "); double pr = sc.nextDouble();
                    sc.nextLine();
                    boolean added = mgr.addProduct(new Product(id, name, cat, sup, q, r, pr));
                    System.out.println(added ? "Added." : "ID already exists.");
                    break;
                case 3:
                    System.out.print("ID to update: "); String uid = sc.nextLine();
                    Product existing = mgr.findById(uid);
                    if (existing == null) { System.out.println("Not found"); break; }
                    System.out.print("New name: "); String nn = sc.nextLine();
                    System.out.print("New category: "); String nc = sc.nextLine();
                    System.out.print("New supplier: "); String ns = sc.nextLine();
                    System.out.print("New quantity: "); int nq = sc.nextInt();
                    System.out.print("New reorder level: "); int nr = sc.nextInt();
                    System.out.print("New price: "); double np = sc.nextDouble();
                    sc.nextLine();
                    mgr.updateProduct(uid, new Product(uid, nn, nc, ns, nq, nr, np));
                    System.out.println("Updated.");
                    break;
                case 4:
                    System.out.print("ID to remove: "); String rid = sc.nextLine();
                    System.out.println(mgr.removeProduct(rid) ? "Removed." : "Not found.");
                    break;
                case 5:
                    System.out.print("Keyword: "); String k = sc.nextLine();
                    List<Product> res = mgr.searchByName(k);
                    res.forEach(System.out::println);
                    break;
                case 6:
                    System.out.print("ID: "); String sid = sc.nextLine();
                    System.out.print("Amount: "); int amt = sc.nextInt(); sc.nextLine();
                    double total = mgr.sellProduct(sid, amt);
                    if (total < 0) System.out.println("Cannot sell (not enough stock or not found).");
                    else System.out.println("Sold. Total price: " + total);
                    break;
                case 7:
                    System.out.print("ID: "); String rsid = sc.nextLine();
                    System.out.print("Add amount: "); int add = sc.nextInt(); sc.nextLine();
                    System.out.println(mgr.restockProduct(rsid, add) ? "Restocked." : "Not found.");
                    break;
                case 8:
                    List<Product> low = mgr.lowStockProducts();
                    if (low.isEmpty()) System.out.println("No low stock.");
                    else low.forEach(System.out::println);
                    break;
                case 9:
                    boolean ok = FileHandler.exportCSV(mgr.toCSVLines(), "inventory_export.csv");
                    System.out.println(ok ? "Exported to inventory_export.csv" : "Export failed.");
                    break;
                case 0:
                    System.out.println("Bye.");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid.");
            }
        }
    }
}
