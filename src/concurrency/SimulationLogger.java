package concurrency;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Thread-safe logger capturing concurrent task telemetry and streaming
 * events in real-time to the Concurrency Lab dashboard.
 */
public class SimulationLogger {

    private final List<String> logEntries = Collections.synchronizedList(new ArrayList<>());
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    private Consumer<String> liveLogListener;

    public void setLiveLogListener(Consumer<String> listener) {
        this.liveLogListener = listener;
    }

    public void log(String threadName, String message) {
        String timestamp = LocalTime.now().format(TIME_FMT);
        String entry = String.format("[%s] [%s] %s", timestamp, threadName, message);
        logEntries.add(entry);

        if (liveLogListener != null) {
            liveLogListener.accept(entry);
        }
    }

    public List<String> getEntries() {
        return new ArrayList<>(logEntries);
    }

    public void clear() {
        logEntries.clear();
    }
}

