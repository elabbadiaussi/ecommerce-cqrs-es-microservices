package ma.enset.orderservice.commonapi.dtos;

/** discount = remise en pourcentage (0 à 100) */
public record OrderLineDTO(String id, String productId, int quantity, double unitPrice, double discount) {
}
