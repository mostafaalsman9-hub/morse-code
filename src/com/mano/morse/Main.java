package com.mano.morse;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Vibrator;
import android.text.*;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0B0E17"), CARD = Color.parseColor("#1A2133"), AM = Color.parseColor("#FBBF24"), TXT = Color.parseColor("#F4F6FF"), SUB = Color.parseColor("#97A0BC");
    static final String[][] M = {{"A",".-"},{"B","-..."},{"C","-.-."},{"D","-.."},{"E","."},{"F","..-."},{"G","--."},{"H","...."},{"I",".."},{"J",".---"},{"K","-.-"},{"L",".-.."},{"M","--"},{"N","-."},{"O","---"},{"P",".--."},{"Q","--.-"},{"R",".-."},{"S","..."},{"T","-"},{"U","..-"},{"V","...-"},{"W",".--"},{"X","-..-"},{"Y","-.--"},{"Z","--.."},
        {"0","-----"},{"1",".----"},{"2","..---"},{"3","...--"},{"4","....-"},{"5","....."},{"6","-...."},{"7","--..."},{"8","---.."},{"9","----."},
        {"ا",".-"},{"ب","-..."},{"ت","-"},{"ث","-.-."},{"ج",".---"},{"ح","...."},{"خ","---"},{"د","-.."},{"ذ","--.."},{"ر",".-."},{"ز","---."},{"س","..."},{"ش","----"},{"ص","-..-"},{"ض","...-"},{"ط","..-"},{"ظ","-.--"},{"ع",".-.-"},{"غ","--."},{"ف","..-."},{"ق","--.-"},{"ك","-.-"},{"ل",".-.."},{"م","--"},{"ن","-."},{"ه","..-.."},{"و",".--"},{"ي",".."}};
    Map<String, String> enc = new HashMap<>(), dec = new HashMap<>(), decAr = new HashMap<>();
    EditText in; TextView out, flash; Handler h = new Handler(); boolean playing; Vibrator vib; ToneGenerator tone; boolean toMorse = true; LinearLayout modeRow;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); vib = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        for (String[] e : M) { enc.put(e[0], e[1]); boolean ar = e[0].charAt(0) >= 0x0600; if (!ar) dec.put(e[1], e[0]); else if (!decAr.containsKey(e[1])) decAr.put(e[1], e[0]); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("📡 مورس", 30, AM, true)); c.addView(tv("حوّل النص إلى شفرة مورس (عربي وإنجليزي) وارسلها وميضاً واهتزازاً وصوتاً", 14, SUB, false));
        modeRow = new LinearLayout(this); c.addView(modeRow, lp(12)); drawMode();
        in = new EditText(this); in.setHint("اكتب هنا"); in.setHintTextColor(SUB); in.setTextColor(TXT); in.setTextSize(17); in.setMinLines(3); in.setGravity(Gravity.START | Gravity.TOP); in.setBackground(bg(CARD, 14)); in.setPadding(dp(12), dp(10), dp(12), dp(10)); c.addView(in, lp(10));
        in.addTextChangedListener(new TextWatcher() { public void beforeTextChanged(CharSequence s, int a, int b, int d) {} public void onTextChanged(CharSequence s, int a, int b, int d) {} public void afterTextChanged(Editable e) { convert(); } });
        out = tv("", 22, AM, true); out.setTypeface(Typeface.MONOSPACE, Typeface.BOLD); out.setLayoutDirection(View.LAYOUT_DIRECTION_LTR); out.setGravity(Gravity.START); out.setTextIsSelectable(true); out.setPadding(dp(14), dp(14), dp(14), dp(14)); out.setBackground(bg(CARD, 14)); c.addView(out, lp(10));
        flash = tv("▶️ أرسل (وميض + اهتزاز + صوت)", 16, Color.BLACK, true); flash.setGravity(Gravity.CENTER); flash.setPadding(dp(14), dp(18), dp(14), dp(18)); flash.setBackground(bg(AM, 18)); flash.setOnClickListener(v -> play()); c.addView(flash, lp(12));
        c.addView(tv("النقطة وحدة زمن، الشرطة ٣ وحدات، الفاصل بين الحروف ٣، وبين الكلمات ٧. الوميض يظهر على لون زر الإرسال والصوت من نغمة النظام.", 12, SUB, false), lp(14));
        setContentView(sv);
    }

    void drawMode() { modeRow.removeAllViews(); String[] n = {"نص ← مورس", "مورس ← نص"}; for (int i = 0; i < 2; i++) { final boolean m = i == 0; boolean on = toMorse == m; TextView t = tv(n[i], 14, on ? Color.BLACK : TXT, true); t.setPadding(dp(16), dp(9), dp(16), dp(9)); t.setBackground(bg(on ? AM : CARD, 14));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.setMarginEnd(dp(8)); t.setOnClickListener(v -> { toMorse = m; drawMode(); in.setHint(m ? "اكتب نصاً (عربي أو إنجليزي)" : "اكتب نقاط وشرطات . - والمسافة بين الحروف، و / بين الكلمات"); convert(); }); modeRow.addView(t, p); } }

    String morse() { StringBuilder s = new StringBuilder(); String t = in.getText().toString().toUpperCase(Locale.ROOT).replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا').replace('ة', 'ه').replace('ى', 'ي').replace('ئ', 'ي').replace('ؤ', 'و');
        for (String w : t.split("\\s+")) { if (w.isEmpty()) continue; if (s.length() > 0) s.append(" / "); StringBuilder x = new StringBuilder(); for (char ch : w.toCharArray()) { String m = enc.get(String.valueOf(ch)); if (m != null) { if (x.length() > 0) x.append(' '); x.append(m); } } s.append(x); } return s.toString(); }

    void convert() {
        if (toMorse) { out.setText(morse()); return; }
        StringBuilder s = new StringBuilder(); boolean ar = false; for (char ch : in.getText().toString().toCharArray()) if (ch >= 0x0600) ar = true;
        for (String w : in.getText().toString().trim().split("\\s*/\\s*")) { if (s.length() > 0) s.append(' '); for (String ch : w.trim().split("\\s+")) { if (ch.isEmpty()) continue; String r = dec.get(ch.replace('·', '.').replace('−', '-')); if (r == null) r = decAr.get(ch); s.append(r == null ? "?" : r); } }
        out.setText(s); out.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    }

    void play() {
        if (playing) { playing = false; h.removeCallbacksAndMessages(null); flash.setText("▶️ أرسل (وميض + اهتزاز + صوت)"); flash.setBackground(bg(AM, 18)); return; }
        final String m = toMorse ? out.getText().toString() : in.getText().toString(); if (m.trim().isEmpty()) return; playing = true; flash.setText("⏹️ إيقاف");
        if (tone == null) try { tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 80); } catch (Exception e) {}
        final int U = 120; long t = 0;
        for (char ch : m.toCharArray()) {
            if (ch == '.' || ch == '-' || ch == '·' || ch == '−') { final int d = (ch == '.' || ch == '·') ? U : 3 * U; h.postDelayed(() -> on(d), t); t += d + U; }
            else if (ch == ' ') t += 2 * U; else if (ch == '/') t += 4 * U;
        }
        h.postDelayed(() -> { playing = false; flash.setText("▶️ أرسل (وميض + اهتزاز + صوت)"); flash.setBackground(bg(AM, 18)); }, t + 200);
    }

    void on(final int d) { if (!playing) return; flash.setBackground(bg(Color.WHITE, 18)); try { if (vib != null) vib.vibrate(d); } catch (Exception e) {} try { if (tone != null) tone.startTone(ToneGenerator.TONE_DTMF_1, d); } catch (Exception e) {} h.postDelayed(() -> { if (playing) flash.setBackground(bg(Color.parseColor("#7C5A06"), 18)); }, d); }
}
