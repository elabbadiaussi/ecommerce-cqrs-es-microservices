package ma.enset.orderservice.commonapi.queries;

/** status : filtre optionnel ("" = toutes les commandes) */
public record GetAllOrdersQuery(String status) {
}
