package com.gaghacks.talkiestudio;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.TextView;
import android.graphics.Typeface;

public class OpeningOverlayService extends AccessibilityService {
    private WindowManager wm;
    private TextView overlay;
    private WindowManager.LayoutParams params;
    private String lastOriginal = "";
    private String lastReplacement = "";
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override public void onServiceConnected() {
        super.onServiceConnected();
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || !isTalkie(event.getPackageName())) {
            removeOverlay();
            return;
        }
        handler.removeCallbacks(scanTask);
        handler.postDelayed(scanTask, 180);
    }

    private boolean isTalkie(CharSequence pkg) {
        return pkg != null && "com.weaver.app.prod".contentEquals(pkg);
    }

    private final Runnable scanTask = new Runnable() {
        @Override public void run() {
            android.content.SharedPreferences prefs = getSharedPreferences("openings", MODE_PRIVATE);
            String original = prefs.getString("original", "").trim();
            String replacement = prefs.getString("edited", "");
            if (original.isEmpty() || replacement.isEmpty()) { removeOverlay(); return; }
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root == null) { removeOverlay(); return; }
            Rect found = new Rect();
            boolean matched = findText(root, original, found);
            root.recycle();
            if (!matched || found.width() < 20 || found.height() < 10) { removeOverlay(); return; }
            showOverlay(found, replacement);
        }
    };

    private boolean findText(AccessibilityNodeInfo node, String target, Rect out) {
        if (node == null) return false;
        CharSequence text = node.getText();
        if (text != null && text.toString().contains(target)) {
            node.getBoundsInScreen(out);
            return true;
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                boolean hit = findText(child, target, out);
                child.recycle();
                if (hit) return true;
            }
        }
        return false;
    }

    private void showOverlay(Rect bounds, String text) {
        if (wm == null) return;
        if (overlay == null) {
            overlay = new TextView(this);
            overlay.setTextColor(Color.WHITE);
            overlay.setBackgroundColor(Color.rgb(38, 38, 42));
            overlay.setTextSize(15);
            overlay.setTypeface(null, Typeface.NORMAL);
            overlay.setPadding(10, 8, 10, 8);
            overlay.setGravity(Gravity.TOP | Gravity.START);
            params = new WindowManager.LayoutParams(
                Math.max(120, bounds.width()), Math.max(48, bounds.height()),
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
            params.gravity = Gravity.TOP | Gravity.START;
            try { wm.addView(overlay, params); } catch (Exception ignored) { overlay = null; return; }
        }
        overlay.setText(text);
        params.x = bounds.left;
        params.y = bounds.top;
        params.width = Math.max(120, bounds.width());
        params.height = Math.max(48, bounds.height());
        try { wm.updateViewLayout(overlay, params); } catch (Exception ignored) {}
    }

    private void removeOverlay() {
        if (overlay != null && wm != null) {
            try { wm.removeView(overlay); } catch (Exception ignored) {}
            overlay = null;
        }
    }

    @Override public void onInterrupt() { removeOverlay(); }
    @Override public void onDestroy() { removeOverlay(); super.onDestroy(); }
}
