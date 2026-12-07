package org.telegram.ui.Components;

import org.telegram.messenger.EdgeConfig;

/**
 * Single place that knows how much room the switch takes inside a cell.
 * Both styles share the layout size, so a new Telegram base only needs the numbers here.
 */
public final class EdgeSwitch {

    public static int width() {
        return EdgeConfig.switchStyle() ? 50 : 37;
    }

    public static int height() {
        return EdgeConfig.switchStyle() ? 32 : 20;
    }

    private EdgeSwitch() {
    }
}