package ma.enset.customerservice.query.handlers;

import ma.enset.customerservice.commonapi.events.CustomerCreatedEvent;
import ma.enset.customerservice.commonapi.events.CustomerDeletedEvent;
import ma.enset.customerservice.commonapi.events.CustomerUpdatedEvent;
import ma.enset.customerservice.query.entities.Customer;
import ma.enset.customerservice.query.repositories.CustomerRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Projection : met à jour la base de lecture (MySQL) à partir des événements */
@Component
@Transactional
public class CustomerEventHandler {

    private final CustomerRepository repository;

    public CustomerEventHandler(CustomerRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(CustomerCreatedEvent e) {
        repository.save(new Customer(e.id(), e.name(), e.address(), e.email(), e.phone()));
    }

    @EventHandler
    public void on(CustomerUpdatedEvent e) {
        repository.findById(e.id()).ifPresent(c -> {
            c.setName(e.name());
            c.setAddress(e.address());
            c.setEmail(e.email());
            c.setPhone(e.phone());
            repository.save(c);
        });
    }

    @EventHandler
    public void on(CustomerDeletedEvent e) {
        repository.deleteById(e.id());
    }
}
