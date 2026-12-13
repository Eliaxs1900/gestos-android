// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import io.github.eliaxs1900.gestos.core.Gesture;
import io.github.eliaxs1900.gestos.core.Scripts;

import java.util.ArrayList;

/**
 * Arrastrar y soltar con uno o varios dedos: cada dedo que cae sobre una ficha la coge, y la
 * ficha se queda en la cesta donde se suelta. Con varios dedos se mueven varias fichas a la vez,
 * algo que con un ratón no se puede hacer. Si Android cancela los toques, las fichas vuelven.
 * Dice dónde están las fichas y las cestas (Scripts.ChipLayout) para los gestos simulados.
 */
public final class ChipsView extends View implements Scripts.ChipLayout {
    private static final String[] EMOJI = {"🍎", "🍊", "🍐", "🍇"};
    private static final int[] NAMES = {R.string.chip_apple, R.string.chip_orange, R.string.chip_pear, R.string.chip_grapes};
    private static final int[] FILL = {0xFFFFCDD2, 0xFFFFE0B2, 0xFFDCEDC8, 0xFFE1BEE7};
    private static final int[] ZONES = {R.string.zone_tray, R.string.zone_basket_a, R.string.zone_basket_b};

    private static final class Chip {
        final int index;
        int zone;
        float x;
        float y;
        int pointer = -1;
        float offsetX;
        float offsetY;

        Chip(int index) {
            this.index = index;
        }
    }

    private final Chip[] chips = new Chip[EMOJI.length];
    /** Orden de dibujo: la última ficha cogida va encima. */
    private final ArrayList<Chip> order = new ArrayList<>();
    private final RectF[] zones = new RectF[ZONES.length];
    private final float size;
    private final float pad;
    private final float titleHeight;
    private final float labelHeight;
    private final float corner;
    private final Paint title = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint zoneFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint zoneLine = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint zoneLabel = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint chipFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint chipLine = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emoji = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF scratch = new RectF();
    private final Session session;
    private boolean twoLatched;

    public ChipsView(Context context, AttributeSet attrs) {
        super(context, attrs);
        session = Session.get(context);
        float density = getResources().getDisplayMetrics().density;
        size = 44f * density;
        pad = 6f * density;
        titleHeight = 20f * density;
        labelHeight = 18f * density;
        corner = 10f * density;
        title.setTextSize(12.5f * density);
        title.setColor(0x8A000000);
        zoneLine.setStyle(Paint.Style.STROKE);
        zoneLabel.setTextSize(12f * density);
        zoneLabel.setFakeBoldText(true);
        zoneLabel.setColor(0xDE000000);
        chipLine.setStyle(Paint.Style.STROKE);
        chipLine.setStrokeWidth(1f * density);
        chipLine.setColor(0x33000000);
        emoji.setTextSize(24f * density);
        emoji.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < chips.length; i++) {
            chips[i] = new Chip(i);
            order.add(chips[i]);
        }
        for (int z = 0; z < zones.length; z++) {
            zones[z] = new RectF();
        }
    }

    /** Todas las fichas vuelven a la bandeja. */
    void reset() {
        for (Chip c : chips) {
            c.zone = 0;
            c.pointer = -1;
        }
        twoLatched = false;
        arrange();
        invalidate();
    }

    @Override
    public void chip(int i, float[] out) {
        out[0] = chips[i].x;
        out[1] = chips[i].y;
    }

    @Override
    public void zone(int z, float[] out) {
        out[0] = zones[z].centerX();
        out[1] = zones[z].centerY() + labelHeight / 2f;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float zoneWidth = (w - pad * (zones.length + 1)) / zones.length;
        for (int z = 0; z < zones.length; z++) {
            float left = pad + z * (zoneWidth + pad);
            zones[z].set(left, titleHeight, left + zoneWidth, h - pad);
        }
        arrange();
    }

    /** Coloca en su cesta, en filas, las fichas que no lleva ningún dedo. */
    private void arrange() {
        for (int z = 0; z < zones.length; z++) {
            RectF r = zones[z];
            int columns = Math.max(1, (int) ((r.width() - pad) / (size + pad)));
            float used = columns * size + (columns - 1) * pad;
            float firstX = r.centerX() - used / 2f + size / 2f;
            int k = 0;
            for (Chip c : chips) {
                if (c.zone != z || c.pointer != -1) {
                    continue;
                }
                c.x = firstX + (k % columns) * (size + pad);
                c.y = r.top + labelHeight + pad / 2f + size / 2f + (k / columns) * (size + pad);
                k++;
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        final int action = ev.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                grab(ev, ev.getActionIndex());
                break;
            case MotionEvent.ACTION_MOVE:
                for (Chip c : chips) {
                    if (c.pointer == -1) {
                        continue;
                    }
                    int i = ev.findPointerIndex(c.pointer);
                    if (i >= 0) {
                        c.x = ev.getX(i) - c.offsetX;
                        c.y = ev.getY(i) - c.offsetY;
                    }
                }
                break;
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_UP:
                drop(ev.getPointerId(ev.getActionIndex()));
                break;
            case MotionEvent.ACTION_CANCEL:
                cancelAll(ev.getPointerCount());
                break;
            default:
                break;
        }
        int dragging = dragging();
        if (dragging >= 2 && !twoLatched) {
            twoLatched = true;
            session.hit(Gesture.DRAG_TWO, getContext().getString(R.string.msg_moving_n, dragging, draggedEmoji()));
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            twoLatched = false;
        }
        session.fingers(this, Session.remaining(ev), ev.getToolType(0));
        invalidate();
        return true;
    }

    private void grab(MotionEvent ev, int index) {
        float x = ev.getX(index);
        float y = ev.getY(index);
        float reach = size / 2f + pad;
        for (int k = order.size() - 1; k >= 0; k--) {
            Chip c = order.get(k);
            if (c.pointer == -1 && Math.abs(x - c.x) <= reach && Math.abs(y - c.y) <= reach) {
                c.pointer = ev.getPointerId(index);
                c.offsetX = x - c.x;
                c.offsetY = y - c.y;
                order.remove(k);
                order.add(c);
                if (dragging() == 1) {
                    session.live(getContext().getString(R.string.msg_moving, name(c)));
                }
                return;
            }
        }
    }

    private void drop(int pointer) {
        for (Chip c : chips) {
            if (c.pointer != pointer) {
                continue;
            }
            c.pointer = -1;
            int z = zoneAt(c.x, c.y);
            if (z >= 0 && z != c.zone) {
                c.zone = z;
                session.hit(Gesture.DRAG_DROP, getContext().getString(R.string.msg_drop, name(c),
                        getContext().getString(ZONES[z])));
            } else if (dragging() == 0) {
                session.endLive();
            }
            arrange();
            return;
        }
    }

    private void cancelAll(int fingers) {
        boolean any = false;
        for (Chip c : chips) {
            if (c.pointer != -1) {
                c.pointer = -1;
                any = true;
            }
        }
        arrange();
        if (any || fingers > 0) {
            session.cancelled(fingers);
        }
    }

    private int zoneAt(float x, float y) {
        for (int z = 0; z < zones.length; z++) {
            scratch.set(zones[z]);
            scratch.inset(-pad / 2f, -pad / 2f);
            if (scratch.contains(x, y)) {
                return z;
            }
        }
        return -1;
    }

    private int dragging() {
        int n = 0;
        for (Chip c : chips) {
            if (c.pointer != -1) {
                n++;
            }
        }
        return n;
    }

    private String draggedEmoji() {
        StringBuilder sb = new StringBuilder();
        for (Chip c : chips) {
            if (c.pointer != -1) {
                sb.append(EMOJI[c.index]);
            }
        }
        return sb.toString();
    }

    private String name(Chip c) {
        return EMOJI[c.index] + " " + getContext().getString(NAMES[c.index]);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        String heading = getContext().getString(R.string.chips_heading);
        float room = getWidth() - 2f * pad;
        float needed = title.measureText(heading);
        title.setTextScaleX(needed > room ? room / needed : 1f);
        canvas.drawText(heading, pad, titleHeight - pad, title);

        float density = getResources().getDisplayMetrics().density;
        for (int z = 0; z < zones.length; z++) {
            boolean target = false;
            for (Chip c : chips) {
                if (c.pointer != -1 && zoneAt(c.x, c.y) == z && z != c.zone) {
                    target = true;
                }
            }
            zoneFill.setColor(target ? 0xFFFFF3C4 : 0xFFFFFFFF);
            zoneLine.setColor(target ? 0xFFFFA000 : 0xFFFFD060);
            zoneLine.setStrokeWidth((target ? 3f : 2f) * density);
            canvas.drawRoundRect(zones[z], corner, corner, zoneFill);
            canvas.drawRoundRect(zones[z], corner, corner, zoneLine);
            int count = 0;
            for (Chip c : chips) {
                if (c.zone == z && c.pointer == -1) {
                    count++;
                }
            }
            canvas.drawText(getContext().getString(ZONES[z]) + " (" + count + ")", zones[z].left + pad,
                    zones[z].top + labelHeight - pad / 2f, zoneLabel);
        }

        Paint.FontMetrics fm = emoji.getFontMetrics();
        float baseline = -(fm.ascent + fm.descent) / 2f;
        for (Chip c : order) {
            boolean held = c.pointer != -1;
            float half = size / 2f * (held ? 1.15f : 1f);
            scratch.set(c.x - half, c.y - half, c.x + half, c.y + half);
            chipFill.setColor(FILL[c.index]);
            if (held) {
                chipFill.setShadowLayer(6f * density, 0, 3f * density, 0x66000000);
            } else {
                chipFill.clearShadowLayer();
            }
            canvas.drawRoundRect(scratch, corner, corner, chipFill);
            canvas.drawRoundRect(scratch, corner, corner, chipLine);
            canvas.drawText(EMOJI[c.index], c.x, c.y + baseline, emoji);
        }
    }
}
