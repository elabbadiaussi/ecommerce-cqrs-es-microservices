package ma.enset.customerservice.query.controllers;

import ma.enset.customerservice.commonapi.queries.GetAllCustomersQuery;
import ma.enset.customerservice.commonapi.queries.GetCustomerByIdQuery;
import ma.enset.customerservice.query.entities.Customer;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries/customers")
public class CustomerQueryController {

    private final QueryGateway queryGateway;

    public CustomerQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public CompletableFuture<List<Customer>> all(@RequestParam(defaultValue = "") String keyword) {
        return queryGateway.query(new GetAllCustomersQuery(keyword),
                ResponseTypes.multipleInstancesOf(Customer.class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Customer> byId(@PathVariable String id) {
        return queryGateway.query(new GetCustomerByIdQuery(id),
                ResponseTypes.instanceOf(Customer.class));
    }
}
