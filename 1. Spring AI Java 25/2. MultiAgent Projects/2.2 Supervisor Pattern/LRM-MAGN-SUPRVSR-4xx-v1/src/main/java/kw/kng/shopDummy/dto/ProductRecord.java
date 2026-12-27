package kw.kng.shopDummy.dto;

public record ProductRecord(
        String name,
        double price,
        int inStock,
        int maxPerOrder,
        String description
) {
}
