package ma.enset.orderservice.commonapi.commands;

import ma.enset.orderservice.commonapi.dtos.OrderLineDTO;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.List;

public record CreateOrderCommand(@TargetAggregateIdentifier String id, String customerId, String deliveryDate,
                                 String deliveryAddress, List<OrderLineDTO> lines) {
}
