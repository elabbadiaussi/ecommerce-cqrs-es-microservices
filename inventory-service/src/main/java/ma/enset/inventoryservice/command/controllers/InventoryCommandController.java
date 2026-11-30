package ma.enset.inventoryservice.command.controllers;

import ma.enset.inventoryservice.commonapi.commands.*;
import ma.enset.inventoryservice.commonapi.dtos.CategoryRequestDTO;
import ma.enset.inventoryservice.commonapi.dtos.ProductRequestDTO;
import ma.enset.inventoryservice.commonapi.enums.ProductStatus;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands")
public class InventoryCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public InventoryCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    // ----- Catégories -----
    @PostMapping("/categories")
    public CompletableFuture<String> createCategory(@RequestBody CategoryRequestDTO req) {
        return commandGateway.send(new CreateCategoryCommand(UUID.randomUUID().toString(),
                req.name(), req.description()));
    }

    @PutMapping("/categories/{id}")
    public CompletableFuture<String> updateCategory(@PathVariable String id, @RequestBody CategoryRequestDTO req) {
        return commandGateway.send(new UpdateCategoryCommand(id, req.name(), req.description()))
                .thenApply(r -> id);
    }

    // ----- Produits -----
    @PostMapping("/products")
    public CompletableFuture<String> createProduct(@RequestBody ProductRequestDTO req) {
        return commandGateway.send(new CreateProductCommand(UUID.randomUUID().toString(),
                req.name(), req.price(), req.quantity(), req.categoryId()));
    }

    @PutMapping("/products/{id}/stock")
    public CompletableFuture<String> updateStock(@PathVariable String id, @RequestParam int quantity) {
        return commandGateway.send(new UpdateProductStockCommand(id, quantity)).thenApply(r -> id);
    }

    @PutMapping("/products/{id}/status")
    public CompletableFuture<String> changeStatus(@PathVariable String id, @RequestParam ProductStatus status) {
        return commandGateway.send(new ChangeProductStatusCommand(id, status)).thenApply(r -> id);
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
