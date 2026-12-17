package bookshop;

import bookshop.model.*;
import java.util.ArrayList;
import java.util.List;

public class TestModels {

    public static void main(String[] args) {

        System.out.println("--- Testing simple model classes ---");
        Category fiction = new Category("Fiction");
        System.out.println(fiction);

        Supplier supplier = new Supplier("Vijitha Yapa Publications", "0112345678",
                "[email protected]", "Colombo 03");
        System.out.println(supplier);

        Customer customer = new Customer("Sanduni Rathnayake", "0771234567",
                "[email protected]", "Kandy");
        System.out.println(customer);

        System.out.println("\n--- Testing Book with validation ---");
        Book book = new Book("978-0099", "Test Driven Java", "Kasun Silva", 1, 1, 1500.00, 10);
        System.out.println(book);

        try {
            book.setPrice(-500); // should be rejected
        } catch (IllegalArgumentException e) {
            System.out.println("Validation works! Rejected negative price: " + e.getMessage());
        }

        System.out.println("\n--- Testing Inheritance & Polymorphism (Admin vs Staff) ---");
        List<User> users = new ArrayList<>();
        users.add(new Admin("admin", "admin123", "Kamal Perera"));
        users.add(new Staff("staff1", "staff123", "Nimali Silva"));

        for (User u : users) {
            System.out.println(u + " -> Can manage books? " + u.canManageBooks());
        }

        System.out.println("\n--- Testing SaleItem calculated subtotal ---");
        SaleItem item = new SaleItem(1, 1, 3, 500.00);
        System.out.println(item);
    }
}