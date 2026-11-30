package ma.enset.customerservice.commonapi.queries;

/** keyword : filtre optionnel sur le nom ("" = tous les clients) */
public record GetAllCustomersQuery(String keyword) {
}
