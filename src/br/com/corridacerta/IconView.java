package br.com.corridacerta;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/**
 * 5.08: ícone desenhado a partir do "path" de um SVG 24×24 (comandos M L H V C S Q T Z, maiúsculos e minúsculos).
 * Sem arquivos de recurso: o desenho fica no código e a cor muda com {@link #setColor}.
 */
public final class IconView extends View {
    // Ícones Material (Apache 2.0), caixa 24×24.
    public static final String HOME = "M10,20v-6h4v6h5v-8h3L12,3 2,12h3v8z";
    public static final String HISTORY = "M13,3c-4.97,0 -9,4.03 -9,9L1,12l3.89,3.89 0.07,0.14L9,12L6,12c0,-3.87 3.13,-7 7,-7s7,3.13 7,7 -3.13,7 -7,7c-1.93,0 -3.68,-0.79 -4.94,-2.06l-1.42,1.42C8.27,19.99 10.51,21 13,21c4.97,0 9,-4.03 9,-9s-4.03,-9 -9,-9zM12,8v5l4.28,2.54 0.72,-1.21 -3.5,-2.08L13.5,8L12,8z";
    public static final String WALLET = "M21,18v1c0,1.1 -0.9,2 -2,2L5,21c-1.11,0 -2,-0.9 -2,-2L3,5c0,-1.1 0.89,-2 2,-2h14c1.1,0 2,0.9 2,2v1h-9c-1.11,0 -2,0.9 -2,2v8c0,1.1 0.89,2 2,2h9zM12,16h10L22,8L12,8v8zM16,13.5c-0.83,0 -1.5,-0.67 -1.5,-1.5s0.67,-1.5 1.5,-1.5 1.5,0.67 1.5,1.5 -0.67,1.5 -1.5,1.5z";
    public static final String SETTINGS = "M19.14,12.94c0.04,-0.3 0.06,-0.61 0.06,-0.94c0,-0.32 -0.02,-0.64 -0.07,-0.94l2.03,-1.58c0.18,-0.14 0.23,-0.41 0.12,-0.61l-1.92,-3.32c-0.12,-0.22 -0.37,-0.29 -0.59,-0.22l-2.39,0.96c-0.5,-0.38 -1.03,-0.7 -1.62,-0.94L14.4,2.81c-0.04,-0.24 -0.24,-0.41 -0.48,-0.41h-3.84c-0.24,0 -0.43,0.17 -0.47,0.41L9.25,5.35C8.66,5.59 8.12,5.92 7.63,6.29L5.24,5.33c-0.22,-0.08 -0.47,0 -0.59,0.22L2.74,8.87C2.62,9.08 2.66,9.34 2.86,9.48l2.03,1.58C4.84,11.36 4.8,11.69 4.8,12s0.02,0.64 0.07,0.94l-2.03,1.58c-0.18,0.14 -0.23,0.41 -0.12,0.61l1.92,3.32c0.12,0.22 0.37,0.29 0.59,0.22l2.39,-0.96c0.5,0.38 1.03,0.7 1.62,0.94l0.36,2.54c0.05,0.24 0.24,0.41 0.48,0.41h3.84c0.24,0 0.44,-0.17 0.47,-0.41l0.36,-2.54c0.59,-0.24 1.13,-0.56 1.62,-0.94l2.39,0.96c0.22,0.08 0.47,0 0.59,-0.22l1.92,-3.32c0.12,-0.22 0.07,-0.47 -0.12,-0.61L19.14,12.94zM12,15.6c-1.98,0 -3.6,-1.62 -3.6,-3.6s1.62,-3.6 3.6,-3.6s3.6,1.62 3.6,3.6S13.98,15.6 12,15.6z";
    /** 5.147: bandeira (aba Metas). */
    public static final String FLAG = "M14.4,6L14,4H5v17h2v-7h5.6l0.4,2h7V6z";
    public static final String CHEVRON = "M10,6L8.59,7.41 13.17,12l-4.58,4.59L10,18l6,-6z";

    private final Path path = new Path();
    private final Path scaled = new Path();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Matrix m = new android.graphics.Matrix();

    public IconView(Context c, String svg, int color) {
        super(c);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        try { parse(svg, path); } catch (Throwable ignored) { path.reset(); }
    }
    public void setColor(int color) { paint.setColor(color); invalidate(); }

    @Override protected void onDraw(Canvas canvas) {
        float s = Math.min(getWidth(), getHeight()) / 24f;
        m.reset(); m.setScale(s, s); m.postTranslate((getWidth() - 24 * s) / 2f, (getHeight() - 24 * s) / 2f);
        path.transform(m, scaled);
        canvas.drawPath(scaled, paint);
    }

    // ---------- leitor do path ----------
    private static final class Tok {
        final String s; int i;
        Tok(String s) { this.s = s; }
        void skip() { while (i < s.length() && (Character.isWhitespace(s.charAt(i)) || s.charAt(i) == ',')) i++; }
        boolean hasNumber() { skip(); if (i >= s.length()) return false; char c = s.charAt(i); return c == '-' || c == '+' || c == '.' || Character.isDigit(c); }
        float num() {
            skip(); int st = i; boolean dot = false, exp = false;
            if (i < s.length() && (s.charAt(i) == '-' || s.charAt(i) == '+')) i++;
            while (i < s.length()) {
                char c = s.charAt(i);
                if (Character.isDigit(c)) i++;
                else if (c == '.' && !dot && !exp) { dot = true; i++; }
                else if ((c == 'e' || c == 'E') && !exp) { exp = true; i++; if (i < s.length() && (s.charAt(i) == '-' || s.charAt(i) == '+')) i++; }
                else break;
            }
            return Float.parseFloat(s.substring(st, i));
        }
    }

    static void parse(String d, Path p) {
        Tok t = new Tok(d);
        float x = 0, y = 0, sx = 0, sy = 0, cx = 0, cy = 0; char cmd = 0, prev = 0;
        while (true) {
            t.skip();
            if (t.i >= d.length()) break;
            char c = d.charAt(t.i);
            if (Character.isLetter(c)) { cmd = c; t.i++; }
            else if (cmd == 0) break;
            boolean rel = Character.isLowerCase(cmd);
            switch (Character.toUpperCase(cmd)) {
                case 'M': { float nx = t.num(), ny = t.num(); if (rel) { nx += x; ny += y; } p.moveTo(nx, ny); x = sx = nx; y = sy = ny; cmd = rel ? 'l' : 'L'; break; }
                case 'L': { float nx = t.num(), ny = t.num(); if (rel) { nx += x; ny += y; } p.lineTo(nx, ny); x = nx; y = ny; break; }
                case 'H': { float nx = t.num(); if (rel) nx += x; p.lineTo(nx, y); x = nx; break; }
                case 'V': { float ny = t.num(); if (rel) ny += y; p.lineTo(x, ny); y = ny; break; }
                case 'C': {
                    float x1 = t.num(), y1 = t.num(), x2 = t.num(), y2 = t.num(), nx = t.num(), ny = t.num();
                    if (rel) { x1 += x; y1 += y; x2 += x; y2 += y; nx += x; ny += y; }
                    p.cubicTo(x1, y1, x2, y2, nx, ny); cx = x2; cy = y2; x = nx; y = ny; break;
                }
                case 'S': {
                    char pu = Character.toUpperCase(prev);
                    float x1 = pu == 'C' || pu == 'S' ? 2 * x - cx : x, y1 = pu == 'C' || pu == 'S' ? 2 * y - cy : y;
                    float x2 = t.num(), y2 = t.num(), nx = t.num(), ny = t.num();
                    if (rel) { x2 += x; y2 += y; nx += x; ny += y; }
                    p.cubicTo(x1, y1, x2, y2, nx, ny); cx = x2; cy = y2; x = nx; y = ny; break;
                }
                case 'Q': {
                    float x1 = t.num(), y1 = t.num(), nx = t.num(), ny = t.num();
                    if (rel) { x1 += x; y1 += y; nx += x; ny += y; }
                    p.quadTo(x1, y1, nx, ny); cx = x1; cy = y1; x = nx; y = ny; break;
                }
                case 'T': {
                    char pu = Character.toUpperCase(prev);
                    float x1 = pu == 'Q' || pu == 'T' ? 2 * x - cx : x, y1 = pu == 'Q' || pu == 'T' ? 2 * y - cy : y;
                    float nx = t.num(), ny = t.num(); if (rel) { nx += x; ny += y; }
                    p.quadTo(x1, y1, nx, ny); cx = x1; cy = y1; x = nx; y = ny; break;
                }
                case 'Z': { p.close(); x = sx; y = sy; prev = cmd; cmd = 0; continue; }
                default: return;
            }
            prev = cmd;
            if (!t.hasNumber() && t.i < d.length() && !Character.isLetter(d.charAt(t.i))) break;
        }
    }
}
