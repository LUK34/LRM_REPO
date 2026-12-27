package kw.kng.shopDummy.dto;

import java.time.LocalDate;

/**
 * One customer order. deliveredOn is null until the order arrives.
 */
public record OrderRecord(
        String id,
        String customerId,
        String product,
        double price,
        String status,
        LocalDate deliveredOn
) {
}
