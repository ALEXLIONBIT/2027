package it.ale.felice2027;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;
import java.util.Random;

/** Base comune: tocchi, colori, scritte e record. */
abstract class Gioco extends View {
    protected final Random r = new Random();
    protected final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    Gioco(Context c) {
        super(c);
    }

    abstract void reset();

    abstract void tocco(float x, float y);

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int a = e.getActionMasked();
        if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_POINTER_DOWN) {
            int i = e.getActionIndex();
            tocco(e.getX(i), e.getY(i));
            invalidate();
        } else if (a == MotionEvent.ACTION_UP) {
            performClick();
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    static int colore(float hue, float s, float v) {
        return Color.HSVToColor(new float[] {(hue % 360 + 360) % 360, s, v});
    }

    protected void sfumatura(Canvas c, float hue) {
        p.setShader(new LinearGradient(0, 0, getWidth(), getHeight(), colore(hue, 0.8f, 0.55f),
                colore(hue + 70, 0.85f, 0.25f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, getWidth(), getHeight(), p);
        p.setShader(null);
    }

    /** Scritta centrata; size è una frazione della larghezza. */
    protected void testo(Canvas c, String s, float x, float y, float size, int color) {
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setTextSize(getWidth() * size);
        p.setColor(color);
        p.setShadowLayer(10, 0, 3, Color.BLACK);
        c.drawText(s, x, y, p);
        p.clearShadowLayer();
    }

    protected SharedPreferences record() {
        return getContext().getSharedPreferences("record", Context.MODE_PRIVATE);
    }
}
