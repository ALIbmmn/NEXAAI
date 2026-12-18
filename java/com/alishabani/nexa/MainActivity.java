package com.alishabani.nexa;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;

public class MainActivity extends Activity {

    LinearLayout messages;
    EditText input;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 20, 20, 20);
        root.setBackgroundColor(Color.rgb(15, 20, 35));

        TextView title = new TextView(this);
        title.setText("NEXA AI");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        ScrollView scroll = new ScrollView(this);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(messages);

        root.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        input = new EditText(this);
        input.setHint("پیامت را بنویس...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        root.addView(input);

        Button send = new Button(this);
        send.setText("ارسال");
        root.addView(send);

        send.setOnClickListener(v -> {
            String message = input.getText().toString().trim();
            if (message.isEmpty()) return;

            addMessage("شما: " + message);

            String answer = "سلام! من NEXA هستم. پیام تو را دریافت کردم. برای پاسخ هوشمند واقعی باید موتور هوش مصنوعی به برنامه اضافه شود.";

            addMessage("NEXA: " + answer);
            input.setText("");
            scroll.post(() -> scroll.fullScroll(ViewGroup.FOCUS_DOWN));
        });

        setContentView(root);
        addMessage("سلام! من NEXA AI هستم. چطور می‌توانم کمکت کنم؟");
    }

    private void addMessage(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(Color.WHITE);
        view.setTextSize(16);
        view.setPadding(12, 12, 12, 12);
        messages.addView(view);
    }
    }گ
