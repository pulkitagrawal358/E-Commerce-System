import java.util.*;
public class ECommerceSystem 
{
    static class Product 
    {
        private String id;
        private String name;
        private double price;
        private int stock;
        public Product(String id, String name, double price, int stock) 
        {
            this.id = id;
            this.name = name;
            this.price = price;
            this.stock = stock;
        }
        public String getId()
        {
            return id;
        }
        public String getName()
        {
            return name;
        }
        public double getPrice() 
        {
            return price;
        }
        public int getStock() 
        {
            return stock;
        }
        public void decreaseStock(int quantity) 
        {
            if (this.stock >= quantity) 
            {
                this.stock -= quantity;
            } else 
            {
                System.out.println("Error: Not enough stock for " + name);
            }
        }
        public String toString() 
        {
            return String.format("[%s] %s - ₹%.2f (Stock: %d)", id, name, price, stock);
        }
    }
    static class ShoppingCart 
    {
        private Map<String, Integer> items;
        private Map<String, Product> productCatalogRef;
        public ShoppingCart(Map<String, Product> productCatalog) 
        {
            this.items = new HashMap<>();
            this.productCatalogRef = productCatalog;
        }
        public void addItem(String productId, int quantity) 
        {
            Product product = productCatalogRef.get(productId);
            if (product == null) 
            {
                System.out.println("Product with ID " + productId + " not found.");
                return;
            }
            if (quantity <= 0) 
            {
                System.out.println("Quantity must be positive.");
                return;
            }
            if (product.getStock() < quantity) 
            {
                System.out.println("Sorry, only " + product.getStock() + " of " + product.getName() + " available in stock.");
                return;
            }
            items.put(productId, items.getOrDefault(productId, 0) + quantity);
            System.out.println(quantity + " x " + product.getName() + " added to cart.");
        }
        public void removeItem(String productId, int quantity) 
        {
            if (!items.containsKey(productId)) 
            {
                System.out.println("Product with ID " + productId + " not in your cart.");
                return;
            }
            if (quantity <= 0) {
                System.out.println("Quantity to remove must be positive.");
                return;
            }

            int currentQuantity = items.get(productId);
            if (quantity >= currentQuantity) {
                items.remove(productId);
                System.out.println("All units of " + productCatalogRef.get(productId).getName() + " removed from cart.");
            } else {
                items.put(productId, currentQuantity - quantity);
                System.out.println(quantity + " x " + productCatalogRef.get(productId).getName() + " removed from cart.");
            }
        }                                                                                                                              

        public void viewCart() {
            if (items.isEmpty()) {
                System.out.println("Your cart is empty.");
                return;
            }
            System.out.println("\n--- Your Shopping Cart ---");
            double total = 0;
            for (Map.Entry<String, Integer> entry : items.entrySet()) {
                String productId = entry.getKey();
                int quantity = entry.getValue();
                Product product = productCatalogRef.get(productId);
                if (product != null) {
                    double itemTotal = product.getPrice() * quantity;
                    System.out.printf("%d x %s (%s) - ₹%.2f (Subtotal: ₹%.2f)\n",
                                      quantity, product.getName(), product.getId(), product.getPrice(), itemTotal);
                    total += itemTotal;
                }
            }
            System.out.printf("---------------------------\n");
            System.out.printf("Total: ₹%.2f\n", total);
            System.out.println("---------------------------\n");
        }

        public double calculateTotal() {
            double total = 0;
            for (Map.Entry<String, Integer> entry : items.entrySet()) {
                String productId = entry.getKey();
                int quantity = entry.getValue();
                Product product = productCatalogRef.get(productId);
                if (product != null) {
                    total += product.getPrice() * quantity;
                }
            }
            return total;
        }

        public Map<String, Integer> getItems() {
            return items;
        }

        public void clearCart() {
            items.clear();
        }
    }

    // --- Order Class (Simplified) ---
    static class Order {
        private static int nextOrderId = 1001; // Simple order ID generator
        private String orderId;
        private Map<String, Integer> orderedItems; // Product ID -> Quantity
        private double totalAmount;
        private String status; // e.g., "Pending", "Completed"

        public Order(Map<String, Integer> cartItems, double total) {
            this.orderId = "ORD-" + nextOrderId++;
            this.orderedItems = new HashMap<>(cartItems); // Copy items from cart
            this.totalAmount = total;
            this.status = "Pending";
        }

        public String getOrderId() {
            return orderId;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("Order ID: %s\n", orderId));
            sb.append(String.format("Total Amount: ₹%.2f\n", totalAmount));
            sb.append(String.format("Status: %s\n", status));
            sb.append("Items:\n");
            // Note: To display actual product names here, you'd need the product catalog reference.
            // For simplicity, we just list product IDs and quantities as copied from the cart.
            for (Map.Entry<String, Integer> entry : orderedItems.entrySet()) {
                sb.append(String.format("  - %s x %d\n", entry.getKey(), entry.getValue()));
            }
            return sb.toString();
        }
    }                                                                                                                               

    // --- Main E-commerce System Logic ---
    private static Map<String, Product> productCatalog = new HashMap<>(); // Stores all available products
    private static List<Order> orders = new ArrayList<>(); // Stores all placed orders

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Populate initial product catalog
        initializeProducts();

        ShoppingCart cart = new ShoppingCart(productCatalog);

        System.out.println("--- Welcome to the Simple E-commerce System! ---");

        while (true) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. View Products");
            System.out.println("2. Add Item to Cart");
            System.out.println("3. Remove Item from Cart");
            System.out.println("4. View Cart");
            System.out.println("5. Checkout");
            System.out.println("6. View My Orders (Simplified)");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    viewProducts();
                    break;
                case "2":
                    addItemToCart(scanner, cart);
                    break;
                case "3":
                    removeItemFromCart(scanner, cart);
                    break;
                case "4":
                    cart.viewCart();
                    break;
                case "5":
                    checkout(scanner, cart);
                    break;
                case "6":
                    viewOrders();
                    break;
                case "7":
                    System.out.println("Thank you for shopping with us! Goodbye.");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void initializeProducts() {
        productCatalog.put("P001", new Product("P001", "Laptop", 75000.00, 10));
        productCatalog.put("P002", new Product("P002", "Smartphone", 30000.00, 25));
        productCatalog.put("P003", new Product("P003", "Headphones", 2500.00, 50));
        productCatalog.put("P004", new Product("P004", "Keyboard", 1500.00, 30));
        productCatalog.put("P005", new Product("P005", "Mouse", 800.00, 40));
    }

    private static void viewProducts() {
        System.out.println("\n--- Available Products ---");
        if (productCatalog.isEmpty()) {
            System.out.println("No products available.");
            return;
        }
        for (Product product : productCatalog.values()) {
            System.out.println(product);
        }
        System.out.println("--------------------------\n");
    }

    private static void addItemToCart(Scanner scanner, ShoppingCart cart) {
        System.out.print("Enter Product ID to add: ");
        String productId = scanner.nextLine().toUpperCase();
        System.out.print("Enter Quantity: ");
        int quantity = -1;
        try {
            quantity = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid quantity. Please enter a number.");
            return;
        }
        cart.addItem(productId, quantity);
    }                                                                                                                             

    private static void removeItemFromCart(Scanner scanner, ShoppingCart cart) {
        System.out.print("Enter Product ID to remove: ");
        String productId = scanner.nextLine().toUpperCase();
        System.out.print("Enter Quantity to remove: ");
        int quantity = -1;
        try {
            quantity = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid quantity. Please enter a number.");
            return;
        }
        cart.removeItem(productId, quantity);
    }

    private static void checkout(Scanner scanner, ShoppingCart cart) {
        if (cart.getItems().isEmpty()) {
            System.out.println("Your cart is empty. Cannot checkout.");
            return;
        }

        cart.viewCart(); // Show cart one last time before checkout
        System.out.print("Proceed to checkout? (yes/no): ");
        String confirmation = scanner.nextLine().toLowerCase();

        if (confirmation.equals("yes")) {
            double total = cart.calculateTotal();

            // Simulate stock reduction
            boolean stockAvailable = true;
            for(Map.Entry<String, Integer> entry : cart.getItems().entrySet()) {
                Product p = productCatalog.get(entry.getKey());
                if(p.getStock() < entry.getValue()) {
                    System.out.println("ERROR: Not enough stock for " + p.getName() + ". Available: " + p.getStock());
                    stockAvailable = false;
                    break;
                }
            }

            if (!stockAvailable) {
                System.out.println("Order cancelled due to insufficient stock.");
                return;
            }

            // Decrease stock for ordered items
            for(Map.Entry<String, Integer> entry : cart.getItems().entrySet()) {
                Product p = productCatalog.get(entry.getKey());
                p.decreaseStock(entry.getValue());
            }


            Order newOrder = new Order(cart.getItems(), total);
            orders.add(newOrder);
            cart.clearCart(); // Clear cart after successful order

            System.out.println("\nOrder Placed Successfully!");
            System.out.println(newOrder);
            System.out.println("Thank you for your purchase!");
        } else {
            System.out.println("Checkout cancelled.");
        }
    }

    private static void viewOrders() {
        System.out.println("\n--- Your Placed Orders (Simplified) ---");
        if (orders.isEmpty()) {
            System.out.println("You have no placed orders yet.");
            return;
        }
        for (Order order : orders) {
            System.out.println("---------------------------------------");
            System.out.println(order);
        }
        System.out.println("---------------------------------------\n");
    }
}