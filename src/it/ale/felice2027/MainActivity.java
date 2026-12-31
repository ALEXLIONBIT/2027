package it.ale.felice2027;

import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import java.util.ArrayList;
import java.util.Random;

/** Tocca lo schermo: cambia colore e compare un nuovo 2027. */
public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(new Festa(this));
    }

    static final class Scritta {
        float x, y, size, angle, hue;
        int stile, font;
    }

    static final class Festa extends View {
        private final Random r = new Random();
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ArrayList<Scritta> scritte = new ArrayList<>();
        private final Typeface[] fonts = {
            Typeface.create("sans-serif-black", Typeface.NORMAL),
            Typeface.create("serif", Typeface.BOLD_ITALIC),
            Typeface.create("monospace", Typeface.BOLD),
            Typeface.create("cursive", Typeface.BOLD),
            Typeface.create("casual", Typeface.BOLD),
            Typeface.create("sans-serif-thin", Typeface.NORMAL),
            Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC),
            Typeface.create("serif-monospace", Typeface.NORMAL),
        };
        private float sfondo = -1;

        Festa(Context c) {
            super(c);
            setLayerType(LAYER_TYPE_SOFTWARE, null);
        }

        private static int colore(float hue, float s, float v) {
            return Color.HSVToColor(new float[] {(hue % 360 + 360) % 360, s, v});
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (e.getActionMasked() != MotionEvent.ACTION_DOWN
                    && e.getActionMasked() != MotionEvent.ACTION_POINTER_DOWN) return true;
            int i = e.getActionIndex();
            sfondo = (Math.max(sfondo, 0) + 60 + r.nextInt(240)) % 360;
            Scritta s = new Scritta();
            s.x = e.getX(i);
            s.y = e.getY(i);
            s.size = getWidth() * (0.14f + r.nextFloat() * 0.18f);
            s.angle = r.nextInt(61) - 30;
            s.hue = sfondo + 150 + r.nextInt(60);
            s.stile = r.nextInt(5);
            s.font = r.nextInt(fonts.length);
            scritte.add(s);
            if (scritte.size() > 25) scritte.remove(0);
            performClick();
            invalidate();
            return true;
        }

        @Override
        public boolean performClick() {
            return super.performClick();
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight();
            if (sfondo < 0) {
                int[] arc = new int[7];
                for (int i = 0; i < 7; i++) arc[i] = colore(i * 55, 0.85f, 1f);
                p.setShader(new LinearGradient(0, 0, w, h, arc, null, Shader.TileMode.CLAMP));
            } else {
                p.setShader(new LinearGradient(0, 0, w, h, colore(sfondo, 0.9f, 0.95f),
                        colore(sfondo + 50, 0.9f, 0.55f), Shader.TileMode.CLAMP));
            }
            c.drawRect(0, 0, w, h, p);
            p.setShader(null);

            Random fisso = new Random(scritte.size() * 31L + 7);
            for (int i = 0; i < 120; i++) {
                p.setColor(colore(fisso.nextInt(360), 0.7f, 1f));
                c.drawCircle(fisso.nextFloat() * w, fisso.nextFloat() * h, 5 + fisso.nextInt(12), p);
            }

            for (Scritta s : scritte) disegna(c, s);

            p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(fonts[0]);
            p.setColor(Color.WHITE);
            p.setShadowLayer(16, 0, 4, Color.BLACK);
            p.setTextSize(w * 0.085f);
            c.drawText("Felice Anno Nuovo!", w / 2, h * 0.12f, p);
            if (scritte.isEmpty()) {
                p.setTextSize(w * 0.34f);
                c.drawText("2027", w / 2, h * 0.52f, p);
                p.setTextSize(w * 0.055f);
                c.drawText("Tocca lo schermo \uD83C\uDF89", w / 2, h * 0.88f, p);
            }
            p.clearShadowLayer();
        }

        private void disegna(Canvas c, Scritta s) {
            c.save();
            c.rotate(s.angle, s.x, s.y);
            p.setTypeface(fonts[s.font]);
            p.setTextSize(s.size);
            p.setTextAlign(Paint.Align.CENTER);
            int col = colore(s.hue, 0.9f, 1f);
            float y = s.y + s.size * 0.35f;
            p.setColor(col);
            if (s.stile == 0) {
                p.setShadowLayer(14, 8, 8, Color.BLACK);
                c.drawText("2027", s.x, y, p);
            } else if (s.stile == 1) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(s.size * 0.06f);
                p.setColor(Color.WHITE);
                c.drawText("2027", s.x, y, p);
            } else if (s.stile == 2) {
                p.setShadowLayer(s.size * 0.25f, 0, 0, col);
                c.drawText("2027", s.x, y, p);
                p.setColor(Color.WHITE);
                c.drawText("2027", s.x, y, p);
            } else if (s.stile == 3) {
                int[] arc = new int[6];
                for (int i = 0; i < 6; i++) arc[i] = colore(s.hue + i * 60, 0.9f, 1f);
                float m = p.measureText("2027") / 2;
                p.setShader(new LinearGradient(s.x - m, y, s.x + m, y, arc, null, Shader.TileMode.CLAMP));
                c.drawText("2027", s.x, y, p);
            } else {
                p.setColor(Color.BLACK);
                for (int i = 12; i > 0; i -= 2) c.drawText("2027", s.x + i, y + i, p);
                p.setColor(col);
                c.drawText("2027", s.x, y, p);
            }
            p.setShader(null);
            p.clearShadowLayer();
            p.setStyle(Paint.Style.FILL);
            c.restore();
        }
    }
}
