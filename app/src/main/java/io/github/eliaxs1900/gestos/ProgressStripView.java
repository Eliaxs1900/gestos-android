// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import io.github.eliaxs1900.gestos.core.Gesture;
import io.github.eliaxs1900.gestos.core.Results;

/** Una barra con un tramo por prueba, del color de su estado: el resumen de un vistazo. */
public final class ProgressStripView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float gap;
    private final float corner;

    public ProgressStripView(Context context, AttributeSet attrs) {
        super(context, attrs);
        float density = getResources().getDisplayMetrics().density;
        gap = 2f * density;
        corner = 3f * density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        Results r = Session.get(getContext()).results();
        Gesture[] all = Gesture.values();
        float w = (getWidth() - gap * (all.length - 1)) / all.length;
        for (int i = 0; i < all.length; i++) {
            float left = i * (w + gap);
            rect.set(left, 0, left + w, getHeight());
            paint.setColor(Texts.color(r.get(all[i]).status()));
            canvas.drawRoundRect(rect, corner, corner, paint);
        }
    }
}
