package ma.enset.orderservice.command.aggregates;

import ma.enset.orderservice.commonapi.commands.ChangeOrderStatusCommand;
import ma.enset.orderservice.commonapi.commands.CreateOrderCommand;
import ma.enset.orderservice.commonapi.dtos.OrderLineDTO;
import ma.enset.orderservice.commonapi.enums.OrderStatus;
import ma.enset.orderservice.commonapi.events.OrderCreatedEvent;
import ma.enset.orderservice.commonapi.events.OrderStatusChangedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Aggregate
public class OrderAggregate {

    @AggregateIdentifier
    private String orderId;
    private OrderStatus status;

    public OrderAggregate() {
    }

    @CommandHandler
    public OrderAggregate(CreateOrderCommand cmd) {
        if (cmd.customerId() == null || cmd.customerId().isBlank())
            throw new IllegalArgumentException("Le client est obligatoire");
        if (cmd.lines() == null || cmd.lines().isEmpty())
            throw new IllegalArgumentException("Une commande doit contenir au moins une ligne");
        LocalDate delivery = LocalDate.parse(cmd.deliveryDate());
        if (delivery.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("La date de livraison doit être dans le futur");

        double total = 0;
        var lines = new java.util.ArrayList<OrderLineDTO>();
        for (OrderLineDTO l : cmd.lines()) {
            if (l.quantity() <= 0) throw new IllegalArgumentException("Quantité invalide");
            if (l.unitPrice() <= 0) throw new IllegalArgumentException("Prix unitaire invalide");
            if (l.discount() < 0 || l.discount() > 100) throw new IllegalArgumentException("Remise entre 0 et 100 %");
            String lineId = l.id() == null ? UUID.randomUUID().toString() : l.id();
            lines.add(new OrderLineDTO(lineId, l.productId(), l.quantity(), l.unitPrice(), l.discount()));
            total += l.quantity() * l.unitPrice() * (1 - l.discount() / 100);
        }
        total = Math.round(total * 100.0) / 100.0;

        AggregateLifecycle.apply(new OrderCreatedEvent(cmd.id(), cmd.customerId(),
                LocalDateTime.now().toString(), cmd.deliveryDate(), cmd.deliveryAddress(),
                OrderStatus.CREEE, total, lines));
    }

    @CommandHandler
    public void handle(ChangeOrderStatusCommand cmd) {
        if (cmd.status() == null || !status.canMoveTo(cmd.status()))
            throw new IllegalStateException("Transition interdite : " + status + " -> " + cmd.status());
        AggregateLifecycle.apply(new OrderStatusChangedEvent(cmd.id(), cmd.status()));
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent e) {
        this.orderId = e.id();
        this.status = e.status();
    }

    @EventSourcingHandler
    public void on(OrderStatusChangedEvent e) {
        this.status = e.status();
    }
}
