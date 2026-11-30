package ma.enset.orderservice.query.repositories;

import ma.enset.orderservice.commonapi.enums.OrderStatus;
import ma.enset.orderservice.query.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, String> {
    List<Order> findByStatus(OrderStatus status);
    List<Order> findByCustomerId(String customerId);
}
