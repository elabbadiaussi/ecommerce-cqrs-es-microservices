package ma.enset.inventoryservice.commonapi.events;

import ma.enset.inventoryservice.commonapi.enums.ProductStatus;

public record ProductCreatedEvent(String id, String name, double price, int quantity,
                                  String categoryId, ProductStatus status) {
}
