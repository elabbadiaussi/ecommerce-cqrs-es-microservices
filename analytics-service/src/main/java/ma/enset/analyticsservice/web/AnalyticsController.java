package ma.enset.analyticsservice.web;

import ma.enset.analyticsservice.streams.StatsStore;
import ma.enset.analyticsservice.streams.WindowStats;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    private final StatsStore statsStore;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    public AnalyticsController(StatsStore statsStore) {
        this.statsStore = statsStore;
    }

    /** Historique des dernières fenêtres de 5 s */
    @GetMapping("/stats")
    public List<WindowStats> stats() {
        return statsStore.all();
    }

    /** Dernière fenêtre calculée */
    @GetMapping("/stats/last")
    public WindowStats last() {
        return statsStore.last();
    }

    /** Flux temps réel (Server-Sent Events) : une mise à jour par seconde */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        SseEmitter emitter = new SseEmitter(0L);
        var task = scheduler.scheduleAtFixedRate(() -> {
            try {
                emitter.send(statsStore.last());
            } catch (IOException | IllegalStateException e) {
                emitter.completeWithError(e);
            }
        }, 0, 1, TimeUnit.SECONDS);
        emitter.onCompletion(() -> task.cancel(true));
        emitter.onTimeout(() -> task.cancel(true));
        emitter.onError(e -> task.cancel(true));
        return emitter;
    }
}
