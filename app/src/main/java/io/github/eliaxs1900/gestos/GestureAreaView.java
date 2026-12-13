// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;

/**
 * La zona de gestos: los dedos (FingerView) sobre una foto que se arrastra, se pellizca y se
 * gira, y los detectores de gestos (GestureTracker). Con setEdgeHint dibuja además dos flechas
 * en los bordes, para la prueba de «atrás desde el borde».
 */
public final class GestureAreaView extends FingerView {
    private final PhotoCard card;
    private final GestureTracker tracker;
    private final Paint arrow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private boolean edgeHint;

    public GestureAreaView(Context context, AttributeSet attrs) {
        super(context, attrs);
        card = new PhotoCard(density, context.getString(R.string.photo_caption));
        tracker = new GestureTracker(context, card);
        arrow.setColor(0x661E88E5);
        hint.setColor(0x8A000000);
        hint.setTextSize(13f * density);
        hint.setTextAlign(Paint.Align.CENTER);
    }

    public void setEdgeHint(boolean show) {
        edgeHint = show;
        invalidate();
    }

    /** La foto a su sitio y sin dedos. */
    public void reset() {
        card.reset();
        clearFingers();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        card.layout(w, h);
    }

    @Override
    protected void onTouch(MotionEvent ev) {
        tracker.onTouchEvent(ev);
    }

    @Override
    protected void drawContent(Canvas canvas) {
        card.draw(canvas);
        if (edgeHint) {
            float h = getHeight() / 2f;
            float s = 22f * density;
            for (int side = 0; side < 2; side++) {
                float x = side == 0 ? 4f * density : getWidth() - 4f * density;
                float dir = side == 0 ? 1f : -1f;
                path.reset();
                path.moveTo(x, h - s);
                path.lineTo(x + dir * s * 1.4f, h);
                path.lineTo(x, h + s);
                path.close();
                canvas.drawPath(path, arrow);
            }
            canvas.drawText(getContext().getString(R.string.edge_hint), getWidth() / 2f, getHeight() - 16f * density, hint);
        }
    }
}
