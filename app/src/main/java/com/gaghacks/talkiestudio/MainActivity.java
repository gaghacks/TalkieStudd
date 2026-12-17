package com.gaghacks.talkiestudio;

import android.app.Activity;
import android.os.Bundle;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private EditText original, edited;
    private android.content.SharedPreferences prefs;
    private TextView heading(String text) {
        TextView v = new TextView(this); v.setText(text); v.setTextSize(17);
        v.setTypeface(null, Typeface.BOLD); v.setPadding(0, 18, 0, 8); return v;
    }
    private EditText editor(String hint) {
        EditText e = new EditText(this); e.setHint(hint); e.setMinLines(5);
        e.setGravity(Gravity.TOP); e.setTextSize(15); e.setPadding(14, 12, 14, 12);
        e.setBackgroundResource(android.R.drawable.edit_text); return e;
    }
    private Button button(String label, LinearLayout root) {
        Button b = new Button(this); b.setText(label); root.addView(b); return b;
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("openings", MODE_PRIVATE);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 18, 20, 24); scroll.addView(root); setContentView(scroll);
        TextView title = new TextView(this); title.setText("Talkie Opening Studio");
        title.setTextSize(25); title.setTypeface(null, Typeface.BOLD); root.addView(title);
        TextView note = new TextView(this);
        note.setText("Save the original and your replacement. The optional accessibility overlay attempts to cover matching opening text in Talkie on this phone.");
        note.setTextSize(14); note.setPadding(0, 8, 0, 12); root.addView(note);
        root.addView(heading("Original opening"));
        original = editor("Paste the exact opening text shown in Talkie..."); root.addView(original);
        root.addView(heading("Your edited opening"));
        edited = editor("Write the replacement opening..."); root.addView(edited);
        original.setText(prefs.getString("original", "")); edited.setText(prefs.getString("edited", ""));
        Button save = button("Save both versions", root);
        save.setOnClickListener(v -> {
            prefs.edit().putString("original", original.getText().toString())
                .putString("edited", edited.getText().toString()).apply();
            Toast.makeText(this, "Saved on this device", Toast.LENGTH_SHORT).show();
        });
        Button accessibility = button("Enable Talkie screen replacement", root);
        accessibility.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        Button copy = button("Copy edited opening", root);
        copy.setOnClickListener(v -> {
            String value = edited.getText().toString();
            if (value.trim().isEmpty()) { Toast.makeText(this, "Nothing to copy yet", Toast.LENGTH_SHORT).show(); return; }
            ClipboardManager cm = (ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("Edited Talkie opening", value));
            Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_LONG).show();
        });
        Button clear = button("Clear editors", root);
        clear.setOnClickListener(v -> { original.setText(""); edited.setText(""); });
        TextView info = new TextView(this);
        info.setText("\nHow to use: save both versions, tap Enable, find Talkie Opening replacement in Android Accessibility settings and turn it on, then reopen Talkie. The overlay only works if Talkie's accessibility tree exposes the exact original text. It changes only what is displayed on your phone; it does not change Talkie's server-side prompt or other users' view. Turn the service off in Accessibility settings to disable it.");
        info.setTextSize(13); root.addView(info);
    }
}
