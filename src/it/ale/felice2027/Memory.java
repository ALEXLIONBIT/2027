package it.ale.felice2027;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;

final class Memory extends Gioco {
    private static final String[] FACCE = {"🎆", "🥂", "🎉", "🍾", "🎊", "⭐", "🎁", "🕛"};
    private final int[] carte = new int[16];
    private final boolean[] trovata = new boolean[16];
    private int prima = -1, seconda = -1, mosse, coppie;
    private final Runnable nascondi = () -> {
        prima = seconda = -1;
        invalidate();
    };

    Memory(Context c) {
        super(c);
        reset();
    }

    @Override
    void reset() {
        removeCallbacks(nascondi);
        for (int i = 0; i < 16; i++) {
            carte[i] = i / 2;
            trovata[i] = false;
        }
        for (int i = 15; i > 0; i--) {
            int j = r.nextInt(i + 1), t = carte[i];
            carte[i] = carte[j];
            carte[j] = t;
        }
        prima = seconda = -1;
        mosse = coppie = 0;
        invalidate();
    }

    private float lato() {
        return Math.min(getWidth() * 0.94f / 4, getHeight() * 0.62f / 4);
    }

    private float sinistra() { return (getWidth() - 4 * lato()) / 2; }

    private float alto() { return getHeight() * 0.18f; }

    @Override
    void tocco(float x, float y) {
        if (coppie == 8 || seconda >= 0) return;
        int col = (int) Math.floor((x - sinistra()) / lato()), rig = (int) Math.floor((y - alto()) / lato());
        if (col < 0 || col > 3 || rig < 0 || rig > 3) return;
        int i = rig * 4 + col;
        if (trovata[i] || i == prima) return;
        if (prima < 0) {
            prima = i;
            return;
        }
        seconda = i;
        mosse++;
        if (carte[prima] == carte[seconda]) {
            trovata[prima] = trovata[seconda] = true;
            prima = seconda = -1;
            if (++coppie == 8) {
                int best = record().getInt("memory", 0);
                if (best == 0 || mosse < best) record().edit().putInt("memory", mosse).apply();
            }
        } else {
            postDelayed(nascondi, 800);
        }
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), l = lato();
        sfumatura(c, 290);
        testo(c, "Memory di Capodanno", w / 2, h * 0.07f, 0.065f, Color.WHITE);
        testo(c, "Mosse: " + mosse, w / 2, h * 0.13f, 0.05f, Color.YELLOW);
        for (int i = 0; i < 16; i++) {
            float x = sinistra() + i % 4 * l, y = alto() + i / 4 * l;
            boolean su = trovata[i] || i == prima || i == seconda;
            p.setColor(su ? Color.WHITE : colore(i * 22, 0.75f, 0.95f));
            c.drawRoundRect(x + 8, y + 8, x + l - 8, y + l - 8, 28, 28, p);
            testo(c, su ? FACCE[carte[i]] : "?", x + l / 2, y + l * 0.66f, 0.11f, Color.WHITE);
        }
        int best = record().getInt("memory", 0);
        String sotto = coppie == 8 ? "Bravo! Premi Reset per rigiocare"
                : best == 0 ? "Trova le 8 coppie" : "Record: " + best + " mosse";
        testo(c, sotto, w / 2, alto() + 4 * l + h * 0.08f, 0.048f, Color.WHITE);
    }
}
