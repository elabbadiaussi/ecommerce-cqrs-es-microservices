package ma.enset.inventoryservice.query.handlers;

import ma.enset.inventoryservice.commonapi.queries.GetAllCategoriesQuery;
import ma.enset.inventoryservice.commonapi.queries.GetAllProductsQuery;
import ma.enset.inventoryservice.commonapi.queries.GetProductByIdQuery;
import ma.enset.inventoryservice.commonapi.queries.GetProductsByCategoryQuery;
import ma.enset.inventoryservice.query.entities.Category;
import ma.enset.inventoryservice.query.entities.Product;
import ma.enset.inventoryservice.query.repositories.CategoryRepository;
import ma.enset.inventoryservice.query.repositories.ProductRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InventoryQueryHandler {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public InventoryQueryHandler(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @QueryHandler
    public List<Category> on(GetAllCategoriesQuery q) {
        return categoryRepository.findByNameContainingIgnoreCase(q.keyword() == null ? "" : q.keyword());
    }

    @QueryHandler
    public List<Product> on(GetAllProductsQuery q) {
        return productRepository.findByNameContainingIgnoreCase(q.keyword() == null ? "" : q.keyword());
    }

    @QueryHandler
    public Product on(GetProductByIdQuery q) {
        return productRepository.findById(q.id())
                .orElseThrow(() -> new RuntimeException("Produit introuvable : " + q.id()));
    }

    @QueryHandler
    public List<Product> on(GetProductsByCategoryQuery q) {
        return productRepository.findByCategoryId(q.categoryId());
    }
}
