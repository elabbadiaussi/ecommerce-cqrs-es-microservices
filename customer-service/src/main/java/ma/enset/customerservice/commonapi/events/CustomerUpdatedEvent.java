package ma.enset.customerservice.commonapi.events;

public record CustomerUpdatedEvent(String id, String name, String address, String email, String phone) {
}
