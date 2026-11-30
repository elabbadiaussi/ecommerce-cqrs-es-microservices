package ma.enset.inventoryservice.query.handlers;

import ma.enset.inventoryservice.commonapi.events.*;
import ma.enset.inventoryservice.query.entities.Category;
import ma.enset.inventoryservice.query.entities.Product;
import ma.enset.inventoryservice.query.repositories.CategoryRepository;
import ma.enset.inventoryservice.query.repositories.ProductRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Projection : met à jour la base de lecture (MySQL) à partir des événements */
@Component
@Transactional
public class InventoryEventHandler {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public InventoryEventHandler(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @EventHandler
    public void on(CategoryCreatedEvent e) {
        categoryRepository.save(new Category(e.id(), e.name(), e.description()));
    }

    @EventHandler
    public void on(CategoryUpdatedEvent e) {
        categoryRepository.findById(e.id()).ifPresent(c -> {
            c.setName(e.name());
            c.setDescription(e.description());
            categoryRepository.save(c);
        });
    }

    @EventHandler
    public void on(ProductCreatedEvent e) {
        Product p = new Product();
        p.setId(e.id());
        p.setName(e.name());
        p.setPrice(e.price());
        p.setQuantity(e.quantity());
        p.setStatus(e.status());
        if (e.categoryId() != null)
            categoryRepository.findById(e.categoryId()).ifPresent(p::setCategory);
        productRepository.save(p);
    }

    @EventHandler
    public void on(ProductStockUpdatedEvent e) {
        productRepository.findById(e.id()).ifPresent(p -> {
            p.setQuantity(e.quantity());
            p.setStatus(e.status());
            productRepository.save(p);
        });
    }

    @EventHandler
    public void on(ProductStatusChangedEvent e) {
        productRepository.findById(e.id()).ifPresent(p -> {
            p.setStatus(e.status());
            productRepository.save(p);
        });
    }
}
