package com.strikearena.mobile;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private VillageView game;
    private TextView status;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512 | 4096);
        FrameLayout root = new FrameLayout(this);
        game = new VillageView(this);
        root.addView(game);
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(18, 10, 18, 10);
        top.setBackgroundColor(0x990D1725);
        TextView title = new TextView(this);
        title.setText("STRIKE ARENA  •  VILLAGE");
        title.setTextColor(Color.WHITE); title.setTextSize(17); title.setPadding(8, 4, 18, 4);
        top.addView(title);
        Button room1 = makeButton("1v1 xona");
        Button room4 = makeButton("4v4 xona");
        Button explore = makeButton("Erkin sayr");
        top.addView(room1); top.addView(room4); top.addView(explore);
        status = new TextView(this);
        status.setText("Qishloqni o‘rganing");
        status.setTextColor(Color.WHITE); status.setTextSize(13);
        status.setPadding(14, 8, 14, 8);
        top.addView(status);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP);
        root.addView(top, tp);
        LinearLayout controls = new LinearLayout(this);
        controls.setPadding(18, 8, 18, 16);
        controls.setGravity(Gravity.BOTTOM);
        Button left = makeButton("◀");
        Button forward = makeButton("▲");
        Button back = makeButton("▼");
        Button right = makeButton("▶");
        controls.addView(left); controls.addView(forward); controls.addView(back); controls.addView(right);
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        root.addView(controls, cp);
        bindMove(left, -1, 0); bindMove(right, 1, 0); bindMove(forward, 0, 1); bindMove(back, 0, -1);
        room1.setOnClickListener(v -> status.setText("1v1 xona tanlandi • sayr rejimi"));
        room4.setOnClickListener(v -> status.setText("4v4 xona tanlandi • sayr rejimi"));
        explore.setOnClickListener(v -> status.setText("Erkin sayr rejimi"));
        setContentView(root);
    }
    private Button makeButton(String text) {
        Button b = new Button(this); b.setText(text); b.setTextColor(Color.WHITE);
        b.setTextSize(12); b.setAllCaps(false); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xCC176B87));
        return b;
    }
    private void bindMove(Button b, float x, float z) {
        b.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) game.setMove(x, z);
            if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) game.setMove(0, 0);
            return true;
        });
    }
    @Override protected void onPause() { super.onPause(); if (game != null) game.onPause(); }
    @Override protected void onResume() { super.onResume(); if (game != null) game.onResume(); }
}
