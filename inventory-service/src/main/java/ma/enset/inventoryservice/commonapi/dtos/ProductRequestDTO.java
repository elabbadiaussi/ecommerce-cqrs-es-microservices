package ma.enset.inventoryservice.commonapi.dtos;

public record ProductRequestDTO(String name, double price, int quantity, String categoryId) {
}
