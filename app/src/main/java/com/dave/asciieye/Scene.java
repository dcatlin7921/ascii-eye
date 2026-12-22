// Spherical gaze, heartbeat and reflexes adapted from Jesse C. Hale's All-Seeing Eye (MIT).
package com.dave.asciieye;

import static java.lang.Math.*;

/** One fixed-step simulation per session. Time is supplied only by visible viewers. */
final class Scene {
    static final int PREDATOR = 0, SEAL = 1, BLOOM = 2;
    static final double STEP = 1.0 / 60;
    static final double SHATTER = 2.6;
    int mode, cracks;
    double time, yaw, pitch, pupil = .19, squint, dread = .18, pulse, beat;
    double lid, bloom = .45, burst = 10, shatter = 10, rotation;
    boolean reduced;
    int blinks;
    private double targetX, targetY, jitterX, jitterY, releaseAt, nextLook = .6;
    private double nextBlink = 2.8, blinkPhase = PI, blinkSpeed = 6.4, snapAt = -1, heartbeat;
    private long seed = 125891, lastNanos = -1, remainder;

    private double random() {
        seed = seed * 16807 % 2147483647;
        return seed / 2147483647.0;
    }

    void mode(int value) {
        if (value == mode) return;
        mode = value;
        cracks = 0;
        shatter = burst = 10;
        snapAt = -1;
        bloom = .45;
    }

    void aim(double x, double y) {
        targetX = clamp(x, -1, 1) * .85;
        targetY = clamp(y, -1, 1) * .65;
        releaseAt = time + 1.4;
        nextLook = releaseAt;
    }

    boolean tap(double x, double y) {
        aim(x, y);
        dread = min(1, dread + .34);
        pulse = 1;
        if (mode == SEAL) {
            if (shatter >= SHATTER && ++cracks == 3) {
                cracks = 0;
                shatter = 0;
                blink(true);
                return true;
            }
        } else if (mode == BLOOM) {
            bloom = min(1, bloom + .45);
            if (bloom >= .99) {
                blink(true);
                snapAt = time + .22;
            }
        } else {
            burst = 0;
        }
        return false;
    }

    private void blink(boolean hard) {
        blinkPhase = 0;
        blinkSpeed = hard ? 7.8 : 6.4;
        nextBlink = time + 2.4 + random() * 4.2;
        blinks++;
    }

    void resumeAt(double t, double x, double y, double angle, int fractures) {
        time = t; yaw = x; pitch = y; rotation = angle; cracks = fractures;
        nextLook = t + .6; nextBlink = t + 2.8;
        targetX = yaw / .62; targetY = pitch / .45;
    }

    void pause() { lastNanos = -1; }

    void advance(long now) {
        if (lastNanos >= 0 && now > lastNanos) {
            // Accumulate in sixtieths of a nanosecond to avoid cadence drift.
            remainder += min(250_000_000L, now - lastNanos) * 60;
            while (remainder >= 1_000_000_000L) {
                step();
                remainder -= 1_000_000_000L;
            }
        }
        lastNanos = now;
    }

    private void step() {
        time += STEP;
        burst += STEP;
        shatter += STEP;
        if (time >= nextLook) {
            nextLook = time + .35 + random() * 1.45;
            targetX = (random() - .5) * .85;
            targetY = (random() - .5) * .52;
            jitterX = (random() - .5) * .075;
            jitterY = (random() - .5) * .055;
        }
        boolean watching = time < releaseAt;
        double dist = watching ? hypot(targetX / .85, targetY / .65) : 1.2;
        double ease = reduced ? .055 : .1744;
        double travel = reduced ? .45 : 1;
        yaw += ((targetX * .62 + jitterX) * travel - yaw) * ease;
        pitch += ((targetY * .45 + jitterY) * travel - pitch) * ease;
        double intensity = watching ? clamp(1.05 - dist * .85, .22, 1) : .18 + sin(time * .7) * .06;
        dread += (intensity - dread) * .04081;
        double bpm = 86 + dread * 82 + (shatter < SHATTER ? 22 : 0);
        heartbeat = (heartbeat + bpm * STEP * PI / 30) % (2 * PI);
        beat = reduced ? .18 : min(1, pow(max(0, sin(heartbeat)), 8)
                + .65 * pow(max(0, sin(heartbeat - .55)), 12));
        squint += (max(0, .48 - dist) * .68 - squint) * .08;
        if (time >= nextBlink) blink(false);
        blinkPhase += STEP * blinkSpeed;
        lid = blinkPhase < PI ? pow(sin(blinkPhase), 1.45) : 0;
        pulse = max(0, pulse - STEP * 1.9);
        pupil += (.195 - dread * .065 - pulse * .055 + beat * .012 - pupil) * .18127;
        if (snapAt >= 0 && time >= snapAt) {
            bloom = .12;
            snapAt = -1;
        }
        bloom += (.35 + dread * .55 + sin(time * .82) * .11 - bloom) * STEP * 1.6;
        rotation += STEP * (.45 + dread * 1.1) * (reduced ? .18 : 1);
    }

    static double clamp(double n, double lo, double hi) { return max(lo, min(hi, n)); }
}
