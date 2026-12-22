package com.dave.asciieye;

import static org.junit.Assert.*;
import org.junit.Test;

public final class SceneTest {
    @Test public void cadenceDoesNotChangeTheReflexes() {
        Scene a = simulate(15), b = simulate(120);
        assertEquals(20, a.time, 1e-8);
        assertEquals(a.yaw, b.yaw, 0);
        assertEquals(a.pupil, b.pupil, 0);
        assertEquals(a.blinks, b.blinks);
        assertTrue(a.blinks > 1);
    }

    private Scene simulate(int fps) {
        Scene s = new Scene();
        for (int i = 0; i <= 20 * fps; i++) s.advance(i * 1_000_000_000L / fps);
        return s;
    }

    @Test public void hiddenTimeAndRepeatedFramesAreIgnored() {
        Scene s = simulate(30);
        double time = s.time;
        s.pause();
        s.advance(4_000_000_000_000L);
        s.advance(4_000_000_000_000L);
        assertEquals(time, s.time, 0);
        s.advance(4_000_100_000_000L);
        assertEquals(time + .1, s.time, 1e-9);
    }

    @Test public void sealIgnoresTapsUntilReformed() {
        Scene s = new Scene();
        s.mode(Scene.SEAL);
        assertFalse(s.tap(0, 0));
        assertFalse(s.tap(0, 0));
        assertTrue(s.tap(0, 0));
        assertFalse(s.tap(0, 0));
        assertEquals(0, s.cracks);
        for (int i = 0; i <= 30; i++) s.advance(i * 100_000_000L);
        assertFalse(s.tap(0, 0));
        assertEquals(1, s.cracks);
        s.mode(Scene.PREDATOR);
        assertEquals(0, s.cracks);
    }

    @Test public void bloomSnapsAndGazeReturnsToIdle() {
        Scene s = new Scene();
        s.mode(Scene.BLOOM);
        s.tap(1, 0);
        s.tap(1, 0);
        assertEquals(1, s.bloom, 1e-6);
        s.advance(0);
        s.advance(250_000_000L);
        assertTrue(s.bloom < .3);
        assertTrue(s.yaw > .4);
        for (int i = 3; i <= 30; i++) s.advance(i * 100_000_000L);
        assertTrue(Math.abs(s.yaw) < .35);
    }

    @Test public void coverInnerAndRotationKeepEyeClearOfBands() {
        Frame f = new Frame();
        for (int[] size : new int[][]{{968,2376},{2184,1968},{1920,1080},{360,800}}) {
            for (int fit = 0; fit < 3; fit++) for (int pos : new int[]{25,48,75}) {
                f.set(size[0], size[1], 0, 85, 0, 72, fit, pos, true, true);
                assertTrue(f.cy - f.radius * .8 >= f.top);
                assertTrue(f.cy + f.radius * .8 <= f.bottom);
                assertTrue(f.cx - f.radius > 0 && f.cx + f.radius < f.width);
            }
        }
    }

    @Test public void glyphBatchFitsAllModesAndDetails() {
        final class Counter implements EyeArt.Ink {
            int count;
            public void glyph(double x, double y, double size, char c, int color, double a) {
                assertTrue(Double.isFinite(x + y + size + a));
                assertTrue(c < 128 || c == '·');
                count++;
            }
            public void light(double x, double y, double w, double h, int rgb, double a) { count++; }
            public void black(double left, double top, double right, double bottom) { count++; }
        }
        Scene s = new Scene();
        Frame f = new Frame();
        f.set(968, 2376, 0, 0, 0, 0, 2, 48, true, true);
        EyeArt art = new EyeArt();
        for (int mode = 0; mode <= 2; mode++) {
            s.mode(mode);
            s.bloom = 1;
            for (int columns : Prefs.COLUMNS) {
                Counter c = new Counter();
                art.render(c, s, f, columns, true);
                assertTrue(c.count > 800);
                assertTrue(c.count < 18000);
            }
        }
    }
}
