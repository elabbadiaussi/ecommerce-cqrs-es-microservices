package ma.enset.orderservice.commonapi.commands;

import ma.enset.orderservice.commonapi.enums.OrderStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ChangeOrderStatusCommand(@TargetAggregateIdentifier String id, OrderStatus status) {
}
