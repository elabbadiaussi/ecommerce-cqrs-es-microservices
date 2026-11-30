package ma.enset.analyticsservice.streams;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/** Garde en mémoire les dernières fenêtres calculées (pour l'API REST / le frontend) */
@Component
public class StatsStore {

    private static final int MAX_WINDOWS = 60;
    private final ConcurrentSkipListMap<Long, WindowStats> windows = new ConcurrentSkipListMap<>();

    public void update(WindowStats stats) {
        windows.put(stats.windowStart(), stats);
        while (windows.size() > MAX_WINDOWS) windows.pollFirstEntry();
    }

    public List<WindowStats> all() {
        return new ArrayList<>(windows.values());
    }

    public WindowStats last() {
        Map.Entry<Long, WindowStats> e = windows.lastEntry();
        return e == null ? new WindowStats(0, 0, 0, 0) : e.getValue();
    }
}
