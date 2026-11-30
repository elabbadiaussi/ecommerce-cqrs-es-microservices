package ma.enset.inventoryservice.commonapi.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateProductStockCommand(@TargetAggregateIdentifier String id, int quantity) {
}
