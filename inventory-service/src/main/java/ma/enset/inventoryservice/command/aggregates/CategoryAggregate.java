package ma.enset.inventoryservice.command.aggregates;

import ma.enset.inventoryservice.commonapi.commands.CreateCategoryCommand;
import ma.enset.inventoryservice.commonapi.commands.UpdateCategoryCommand;
import ma.enset.inventoryservice.commonapi.events.CategoryCreatedEvent;
import ma.enset.inventoryservice.commonapi.events.CategoryUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class CategoryAggregate {

    @AggregateIdentifier
    private String categoryId;
    private String name;
    private String description;

    public CategoryAggregate() {
    }

    @CommandHandler
    public CategoryAggregate(CreateCategoryCommand cmd) {
        if (cmd.name() == null || cmd.name().isBlank())
            throw new IllegalArgumentException("Le nom de la catégorie est obligatoire");
        AggregateLifecycle.apply(new CategoryCreatedEvent(cmd.id(), cmd.name(), cmd.description()));
    }

    @CommandHandler
    public void handle(UpdateCategoryCommand cmd) {
        if (cmd.name() == null || cmd.name().isBlank())
            throw new IllegalArgumentException("Le nom de la catégorie est obligatoire");
        AggregateLifecycle.apply(new CategoryUpdatedEvent(cmd.id(), cmd.name(), cmd.description()));
    }

    @EventSourcingHandler
    public void on(CategoryCreatedEvent e) {
        this.categoryId = e.id();
        this.name = e.name();
        this.description = e.description();
    }

    @EventSourcingHandler
    public void on(CategoryUpdatedEvent e) {
        this.name = e.name();
        this.description = e.description();
    }
}
