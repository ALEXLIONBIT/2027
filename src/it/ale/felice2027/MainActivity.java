package it.ale.felice2027;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** Menu principale e passaggio tra festa e minigiochi. */
public class MainActivity extends Activity {
    private boolean inGioco;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        menu();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private Button pulsante(String testo, int colore, Runnable azione) {
        Button b = new Button(this);
        b.setText(testo);
        b.setAllCaps(false);
        b.setTextSize(20);
        b.setTextColor(Color.WHITE);
        GradientDrawable g = new GradientDrawable();
        g.setColor(colore);
        g.setCornerRadius(dp(28));
        b.setBackground(g);
        b.setOnClickListener(v -> azione.run());
        return b;
    }

    private void menu() {
        inGioco = false;
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.setPadding(dp(32), dp(40), dp(32), dp(24));
        l.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[] {0xFF4A148C, 0xFF0D47A1, 0xFF006064}));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.ic_launcher);
        l.addView(logo, new LinearLayout.LayoutParams(dp(150), dp(150)));

        TextView titolo = new TextView(this);
        titolo.setText("Felice 2027!");
        titolo.setTextSize(36);
        titolo.setTextColor(Color.WHITE);
        titolo.setGravity(Gravity.CENTER);
        titolo.setPadding(0, dp(12), 0, dp(20));
        l.addView(titolo);

        aggiungi(l, pulsante("🎆  Festa", 0xFFE91E63, () -> apri(new Festa(this))));
        aggiungi(l, pulsante("🎈  Palloncini", 0xFFF57C00, () -> apri(new Palloncini(this))));
        aggiungi(l, pulsante("🎯  Acchiappa il 2027", 0xFF2E7D32, () -> apri(new Acchiappa(this))));
        aggiungi(l, pulsante("🃏  Memory", 0xFF7B1FA2, () -> apri(new Memory(this))));
        aggiungi(l, pulsante("↺  Azzera i record", 0xFF546E7A, this::azzera));
        setContentView(l);
    }

    private void aggiungi(LinearLayout l, Button b) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(58));
        lp.topMargin = dp(12);
        l.addView(b, lp);
    }

    private void azzera() {
        new AlertDialog.Builder(this)
                .setMessage("Cancellare tutti i record?")
                .setNegativeButton("No", null)
                .setPositiveButton("Sì", (d, w) -> {
                    getSharedPreferences("record", Context.MODE_PRIVATE).edit().clear().apply();
                    Toast.makeText(this, "Record azzerati", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void apri(Gioco gioco) {
        inGioco = true;
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackgroundColor(Color.BLACK);
        l.setPadding(0, dp(32), 0, 0); // foro della fotocamera

        LinearLayout barra = new LinearLayout(this);
        barra.setPadding(dp(8), dp(4), dp(8), dp(4));
        LinearLayout.LayoutParams meta = new LinearLayout.LayoutParams(0, dp(48), 1);
        meta.setMargins(dp(4), 0, dp(4), 0);
        barra.addView(pulsante("←  Menu", 0xFF37474F, this::menu), meta);
        barra.addView(pulsante("↺  Reset", 0xFFC62828, gioco::reset), new LinearLayout.LayoutParams(meta));
        l.addView(barra);
        l.addView(gioco, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(l);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (inGioco) menu();
        else super.onBackPressed();
    }
}
