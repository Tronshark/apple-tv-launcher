package com.tronshark.apple;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;
import java.util.Calendar;

public class AnalogClockView extends View {
    private final Paint circle = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hand = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tick = new Paint(Paint.ANTI_ALIAS_FLAG);

    public AnalogClockView(Context context) {
        super(context);
        circle.setColor(0x55FFFFFF);
        circle.setStyle(Paint.Style.STROKE);
        circle.setStrokeWidth(dp(3));
        hand.setColor(Color.WHITE);
        hand.setStrokeCap(Paint.Cap.ROUND);
        tick.setColor(0xCCFFFFFF);
        tick.setStrokeWidth(dp(2));
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        float w = getWidth(), h = getHeight();
        float r = Math.min(w, h) / 2f - dp(8);
        float cx = w / 2f, cy = h / 2f;
        c.drawCircle(cx, cy, r, circle);
        for (int i = 0; i < 12; i++) {
            double a = Math.toRadians(i * 30 - 90);
            float inner = r - dp(i % 3 == 0 ? 16 : 10);
            c.drawLine(cx + (float)Math.cos(a)*inner, cy + (float)Math.sin(a)*inner,
                    cx + (float)Math.cos(a)*(r-dp(4)), cy + (float)Math.sin(a)*(r-dp(4)), tick);
        }
        Calendar cal = Calendar.getInstance();
        int ms = cal.get(Calendar.MILLISECOND);
        float sec = cal.get(Calendar.SECOND) + ms / 1000f;
        float min = cal.get(Calendar.MINUTE) + sec / 60f;
        float hr = cal.get(Calendar.HOUR) + min / 60f;
        drawHand(c, cx, cy, hr * 30f, r * 0.55f, dp(6));
        drawHand(c, cx, cy, min * 6f, r * 0.78f, dp(4));
        hand.setColor(0xFFFF6A5A);
        drawHand(c, cx, cy, sec * 6f, r * 0.86f, dp(2));
        hand.setColor(Color.WHITE);
        c.drawCircle(cx, cy, dp(5), hand);
        postInvalidateOnAnimation();
    }

    private void drawHand(Canvas c, float cx, float cy, float deg, float len, float width) {
        double a = Math.toRadians(deg - 90);
        hand.setStrokeWidth(width);
        c.drawLine(cx, cy, cx + (float)Math.cos(a)*len, cy + (float)Math.sin(a)*len, hand);
    }

    private float dp(float v) { return v * getResources().getDisplayMetrics().density; }
}
