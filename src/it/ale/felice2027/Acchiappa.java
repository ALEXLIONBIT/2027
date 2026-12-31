package it.ale.felice2027;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;

final class Acchiappa extends GiocoATempo {
    private static final String[] NUMERI = {"2027", "2026", "2072", "2207"};
    private final float[][] pos = new float[NUMERI.length][3]; // x, y, tinta
    private float salto;

    Acchiappa(Context c) {
        super(c);
    }

    String chiave() { return "acchiappa"; }
    String titolo() { return "Acchiappa il 2027"; }
    String istruzioni() { return "Solo il 2027! Gli altri tolgono punti"; }

    void azzera() {
        salto = 0;
    }

    /** Celle diverse di una griglia 3x5, così i numeri non si sovrappongono. */
    private void sposta() {
        boolean[] occupata = new boolean[15];
        for (float[] q : pos) {
            int cella;
            do cella = r.nextInt(15);
            while (occupata[cella]);
            occupata[cella] = true;
            q[0] = getWidth() * (cella % 3 * 2 + 1) / 6f;
            q[1] = getHeight() * (0.2f + cella / 3 * 0.16f);
            q[2] = r.nextInt(360);
        }
        salto = Math.max(0.7f, 1.4f - punti * 0.035f);
    }

    void aggiorna(float dt) {
        salto -= dt;
        if (salto <= 0) sposta();
    }

    void colpisci(float x, float y) {
        for (int i = 0; i < pos.length; i++) {
            if (Math.abs(x - pos[i][0]) < getWidth() / 6f && Math.abs(y - pos[i][1]) < getHeight() * 0.06f) {
                punti = i == 0 ? punti + 1 : Math.max(0, punti - 1);
                sposta();
                return;
            }
        }
    }

    void disegnaGioco(Canvas c) {
        for (int i = 0; i < pos.length; i++)
            testo(c, NUMERI[i], pos[i][0], pos[i][1] + getWidth() * 0.035f, 0.1f, colore(pos[i][2], 0.55f, 1f));
    }
}
