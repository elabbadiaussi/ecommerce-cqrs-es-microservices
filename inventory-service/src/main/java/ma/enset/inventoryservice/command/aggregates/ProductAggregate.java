package ma.enset.inventoryservice.command.aggregates;

import ma.enset.inventoryservice.commonapi.commands.ChangeProductStatusCommand;
import ma.enset.inventoryservice.commonapi.commands.CreateProductCommand;
import ma.enset.inventoryservice.commonapi.commands.UpdateProductStockCommand;
import ma.enset.inventoryservice.commonapi.enums.ProductStatus;
import ma.enset.inventoryservice.commonapi.events.ProductCreatedEvent;
import ma.enset.inventoryservice.commonapi.events.ProductStatusChangedEvent;
import ma.enset.inventoryservice.commonapi.events.ProductStockUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class ProductAggregate {

    @AggregateIdentifier
    private String productId;
    private double price;
    private int quantity;
    private ProductStatus status;

    public ProductAggregate() {
    }

    @CommandHandler
    public ProductAggregate(CreateProductCommand cmd) {
        if (cmd.name() == null || cmd.name().isBlank())
            throw new IllegalArgumentException("Le nom du produit est obligatoire");
        if (cmd.price() <= 0)
            throw new IllegalArgumentException("Le prix doit être positif");
        if (cmd.quantity() < 0)
            throw new IllegalArgumentException("La quantité ne peut pas être négative");
        ProductStatus initial = cmd.quantity() > 0 ? ProductStatus.DISPONIBLE : ProductStatus.RUPTURE;
        AggregateLifecycle.apply(new ProductCreatedEvent(
                cmd.id(), cmd.name(), cmd.price(), cmd.quantity(), cmd.categoryId(), initial));
    }

    @CommandHandler
    public void handle(UpdateProductStockCommand cmd) {
        if (status == ProductStatus.ABANDON)
            throw new IllegalStateException("Produit abandonné : stock non modifiable");
        if (cmd.quantity() < 0)
            throw new IllegalArgumentException("La quantité ne peut pas être négative");
        ProductStatus newStatus = status;
        if (cmd.quantity() == 0) newStatus = ProductStatus.RUPTURE;
        else if (status == ProductStatus.RUPTURE) newStatus = ProductStatus.DISPONIBLE;
        AggregateLifecycle.apply(new ProductStockUpdatedEvent(cmd.id(), cmd.quantity(), newStatus));
    }

    @CommandHandler
    public void handle(ChangeProductStatusCommand cmd) {
        if (cmd.status() == null)
            throw new IllegalArgumentException("Statut obligatoire");
        if (cmd.status() == status)
            throw new IllegalStateException("Le produit a déjà le statut " + status);
        if (status == ProductStatus.ABANDON)
            throw new IllegalStateException("Un produit abandonné ne peut plus changer de statut");
        AggregateLifecycle.apply(new ProductStatusChangedEvent(cmd.id(), cmd.status()));
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent e) {
        this.productId = e.id();
        this.price = e.price();
        this.quantity = e.quantity();
        this.status = e.status();
    }

    @EventSourcingHandler
    public void on(ProductStockUpdatedEvent e) {
        this.quantity = e.quantity();
        this.status = e.status();
    }

    @EventSourcingHandler
    public void on(ProductStatusChangedEvent e) {
        this.status = e.status();
    }
}
