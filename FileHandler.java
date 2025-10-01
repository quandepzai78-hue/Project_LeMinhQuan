/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package inventory;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {
    public static boolean exportCSV(List<String> lines, String filename) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<Product> importCSV(String filename) {
        List<Product> result = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String header = br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 7) continue;
                String id = parts[0].trim();
                String name = parts[1].trim();
                String category = parts[2].trim();
                String supplier = parts[3].trim();
                int quantity = Integer.parseInt(parts[4].trim());
                int reorder = Integer.parseInt(parts[5].trim());
                double price = Double.parseDouble(parts[6].trim());
                result.add(new Product(id, name, category, supplier, quantity, reorder, price));
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
        return result;
    }
}
