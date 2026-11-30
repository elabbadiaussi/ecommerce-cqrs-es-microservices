package ma.enset.inventoryservice.query.controllers;

import ma.enset.inventoryservice.commonapi.queries.GetAllCategoriesQuery;
import ma.enset.inventoryservice.commonapi.queries.GetAllProductsQuery;
import ma.enset.inventoryservice.commonapi.queries.GetProductByIdQuery;
import ma.enset.inventoryservice.commonapi.queries.GetProductsByCategoryQuery;
import ma.enset.inventoryservice.query.entities.Category;
import ma.enset.inventoryservice.query.entities.Product;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries")
public class InventoryQueryController {

    private final QueryGateway queryGateway;

    public InventoryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/categories")
    public CompletableFuture<List<Category>> categories(@RequestParam(defaultValue = "") String keyword) {
        return queryGateway.query(new GetAllCategoriesQuery(keyword), ResponseTypes.multipleInstancesOf(Category.class));
    }

    @GetMapping("/categories/{id}/products")
    public CompletableFuture<List<Product>> productsByCategory(@PathVariable String id) {
        return queryGateway.query(new GetProductsByCategoryQuery(id), ResponseTypes.multipleInstancesOf(Product.class));
    }

    @GetMapping("/products")
    public CompletableFuture<List<Product>> products(@RequestParam(defaultValue = "") String keyword) {
        return queryGateway.query(new GetAllProductsQuery(keyword), ResponseTypes.multipleInstancesOf(Product.class));
    }

    @GetMapping("/products/{id}")
    public CompletableFuture<Product> product(@PathVariable String id) {
        return queryGateway.query(new GetProductByIdQuery(id), ResponseTypes.instanceOf(Product.class));
    }
}
