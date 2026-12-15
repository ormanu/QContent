package ormanu.qcontent.config;

import eu.midnightdust.lib.config.MidnightConfig;

public class QConfig extends MidnightConfig {

    public enum HudAnchor {
        HOTBAR_RIGHT,
        ABOVE_HOTBAR,
        TOP_LEFT,
        TOP_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_RIGHT,
        CROSSHAIR
    }

    @Entry(category = "all") public static double fireworkRecoilPower = 1.5;
    @Entry(category = "all") public static double fireworkUpwardKick = 0.5;
    @Entry(category = "all") public static double airAcceleration = 0.09;
    @Entry(category = "all") public static double maxAirSpeed = 2.5;
    @Entry(category = "all") public static double magnet_range = 8;
    @Entry(category = "all") public static boolean fireworkHudEnabled = true;
    @Entry(category = "all") public static HudAnchor fireworkHudAnchor = HudAnchor.HOTBAR_RIGHT;
    @Entry(category = "all", min = -1000, max = 1000) public static int fireworkHudOffsetX = 0;
    @Entry(category = "all", min = -1000, max = 1000) public static int fireworkHudOffsetY = 0;

}