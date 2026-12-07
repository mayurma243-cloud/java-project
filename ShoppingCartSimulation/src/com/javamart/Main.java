package com.javamart;

import com.javamart.coupon.CategoryCoupon;
import com.javamart.coupon.Coupon;
import com.javamart.coupon.FlatCoupon;
import com.javamart.coupon.PercentCoupon;
import com.javamart.model.Cart;
import com.javamart.model.CartItem;
import com.javamart.model.Category;
import com.javamart.model.Product;
import com.javamart.order.Order;
import com.javamart.order.OrderService;
import com.javamart.payment.CardPayment;
import com.javamart.payment.CashOnDelivery;
import com.javamart.payment.PaymentMethod;
import com.javamart.payment.WalletPayment;
import com.javamart.pricing.PriceBreakdown;
import com.javamart.pricing.PricingEngine;
import com.javamart.service.Inventory;

import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/** Console UI for the JavaMart shopping cart simulation. */
public class Main {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Inventory inventory = new Inventory();
    private final Cart cart = new Cart();
    private final OrderService orderService = new OrderService();
    private final Map<String, Coupon> coupons = new LinkedHashMap<>();
    private final WalletPayment wallet = new WalletPayment("500.00");
    private final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        new Main().run();
    }

    public Main() { seedData(); }

    private void seedData() {
        inventory.add(new Product("E101", "Wireless Headphones", Category.ELECTRONICS, "59.99", 10));
        inventory.add(new Product("E102", "USB-C Charger 65W", Category.ELECTRONICS, "29.50", 25));
        inventory.add(new Product("E103", "Mechanical Keyboard", Category.ELECTRONICS, "89.00", 5));
        inventory.add(new Product("C201", "Cotton T-Shirt", Category.CLOTHING, "14.99", 50));
        inventory.add(new Product("C202", "Denim Jeans", Category.CLOTHING, "39.95", 20));
        inventory.add(new Product("B301", "Effective Java", Category.BOOKS, "45.00", 8));
        inventory.add(new Product("B302", "Clean Code", Category.BOOKS, "37.49", 3));
        inventory.add(new Product("G401", "Organic Coffee 1kg", Category.GROCERY, "18.75", 30));
        inventory.add(new Product("H501", "Desk Lamp", Category.HOME, "24.99", 12));

        addCoupon(new PercentCoupon("SAVE10", 10, "50"));
        addCoupon(new FlatCoupon("FLAT20", "20", "150"));
        addCoupon(new CategoryCoupon("BOOKS25", Category.BOOKS, 25));
    }

    private void addCoupon(Coupon c) { coupons.put(c.getCode(), c); }

    void run() {
        System.out.println("=============================================");
        System.out.println("     Welcome to JavaMart - Shopping Cart     ");
        System.out.println("=============================================");
        while (true) {
            printMenu();
            String choice = prompt("Choose an option: ");
            if (choice == null) { System.out.println("\nInput closed. Goodbye!"); return; }
            try {
                switch (choice) {
                    case "1": listProducts(inventory.all()); break;
                    case "2": searchProducts(); break;
                    case "3": addToCart(); break;
                    case "4": viewCart(); break;
                    case "5": updateCart(); break;
                    case "6": removeFromCart(); break;
                    case "7": applyCoupon(); break;
                    case "8": checkout(); break;
                    case "9": showOrders(); break;
                    case "0": System.out.println("Thanks for shopping at JavaMart. Goodbye!"); return;
                    default: System.out.println("Invalid option. Try again.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("!! " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n---------------- MAIN MENU ----------------  [Cart: "
                + cart.totalUnits() + " item(s), $" + cart.subtotal() + "]");
        System.out.println(" 1. View all products     6. Remove item from cart");
        System.out.println(" 2. Search products       7. Apply coupon");
        System.out.println(" 3. Add item to cart      8. Checkout");
        System.out.println(" 4. View cart             9. Order history");
        System.out.println(" 5. Update item quantity  0. Exit");
    }

    private String prompt(String msg) {
        System.out.print(msg);
        if (!in.hasNextLine()) return null;
        return in.nextLine().trim();
    }

    private String promptRequired(String msg) {
        String s = prompt(msg);
        if (s == null) throw new IllegalStateException("Input closed.");
        return s;
    }

    private int promptInt(String msg) {
        String s = promptRequired(msg);
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + s + "' is not a valid number.");
        }
    }

    private void listProducts(Collection<Product> list) {
        if (list.isEmpty()) { System.out.println("No products found."); return; }
        System.out.printf("%n%-6s %-24s %-12s %10s %7s%n", "ID", "Name", "Category", "Price", "Stock");
        System.out.println("-".repeat(63));
        for (Product p : list) {
            System.out.printf("%-6s %-24s %-12s %10s %7s%n", p.getId(), p.getName(), p.getCategory(),
                    "$" + p.getPrice(), p.getStock() == 0 ? "SOLD" : String.valueOf(p.getStock()));
        }
    }

    private void searchProducts() {
        String k = promptRequired("Enter keyword or category: ");
        if (k.isEmpty()) throw new IllegalArgumentException("Keyword cannot be empty.");
        listProducts(inventory.search(k));
    }

    private void addToCart() {
        String id = promptRequired("Product ID: ");
        Product p = inventory.find(id)
                .orElseThrow(() -> new IllegalArgumentException("No product with ID '" + id + "'."));
        int qty = promptInt("Quantity: ");
        cart.add(p, qty);
        System.out.println("Added " + qty + " x " + p.getName() + " to cart.");
    }

    private void viewCart() {
        if (cart.isEmpty()) { System.out.println("Your cart is empty."); return; }
        System.out.printf("%n%-6s %-24s %10s %5s %11s%n", "ID", "Item", "Price", "Qty", "Total");
        System.out.println("-".repeat(60));
        for (CartItem i : cart.getItems()) {
            Product p = i.getProduct();
            System.out.printf("%-6s %-24s %10s %5d %11s%n", p.getId(), p.getName(),
                    "$" + p.getPrice(), i.getQuantity(), "$" + i.lineTotal());
        }
        printBreakdown(PricingEngine.calculate(cart));
    }

    private void printBreakdown(PriceBreakdown b) {
        System.out.println("-".repeat(60));
        System.out.printf("%-46s %13s%n", "Subtotal:", "$" + b.subtotal);
        Coupon c = cart.getCoupon();
        if (c != null) {
            String label = c.isEligible(cart) ? "Coupon " + c.getCode() + ":"
                    : "Coupon " + c.getCode() + " (not eligible yet):";
            System.out.printf("%-46s %13s%n", label, "-$" + b.discount);
        }
        System.out.printf("%-46s %13s%n", "Tax (8%):", "$" + b.tax);
        System.out.printf("%-46s %13s%n",
                "Shipping" + (b.shipping.signum() == 0 ? " (FREE over $100):" : ":"), "$" + b.shipping);
        System.out.printf("%-46s %13s%n", "TOTAL:", "$" + b.total);
    }

    private void updateCart() {
        if (cart.isEmpty()) { System.out.println("Your cart is empty."); return; }
        String id = promptRequired("Product ID to update: ");
        int qty = promptInt("New quantity (0 removes): ");
        cart.updateQuantity(id, qty);
        System.out.println("Cart updated.");
    }

    private void removeFromCart() {
        if (cart.isEmpty()) { System.out.println("Your cart is empty."); return; }
        cart.remove(promptRequired("Product ID to remove: "));
        System.out.println("Item removed.");
    }

    private void applyCoupon() {
        System.out.println("Available coupons:");
        for (Coupon c : coupons.values()) System.out.println("  " + c.getCode() + " - " + c.describe());
        String code = promptRequired("Enter coupon code: ");
        Coupon c = coupons.get(code.toUpperCase());
        if (c == null) throw new IllegalArgumentException("Invalid coupon code.");
        cart.setCoupon(c);
        if (c.isEligible(cart))
            System.out.println("Coupon applied! You save $" + c.discount(cart) + ".");
        else
            System.out.println("Coupon saved, but your cart doesn't qualify yet (" + c.describe() + ").");
    }

    private void checkout() {
        if (cart.isEmpty()) { System.out.println("Your cart is empty."); return; }
        viewCart();
        System.out.println("\nPayment methods: 1) Card  2) " + wallet.name() + "  3) Cash on Delivery");
        PaymentMethod method;
        switch (promptRequired("Select payment: ")) {
            case "1": method = new CardPayment(promptRequired("Card number: ")); break;
            case "2": method = wallet; break;
            case "3": method = new CashOnDelivery(); break;
            default: throw new IllegalArgumentException("Invalid payment option.");
        }
        Order o = orderService.checkout(cart, method);
        System.out.println("\n*** Order #" + o.getOrderId() + " placed successfully! ***");
        System.out.println("Paid $" + o.getPrice().total + " via " + o.getPayment());
    }

    private void showOrders() {
        List<Order> orders = orderService.getHistory();
        if (orders.isEmpty()) { System.out.println("No orders yet."); return; }
        for (Order o : orders) {
            PriceBreakdown p = o.getPrice();
            System.out.println("\nOrder #" + o.getOrderId() + "  |  " + o.getPlacedAt().format(FMT)
                    + "  |  " + o.getPayment());
            for (String line : o.getLines()) System.out.println("   " + line);
            System.out.println("   Discount: -$" + p.discount + "  Tax: $" + p.tax
                    + "  Shipping: $" + p.shipping + "  TOTAL: $" + p.total);
        }
    }
}
