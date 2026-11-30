package ma.enset.inventoryservice.commonapi.events;

import ma.enset.inventoryservice.commonapi.enums.ProductStatus;

public record ProductStatusChangedEvent(String id, ProductStatus status) {
}
