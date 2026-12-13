// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import io.github.eliaxs1900.gestos.core.Gesture;
import io.github.eliaxs1900.gestos.core.Results;

/**
 * La lista de pruebas de la zona libre en dos columnas, «con un dedo» y «con varios dedos», con el
 * estado de cada una y el recuento arriba. La que se acaba de superar se resalta un momento.
 */
public final class ChecklistView extends View {
    private static final long FLASH_MS = 1500;

    private final float density;
    private final float pad;
    private final float rowHeight;
    private final float scoreHeight;
    private final Paint score = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint heading = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mark = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint name = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint flash = new Paint();

    public ChecklistView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        pad = 12f * density;
        rowHeight = 20f * density;
        scoreHeight = 24f * density;
        score.setTextSize(15f * density);
        score.setFakeBoldText(true);
        score.setColor(0xDE000000);
        heading.setTextSize(12.5f * density);
        heading.setFakeBoldText(true);
        heading.setColor(0x8A000000);
        mark.setTextSize(14f * density);
        mark.setFakeBoldText(true);
        name.setTextSize(13f * density);
        flash.setColor(0xFFC8E6C9);
    }

    private static int count(Gesture.Category c) {
        int n = 0;
        for (Gesture g : Gesture.values()) {
            if (g.category == c) {
                n++;
            }
        }
        return n;
    }

    private static int rows() {
        return Math.max(count(Gesture.Category.ONE_FINGER), count(Gesture.Category.MULTI_FINGER));
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = Math.round(scoreHeight + rowHeight * (rows() + 1) + pad / 2f);
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        Context c = getContext();
        Session session = Session.get(c);
        Results r = session.results();
        int multiTotal = count(Gesture.Category.MULTI_FINGER);
        String line = c.getString(R.string.checklist_score, r.count(Results.Status.PASSED, null), Gesture.values().length,
                r.count(Results.Status.PASSED, Gesture.Category.MULTI_FINGER), multiTotal);
        drawFitted(canvas, line, pad, scoreHeight - 6f * density, getWidth() - 2 * pad, score);

        float column = (getWidth() - pad) / 2f;
        float[] x = {pad, pad + column};
        String[] heads = {c.getString(R.string.category_one_finger), c.getString(R.string.category_multi_finger)};
        float top = scoreHeight;
        for (int k = 0; k < 2; k++) {
            canvas.drawText(heads[k], x[k], top + rowHeight - 6f * density, heading);
        }
        int[] row = {0, 0};
        long now = SystemClock.uptimeMillis();
        boolean flashing = false;
        float markWidth = 18f * density;
        for (Gesture g : Gesture.values()) {
            int k = g.multi() ? 1 : 0;
            float rowTop = top + rowHeight * (row[k] + 1);
            row[k]++;
            Results.Status status = r.get(g).status();
            long since = now - session.lastHit(g);
            if (session.lastHit(g) > 0 && since < FLASH_MS) {
                flashing = true;
                canvas.drawRect(x[k] - 4f * density, rowTop + 1f * density, x[k] + column - 8f * density,
                        rowTop + rowHeight - 1f * density, flash);
            }
            float baseline = rowTop + rowHeight - 5f * density;
            mark.setColor(status == Results.Status.PENDING ? 0x61000000 : Texts.color(status));
            canvas.drawText(Texts.mark(status), x[k], baseline, mark);
            name.setColor(status == Results.Status.PASSED ? 0xDE000000 : 0x8A000000);
            drawFitted(canvas, c.getString(Texts.name(g)), x[k] + markWidth, baseline, column - markWidth - 10f * density, name);
        }
        if (flashing) {
            postInvalidateDelayed(100);
        }
    }

    /** Escribe el texto estrechándolo si no cabe en «room». */
    private static void drawFitted(Canvas canvas, String text, float x, float y, float room, Paint p) {
        float needed = p.measureText(text);
        p.setTextScaleX(needed > room ? room / needed : 1f);
        canvas.drawText(text, x, y, p);
        p.setTextScaleX(1f);
    }
}
