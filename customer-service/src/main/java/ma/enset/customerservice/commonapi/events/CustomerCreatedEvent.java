package ma.enset.customerservice.commonapi.events;

public record CustomerCreatedEvent(String id, String name, String address, String email, String phone) {
}
