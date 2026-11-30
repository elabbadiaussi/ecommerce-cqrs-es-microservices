package ma.enset.inventoryservice.commonapi.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateCategoryCommand(@TargetAggregateIdentifier String id, String name, String description) {
}
