package ma.enset.inventoryservice.commonapi.events;

import ma.enset.inventoryservice.commonapi.enums.ProductStatus;

public record ProductStockUpdatedEvent(String id, int quantity, ProductStatus status) {
}
