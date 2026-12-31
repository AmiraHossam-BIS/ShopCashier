package pos;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final ProductRepository repo = new ProductRepository();
    private static final SaleRepository saleRepo = new SaleRepository();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("=== Shop Cashier ===");
            System.out.println("1) Show products");
            System.out.println("2) Add product");
            System.out.println("3) Update stock");
            System.out.println("4) Delete product");
            System.out.println("5) New sale");
            System.out.println("6) Today's report");
            System.out.println("0) Exit");
            System.out.print("Choose: ");

            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1": showProducts(); break;
                    case "2": addProduct(); break;
                    case "3": updateStock(); break;
                    case "4": deleteProduct(); break;
                    case "5": newSale(); break;
                    case "6": todayReport(); break;
                    case "0": running = false; break;
                    default: System.out.println("Unknown choice");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Bye");
    }

    private static void showProducts() throws Exception {
        List<Product> products = repo.findAll();
        System.out.println("Products: " + products.size());
        System.out.println("----------------------------------------");
        for (Product p : products) {
            System.out.println(p.getId() + " | " + p.getName() + " | " + p.getPrice() + " | stock: " + p.getStockQty() + (p.isLowStock() ? "  (low)" : ""));
        }
    }

    private static void addProduct() throws Exception {
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Barcode: ");
        String barcode = sc.nextLine().trim();
        System.out.print("Price: ");
        BigDecimal price = new BigDecimal(sc.nextLine().trim());
        System.out.print("Stock: ");
        int stock = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Reorder level: ");
        int reorder = Integer.parseInt(sc.nextLine().trim());

        repo.insert(name, barcode, price, stock, reorder);
        System.out.println("Added.");
    }

    private static void updateStock() throws Exception {
        System.out.print("Product id: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.print("New stock: ");
        int qty = Integer.parseInt(sc.nextLine().trim());
        repo.updateStock(id, qty);
        System.out.println("Updated.");
    }

    private static void deleteProduct() throws Exception {
        System.out.print("Product id: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        repo.delete(id);
        System.out.println("Deleted.");
    }

    private static void newSale() throws Exception {
        List<Product> products = repo.findAll();
        if (products.isEmpty()) {
            System.out.println("No products.");
            return;
        }
        showProducts();

        List<CartLine> cart = new ArrayList<>();
        while (true) {
            System.out.print("Product id (0 to finish): ");
            int id = Integer.parseInt(sc.nextLine().trim());
            if (id == 0) break;

            Product p = null;
            for (Product x : products) {
                if (x.getId() == id) { p = x; break; }
            }
            if (p == null) {
                System.out.println("Not found.");
                continue;
            }

            System.out.print("Qty: ");
            int qty = Integer.parseInt(sc.nextLine().trim());
            if (qty <= 0) {
                System.out.println("Bad qty");
                continue;
            }
            if (qty > p.getStockQty()) {
                System.out.println("Only " + p.getStockQty() + " in stock");
                continue;
            }
            cart.add(new CartLine(p.getId(), p.getName(), qty, p.getPrice()));
            System.out.println("Added: " + p.getName() + " x" + qty);
        }

        if (cart.isEmpty()) {
            System.out.println("Empty sale.");
            return;
        }

        BigDecimal total = BigDecimal.ZERO;
        System.out.println("--------");
        for (CartLine line : cart) {
            System.out.println(line.getName() + " x" + line.getQty() + " = " + line.getLineTotal());
            total = total.add(line.getLineTotal());
        }
        System.out.println("Total: " + total);

        System.out.print("Confirm sale? (y/n): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("Cancelled.");
            return;
        }

        int saleId = saleRepo.createSale(cart);
        System.out.println("Sale #" + saleId + " saved.");
    }

    private static void todayReport() throws Exception {
        System.out.println("Sales today: " + saleRepo.todayCount());
        System.out.println("Total today: " + saleRepo.todayTotal());
    }
}