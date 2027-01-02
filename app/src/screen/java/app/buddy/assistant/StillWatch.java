package app.buddy.assistant;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * When each window last said that something in it changed (Android's content events), to tell a screen that is ready from
 * one still on its way without waiting as long as looking at it now and then needs. Only a hint for ending a wait early:
 * a window that says nothing at all (a game, some web pages) proves nothing. Plain rules, without Android:
 * tools/stillwatch-test.sh runs them. Times are in ms, by the clock of the events (uptimeMillis).
 */
final class StillWatch {
    /** What was heard longer ago than this belongs to something earlier: the window isn't known to speak up now. */
    static final long HEARD_MS = 5000;

    /** A window that comes to the front slides or grows into place for about this long, and says nothing of it. */
    static final long OPENS_MS = 450;

    private final Map<Integer, Long> last = new ConcurrentHashMap<>(), opened = new ConcurrentHashMap<>();

    /** Something changed in that window (any thread; events can come out of order). */
    void changed(int window, long at) {
        later(last, window, at);
    }

    /** That window came, came to the front or was moved: what is in it may still be on its way to its place. */
    void opened(int window, long at) {
        later(opened, window, at);
        later(last, window, at);
    }

    private static void later(Map<Integer, Long> times, int window, long at) {
        Long was = times.get(window);
        if (was == null || at > was) times.put(window, at);
    }

    /** Forgets all: from now on nothing is known. */
    void clear() {
        last.clear();
        opened.clear();
    }

    /** One of these windows changed a moment ago, and for at least quiet ms none has. */
    boolean still(Iterable<Integer> windows, long now, long quiet) {
        boolean heard = false;
        for (int w : windows) {
            Long came = opened.get(w);
            if (came != null && now - came < OPENS_MS) return false;
            Long at = last.get(w);
            if (at == null) continue;
            if (now - at < quiet) return false;
            heard |= now - at <= HEARD_MS;
        }
        return heard;
    }
}
