package ma.enset.orderservice.command.controllers;

import ma.enset.orderservice.commonapi.commands.ChangeOrderStatusCommand;
import ma.enset.orderservice.commonapi.commands.CreateOrderCommand;
import ma.enset.orderservice.commonapi.dtos.OrderRequestDTO;
import ma.enset.orderservice.commonapi.enums.OrderStatus;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/orders")
public class OrderCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public OrderCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    public CompletableFuture<String> create(@RequestBody OrderRequestDTO req) {
        return commandGateway.send(new CreateOrderCommand(UUID.randomUUID().toString(),
                req.customerId(), req.deliveryDate(), req.deliveryAddress(), req.lines()));
    }

    @PutMapping("/{id}/status")
    public CompletableFuture<String> changeStatus(@PathVariable String id, @RequestParam OrderStatus status) {
        return commandGateway.send(new ChangeOrderStatusCommand(id, status)).thenApply(r -> id);
    }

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
