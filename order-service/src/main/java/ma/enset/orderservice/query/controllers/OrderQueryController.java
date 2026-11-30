package ma.enset.orderservice.query.controllers;

import ma.enset.orderservice.commonapi.queries.GetAllOrdersQuery;
import ma.enset.orderservice.commonapi.queries.GetOrderByIdQuery;
import ma.enset.orderservice.commonapi.queries.GetOrdersByCustomerQuery;
import ma.enset.orderservice.query.entities.Order;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries/orders")
public class OrderQueryController {

    private final QueryGateway queryGateway;

    public OrderQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public CompletableFuture<List<Order>> all(@RequestParam(defaultValue = "") String status) {
        return queryGateway.query(new GetAllOrdersQuery(status), ResponseTypes.multipleInstancesOf(Order.class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Order> byId(@PathVariable String id) {
        return queryGateway.query(new GetOrderByIdQuery(id), ResponseTypes.instanceOf(Order.class));
    }

    @GetMapping("/customer/{customerId}")
    public CompletableFuture<List<Order>> byCustomer(@PathVariable String customerId) {
        return queryGateway.query(new GetOrdersByCustomerQuery(customerId), ResponseTypes.multipleInstancesOf(Order.class));
    }
}
