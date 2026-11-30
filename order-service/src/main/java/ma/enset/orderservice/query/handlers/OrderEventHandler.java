package ma.enset.orderservice.query.handlers;

import ma.enset.orderservice.commonapi.dtos.OrderLineDTO;
import ma.enset.orderservice.commonapi.events.OrderCreatedEvent;
import ma.enset.orderservice.commonapi.events.OrderStatusChangedEvent;
import ma.enset.orderservice.kafka.OrderKafkaPublisher;
import ma.enset.orderservice.query.entities.Order;
import ma.enset.orderservice.query.entities.OrderLine;
import ma.enset.orderservice.query.repositories.OrderRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Projection MySQL + publication Kafka */
@Component
@Transactional
public class OrderEventHandler {

    private final OrderRepository repository;
    private final OrderKafkaPublisher publisher;

    public OrderEventHandler(OrderRepository repository, OrderKafkaPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @EventHandler
    public void on(OrderCreatedEvent e) {
        Order order = new Order();
        order.setId(e.id());
        order.setCustomerId(e.customerId());
        order.setOrderDate(e.orderDate());
        order.setDeliveryDate(e.deliveryDate());
        order.setDeliveryAddress(e.deliveryAddress());
        order.setStatus(e.status());
        order.setTotal(e.total());
        for (OrderLineDTO dto : e.lines()) {
            OrderLine line = new OrderLine();
            line.setId(dto.id());
            line.setProductId(dto.productId());
            line.setQuantity(dto.quantity());
            line.setUnitPrice(dto.unitPrice());
            line.setDiscount(dto.discount());
            line.setOrder(order);
            order.getLines().add(line);
        }
        repository.save(order);
        publisher.publish(e);
    }

    @EventHandler
    public void on(OrderStatusChangedEvent e) {
        repository.findById(e.id()).ifPresent(o -> {
            o.setStatus(e.status());
            repository.save(o);
        });
    }
}
