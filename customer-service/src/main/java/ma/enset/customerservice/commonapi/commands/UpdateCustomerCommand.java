package ma.enset.customerservice.commonapi.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateCustomerCommand(
        @TargetAggregateIdentifier String id,
        String name,
        String address,
        String email,
        String phone) {
}
