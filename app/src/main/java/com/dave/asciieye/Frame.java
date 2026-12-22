package com.dave.asciieye;

import static java.lang.Math.*;

/** Geometry in surface pixels, including space reserved for the clock and dock. */
final class Frame {
    int width, height;
    double cx, cy, radius, top, bottom;
    boolean topBar, bottomBar;

    void set(int w, int h, int left, int up, int right, int down,
             int fit, int position, boolean blackTop, boolean blackBottom) {
        width = w;
        height = h;
        topBar = blackTop;
        bottomBar = blackBottom;
        double safeWidth = max(w * .5, w - left - right);
        cx = left + safeWidth * .5;
        top = min(h * .30, max(up, h * .12));
        bottom = max(h * .70, min(h - down, h * .90));
        // Fill may trim the outer corners, never the pupil. Preserve round irises.
        double scale = fit == 0 ? .334 : fit == 1 ? .404 : .468;
        radius = min(safeWidth * scale, (bottom - top) * .59);
        double clearance = radius * .82;
        cy = Scene.clamp(h * (position / 100.0), top + clearance, bottom - clearance);
    }
}
