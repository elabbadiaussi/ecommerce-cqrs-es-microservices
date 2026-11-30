package ma.enset.orderservice.commonapi.events;

import ma.enset.orderservice.commonapi.enums.OrderStatus;

public record OrderStatusChangedEvent(String id, OrderStatus status) {
}
