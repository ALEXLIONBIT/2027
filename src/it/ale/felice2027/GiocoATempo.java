package it.ale.felice2027;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.SystemClock;

/** Partita di 30 secondi: attesa, gioco, fine. */
abstract class GiocoATempo extends Gioco {
    private static final float DURATA = 30f;
    protected int punti;
    private int stato; // 0 attesa, 1 in corso, 2 finita
    private float resto = DURATA;
    private long ultimo, fine;

    GiocoATempo(Context c) {
        super(c);
    }

    abstract String chiave();
    abstract String titolo();
    abstract String istruzioni();
    abstract void azzera();
    abstract void aggiorna(float dt);
    abstract void colpisci(float x, float y);
    abstract void disegnaGioco(Canvas c);

    @Override
    void reset() {
        stato = 0;
        punti = 0;
        resto = DURATA;
        azzera();
        invalidate();
    }

    @Override
    void tocco(float x, float y) {
        if (stato == 0) {
            stato = 1;
            ultimo = SystemClock.uptimeMillis();
        } else if (stato == 1) {
            colpisci(x, y);
        } else if (SystemClock.uptimeMillis() - fine > 1000) {
            reset();
        }
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        sfumatura(c, 220);
        if (stato == 1) {
            long ora = SystemClock.uptimeMillis();
            float dt = Math.min((ora - ultimo) / 1000f, 0.05f);
            ultimo = ora;
            resto -= dt;
            aggiorna(dt);
            if (resto <= 0) {
                stato = 2;
                fine = ora;
                if (punti > record().getInt(chiave(), 0)) record().edit().putInt(chiave(), punti).apply();
            }
        }
        if (stato == 1) {
            disegnaGioco(c);
            testo(c, "Punti " + punti + "   Tempo " + (int) Math.ceil(resto), w / 2, h * 0.07f, 0.06f, Color.WHITE);
            postInvalidateOnAnimation();
        } else {
            testo(c, titolo(), w / 2, h * 0.3f, 0.08f, Color.WHITE);
            if (stato == 0) {
                testo(c, istruzioni(), w / 2, h * 0.45f, 0.045f, Color.WHITE);
                testo(c, "Tocca per iniziare", w / 2, h * 0.6f, 0.06f, Color.YELLOW);
            } else {
                testo(c, "Punti: " + punti, w / 2, h * 0.46f, 0.11f, Color.YELLOW);
                testo(c, "Tocca per rigiocare", w / 2, h * 0.62f, 0.055f, Color.WHITE);
            }
            testo(c, "Record: " + record().getInt(chiave(), 0), w / 2, h * 0.75f, 0.05f, Color.WHITE);
        }
    }
}
