package ma.enset.inventoryservice.commonapi.events;

public record CategoryUpdatedEvent(String id, String name, String description) {
}
