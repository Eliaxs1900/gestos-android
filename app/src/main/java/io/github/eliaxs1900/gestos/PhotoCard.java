// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

/**
 * Una «foto» (un paisaje dibujado) que la zona de gestos mueve, amplía y gira, como un visor de
 * fotos o un mapa. Así el pellizco y el giro se ven, no solo se leen.
 */
final class PhotoCard {
    private static final float MIN_SCALE = 0.3f;
    private static final float MAX_SCALE = 4f;

    private final float width;
    private final float height;
    private final float border;
    private final float caption;
    /** Margen que el centro de la foto no pasa, para que no se salga de la zona del todo. */
    private final float margin;
    private final RectF image;
    private final RectF frame;
    private final Paint sky = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sun = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hillBack = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hillFront = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paper = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path back = new Path();
    private final Path front = new Path();

    private float viewWidth;
    private float viewHeight;
    private boolean placed;
    private float cx;
    private float cy;
    private float scale = 1f;
    private float angle;

    private final String label;

    PhotoCard(float density, String label) {
        this.label = label;
        width = 220f * density;
        height = 140f * density;
        border = 7f * density;
        caption = 24f * density;
        margin = 70f * density;
        float w2 = width / 2f;
        float h2 = height / 2f;
        image = new RectF(-w2, -h2, w2, h2);
        frame = new RectF(-w2 - border, -h2 - border, w2 + border, h2 + border + caption);

        sky.setShader(new LinearGradient(0, -h2, 0, h2, 0xFF4FC3F7, 0xFFE1F5FE, Shader.TileMode.CLAMP));
        sun.setColor(0xFFFFC107);
        hillBack.setColor(0xFF81C784);
        hillFront.setColor(0xFF2E7D32);
        paper.setColor(0xFFFFFFFF);
        paper.setShadowLayer(5f * density, 0, 2f * density, 0x55000000);
        text.setColor(0xDE000000);
        text.setTextSize(12f * density);
        text.setTextAlign(Paint.Align.CENTER);

        back.moveTo(-w2, h2);
        back.lineTo(-w2, h2 * 0.35f);
        back.lineTo(-width * 0.18f, -h2 * 0.25f);
        back.lineTo(width * 0.22f, h2);
        back.close();
        front.moveTo(-width * 0.12f, h2);
        front.lineTo(width * 0.22f, -h2 * 0.05f);
        front.lineTo(w2, h2 * 0.3f);
        front.lineTo(w2, h2);
        front.close();
    }

    void layout(int w, int h) {
        viewWidth = w;
        viewHeight = h;
        if (!placed) {
            placed = true;
            reset();
        } else {
            translate(0, 0);
        }
    }

    void reset() {
        cx = viewWidth / 2f;
        cy = viewHeight / 2f;
        scale = 1f;
        angle = 0f;
    }

    void translate(float dx, float dy) {
        float mx = Math.min(margin, viewWidth / 2f);
        float my = Math.min(margin, viewHeight / 2f);
        cx = clamp(cx + dx, mx, viewWidth - mx);
        cy = clamp(cy + dy, my, viewHeight - my);
    }

    void scaleBy(float factor) {
        scale = clamp(scale * factor, MIN_SCALE, MAX_SCALE);
    }

    float scale() {
        return scale;
    }

    void rotateBy(float degrees) {
        angle = (angle + degrees) % 360f;
    }

    void draw(Canvas canvas) {
        canvas.save();
        canvas.translate(cx, cy);
        canvas.rotate(angle);
        canvas.scale(scale, scale);
        canvas.drawRect(frame, paper);
        canvas.save();
        canvas.clipRect(image);
        canvas.drawRect(image, sky);
        canvas.drawCircle(width * 0.28f, -height * 0.22f, height * 0.14f, sun);
        canvas.drawPath(back, hillBack);
        canvas.drawPath(front, hillFront);
        canvas.restore();
        float room = width;
        float needed = text.measureText(label);
        text.setTextScaleX(needed > room ? room / needed : 1f);
        canvas.drawText(label, 0, height / 2f + border + caption * 0.68f, text);
        canvas.restore();
    }

    private static float clamp(float v, float lo, float hi) {
        return io.github.eliaxs1900.gestos.core.Geometry.clamp(v, lo, hi);
    }
}
