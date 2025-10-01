/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package inventory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class InventoryGUI extends JFrame {
    private InventoryManager mgr;
    private DefaultTableModel tableModel;
    private JTable table;

    public InventoryGUI() {
        mgr = new InventoryManager();
        seedSampleData();

        setTitle("Inventory Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Table
        String[] cols = {"ID","Name","Category","Supplier","Qty","Reorder","Price"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        refreshTable();

        JScrollPane scroll = new JScrollPane(table);

        // Left panel: buttons
        JPanel left = new JPanel();
        left.setLayout(new GridLayout(0,1,5,5));
        JButton btnAdd = new JButton("Add");
        JButton btnEdit = new JButton("Edit");
        JButton btnRemove = new JButton("Remove");
        JButton btnSell = new JButton("Sell");
        JButton btnRestock = new JButton("Restock");
        JButton btnLowStock = new JButton("Low Stock");
        JButton btnExport = new JButton("Export CSV");
        JButton btnSearch = new JButton("Search");

        left.add(btnAdd); left.add(btnEdit); left.add(btnRemove);
        left.add(btnSell); left.add(btnRestock); left.add(btnLowStock);
        left.add(btnSearch); left.add(btnExport);

        // Top: search field
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtSearch = new JTextField(30);
        JButton btnDoSearch = new JButton("Go");
        top.add(new JLabel("Search by name: "));
        top.add(txtSearch);
        top.add(btnDoSearch);

        // Layout
        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(left, BorderLayout.EAST);

        // Button actions
        btnAdd.addActionListener(e -> openAddDialog());
        btnEdit.addActionListener(e -> openEditDialog());
        btnRemove.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) { showMsg("Select a row."); return; }
            String id = tableModel.getValueAt(r,0).toString();
            if (mgr.removeProduct(id)) { showMsg("Removed."); refreshTable(); }
            else showMsg("Remove failed.");
        });
        btnSell.addActionListener(e -> {
            int r = table.getSelectedRow(); if (r==-1){ showMsg("Select a row."); return; }
            String id = tableModel.getValueAt(r,0).toString();
            String s = JOptionPane.showInputDialog(this, "Amount to sell:");
            if (s==null) return;
            try {
                int amt = Integer.parseInt(s);
                double total = mgr.sellProduct(id, amt);
                if (total < 0) showMsg("Cannot sell.");
                else { showMsg("Sold. Total: " + total); refreshTable(); }
            } catch (NumberFormatException ex) { showMsg("Invalid number."); }
        });
        btnRestock.addActionListener(e -> {
            int r = table.getSelectedRow(); if (r==-1){ showMsg("Select a row."); return; }
            String id = tableModel.getValueAt(r,0).toString();
            String s = JOptionPane.showInputDialog(this, "Amount to add:");
            if (s==null) return;
            try {
                int add = Integer.parseInt(s);
                if (mgr.restockProduct(id, add)) { showMsg("Restocked."); refreshTable(); }
                else showMsg("Restock failed.");
            } catch (NumberFormatException ex) { showMsg("Invalid number."); }
        });
        btnLowStock.addActionListener(e -> {
            List<Product> low = mgr.lowStockProducts();
            if (low.isEmpty()) showMsg("No low stock items.");
            else {
                StringBuilder sb = new StringBuilder();
                low.forEach(p -> sb.append(p.toString()).append("\n"));
                showLargeMessage("Low stock items", sb.toString());
            }
        });
        btnExport.addActionListener(e -> {
            boolean ok = FileHandler.exportCSV(mgr.toCSVLines(), "inventory_export.csv");
            showMsg(ok ? "Exported to inventory_export.csv" : "Export failed.");
        });
        btnSearch.addActionListener(e -> {
            String k = JOptionPane.showInputDialog(this, "Enter keyword:");
            if (k==null) return;
            List<Product> results = mgr.searchByName(k);
            if (results.isEmpty()) showMsg("No results.");
            else showLargeMessage("Search results", results.toString().replace(", ", "\n"));
        });
        btnDoSearch.addActionListener(e -> {
            String kw = txtSearch.getText().trim();
            if (kw.isEmpty()) { refreshTable(); return; }
            List<Product> results = mgr.searchByName(kw);
            refreshTable(results);
        });

        setVisible(true);
    }

    private void openAddDialog() {
        ProductForm form = new ProductForm(this, null);
        form.setVisible(true);
        if (form.isSaved()) {
            Product p = form.getProduct();
            if (!mgr.addProduct(p)) showMsg("ID exists.");
            refreshTable();
        }
    }

    private void openEditDialog() {
        int r = table.getSelectedRow();
        if (r == -1) { showMsg("Select a row."); return; }
        String id = tableModel.getValueAt(r,0).toString();
        Product existing = mgr.findById(id);
        if (existing == null) { showMsg("Not found."); return; }
        ProductForm form = new ProductForm(this, existing);
        form.setVisible(true);
        if (form.isSaved()) {
            Product updated = form.getProduct();
            mgr.updateProduct(id, updated);
            refreshTable();
        }
    }

    private void refreshTable() { refreshTable(mgr.listAll()); }

    private void refreshTable(List<Product> list) {
        tableModel.setRowCount(0);
        for (Product p : list) {
            tableModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getCategory(),
                    p.getSupplier(), p.getQuantity(), p.getReorderLevel(), p.getPrice()
            });
        }
    }

    private void showMsg(String s) { JOptionPane.showMessageDialog(this, s); }

    private void showLargeMessage(String title, String message) {
        JTextArea area = new JTextArea(15,50); area.setText(message); area.setEditable(false);
        JScrollPane sp = new JScrollPane(area);
        JOptionPane.showMessageDialog(this, sp, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void seedSampleData() {
        mgr.addProduct(new Product("P001", "USB-C Cable", "Accessories", "Vention", 50, 10, 120000));
        mgr.addProduct(new Product("P002", "Wireless Mouse", "Peripheral", "Logi", 20, 5, 350000));
        mgr.addProduct(new Product("P003", "Laptop 15\"", "Laptop", "Lenovo", 5, 2, 25000000));
    }

    // ProductForm inner class (dialog for Add/Edit)
    static class ProductForm extends JDialog {
        private boolean saved = false;
        private JTextField txtId, txtName, txtCat, txtSup, txtQty, txtReorder, txtPrice;

        public ProductForm(JFrame owner, Product existing) {
            super(owner, true);
            setTitle(existing == null ? "Add Product" : "Edit Product");
            setSize(400, 350);
            setLocationRelativeTo(owner);
            setLayout(new GridLayout(0,2,5,5));

            add(new JLabel("ID:")); txtId = new JTextField(); add(txtId);
            add(new JLabel("Name:")); txtName = new JTextField(); add(txtName);
            add(new JLabel("Category:")); txtCat = new JTextField(); add(txtCat);
            add(new JLabel("Supplier:")); txtSup = new JTextField(); add(txtSup);
            add(new JLabel("Quantity:")); txtQty = new JTextField(); add(txtQty);
            add(new JLabel("Reorder Level:")); txtReorder = new JTextField(); add(txtReorder);
            add(new JLabel("Price:")); txtPrice = new JTextField(); add(txtPrice);

            JButton btnSave = new JButton("Save");
            JButton btnCancel = new JButton("Cancel");
            add(btnSave); add(btnCancel);

            if (existing != null) {
                txtId.setText(existing.getId()); txtId.setEditable(false);
                txtName.setText(existing.getName());
                txtCat.setText(existing.getCategory());
                txtSup.setText(existing.getSupplier());
                txtQty.setText(String.valueOf(existing.getQuantity()));
                txtReorder.setText(String.valueOf(existing.getReorderLevel()));
                txtPrice.setText(String.valueOf(existing.getPrice()));
            }

            btnSave.addActionListener(e -> {
                try {
                    String id = txtId.getText().trim();
                    String name = txtName.getText().trim();
                    String cat = txtCat.getText().trim();
                    String sup = txtSup.getText().trim();
                    int qty = Integer.parseInt(txtQty.getText().trim());
                    int reorder = Integer.parseInt(txtReorder.getText().trim());
                    double price = Double.parseDouble(txtPrice.getText().trim());
                    if (id.isEmpty() || name.isEmpty()) { JOptionPane.showMessageDialog(this,"ID & Name required"); return; }
                    saved = true;
                    // create product and close
                    Product p = new Product(id, name, cat, sup, qty, reorder, price);
                    this.setVisible(false);
                    this.dispose();
                    // store product in client via getter
                    this.product = p;
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this,"Invalid number format");
                }
            });

            btnCancel.addActionListener(e -> { saved = false; setVisible(false); dispose(); });

        }

        private Product product;
        public boolean isSaved() { return saved; }
        public Product getProduct() { return product; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(InventoryGUI::new);
    }
}
