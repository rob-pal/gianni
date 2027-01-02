package app.buddy.assistant;

import java.util.Arrays;
import java.util.Collections;

public class StillWatchTest {
    static int n;

    static void is(boolean want, boolean got, String what) {
        n++;
        if (want != got) throw new AssertionError(what + ": " + got);
    }

    public static void main(String[] a) {
        StillWatch w = new StillWatch();
        is(false, w.still(Arrays.asList(1, 2), 1000, 250), "nothing heard proves nothing");
        w.changed(1, 1000);
        is(false, w.still(Arrays.asList(1), 1100, 250), "just changed");
        is(false, w.still(Arrays.asList(1), 1249, 250), "not long enough");
        is(true, w.still(Arrays.asList(1), 1250, 250), "quiet long enough");
        is(true, w.still(Arrays.asList(1, 2), 1250, 250), "a silent window beside it doesn't matter");
        is(false, w.still(Arrays.asList(2), 1250, 250), "another window's changes say nothing of this one");
        is(false, w.still(Collections.<Integer>emptyList(), 1250, 250), "no window");
        w.changed(2, 1240);
        is(false, w.still(Arrays.asList(1, 2), 1300, 250), "one of two still changes");
        is(true, w.still(Arrays.asList(1), 1300, 250), "a window elsewhere (another display) doesn't hold it up");
        w.changed(2, 900);
        is(false, w.still(Arrays.asList(1, 2), 1300, 250), "an older event that comes late doesn't make it quieter");
        is(true, w.still(Arrays.asList(1, 2), 1490, 250), "both quiet");
        is(false, w.still(Arrays.asList(1), 1000 + StillWatch.HEARD_MS + 1, 250), "heard too long ago");
        w.clear();
        is(false, w.still(Arrays.asList(1, 2), 1600, 250), "forgotten");
        w.opened(3, 2000);
        is(false, w.still(Arrays.asList(3), 2300, 250), "a window that just came still slides in");
        is(false, w.still(Arrays.asList(1, 3), 2449, 250), "nor beside another one");
        is(true, w.still(Arrays.asList(3), 2450, 250), "in its place by then");
        w.changed(3, 2400);
        is(false, w.still(Arrays.asList(3), 2500, 250), "in its place, but its content still changes");
        w.clear();
        is(false, w.still(Arrays.asList(3), 2700, 250), "forgotten too");
        System.out.println("StillWatch: " + n + " checks passed");
    }
}
