package ma.enset.customerservice.command.aggregates;

import ma.enset.customerservice.commonapi.commands.CreateCustomerCommand;
import ma.enset.customerservice.commonapi.commands.DeleteCustomerCommand;
import ma.enset.customerservice.commonapi.commands.UpdateCustomerCommand;
import ma.enset.customerservice.commonapi.events.CustomerCreatedEvent;
import ma.enset.customerservice.commonapi.events.CustomerDeletedEvent;
import ma.enset.customerservice.commonapi.events.CustomerUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class CustomerAggregate {

    @AggregateIdentifier
    private String customerId;
    private String name;
    private String address;
    private String email;
    private String phone;

    // Requis par Axon pour reconstruire l'agrégat à partir des événements
    public CustomerAggregate() {
    }

    // ===== Décision (Command Handlers) =====

    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand cmd) {
        validate(cmd.name(), cmd.email());
        AggregateLifecycle.apply(new CustomerCreatedEvent(
                cmd.id(), cmd.name(), cmd.address(), cmd.email(), cmd.phone()));
    }

    @CommandHandler
    public void handle(UpdateCustomerCommand cmd) {
        validate(cmd.name(), cmd.email());
        AggregateLifecycle.apply(new CustomerUpdatedEvent(
                cmd.id(), cmd.name(), cmd.address(), cmd.email(), cmd.phone()));
    }

    @CommandHandler
    public void handle(DeleteCustomerCommand cmd) {
        AggregateLifecycle.apply(new CustomerDeletedEvent(cmd.id()));
    }

    // ===== Évolution de l'état (Event Sourcing Handlers) =====

    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        this.customerId = event.id();
        this.name = event.name();
        this.address = event.address();
        this.email = event.email();
        this.phone = event.phone();
    }

    @EventSourcingHandler
    public void on(CustomerUpdatedEvent event) {
        this.name = event.name();
        this.address = event.address();
        this.email = event.email();
        this.phone = event.phone();
    }

    @EventSourcingHandler
    public void on(CustomerDeletedEvent event) {
        AggregateLifecycle.markDeleted();
    }

    private static void validate(String name, String email) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Le nom du client est obligatoire");
        if (email == null || !email.contains("@"))
            throw new IllegalArgumentException("Adresse email invalide");
    }
}
