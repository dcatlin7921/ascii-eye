/*
 * Adapted from HaleHound All-Seeing Eye, Copyright (c) 2026 Jesse C. Hale.
 * MIT License. https://github.com/JesseCHale/HaleHound-All-Seeing-Eye
 */
package com.dave.asciieye;

final class Anatomy {
    static final int IRIS_A = 256;
    static final int IRIS_R = 128;
    static final int VEIN_S = 256;

    // Iris rows are radii from pupil edge to limbus. Vein rows are sclera y coordinates.
    static final float[] FIBER = new float[IRIS_A * IRIS_R];
    static final float[] GOLD = new float[IRIS_A * IRIS_R];
    static final float[] VEINS = new float[VEIN_S * VEIN_S];

    private static final double TAU = 2 * Math.PI;

    static {
        buildIrisTextures();
        new CapillaryBuilder().build();
    }

    private Anatomy() {
    }

    private static void buildIrisTextures() {
        int[] frequencies = {7, 13, 19, 29, 43, 61, 89, 127};
        double[] amplitudes = {0.22, 0.20, 0.18, 0.16, 0.14, 0.12, 0.10, 0.08};
        double[] phases = new double[frequencies.length];
        for (int i = 0; i < phases.length; i++) {
            phases[i] = i * 2.39996 + 0.7;
        }

        // Fuchs' crypts are dark pits near the collarette.
        Crypt[] crypts = new Crypt[26];
        for (int i = 0; i < crypts.length; i++) {
            double angle = (double) i / crypts.length * TAU + Math.sin(i * 4.7) * 0.18;
            double radius = 0.34 + (i * 37 % 100) / 100.0 * 0.36;
            double angularWidth = 0.08 + (i * 19 % 10) * 0.012;
            double radialWidth = 0.07 + (i * 23 % 10) * 0.014;
            crypts[i] = new Crypt(angle, radius, angularWidth, radialWidth);
        }

        for (int ri = 0; ri < IRIS_R; ri++) {
            double radius = (double) ri / (IRIS_R - 1);
            double limbus = radius > 0.80 ? Math.pow((radius - 0.80) / 0.20, 1.55) * 0.85 : 0;
            double ruff = radius < 0.07 ? (1 - radius / 0.07) * 0.55 : 0;
            for (int ai = 0; ai < IRIS_A; ai++) {
                double angle = (double) ai / IRIS_A * TAU;
                double fiber = 0.52;
                for (int k = 0; k < frequencies.length; k++) {
                    double twist = radius * (k % 2 == 0 ? 1.8 : -1.4);
                    fiber += Math.sin(angle * frequencies[k] + phases[k] + twist) * amplitudes[k];
                }
                fiber += Math.sin(angle * 173 + radius * 3.1) * 0.09;
                fiber -= Math.sin(radius * 28 + Math.sin(angle * 5) * 0.6)
                        * 0.065 * Math.max(0, radius - 0.45);

                double collaretteRadius = 0.31 + Math.sin(angle * 11) * 0.032
                        + Math.sin(angle * 23 + 1.1) * 0.018;
                double collaretteOffset = (radius - collaretteRadius) / 0.075;
                double collarette = Math.exp(-collaretteOffset * collaretteOffset);
                double cryptCut = 0;
                for (Crypt crypt : crypts) {
                    double da = Math.abs(angle - crypt.angle);
                    if (da > Math.PI) {
                        da = TAU - da;
                    }
                    double dr = radius - crypt.radius;
                    double d2 = da * da / crypt.angularWidthSquared + dr * dr / crypt.radialWidthSquared;
                    if (d2 < 1.8) {
                        cryptCut = Math.max(cryptCut, Math.exp(-d2 * 1.9) * 0.58);
                    }
                }

                int index = ri * IRIS_A + ai;
                FIBER[index] = (float) Math.max(0.03, Math.min(1,
                        fiber * 0.85 + collarette * 0.38 - cryptCut - limbus - ruff));
                GOLD[index] = (float) Math.max(0, Math.min(1,
                        collarette * 0.88 + Math.max(0, 0.35 - radius) * 0.9 - limbus));
            }
        }
    }

    private static final class Crypt {
        final double angle;
        final double radius;
        final double angularWidthSquared;
        final double radialWidthSquared;

        Crypt(double angle, double radius, double angularWidth, double radialWidth) {
            this.angle = angle;
            this.radius = radius;
            angularWidthSquared = angularWidth * angularWidth;
            radialWidthSquared = radialWidth * radialWidth;
        }
    }

    private static final class CapillaryBuilder {
        private long seed = 133742;

        private double random() {
            seed = seed * 16807 % 2147483647;
            return (seed - 1) / 2147483646.0;
        }

        void build() {
            for (int i = 0; i < 16; i++) {
                double angle;
                if (i < 7) {
                    angle = (random() - 0.5) * 0.95;
                } else if (i < 14) {
                    angle = Math.PI + (random() - 0.5) * 0.95;
                } else {
                    angle = (i == 14 ? -Math.PI * 0.5 : Math.PI * 0.5) + (random() - 0.5) * 0.6;
                }
                double x = Math.cos(angle) * (0.90 + random() * 0.08);
                double y = Math.sin(angle) * (0.90 + random() * 0.08);
                double inward = angle + Math.PI + (random() - 0.5) * 0.35;
                growVein(x, y, inward, 0.36 + random() * 0.22,
                        0.0042 + random() * 0.0032, 0.72 + random() * 0.28, 2);
            }
        }

        private void growVein(double x, double y, double angle, double length,
                              double width, double strength, int depth) {
            int steps = (int) (length * 110);
            for (int step = 0; step < steps; step++) {
                double fraction = (double) step / steps;
                angle += (random() - 0.5) * 0.34;
                double turn = Math.atan2(-y, -x) - angle;
                while (turn > Math.PI) {
                    turn -= TAU;
                }
                while (turn < -Math.PI) {
                    turn += TAU;
                }
                angle += turn * 0.035;
                x += Math.cos(angle) * 0.009;
                y += Math.sin(angle) * 0.009;
                double radius = Math.hypot(x, y);
                if (radius < 0.43 || radius > 1.05) {
                    break;
                }

                deposit(x, y, width * (1 - fraction * 0.55), strength * (1 - fraction * 0.45));
                if (depth > 0 && step > 6 && step % 11 == 0 && random() < 0.65) {
                    int side = random() < 0.5 ? 1 : -1;
                    growVein(x, y, angle + side * (0.35 + random() * 0.45),
                            length * 0.52, width * 0.68, strength * 0.78, depth - 1);
                }
            }
        }

        private void deposit(double x, double y, double width, double strength) {
            int cx = (int) Math.floor((x * 0.5 + 0.5) * VEIN_S);
            int cy = (int) Math.floor((y * 0.5 + 0.5) * VEIN_S);
            int radius = (int) Math.ceil(width * VEIN_S);
            for (int py = Math.max(0, cy - radius); py <= Math.min(VEIN_S - 1, cy + radius); py++) {
                for (int px = Math.max(0, cx - radius); px <= Math.min(VEIN_S - 1, cx + radius); px++) {
                    double distance = Math.hypot(px - cx, py - cy) / Math.max(1, radius);
                    if (distance < 1) {
                        double value = (1 - distance * distance) * strength;
                        int index = py * VEIN_S + px;
                        if (value > VEINS[index]) {
                            VEINS[index] = (float) value;
                        }
                    }
                }
            }
        }
    }
}
