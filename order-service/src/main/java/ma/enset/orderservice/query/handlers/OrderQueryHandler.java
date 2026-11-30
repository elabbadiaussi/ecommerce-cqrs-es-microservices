package ma.enset.orderservice.query.handlers;

import ma.enset.orderservice.commonapi.enums.OrderStatus;
import ma.enset.orderservice.commonapi.queries.GetAllOrdersQuery;
import ma.enset.orderservice.commonapi.queries.GetOrderByIdQuery;
import ma.enset.orderservice.commonapi.queries.GetOrdersByCustomerQuery;
import ma.enset.orderservice.query.entities.Order;
import ma.enset.orderservice.query.repositories.OrderRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional(readOnly = true)
public class OrderQueryHandler {

    private final OrderRepository repository;

    public OrderQueryHandler(OrderRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public List<Order> on(GetAllOrdersQuery q) {
        if (q.status() == null || q.status().isBlank()) return repository.findAll();
        return repository.findByStatus(OrderStatus.valueOf(q.status()));
    }

    @QueryHandler
    public Order on(GetOrderByIdQuery q) {
        return repository.findById(q.id())
                .orElseThrow(() -> new RuntimeException("Commande introuvable : " + q.id()));
    }

    @QueryHandler
    public List<Order> on(GetOrdersByCustomerQuery q) {
        return repository.findByCustomerId(q.customerId());
    }
}
