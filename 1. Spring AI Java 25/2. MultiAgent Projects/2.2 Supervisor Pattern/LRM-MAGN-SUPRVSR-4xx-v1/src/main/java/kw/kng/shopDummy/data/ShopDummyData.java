package kw.kng.shopDummy.data;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import kw.kng.shopDummy.dto.*;

/**
 * A tiny in-memory shop, shared by every build in this course.
 * <p>
 * Delivery dates are relative to today, so the return-window examples
 * give the same answer whenever you run them.
 */
@Component
public class ShopDummyData 
{
		//Dummy Data here.

    private final List<CustomerRecord> customers = List.of(
            new CustomerRecord("C-1", "Ava Patel", "ava@example.com", true),
            new CustomerRecord("C-2", "Ben Carter", "ben@example.com", false)
    );

    private final List<OrderRecord> orders = List.of(
            new OrderRecord("O-1001", "C-1", "Wireless Headphones", 129.99, "SHIPPED", null),
            new OrderRecord("O-1002", "C-1", "Running Shoes", 89.50, "DELIVERED", LocalDate.now().minusDays(10)),
            new OrderRecord("O-1003", "C-2", "Coffee Maker", 59.00, "DELIVERED", LocalDate.now().minusDays(45)),
            new OrderRecord("O-1004", "C-2", "Yoga Mat", 25.00, "PROCESSING", null),
            new OrderRecord("O-1005", "C-1", "Laptop", 1200.00, "DELIVERED", LocalDate.now().minusDays(5))
    );

    private final List<ProductRecord> products = List.of(
            new ProductRecord("Wireless Headphones", 129.99, 12, 5, "Noise cancelling, 30 hour battery"),
            new ProductRecord("Running Shoes", 89.50, 0, 2, "Lightweight road running shoes"),
            new ProductRecord("Coffee Maker", 59.00, 5, 2, "12 cup drip coffee maker with timer"),
            new ProductRecord("Yoga Mat", 25.00, 40, 10, "6mm non-slip mat"),
            new ProductRecord("Laptop", 1200.00, 3, 1, "14 inch, 16GB RAM, 512GB SSD")
    );

    public Optional<CustomerRecord> findCustomer(String customerId) 
    {
        return customers.stream()
                		.filter(customer -> customer.id().equalsIgnoreCase(customerId.trim()))
                		.findFirst();
    }

    public Optional<OrderRecord> findOrder(String orderId) 
    {
        return orders.stream()
                	 .filter(order -> order.id().equalsIgnoreCase(orderId.trim()))
                	 .findFirst();
    }

    public Optional<ProductRecord> findProduct(String name) 
    {
        String search = name.trim().toLowerCase();
        return products.stream()
                	   .filter(product -> product.name().toLowerCase().contains(search))
                	   .findFirst();
    }
}
