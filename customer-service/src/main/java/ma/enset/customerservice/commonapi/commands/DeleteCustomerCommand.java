package ma.enset.customerservice.commonapi.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record DeleteCustomerCommand(@TargetAggregateIdentifier String id) {
}
