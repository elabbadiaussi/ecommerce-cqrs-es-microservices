package ma.enset.orderservice.commonapi.dtos;

import java.util.List;

/** deliveryDate au format yyyy-MM-dd */
public record OrderRequestDTO(String customerId, String deliveryDate, String deliveryAddress,
                              List<OrderLineDTO> lines) {
}
