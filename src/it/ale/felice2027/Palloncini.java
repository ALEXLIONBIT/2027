package it.ale.felice2027;

import android.content.Context;
import android.graphics.*;
import java.util.ArrayList;

final class Palloncini extends GiocoATempo {
    private final ArrayList<float[]> palloni = new ArrayList<>(); // x, y, velocità, raggio, tinta
    private float attesa;

    Palloncini(Context c) {
        super(c);
    }

    String chiave() { return "palloncini"; }
    String titolo() { return "Scoppia i palloncini"; }
    String istruzioni() { return "Toccali prima che volino via"; }

    void azzera() {
        palloni.clear();
        attesa = 0;
    }

    void aggiorna(float dt) {
        attesa -= dt;
        if (attesa <= 0) {
            float raggio = getWidth() * (0.065f + r.nextFloat() * 0.045f);
            palloni.add(new float[] {raggio + r.nextFloat() * (getWidth() - 2 * raggio), getHeight() + raggio,
                    getHeight() * (0.2f + r.nextFloat() * 0.25f), raggio, r.nextInt(360)});
            attesa = 0.3f;
        }
        for (float[] b : palloni) b[1] -= b[2] * dt;
        palloni.removeIf(b -> b[1] < -2 * b[3]);
    }

    void colpisci(float x, float y) {
        for (int i = palloni.size() - 1; i >= 0; i--) {
            float[] b = palloni.get(i);
            if (Math.hypot(x - b[0], y - b[1]) < b[3] * 1.3f) {
                palloni.remove(i);
                punti++;
                return;
            }
        }
    }

    void disegnaGioco(Canvas c) {
        for (float[] b : palloni) {
            p.setColor(Color.WHITE);
            p.setStrokeWidth(3);
            c.drawLine(b[0], b[1] + b[3] * 1.2f, b[0], b[1] + b[3] * 2.6f, p);
            p.setColor(colore(b[4], 0.85f, 1f));
            c.drawOval(b[0] - b[3], b[1] - b[3] * 1.2f, b[0] + b[3], b[1] + b[3] * 1.2f, p);
            p.setColor(0x88FFFFFF);
            c.drawCircle(b[0] - b[3] * 0.35f, b[1] - b[3] * 0.5f, b[3] * 0.2f, p);
        }
    }
}
