package ma.enset.customerservice.command.controllers;

import ma.enset.customerservice.commonapi.commands.CreateCustomerCommand;
import ma.enset.customerservice.commonapi.commands.DeleteCustomerCommand;
import ma.enset.customerservice.commonapi.commands.UpdateCustomerCommand;
import ma.enset.customerservice.commonapi.dtos.CustomerRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/customers")
public class CustomerCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public CustomerCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    public CompletableFuture<String> create(@RequestBody CustomerRequestDTO request) {
        return commandGateway.send(new CreateCustomerCommand(
                UUID.randomUUID().toString(),
                request.name(), request.address(), request.email(), request.phone()));
    }

    @PutMapping("/{id}")
    public CompletableFuture<String> update(@PathVariable String id, @RequestBody CustomerRequestDTO request) {
        return commandGateway.send(new UpdateCustomerCommand(
                id, request.name(), request.address(), request.email(), request.phone()))
                .thenApply(r -> id);
    }

    @DeleteMapping("/{id}")
    public CompletableFuture<String> delete(@PathVariable String id) {
        return commandGateway.send(new DeleteCustomerCommand(id)).thenApply(r -> id);
    }

    /** Consulter l'Event Store (Axon Server) : historique complet d'un client */
    @GetMapping("/eventStore/{id}")
    public List<Map<String, Object>> eventStore(@PathVariable String id) {
        return eventStore.readEvents(id).asStream()
                .map(e -> Map.<String, Object>of(
                        "sequence", e.getSequenceNumber(),
                        "type", e.getPayloadType().getSimpleName(),
                        "timestamp", e.getTimestamp().toString(),
                        "payload", e.getPayload()))
                .toList();
    }
}
