package ma.enset.orderservice.commonapi.enums;

import java.util.Map;
import java.util.Set;

/** Créé, Activée, Abandonnée, En préparation, Expédiée, Livrée */
public enum OrderStatus {
    CREEE, ACTIVEE, ABANDONNEE, EN_PREPARATION, EXPEDIEE, LIVREE;

    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = Map.of(
            CREEE, Set.of(ACTIVEE, ABANDONNEE),
            ACTIVEE, Set.of(EN_PREPARATION, ABANDONNEE),
            EN_PREPARATION, Set.of(EXPEDIEE, ABANDONNEE),
            EXPEDIEE, Set.of(LIVREE),
            ABANDONNEE, Set.of(),
            LIVREE, Set.of());

    public boolean canMoveTo(OrderStatus next) {
        return TRANSITIONS.get(this).contains(next);
    }
}
