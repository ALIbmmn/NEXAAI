package com.alishabani.nexaai;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Locale;

/** Voice-first NEXA AI starter. General Qwen inference is not bundled in this starter. */
public class MainActivity extends Activity {
    private static final int REQUEST_MIC = 410;
    private TextView status;
    private Button listenButton;
    private SpeechRecognizer recognizer;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean listening = false;
    private SharedPreferences memory;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        memory = getSharedPreferences("nexa_memory", MODE_PRIVATE);
        showSplash();
    }

    private void showSplash() {
        LinearLayout splash = new LinearLayout(this);
        splash.setOrientation(LinearLayout.VERTICAL);
        splash.setGravity(Gravity.CENTER);
        splash.setPadding(28, 28, 28, 28);
        splash.setBackgroundColor(Color.rgb(5, 15, 31));

        TextView logo = new TextView(this);
        logo.setText("✦");
        logo.setTextColor(Color.rgb(65, 215, 255));
        logo.setTextSize(72);
        logo.setGravity(Gravity.CENTER);
        logo.setAlpha(0f);
        logo.setScaleX(.65f); logo.setScaleY(.65f);
        splash.addView(logo, new LinearLayout.LayoutParams(-1, -2));

        TextView name = new TextView(this);
        name.setText("NEXA AI");
        name.setTextColor(Color.WHITE);
        name.setTextSize(34);
        name.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        name.setGravity(Gravity.CENTER);
        name.setAlpha(0f);
        splash.addView(name);

        TextView creator = new TextView(this);
        creator.setText("سازنده: علی شبانی");
        creator.setTextColor(Color.rgb(130, 190, 220));
        creator.setTextSize(16);
        creator.setGravity(Gravity.CENTER);
        creator.setPadding(0, 18, 0, 0);
        splash.addView(creator);

        setContentView(splash);
        logo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(900).setInterpolator(new AccelerateDecelerateInterpolator()).start();
        name.animate().alpha(1f).setStartDelay(350).setDuration(850).start();
        handler.postDelayed(this::buildVoiceScreen, 2300);
    }

    private void buildVoiceScreen() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setPadding(24, 30, 24, 24);
        page.setBackgroundColor(Color.rgb(8, 19, 37));

        TextView title = new TextView(this);
        title.setText("NEXA AI");
        title.setTextColor(Color.rgb(75, 215, 255));
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        page.addView(title);

        TextView creator = new TextView(this);
        creator.setText("سازنده من علی شبانی است");
        creator.setTextColor(Color.LTGRAY);
        creator.setTextSize(14);
        creator.setGravity(Gravity.CENTER);
        creator.setPadding(0, 8, 0, 22);
        page.addView(creator);

        TextView robot = new TextView(this);
        robot.setText("🤖");
        robot.setTextSize(88);
        robot.setGravity(Gravity.CENTER);
        page.addView(robot, new LinearLayout.LayoutParams(-1, 0, 1));

        status = new TextView(this);
        status.setText("سلام! من نکسا هستم. دکمه را بزن و صحبت کن.");
        status.setTextColor(Color.WHITE);
        status.setTextSize(17);
        status.setGravity(Gravity.CENTER);
        status.setPadding(8, 16, 8, 20);
        page.addView(status);

        listenButton = new Button(this);
        listenButton.setText("🎙  برای صحبت لمس کن");
        listenButton.setTextSize(18);
        page.addView(listenButton, new LinearLayout.LayoutParams(-1, -2));

        Button stopButton = new Button(this);
        stopButton.setText("توقف صدا");
        page.addView(stopButton, new LinearLayout.LayoutParams(-1, -2));
        setContentView(page);

        listenButton.setOnClickListener(v -> requestAndListen());
        stopButton.setOnClickListener(v -> { if (tts != null) tts.stop(); stopListening(); });

        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                int language = tts.setLanguage(new Locale("fa", "IR"));
                ttsReady = language != TextToSpeech.LANG_MISSING_DATA && language != TextToSpeech.LANG_NOT_SUPPORTED;
                if (!ttsReady) setStatus("برای صدای فارسی، موتور گفتار و بسته زبان فارسی را روی گوشی نصب کن.");
            }
        });
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new RecognitionListener() {
                @Override public void onReadyForSpeech(Bundle params) { setStatus("گوش می‌دهم..."); }
                @Override public void onBeginningOfSpeech() { setStatus("ادامه بده، صدایت را می‌شنوم..."); }
                @Override public void onRmsChanged(float rmsdB) { }
                @Override public void onBufferReceived(byte[] buffer) { }
                @Override public void onEndOfSpeech() { listening = false; listenButton.setEnabled(true); }
                @Override public void onError(int error) {
                    listening = false; listenButton.setEnabled(true);
                    setStatus("صدایت دریافت نشد. دوباره تلاش کن؛ تشخیص آفلاین به پشتیبانی سرویس گفتار گوشی نیاز دارد.");
                }
                @Override public void onResults(Bundle results) {
                    ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) handleSpokenText(matches.get(0));
                    listening = false; listenButton.setEnabled(true);
                }
                @Override public void onPartialResults(Bundle partialResults) { }
                @Override public void onEvent(int eventType, Bundle params) { }
            });
        } else {
            setStatus("سرویس تشخیص گفتار روی این گوشی در دسترس نیست.");
            listenButton.setEnabled(false);
        }
        speak("سلام! من نکسا هستم. آماده‌ام با تو صحبت کنم.");
    }

    private void requestAndListen() {
        if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_MIC);
            return;
        }
        startListening();
    }

    private void startListening() {
        if (recognizer == null || listening) return;
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR");
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "fa-IR");
        intent.putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false);
        intent.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true);
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);
        listening = true;
        listenButton.setEnabled(false);
        try { recognizer.startListening(intent); }
        catch (Exception e) { listening = false; listenButton.setEnabled(true); setStatus("شروع دریافت صدا ممکن نشد."); }
    }

    private void handleSpokenText(String spoken) {
        String normalized = spoken.trim();
        setStatus("تو گفتی: " + normalized);
        String answer = makeStarterReply(normalized);
        handler.postDelayed(() -> { setStatus(answer); speak(answer); }, 350);
    }

    // Small offline starter replies only. Replace this with local Qwen inference for open-ended answers.
    private String makeStarterReply(String input) {
        String s = input.toLowerCase(Locale.ROOT);
        if (s.contains("سازنده") || s.contains("علی شبانی")) return "سازنده من علی شبانی است! خوشحالم که با من صحبت می‌کنی.";
        if (s.contains("اسمت") || s.contains("نامت")) return "من نکسا هستم؛ دستیار هوشمند تو.";
        if (s.contains("سلام") || s.contains("درود")) return "سلام رفیق! چه خبر؟ امروز چه کمکی از دستم برمی‌آید؟";
        if (s.contains("خوبی") || s.contains("حالت")) return "من خوبم و آماده‌ام باهات گپ بزنم! تو چطوری؟";
        if (s.contains("خداحافظ")) return "فعلاً رفیق! هر وقت خواستی برگرد.";
        if (s.contains("شوخی") || s.contains("جوک")) return "یه ربات رفت دکتر؛ دکتر گفت مشکلت چیه؟ گفت زیادی هنگ می‌کنم!";
        if (s.contains("اسم من")) {
            String name = input.replace("اسم من", "").trim();
            if (!name.isEmpty()) { memory.edit().putString("user_name", name).apply(); return "چه اسم قشنگی! از این به بعد یادم می‌ماند که اسمت " + name + " است."; }
        }
        if (s.contains("اسمم چیه") || s.contains("نام من چیه")) {
            String name = memory.getString("user_name", "");
            return name.isEmpty() ? "هنوز اسمت را بهم نگفتی." : "اسمت " + name + " است.";
        }
        return "حرفت را شنیدم، اما برای جواب دادن به سؤال‌های متنوع باید مدل هوش مصنوعی آفلاین Qwen به برنامه اضافه شود. این نسخه هنوز مغز کامل Qwen را ندارد.";
    }

    private void speak(String text) {
        if (tts != null && ttsReady) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nexa_voice_reply");
        else setStatus(text + "\n(برای شنیدن پاسخ، صدای فارسی باید روی گوشی نصب باشد.)");
    }

    private void stopListening() {
        if (recognizer != null && listening) recognizer.cancel();
        listening = false;
        if (listenButton != null) listenButton.setEnabled(true);
    }

    private void setStatus(String value) { if (status != null) status.setText(value); }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQUEST_MIC) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) startListening();
            else setStatus("برای صحبت با NEXA باید اجازه میکروفون را فعال کنی.");
        }
    }

    @Override protected void onDestroy() {
        stopListening();
        if (recognizer != null) recognizer.destroy();
        if (tts != null) { tts.stop(); tts.shutdown(); }
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
