package ma.enset.customerservice.query.handlers;

import ma.enset.customerservice.commonapi.queries.GetAllCustomersQuery;
import ma.enset.customerservice.commonapi.queries.GetCustomerByIdQuery;
import ma.enset.customerservice.query.entities.Customer;
import ma.enset.customerservice.query.repositories.CustomerRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomerQueryHandler {

    private final CustomerRepository repository;

    public CustomerQueryHandler(CustomerRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public List<Customer> on(GetAllCustomersQuery query) {
        String kw = query.keyword() == null ? "" : query.keyword();
        return repository.findByNameContainingIgnoreCase(kw);
    }

    @QueryHandler
    public Customer on(GetCustomerByIdQuery query) {
        return repository.findById(query.id())
                .orElseThrow(() -> new RuntimeException("Client introuvable : " + query.id()));
    }
}
