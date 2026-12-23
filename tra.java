
import java.util.*;

// PRODUCT CLASS
class Product {
    private int id;
    private String name;
    private String category;
    private double price;
    private int stock;

    Product(int id, String name, String category,
            double price, int stock) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public void update(String name, String category,
                       double price, int stock) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    public boolean reduceStock(int qty) {
        if (qty > stock || qty <= 0)
            return false;

        stock -= qty;
        return true;
    }

    public void display() {
        System.out.println(id + " | " + name + " | "
                + category + " | Rs." + price
                + " | Stock: " + stock);
    }
}

// CUSTOMER CLASS
class Customer {
    private String name;
    private String email;
    private String password;

    Customer(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public boolean login(String email, String password) {
        return this.email.equals(email)
                && this.password.equals(password);
    }
}

// CART ITEM CLASS
class CartItem {
    Product product;
    private int quantity;

    CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getTotal() {
        return product.getPrice() * quantity;
    }
}

// CART CLASS
class Cart {
    private ArrayList<CartItem> items = new ArrayList<>();

    public void add(Product p, int qty) {
        if (qty <= 0 || qty > p.getStock()) {
            System.out.println("Invalid quantity or insufficient stock!");
            return;
        }

        for (CartItem item : items) {
            if (item.product.getId() == p.getId()) {
                int newQty = item.getQuantity() + qty;

                if (newQty > p.getStock()) {
                    System.out.println("Stock limit exceeded!");
                    return;
                }

                item.setQuantity(newQty);
                System.out.println("Cart updated!");
                return;
            }
        }

        items.add(new CartItem(p, qty));
        System.out.println("Product added to cart!");
    }

    public void updateQuantity(int id, int qty) {
        for (CartItem item : items) {
            if (item.product.getId() == id) {
                if (qty <= 0 || qty > item.product.getStock()) {
                    System.out.println("Invalid quantity!");
                    return;
                }

                item.setQuantity(qty);
                System.out.println("Quantity updated!");
                return;
            }
        }

        System.out.println("Product not found in cart!");
    }

    public void remove(int id) {
        boolean removed = items.removeIf(
            item -> item.product.getId() == id
        );

        System.out.println(removed ?
                "Item removed!" : "Item not found!");
    }

    public double subtotal() {
        double sum = 0;

        for (CartItem item : items)
            sum += item.getTotal();

        return sum;
    }

    public void display() {
        if (items.isEmpty()) {
            System.out.println("Cart is empty!");
            return;
        }

        System.out.println("\n----- SHOPPING CART -----");

        for (CartItem item : items) {
            System.out.println(item.product.getName()
                    + " | Quantity: " + item.getQuantity()
                    + " | Total: Rs." + item.getTotal());
        }

        System.out.println("Subtotal: Rs." + subtotal());
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public boolean checkStock() {
        for (CartItem item : items) {
            if (item.getQuantity() > item.product.getStock())
                return false;
        }
        return true;
    }

    public ArrayList<CartItem> getItems() {
        return items;
    }

    public void clear() {
        items.clear();
    }
}

// PAYMENT INTERFACE (ABSTRACTION)
interface Payment {
    boolean pay(double amount);
}

// CARD PAYMENT
class CardPayment implements Payment {
    public boolean pay(double amount) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter card number (16 digits):");
        String card = sc.nextLine();

        if (card.matches("\\d{16}")) {
            System.out.println("Card payment successful!");
            return true;
        }

        System.out.println("Card payment failed!");
        return false;
    }
}

// UPI PAYMENT
class UpiPayment implements Payment {
    public boolean pay(double amount) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter UPI ID:");
        String upi = sc.nextLine();

        if (upi.matches("[a-zA-Z0-9._-]+@[a-zA-Z]+")) {
            System.out.println("UPI payment successful!");
            return true;
        }

        System.out.println("UPI payment failed!");
        return false;
    }
}

// CASH ON DELIVERY
class CashOnDelivery implements Payment {
    public boolean pay(double amount) {
        System.out.println("Cash on Delivery selected!");
        System.out.println("Pay Rs." + amount + " during delivery.");
        return true;
    }
}

// ORDER ITEM CLASS
class OrderItem {
    String name;
    int quantity;
    double price;

    OrderItem(String name, int quantity, double price) {
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }
}

// ORDER CLASS
class Order {
    private static int nextId = 1001;
    private int orderId;
    private ArrayList<OrderItem> items;
    private double total;
    private String status;

    Order(Cart cart, double total) {
        orderId = nextId++;
        this.total = total;
        this.status = "PLACED";
        items = new ArrayList<>();

        for (CartItem item : cart.getItems()) {
            items.add(new OrderItem(
                item.product.getName(),
                item.getQuantity(),
                item.product.getPrice()
            ));
        }
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void display() {
        System.out.println("\n===== ORDER SUMMARY =====");
        System.out.println("Order ID: " + orderId);

        for (OrderItem item : items) {
            System.out.println(item.name
                    + " | Qty: " + item.quantity
                    + " | Rs." + item.price * item.quantity);
        }

        System.out.println("Final Amount: Rs." + total);
        System.out.println("Order Status: " + status);
    }
}

// STORE CLASS
class Store {
    private ArrayList<Product> products = new ArrayList<>();
    private Scanner sc;

    Store(Scanner sc) {
        this.sc = sc;

        products.add(new Product(1, "Laptop", "Electronics", 50000, 10));
        products.add(new Product(2, "Mobile", "Electronics", 15000, 20));
        products.add(new Product(3, "Shoes", "Fashion", 2000, 15));
        products.add(new Product(4, "Watch", "Accessories", 1500, 12));
    }

    public void addProduct() {
        System.out.print("Enter Product ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        if (findProduct(id) != null) {
            System.out.println("Product ID already exists!");
            return;
        }

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Category: ");
        String category = sc.nextLine();

        System.out.print("Enter Price: ");
        double price = sc.nextDouble();

        System.out.print("Enter Stock: ");
        int stock = sc.nextInt();

        if (price <= 0 || stock < 0) {
            System.out.println("Invalid price or stock!");
            return;
        }

        products.add(new Product(id, name, category, price, stock));
        System.out.println("Product added successfully!");
    }

    public void updateProduct() {
        System.out.print("Enter Product ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        Product p = findProduct(id);

        if (p == null) {
            System.out.println("Product not found!");
            return;
        }

        System.out.print("Enter New Name: ");
        String name = sc.nextLine();

        System.out.print("Enter New Category: ");
        String category = sc.nextLine();

        System.out.print("Enter New Price: ");
        double price = sc.nextDouble();

        System.out.print("Enter New Stock: ");
        int stock = sc.nextInt();

        if (price <= 0 || stock < 0) {
            System.out.println("Invalid values!");
            return;
        }

        p.update(name, category, price, stock);
        System.out.println("Product updated!");
    }

    public void removeProduct() {
        System.out.print("Enter Product ID: ");
        int id = sc.nextInt();

        boolean removed = products.removeIf(
            p -> p.getId() == id
        );

        System.out.println(removed ?
                "Product removed!" : "Product not found!");
    }

    public Product findProduct(int id) {
        for (Product p : products) {
            if (p.getId() == id)
                return p;
        }
        return null;
    }

    public void searchProduct() {
        System.out.println("1. Search by ID");
        System.out.println("2. Search by Name");
        int choice = sc.nextInt();
        sc.nextLine();

        if (choice == 1) {
            System.out.print("Enter ID: ");
            int id = sc.nextInt();

            Product p = findProduct(id);

            if (p != null)
                p.display();
            else
                System.out.println("Not found!");

        } else if (choice == 2) {
            System.out.print("Enter Name: ");
            String name = sc.nextLine();

            boolean found = false;

            for (Product p : products) {
                if (p.getName().toLowerCase()
                        .contains(name.toLowerCase())) {
                    p.display();
                    found = true;
                }
            }

            if (!found)
                System.out.println("Not found!");
        }
    }

    public void displayProducts() {
        System.out.println("\n----- PRODUCT CATALOGUE -----");

        for (Product p : products)
            p.display();
    }
}

// MAIN CLASS
public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        Store store = new Store(sc);
        Customer customer = null;
        Cart cart = new Cart();

        System.out.println("===== ONLINE SHOPPING SYSTEM =====");

        while (true) {
            System.out.println("\n1. Admin");
            System.out.println("2. Customer Register");
            System.out.println("3. Customer Login");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {

                while (true) {
                    System.out.println("\n--- ADMIN MENU ---");
                    System.out.println("1. Add Product");
                    System.out.println("2. Update Product");
                    System.out.println("3. Remove Product");
                    System.out.println("4. View Products");
                    System.out.println("5. Back");

                    int a = sc.nextInt();
                    sc.nextLine();

                    if (a == 1)
                        store.addProduct();
                    else if (a == 2)
                        store.updateProduct();
                    else if (a == 3)
                        store.removeProduct();
                    else if (a == 4)
                        store.displayProducts();
                    else if (a == 5)
                        break;
                    else
                        System.out.println("Invalid choice!");
                }

            } else if (choice == 2) {

                System.out.print("Enter Name: ");
                String name = sc.nextLine();

                System.out.print("Enter Email: ");
                String email = sc.nextLine();

                System.out.print("Enter Password: ");
                String password = sc.nextLine();

                customer = new Customer(name, email, password);
                System.out.println("Registration successful!");

            } else if (choice == 3) {

                if (customer == null) {
                    System.out.println("Register first!");
                    continue;
                }

                System.out.print("Enter Email: ");
                String email = sc.nextLine();

                System.out.print("Enter Password: ");
                String password = sc.nextLine();

                if (!customer.login(email, password)) {
                    System.out.println("Invalid login!");
                    continue;
                }

                System.out.println("Welcome " + customer.getName());

                while (true) {
                    System.out.println("\n--- CUSTOMER MENU ---");
                    System.out.println("1. View Products");
                    System.out.println("2. Search Product");
                    System.out.println("3. Add to Cart");
                    System.out.println("4. Update Cart Quantity");
                    System.out.println("5. Remove Cart Item");
                    System.out.println("6. View Cart");
                    System.out.println("7. Checkout");
                    System.out.println("8. Logout");

                    int c = sc.nextInt();
                    sc.nextLine();

                    if (c == 1) {
                        store.displayProducts();

                    } else if (c == 2) {
                        store.searchProduct();

                    } else if (c == 3) {
                        System.out.print("Enter Product ID: ");
                        int id = sc.nextInt();

                        Product p = store.findProduct(id);

                        if (p != null) {
                            System.out.print("Enter Quantity: ");
                            int qty = sc.nextInt();
                            cart.add(p, qty);
                        } else {
                            System.out.println("Product not found!");
                        }

                    } else if (c == 4) {
                        System.out.print("Enter Product ID: ");
                        int id = sc.nextInt();

                        System.out.print("Enter New Quantity: ");
                        int qty = sc.nextInt();

                        cart.updateQuantity(id, qty);

                    } else if (c == 5) {
                        System.out.print("Enter Product ID: ");
                        int id = sc.nextInt();

                        cart.remove(id);

                    } else if (c == 6) {
                        cart.display();

                    } else if (c == 7) {

                        if (cart.isEmpty()) {
                            System.out.println("Cart is empty!");
                            continue;
                        }

                        if (!cart.checkStock()) {
                            System.out.println("Insufficient stock!");
                            continue;
                        }

                        double subtotal = cart.subtotal();

                        double discount = subtotal >= 5000
                                ? subtotal * 0.10 : 0;

                        double delivery = subtotal >= 3000
                                ? 0 : 100;

                        double total = subtotal - discount + delivery;

                        System.out.println("\n----- BILL -----");
                        System.out.println("Subtotal: Rs." + subtotal);
                        System.out.println("Discount: Rs." + discount);
                        System.out.println("Delivery: Rs." + delivery);
                        System.out.println("Final Amount: Rs." + total);

                        System.out.println("\nSelect Payment Method:");
                        System.out.println("1. Card");
                        System.out.println("2. UPI");
                        System.out.println("3. Cash on Delivery");

                        int payChoice = sc.nextInt();
                        sc.nextLine();

                        Payment payment;

                        if (payChoice == 1)
                            payment = new CardPayment();
                        else if (payChoice == 2)
                            payment = new UpiPayment();
                        else if (payChoice == 3)
                            payment = new CashOnDelivery();
                        else {
                            System.out.println("Invalid payment method!");
                            continue;
                        }

                        // Recheck stock before order confirmation
                        if (!cart.checkStock()) {
                            System.out.println("Stock changed! Order cancelled.");
                            continue;
                        }

                        boolean success = payment.pay(total);

                        if (success) {

                            for (CartItem item : cart.getItems()) {
                                item.product.reduceStock(
                                    item.getQuantity()
                                );
                            }

                            Order order = new Order(cart, total);

                            if (payChoice == 3)
                                order.setStatus("PLACED");
                            else
                                order.setStatus("PAID");

                            order.display();

                            cart.clear();

                        } else {
                            System.out.println(
                                "Payment failed! Order not placed."
                            );
                        }

                    } else if (c == 8) {
                        break;

                    } else {
                        System.out.println("Invalid choice!");
                    }
                }

            } else if (choice == 4) {
                System.out.println("Thank you for shopping!");
                break;

            } else {
                System.out.println("Invalid choice!");
            }
        }

        sc.close();
    }
}
