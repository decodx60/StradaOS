package com.stradaos.launcher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/**
 * Tema «Naturaleza»: fondo inspirado en montañas con degradados de verde bosque, tierra y cielo al atardecer,
 * siluetas de montañas y un sol/luna resplandeciente. Tarjetas translúcidas con borde verde tierra.
 *
 * Todo se dibuja en código y una sola vez. Reusa la barra de arriba, «Solo mapa», las transiciones y la barra de
 * apps de Aurora.
 */
final class Nature {
    private Nature() { }

    static final String ID = "nature";

    // Colores naturales.
    static final int GREEN = 0xFF4CAF50, EARTH = 0xFF8D6E63, SKY = 0xFF64B5F6, SUN = 0xFFFFB300;

    // ── colores (oscuro / claro) ──
    static int base(boolean light) { return light ? 0xFFF0F4F0 : 0xFF0B100B; }
    static int glass(boolean light) { return light ? 0x35FFFFFF : 0x14FFFFFF; }
    static int glassEdge(boolean light) { return light ? GREEN : GREEN; }
    static int pill(boolean light) { return light ? 0xE5F0F4F0 : 0xE50B100B; }
    static int pillEdge(boolean light) { return light ? GREEN : GREEN; }
    static int pillIcon(boolean light) { return light ? GREEN : GREEN; }
    static int soft(boolean light) { return light ? 0x384CAF50 : 0x384CAF50; }
    /** Opacidad de las teselas del mapa. */
    static float mapAlpha(boolean light) { return light ? 0.72f : 0.70f; }

    /** Filtro de color del mapa: teselas oscuras con tinte verde bosque. */
    static android.graphics.ColorMatrixColorFilter mapTone(boolean light) {
        android.graphics.ColorMatrix m = new android.graphics.ColorMatrix();
        m.setSaturation(0.12f);
        android.graphics.ColorMatrix tint = new android.graphics.ColorMatrix(new float[]{
            0.78f, 0,     0,     0, 0,
            0,     1.12f, 0,     0, 0,
            0,     0,     0.6f,  0, 0,
            0,     0,     0,     1, 0});
        m.postConcat(tint);
        android.graphics.ColorMatrix dark = new android.graphics.ColorMatrix(new float[]{
            0.62f, 0,     0,     0, 0,
            0,     0.62f, 0,     0, 0,
            0,     0,     0.62f, 0, 0,
            0,     0,     0,     1, 0});
        m.postConcat(dark);
        return new android.graphics.ColorMatrixColorFilter(m);
    }

    private static Bitmap cache;
    private static String cacheKey;

    /** Fondo para una pantalla de w×h px. Se guarda: al volver a armar el inicio no se repinta. */
    static Bitmap background(int w, int h, boolean light, int accent) {
        int bw = Math.max(64, w / 2), bh = Math.max(64, h / 2);
        String key = bw + "x" + bh + ":" + light + ":" + accent;
        if (cache != null && !cache.isRecycled() && key.equals(cacheKey)) return cache;
        Bitmap b;
        try {
            b = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
        } catch (Throwable e) {
            b = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
            b.eraseColor(base(light));
            return b;
        }
        Canvas c = new Canvas(b);
        paint(c, bw, bh, light, accent);
        mountains(b, light);
        cache = b;
        cacheKey = key;
        return b;
    }

    static int a(int color, float alpha) {
        return (color & 0x00FFFFFF) | (Math.max(0, Math.min(255, (int) (alpha * 255))) << 24);
    }

    /** Fondo: degradado de cielo arriba y tierra abajo, con sol/luna brillante y siluetas de montañas. */
    static void paint(Canvas c, float w, float h, boolean light, int accent) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        // degradado vertical: cielo en la parte superior, tierra en la inferior
        int top = light ? 0xFFE8F5E9 : 0xFF122012;
        int mid = light ? 0xFFC8E6C9 : 0xFF0D160D;
        int bottom = light ? 0xFF8D6E63 : 0xFF0A0C0A;
        p.setShader(new LinearGradient(0, 0, 0, h, new int[]{top, mid, bottom},
            new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        // sol o luna resplandeciente arriba a la derecha
        float sx = w * 0.78f, sy = h * 0.20f, sr = Math.min(w, h) * 0.14f;
        int sunColor = light ? 0xFFFDD835 : 0xFFFFF176;
        glow(c, p, sx, sy, sr * 2.2f, sunColor, light ? 0.30f : 0.45f);
        p.setShader(null);
        p.setColor(sunColor);
        c.drawCircle(sx, sy, sr, p);
        // brillo suave del sol/luna
        p.setShader(new RadialGradient(sx, sy, sr * 1.6f, new int[]{a(sunColor, light ? 0.25f : 0.40f),
            a(sunColor, 0f)}, new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);
    }

    private static void glow(Canvas c, Paint p, float x, float y, float r, int color, float alpha) {
        p.setShader(new RadialGradient(x, y, r, new int[]{a(color, alpha), a(color, alpha * 0.4f), 0},
            new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, c.getWidth(), c.getHeight(), p);
    }

    /** Siluetas de montañas: triángulos superpuestos en tonos de tierra y bosque. */
    static void mountains(Bitmap b, boolean light) {
        int w = b.getWidth(), h = b.getHeight();
        int[] px = new int[w];
        int m1 = light ? a(EARTH, 0.14f) : a(EARTH, 0.28f);
        int m2 = light ? a(GREEN, 0.10f) : a(GREEN, 0.20f);
        int m3 = light ? a(EARTH, 0.08f) : a(EARTH, 0.16f);
        // cada montaña: triángulo definido por (cx, baseY, height, halfWidth)
        float[][] mts = {
            {w * 0.10f, h * 0.82f, h * 0.26f, w * 0.20f},
            {w * 0.42f, h * 0.78f, h * 0.34f, w * 0.28f},
            {w * 0.78f, h * 0.85f, h * 0.22f, w * 0.16f},
            {w * 0.55f, h * 0.74f, h * 0.30f, w * 0.24f},
        };
        int[] mcols = {m1, m2, m3, m2};
        for (int y = 0; y < h; y++) {
            b.getPixels(px, 0, w, 0, y, w, 1);
            for (int x = 0; x < w; x++) {
                for (int mi = 0; mi < mts.length; mi++) {
                    float cx = mts[mi][0], by = mts[mi][1], hh = mts[mi][2], hw = mts[mi][3];
                    if (y >= by - hh && y <= by) {
                        // ancho del triángulo en esta altura
                        float t = (by - y) / hh;   // 0 en la base, 1 en la cumbre
                        float halfW = hw * (1f - t);
                        if (x >= cx - halfW && x <= cx + halfW) {
                            int c = px[x];
                            int g = ((mcols[mi] >>> 24) & 255);
                            int r = ((c >>> 16) & 255) - ((255 - (((mcols[mi] >>> 16) & 255))) * g / 255);
                            int gg = ((c >>> 8) & 255) - ((255 - (((mcols[mi] >>> 8) & 255))) * g / 255);
                            int bb = (c & 255) - ((255 - ((mcols[mi] & 255))) * g / 255);
                            px[x] = 0xFF000000 | (clamp(r) << 16) | (clamp(gg) << 8) | clamp(bb);
                            break;
                        }
                    }
                }
            }
            b.setPixels(px, 0, w, 0, y, w, 1);
        }
    }

    private static int clamp(int v) { return v < 0 ? 0 : v > 255 ? 255 : v; }

    /** Botón «Solo mapa»: cuatro esquinas hacia afuera / hacia adentro. */
    static final class Corners extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        boolean inward;

        Corners(Context c, int color, float stroke) {
            super(c);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setColor(color);
            p.setStrokeWidth(stroke);
        }

        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), m = Math.min(w, h);
            float l = (w - m * 0.5f) / 2, t = (h - m * 0.5f) / 2, r = l + m * 0.5f, b = t + m * 0.5f, k = m * 0.17f;
            path.reset();
            if (!inward) {
                corner(l, t + k, l, t, l + k, t); corner(r - k, t, r, t, r, t + k);
                corner(r, b - k, r, b, r - k, b); corner(l + k, b, l, b, l, b - k);
            } else {
                float cx = (l + r) / 2, cy = (t + b) / 2, g = m * 0.06f;
                corner(cx - g - k, cy - g, cx - g, cy - g, cx - g, cy - g - k);
                corner(cx + g, cy - g - k, cx + g, cy - g, cx + g + k, cy - g);
                corner(cx + g + k, cy + g, cx + g, cy + g, cx + g, cy + g + k);
                corner(cx - g, cy + g + k, cx - g, cy + g, cx - g - k, cy + g);
            }
            c.drawPath(path, p);
        }

        private void corner(float x0, float y0, float x1, float y1, float x2, float y2) {
            path.moveTo(x0, y0); path.lineTo(x1, y1); path.lineTo(x2, y2);
        }
    }

    /**
     * Miniatura del tema para la galería, en horizontal o vertical y en su versión clara u oscura.
     */
    static final class Thumb extends View {
        final boolean portrait, light;
        boolean selected;
        private final float s;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final Path path = new Path();
        private Bitmap bg;

        Thumb(Context c, float s, boolean portrait, boolean light) {
            super(c);
            this.s = s;
            this.portrait = portrait;
            this.light = light;
        }

        @Override protected void onMeasure(int wSpec, int hSpec) {
            int w = MeasureSpec.getSize(wSpec);
            setMeasuredDimension(w, (int) (w * (portrait ? 1.42f : 0.586f)));
        }

        private void rr(Canvas c, float l, float t, float rt, float b, float rad, int color) {
            p.setStyle(Paint.Style.FILL);
            p.setShader(null);
            p.setColor(color);
            r.set(l, t, rt, b);
            c.drawRoundRect(r, rad, rad, p);
        }

        private void glassCard(Canvas c, float l, float t, float rt, float b, float rad) {
            rr(c, l, t, rt, b, rad, glass(light));
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1f, s * 0.8f));
            p.setColor(glassEdge(light));
            r.set(l, t, rt, b);
            c.drawRoundRect(r, rad, rad, p);
        }

        @Override protected void onDraw(Canvas c) {
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            float u = portrait ? w : h, rad = u * 0.06f;
            if (bg == null || bg.getWidth() != w || bg.getHeight() != h) {
                try {
                    bg = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                    paint(new Canvas(bg), w, h, light, Main.RED);
                    mountains(bg, light);
                } catch (Throwable e) { bg = null; }
            }
            r.set(0, 0, w, h);
            if (bg != null) {
                p.setStyle(Paint.Style.FILL);
                p.setShader(new android.graphics.BitmapShader(bg, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
                c.drawRoundRect(r, rad, rad, p);
                p.setShader(null);
            } else rr(c, 0, 0, w, h, rad, base(light));
            int text = light ? 0xFF1B1722 : 0xFFF2F3F5, muted = light ? 0xFF7A7389 : 0xFF8AA08A;
            float pad = w * (portrait ? 0.035f : 0.022f), gap = u * 0.02f, cw = w - 2 * pad, crad = u * 0.04f;
            float hy = h * (portrait ? 0.022f : 0.035f), hh = u * 0.035f;
            rr(c, pad, hy, pad + w * (portrait ? 0.24f : 0.14f), hy + hh, hh / 2, a(muted, 0.85f));
            p.setColor(a(text, 0.35f));
            c.drawCircle(w - pad - hh * 0.6f, hy + hh / 2, hh * 0.75f, p);
            c.drawCircle(w - pad - hh * 2.4f, hy + hh / 2, hh * 0.75f, p);
            float top = hy + hh + gap * 1.6f;
            float pillH = portrait ? w * 0.09f : h * 0.11f, pillY = h - pad - pillH;
            float mapY, mapB = pillY - gap;
            if (!portrait) {
                float hhd = h * 0.25f, wW = cw * 0.184f;
                float wx = pad + cw - 3 * wW - 2 * gap;
                clock(c, pad + cw * 0.02f, top, wx - gap - pad, hhd, text);
                for (int i = 0; i < 3; i++) widget(c, wx + i * (wW + gap), top, wW, hhd, crad, i, text, muted);
                mapY = top + hhd + gap;
            } else {
                float clockH = h * 0.075f;
                clock(c, pad + cw * 0.03f, top, cw * 0.6f, clockH, text);
                float wy = top + clockH + gap, wh = h * 0.135f, wW = (cw - 2 * gap) / 3;
                for (int i = 0; i < 3; i++) widget(c, pad + i * (wW + gap), wy, wW, wh, crad, i, text, muted);
                mapY = wy + wh + gap;
            }
            map(c, pad, mapY, pad + cw, mapB, crad, u);
            // barra tipo píldora con íconos verdes
            float pw = cw * (portrait ? 0.78f : 0.52f), px = (w - pw) / 2;
            rr(c, px, pillY, px + pw, pillY + pillH, pillH / 2, pill(light));
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1f, s * 0.8f));
            p.setColor(pillEdge(light));
            r.set(px, pillY, px + pw, pillY + pillH);
            c.drawRoundRect(r, pillH / 2, pillH / 2, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(a(pillIcon(light), 0.95f));
            for (int i = 0; i < 7; i++) {
                float ix = px + pw * (i + 0.5f) / 7f;
                c.drawCircle(ix, pillY + pillH / 2, pillH * 0.16f, p);
            }
            if (selected) {
                p.setShader(null);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(2.5f * s);
                p.setColor(GREEN);
                r.set(1.25f * s, 1.25f * s, w - 1.25f * s, h - 1.25f * s);
                c.drawRoundRect(r, rad, rad, p);
            }
        }

        private void clock(Canvas c, float x, float y, float w, float hh, int text) {
            float th = Math.min(hh * 0.30f, w * 0.16f), ty = y + hh * 0.5f - th * 0.8f;
            rr(c, x, ty, x + w * 0.62f, ty + th, th * 0.3f, a(text, 0.92f));
            rr(c, x, ty + th * 1.35f, x + w * 0.45f, ty + th * 1.75f, th * 0.2f, a(GREEN, 0.9f));
        }

        /** 0 música, 1 vehículo, 2 clima. */
        private void widget(Canvas c, float x, float y, float w, float hh, float rad, int kind, int text, int muted) {
            glassCard(c, x, y, x + w, y + hh, rad);
            float m = w * 0.1f;
            rr(c, x + m, y + m, x + m + w * 0.32f, y + m + hh * 0.06f, hh * 0.03f, a(muted, 0.8f));
            if (kind == 0) {
                float as = Math.min(w * 0.36f, hh * 0.38f);
                p.setShader(null);
                rr(c, x + m, y + hh * 0.25f, x + m + as, y + hh * 0.25f + as, as * 0.18f, a(GREEN, 0.85f));
                rr(c, x + m * 1.6f + as, y + hh * 0.30f, x + w - m, y + hh * 0.30f + hh * 0.07f, hh * 0.035f, a(text, 0.85f));
                rr(c, x + m * 1.6f + as, y + hh * 0.43f, x + w - m * 2, y + hh * 0.43f + hh * 0.05f, hh * 0.025f, a(muted, 0.8f));
                float cy = y + hh * 0.80f;
                p.setStyle(Paint.Style.FILL);
                p.setColor(a(text, 0.7f));
                c.drawCircle(x + w * 0.28f, cy, hh * 0.045f, p);
                c.drawCircle(x + w * 0.72f, cy, hh * 0.045f, p);
                p.setColor(GREEN);
                c.drawCircle(x + w * 0.5f, cy, hh * 0.08f, p);
            } else if (kind == 1) {
                rr(c, x + m, y + hh * 0.30f, x + w * 0.55f, y + hh * 0.30f + hh * 0.2f, hh * 0.04f, a(text, 0.9f));
                rr(c, x + m, y + hh * 0.68f, x + w - m, y + hh * 0.86f, hh * 0.06f, soft(light));
                rr(c, x + m * 1.4f, y + hh * 0.80f, x + w * 0.6f, y + hh * 0.83f, hh * 0.015f, GREEN);
            } else {
                p.setStyle(Paint.Style.FILL);
                p.setColor(a(text, 0.75f));
                c.drawCircle(x + w * 0.5f, y + hh * 0.42f, Math.min(w, hh) * 0.13f, p);
                rr(c, x + w * 0.3f, y + hh * 0.66f, x + w * 0.7f, y + hh * 0.66f + hh * 0.08f, hh * 0.04f, a(text, 0.9f));
                rr(c, x + w * 0.25f, y + hh * 0.80f, x + w * 0.75f, y + hh * 0.80f + hh * 0.05f, hh * 0.025f, a(muted, 0.8f));
            }
        }

        private void map(Canvas c, float l, float t, float rt, float b, float crad, float u) {
            // Mapa: fondo verde bosque oscuro con caminos tierra y flecha de navegación verde.
            int mapBg = light ? 0xD6F0F4F0 : 0xDB0B100B, road = light ? GREEN : GREEN;
            rr(c, l, t, rt, b, crad, mapBg);
            float mw = rt - l, mh = b - t;
            c.save();
            c.clipRect(l, t, rt, b);
            p.setShader(null);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1.5f, u * 0.016f));
            p.setColor(road);
            for (int i = 1; i < 4; i++) c.drawLine(l, t + mh * i / 4f, rt, t + mh * i / 4f - mh * 0.15f, p);
            for (int i = 1; i < 6; i++) c.drawLine(l + mw * i / 6f, t, l + mw * i / 6f + mw * 0.05f, b, p);
            // flecha de navegación en verde
            p.setColor(GREEN);
            p.setStrokeWidth(Math.max(2f, u * 0.026f));
            c.drawLine(l + mw * 0.25f, b, l + mw * 0.7f, t, p);
            c.restore();
            float ax = l + mw * 0.47f, ay = t + mh * 0.55f, as = u * 0.04f;
            path.reset();
            path.moveTo(ax, ay - as);
            path.lineTo(ax + as * 0.75f, ay + as);
            path.lineTo(ax, ay + as * 0.45f);
            path.lineTo(ax - as * 0.75f, ay + as);
            path.close();
            p.setStyle(Paint.Style.FILL);
            p.setColor(GREEN);
            c.drawPath(path, p);
            p.setColor(light ? 0xE6FFFFFF : 0xE00B100B);
            float m = u * 0.03f, br = u * 0.035f;
            c.drawCircle(rt - m - br, b - m - br, br, p);
        }
    }
}
