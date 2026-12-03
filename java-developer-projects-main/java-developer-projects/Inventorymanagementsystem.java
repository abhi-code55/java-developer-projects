import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Item {

    private final int itemId;
    private final String name;
    private int quantity;
    private double price;
    private final int reorderLevel;

    public Item(int itemId, String name, int quantity,
                double price, int reorderLevel) {

        this.itemId = itemId;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.reorderLevel = reorderLevel;
    }

    public int getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isLowStock() {
        return quantity <= reorderLevel;
    }

    public double getStockValue() {
        return quantity * price;
    }
}

public class Inventorymanagementsystem {

    private final List<Item> items = new ArrayList<>();

    public void addItem(int id, String name, int qty,
                        double price, int reorderLevel) {

        if (qty < 0 || price < 0 || reorderLevel < 0) {
            System.out.println("Invalid item details.");
            return;
        }

        for (Item item : items) {
            if (item.getItemId() == id) {
                System.out.println("Item ID already exists.");
                return;
            }
        }

        items.add(new Item(id, name, qty, price, reorderLevel));

        System.out.println(name + " added to inventory successfully.");
    }

    public void restock(int id, int addQty) {

        if (addQty <= 0) {
            System.out.println("Restock quantity must be positive.");
            return;
        }

        for (Item item : items) {

            if (item.getItemId() == id) {

                item.setQuantity(
                        item.getQuantity() + addQty
                );

                System.out.println(
                        item.getName()
                        + " restocked successfully."
                );

                System.out.println(
                        "New quantity: " + item.getQuantity()
                );

                return;
            }
        }

        System.out.println("Item " + id + " not found.");
    }

    public void sellItem(int id, int qty) {

        if (qty <= 0) {
            System.out.println("Sell quantity must be positive.");
            return;
        }

        for (Item item : items) {

            if (item.getItemId() == id) {

                if (item.getQuantity() < qty) {

                    System.out.println(
                            "Insufficient stock for "
                            + item.getName()
                            + ". Available: "
                            + item.getQuantity()
                    );

                    return;
                }

                item.setQuantity(
                        item.getQuantity() - qty
                );

                double total =
                        qty * item.getPrice();

                System.out.printf(
                        "Sold %d x %s. Total: Rs.%.2f%n",
                        qty,
                        item.getName(),
                        total
                );

                if (item.isLowStock()) {

                    System.out.println(
                            "WARNING: "
                            + item.getName()
                            + " is low on stock."
                    );

                    System.out.println(
                            "Current Quantity: "
                            + item.getQuantity()
                    );
                }

                return;
            }
        }

        System.out.println("Item " + id + " not found.");
    }

    public void showInventory() {

        System.out.println(
                "\n========== Inventory Report =========="
        );

        if (items.isEmpty()) {

            System.out.println(
                    "No items in inventory."
            );

            return;
        }

        System.out.printf(
                "%-6s | %-15s | %-8s | %-10s | %-12s | %-8s%n",
                "ID",
                "Name",
                "Qty",
                "Price",
                "Stock Value",
                "Status"
        );

        System.out.println(
                "---------------------------------------------------------------------"
        );

        double totalValue = 0;

        for (Item item : items) {

            System.out.printf(
                    "%-6d | %-15s | %-8d | %-10.2f | %-12.2f | %-8s%n",
                    item.getItemId(),
                    item.getName(),
                    item.getQuantity(),
                    item.getPrice(),
                    item.getStockValue(),
                    item.isLowStock() ? "LOW" : "OK"
            );

            totalValue += item.getStockValue();
        }

        System.out.println(
                "---------------------------------------------------------------------"
        );

        System.out.printf(
                "Total Inventory Value: Rs.%.2f%n",
                totalValue
        );
    }

    public void showLowStockItems() {

        System.out.println(
                "\n========== Low Stock Items =========="
        );

        boolean found = false;

        for (Item item : items) {

            if (item.isLowStock()) {

                System.out.println(
                        item.getName()
                        + " | Quantity: "
                        + item.getQuantity()
                        + " | Reorder Level: "
                        + item.getReorderLevel()
                );

                found = true;
            }
        }

        if (!found) {

            System.out.println(
                    "No items are low on stock."
            );
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // FIXED CLASS NAME
        Inventorymanagementsystem inventory =
                new Inventorymanagementsystem();

        int choice;

        do {

            System.out.println(
                    "\n===== Inventory Management System ====="
            );

            System.out.println("1. Add Item");
            System.out.println("2. Restock Item");
            System.out.println("3. Sell Item");
            System.out.println("4. Show Inventory");
            System.out.println("5. Show Low Stock Items");
            System.out.println("6. Exit");

            System.out.print("Enter choice: ");

            try {

                choice =
                        Integer.parseInt(
                                sc.nextLine().trim()
                        );

                switch (choice) {

                    case 1 -> {

                        System.out.print("Item ID: ");
                        int id =
                                Integer.parseInt(
                                        sc.nextLine().trim()
                                );

                        System.out.print("Name: ");
                        String name =
                                sc.nextLine().trim();

                        System.out.print("Quantity: ");
                        int qty =
                                Integer.parseInt(
                                        sc.nextLine().trim()
                                );

                        System.out.print("Price: ");
                        double price =
                                Double.parseDouble(
                                        sc.nextLine().trim()
                                );

                        System.out.print("Reorder Level: ");
                        int reorder =
                                Integer.parseInt(
                                        sc.nextLine().trim()
                                );

                        inventory.addItem(
                                id,
                                name,
                                qty,
                                price,
                                reorder
                        );
                    }

                    case 2 -> {

                        System.out.print("Item ID: ");

                        int id =
                                Integer.parseInt(
                                        sc.nextLine().trim()
                                );

                        System.out.print("Add Quantity: ");

                        int qty =
                                Integer.parseInt(
                                        sc.nextLine().trim()
                                );

                        inventory.restock(id, qty);
                    }

                    case 3 -> {

                        System.out.print("Item ID: ");

                        int id =
                                Integer.parseInt(
                                        sc.nextLine().trim()
                                );

                        System.out.print("Sell Quantity: ");

                        int qty =
                                Integer.parseInt(
                                        sc.nextLine().trim()
                                );

                        inventory.sellItem(id, qty);
                    }

                    case 4 ->
                            inventory.showInventory();

                    case 5 ->
                            inventory.showLowStockItems();

                    case 6 ->
                            System.out.println(
                                    "Exiting Inventory Management System..."
                            );

                    default ->
                            System.out.println(
                                    "Invalid choice. Please select 1 to 6."
                            );
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input. Please enter a valid number."
                );

                choice = 0;
            }

        } while (choice != 6);

        sc.close();
    }
}