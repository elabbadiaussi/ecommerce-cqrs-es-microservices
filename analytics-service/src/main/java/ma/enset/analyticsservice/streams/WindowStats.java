package ma.enset.analyticsservice.streams;

/** Statistiques d'une fenêtre de 5 secondes */
public record WindowStats(long windowStart, long windowEnd, long count, double total) {
}
