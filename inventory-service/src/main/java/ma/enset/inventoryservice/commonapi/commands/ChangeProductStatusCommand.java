package ma.enset.inventoryservice.commonapi.commands;

import ma.enset.inventoryservice.commonapi.enums.ProductStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ChangeProductStatusCommand(@TargetAggregateIdentifier String id, ProductStatus status) {
}
