package ma.enset.orderservice.commonapi.events;

import ma.enset.orderservice.commonapi.dtos.OrderLineDTO;
import ma.enset.orderservice.commonapi.enums.OrderStatus;

import java.util.List;

public record OrderCreatedEvent(String id, String customerId, String orderDate, String deliveryDate,
                                String deliveryAddress, OrderStatus status, double total,
                                List<OrderLineDTO> lines) {
}
