package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import java.util.Arrays;
import org.junit.Test;

/** Regression coverage for D-pad quick-control reordering without subscriptions. */
public class QuickControlOrderTest {
    @Test public void defaultsHaveFiveActions() {
        assertEquals(Arrays.asList("system", "picture", "network", "apps", "launcher"),
                QuickControlOrder.orderedFrom(""));
    }

    @Test public void repeatedAndUnknownActionsAreIgnored() {
        assertEquals(Arrays.asList("network", "system", "picture", "apps", "launcher"),
                QuickControlOrder.orderedFrom("network,unknown,network,system"));
    }

    @Test public void reorderMovesOnlyOnePosition() {
        assertEquals("system,network,picture,apps,launcher",
                QuickControlOrder.moved("", "network", -1));
    }

    @Test public void lastAndFirstBoundariesDoNotWrap() {
        assertEquals("system,picture,network,apps,launcher",
                QuickControlOrder.moved("", "system", -1));
        assertEquals("system,picture,network,apps,launcher",
                QuickControlOrder.moved("", "launcher", +1));
    }

    @Test public void missingActionDoesNotChangeOrder() {
        assertEquals("system,picture,network,apps,launcher",
                QuickControlOrder.moved("", "premium", 1));
    }

    @Test public void newActionsSurviveOldPreferences() {
        assertEquals("network,system,picture,apps,launcher",
                QuickControlOrder.moved("network,system,picture,apps", "launcher", +1));
    }
}
