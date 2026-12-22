// Native adaptation of the browser renderer by Jesse C. Hale, 2026. See LICENSE.
package com.dave.asciieye;

import static java.lang.Math.*;
import static com.dave.asciieye.Scene.clamp;

import java.util.Random;

/** Projects a rotated sphere onto an almond aperture, sampling once per ASCII cell. */
final class EyeArt {
    interface Ink {
        void glyph(double x, double y, double size, char ch, int color, double alpha);
        void light(double x, double y, double width, double height, int color, double alpha);
        void black(double left, double top, double right, double bottom);
    }

    private static final String RAMP = " .'\u0060^\",:;Il!i><~+_-?][}{1)(|\\/tfjrxnuvczXYUJCLQ0OZmwqpdbkhao*#MW&8%B@$";
    private static final double TAU = PI * 2;
    private static final double IRIS = .43;
    private final double[] vertexX = new double[6], vertexY = new double[6];
    private final Mote[] dust = new Mote[110];
    private Ink ink;
    private Scene s;
    private Frame f;
    private double size, cosY, sinY, cosP, sinP;
    private int cols;
    private double[] arch, upper, lower, lash;

    EyeArt() {
        Random rng = new Random(133742);
        for (int i = 0; i < dust.length; i++) dust[i] = new Mote(rng, i >= 68);
    }

    void render(Ink canvas, Scene scene, Frame frame, int columns, boolean particles) {
        ink = canvas;
        s = scene;
        f = frame;
        double r = f.radius;
        double aura = .27 + s.dread * .15 + s.beat * .055 + (s.reduced ? 0 : s.pulse * .12);
        ink.light(f.cx + s.yaw * r * .3, f.cy, r * 3.35, r * 2.95, 0xb00721, aura);
        ink.light(f.cx, f.height * 1.19, f.width * 2.45, f.height * .99, 0xb4230a, aura);
        cosY = cos(s.yaw);
        sinY = sin(s.yaw);
        cosP = cos(s.pitch);
        sinP = sin(s.pitch);
        ink.light(f.cx + r * 1.04 * sinY * cosP, f.cy + r * 1.04 * sinP,
                r * s.pupil * 3.8, r * s.pupil * 3.8, 0x000001, 1 - s.lid);
        if (s.mode == Scene.SEAL) prepareSeal();
        if (cols != columns) prepareColumns(columns);
        double dx = 2.0 / cols;
        double dy = dx * 1.34 / .54;
        size = dx * r * 1.70;
        double open = (1 - s.lid) * (1 - s.squint * .34);
        double mid = s.lid * .36;
        int span = (int) ceil((s.mode == Scene.BLOOM ? 1.61 : 1.06) / dx);
        for (int i = -span; i <= span; i++) {
            double u = i * dx;
            int k = i + cols;
            double x = f.cx + u * r;
            if (x < -size || x > f.width + size) continue;
            double upperLid = mid - arch[k] * upper[k] * open;
            double lowerLid = mid + arch[k] * lower[k] * (.26 + .74 * open);
            int start = (int) floor((upperLid - .36) / dy);
            int end = (int) ceil((lowerLid + .29) / dy);
            if (s.mode == Scene.BLOOM) {
                double extent = sqrt(max(0, square(1.03 + s.bloom * .58) - u * u));
                int petals = (int) ceil(extent / dy);
                start = min(start, -petals);
                end = max(end, petals);
            }
            for (int j = start; j <= end; j++) {
                double v = j * dy;
                double y = f.cy + v * r * .54;
                double dt = v - upperLid, db = lowerLid - v;
                if (abs(u) < 1 && dt >= 0 && db >= 0) {
                    eye(x, y, u, v, dt, db);
                } else if (abs(u) < 1.04 && eyelid(x, y, u, -dt, -db, lash[k])) {
                    // Keep the lid in front of the petals.
                } else if (s.mode == Scene.BLOOM) {
                    petals(x, y, u, v);
                }
            }
        }
        if (particles) for (Mote mote : dust) mote.paint(ink, f, s, size);
        if (s.shatter < Scene.SHATTER || s.burst < 1.5) fragments();
        if (f.topBar) ink.black(0, 0, f.width, f.top);
        if (f.bottomBar) ink.black(0, f.bottom, f.width, f.height);
    }

    private void prepareColumns(int columns) {
        cols = columns;
        int count = cols * 2 + 1;
        arch = new double[count];
        upper = new double[count];
        lower = new double[count];
        lash = new double[count];
        for (int i = 0; i < count; i++) {
            double u = clamp((i - cols) * 2.0 / cols, -.995, .995);
            arch[i] = pow(1 - u * u, .78);
            upper[i] = 1 + .14 * sin((u + .24) * 1.4);
            lower[i] = .86 - .08 * sin(u * 1.2);
            lash[i] = sin(u * 42 + sin(u * 11) * 1.5);
        }
    }

    private void eye(double x, double y, double u, double v, double dt, double db) {
        double sx = u / 1.04, sy = v * .54 / 1.04;
        double sz = sqrt(max(.004, 1 - sx * sx - sy * sy));
        double ex = sx * cosY - sz * sinY;
        double z = sx * sinY + sz * cosY;
        double ey = sy * cosP - z * sinP;
        double ez = sy * sinP + z * cosP;
        double distance = sqrt(ex * ex + ey * ey);
        double top = dt >= .4 ? 1 : max(.16, pow(dt * 2.5, .82));
        double red, green, blue, density;
        char fixed = 0;
        if (ez > 0 && distance < IRIS) {
            if (distance < s.pupil) {
                density = .015;
                red = 14; green = 2; blue = 5;
            } else {
                double angle = atan2(ey, ex);
                int a = (int) floor(angle * Anatomy.IRIS_A / TAU) & (Anatomy.IRIS_A - 1);
                int row = min(Anatomy.IRIS_R - 1, (int) ((distance - s.pupil)
                        / (IRIS - s.pupil) * Anatomy.IRIS_R));
                int p = row * Anatomy.IRIS_A + a;
                double gold = Anatomy.GOLD[p];
                double light = max(.45, .88 + (ex * .36 + ey * .44) * 1.15);
                double pulse = 1.17 + s.beat * .28 + s.dread * .22 + s.pulse * .5;
                double shade = min(1.35, Anatomy.FIBER[p] * light * (.28 + .72 * top) * pulse);
                red = 45 + shade * 245 + gold * 65;
                green = 8 + pow(shade, 1.85) * 78 + gold * shade * 155 + s.pulse * 50;
                blue = 12 + pow(shade, 2.3) * 62 + gold * 18;
                density = shade * .96 + gold * .16;
            }
            if (s.mode == Scene.SEAL && s.shatter >= Scene.SHATTER) {
                double d = sealDistance(ex, ey, distance);
                if (d < .03) {
                    double glow = (1 - d / .03) * (.85 + s.beat * .35);
                    red = 255; green += glow * 215; blue += glow * 200;
                    density = .76 + glow * .24;
                    fixed = d < .014 ? '@' : '*';
                }
            }
        } else {
            int vx = (int) clamp((ex + 1) * 128, 0, 255);
            int vy = (int) clamp((ey + 1) * 128, 0, 255);
            double capillary = clamp((Anatomy.VEINS[vy * 256 + vx] - .24) / .52, 0, 1);
            double vein = min(1, capillary * (.75 + s.dread * .65 + s.beat * .25));
            double corner = clamp((1 - abs(u)) * 3.8, .09, 1);
            double occlusion = top * clamp(db * 4.5, .4, 1) * pow(corner, .75);
            double caruncle = clamp((-.76 - u) / .22, 0, 1);
            double light = max(.12, -.36 * sx - .44 * sy + .82 * sz);
            double shade = (.20 + light * .80) * occlusion * (.34 + sz * .66)
                    * clamp(.50 + .50 * (distance - IRIS) / .055, .5, 1);
            red = shade * 232 * (1 - vein * .1) + vein * 195 + caruncle * 130;
            green = shade * 222 * (1 - vein * .92) * (1 - caruncle * .72);
            blue = shade * 228 * (1 - vein * .90) * (1 - caruncle * .64);
            density = shade * .85 + vein * .25;
            if (vein > .42) fixed = vein > .75 ? '#' : '~';
        }
        double spec = 0;
        if (abs(sx) < .35 && abs(sy) < .3) {
            spec = 1.45 * exp(-square((sx + .17) / .068) - square((sy + .16) / .052))
                    + .92 * exp(-square((sx - .16) / .028) - square((sy - .13) / .028));
        }
        double wet = min(1, spec * min(1, dt * 4.5) + max(0, 1 - db / .08) * .42 * (1 - abs(u)));
        if (wet > .16) {
            red += (255 - red) * wet;
            green += (250 - green) * wet;
            blue += (255 - blue) * wet;
            density += wet * .88;
            if (wet > .24) fixed = wet > .72 ? '@' : wet > .42 ? '#' : '*';
        }
        if (density < .04) return;
        char ch = fixed != 0 ? fixed : RAMP.charAt(min(RAMP.length() - 1, (int) (density * RAMP.length())));
        int color = rgb(red, green, blue);
        if (wet > .36 || (distance < IRIS && density > .56))
            ink.light(x, y, size * 2.5, size * 2.5, color, .15);
        ink.glyph(x, y, size, ch, color, 1);
    }

    private boolean eyelid(double x, double y, double u, double dt, double db, double lash) {
        if (dt >= 0 && dt < .17) {
            if (dt < .055) {
                double value = 225 - dt * 675 + s.dread * 25;
                ink.glyph(x, y, size, u < -.32 ? '/' : u > .32 ? '\\' : '=',
                        rgb(value, value * .36, value * .42), 1);
            } else if (lash > .18) {
                double value = 163 - dt * 558;
                ink.glyph(x, y, size, u < -.15 ? '\\' : u > .15 ? '/' : '|',
                        rgb(value, value * .28, value * .34), 1);
            } else return false;
        } else if (abs(dt - .255) < .048 && abs(u) < .88) {
            ink.glyph(x, y, size, u < -.3 ? '/' : u > .3 ? '\\' : '-', 0xb23b49,
                    .55 * (1 - abs(dt - .255) / .06));
        } else if (db >= 0 && db < .085) {
            ink.glyph(x, y, size, db < .036 ? '_' : '.', 0xbe535b, 1 - db * 6.5);
        } else if (abs(db - .22) < .033 && abs(u) < .76) {
            ink.glyph(x, y, size, '.', 0x932936, .38);
        } else return false;
        return true;
    }

    private void petals(double x, double y, double u, double v) {
        double r = sqrt(u * u + v * v);
        if (r < .95 || r > 1.61) return;
        double angle = atan2(v * .54, u);
        double t = s.time * (s.reduced ? .18 : 1);
        double wave = 1.02 + s.bloom * .58 * (.5 + .5 * cos(angle * 6 + t * .5));
        double rim = 1 - abs(r - wave + .12) / .26;
        if (r >= wave || rim <= .15) return;
        boolean thorn = sin(angle * 18 - t * 1.4) > .55;
        ink.glyph(x, y, size, thorn ? '*' : rim > .6 ? '#' : ':',
                thorn ? 0xff445c : 0xd21b34, thorn ? .92 : rim * .8);
    }

    private void prepareSeal() {
        for (int i = 0; i < 6; i++) {
            double a = (i < 3 ? s.rotation : PI / 3 - s.rotation * .79) + i * TAU / 3;
            vertexX[i] = .4 * cos(a);
            vertexY[i] = .4 * sin(a);
        }
    }

    private double sealDistance(double x, double y, double distance) {
        double nearest = square(distance - .395);
        for (int i = 0; i < 6; i++) {
            int j = (i % 3 == 2) ? i - 2 : i + 1;
            double dx = vertexX[j] - vertexX[i], dy = vertexY[j] - vertexY[i];
            double ax = x - vertexX[i], ay = y - vertexY[i];
            double t = clamp((ax * dx + ay * dy) / .48, 0, 1);
            nearest = min(nearest, square(ax - t * dx) + square(ay - t * dy));
        }
        if (s.cracks > 0 && abs(sin(atan2(y, x) * 3.5 + distance * 5.2)) < .055 * s.cracks)
            return .01;
        return sqrt(nearest);
    }

    private void fragments() {
        boolean seal = s.mode == Scene.SEAL;
        double t = seal ? s.shatter : s.burst;
        String symbols = seal ? "/\\*#X<>^!@%" : "*+^.:";
        for (int i = 0; i < (seal ? 95 : 28); i++) {
            Mote mote = dust[i];
            double life = (seal ? 1.1 : .7) * (1 + mote.y) - t;
            if (life <= 0) continue;
            double a = mote.phase;
            double d = (.12 + .17 * mote.y + t * (.22 + mote.x * .97)) * (s.reduced ? .24 : 1);
            double x = f.cx + f.radius * cos(a) * d;
            double y = f.cy + f.radius * (sin(a) * d - .11 * t + (seal ? .26 : -.04) * t * t);
            int color = seal ? (mote.hot ? 0xffe4e8 : 0xff1e38) : 0xff8a3e;
            ink.glyph(x, y, size * 1.24, symbols.charAt((i + (int) (t * 5)) % symbols.length()),
                    color, min(1, life));
        }
    }

    private static final class Mote {
        final double x, y, phase, speed, sway, scale;
        final boolean ember, hot;
        final char ch;

        Mote(Random rng, boolean ember) {
            this.ember = ember;
            x = rng.nextDouble();
            y = rng.nextDouble();
            speed = ember ? -.045 - rng.nextDouble() * .115 : .032 + rng.nextDouble() * .075;
            phase = rng.nextDouble() * TAU;
            sway = .6 + rng.nextDouble() * 1.4;
            scale = .73 + rng.nextDouble() * .84;
            hot = rng.nextDouble() < (ember ? .45 : .24);
            String alphabet = ember ? "*+'·^" : "·.,\u0060~*";
            ch = alphabet.charAt(rng.nextInt(alphabet.length()));
        }

        void paint(Ink ink, Frame f, Scene s, double size) {
            double t = s.time * (s.reduced ? .21 : 1);
            double px = (x + sin(phase + t * sway) * .018) * f.width;
            double p = y + speed * t;
            double py = (p - floor(p)) * f.height;
            double fade = min(1, min(py, f.height - py) / (f.height * .15));
            double flicker = .58 + .42 * sin((ember ? 6 : 2.1) * t + phase);
            double a = fade * (ember ? .2 + .8 * flicker : .24 + .28 * flicker);
            int color = ember ? (hot ? 0xffc15c : 0xff531b) : (hot ? 0xc17b70 : 0xb2aaac);
            double pixels = max(size, min(f.width, f.height) * .016) * scale;
            if (ember) ink.light(px, py, pixels * 2.4, pixels * 2.4, color, .2 * a);
            ink.glyph(px, py, pixels, ch, color, a);
        }
    }

    private static double square(double x) { return x * x; }

    private static int rgb(double r, double g, double b) {
        return (int) min(255, r) << 16 | (int) min(255, g) << 8 | (int) min(255, b);
    }
}
