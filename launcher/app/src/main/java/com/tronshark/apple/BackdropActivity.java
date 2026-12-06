package com.tronshark.apple;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.widget.FrameLayout;

public class BackdropActivity extends Activity {
    private WallpaperPlayer wallpaperPlayer;
    private android.media.MediaPlayer backdropMediaPlayer;
    private android.view.TextureView backdropTexture;
    private final android.os.Handler clockHandler = new android.os.Handler();
    private android.widget.TextView digitalClock;
    private android.widget.TextView digitalAmpm;
    private android.widget.TextView digitalDate;
    private android.view.View analogClock;
    private final Runnable clockTick = new Runnable() {
        @Override public void run() {
            updateClock();
            clockHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(LauncherLocale.wrap(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                | android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF000000);
        setContentView(root);
        Config cfg = Config.load(this);
        String backdrop = getSharedPreferences(Config.SETTINGS_NAME, MODE_PRIVATE).getString("clock_backdrop_video", null);
        if (backdrop == null || backdrop.isEmpty()) {
            java.io.File demo = new java.io.File(Config.dir(this), "Demo-wallpaper.mp4");
            if (demo.isFile()) backdrop = demo.getAbsolutePath();
        }
        if ("none".equals(backdrop)) {
            // black backdrop, no wallpaper
        } else if (backdrop != null && !backdrop.isEmpty() && !"home".equals(backdrop)) {
            java.io.File f = new java.io.File(backdrop);
            if (f.exists()) {
                String lower = f.getName().toLowerCase();
                if (lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".webm") || lower.endsWith(".3gp")) {
                    backdropTexture = new android.view.TextureView(this);
                    FrameLayout.LayoutParams vlp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
                    root.addView(backdropTexture, 0, vlp);
                    final java.io.File vf = f;
                    backdropTexture.setSurfaceTextureListener(new android.view.TextureView.SurfaceTextureListener() {
                        @Override public void onSurfaceTextureAvailable(android.graphics.SurfaceTexture surface, int width, int height) { playBackdropVideo(surface, vf); }
                        @Override public void onSurfaceTextureSizeChanged(android.graphics.SurfaceTexture surface, int width, int height) {}
                        @Override public boolean onSurfaceTextureDestroyed(android.graphics.SurfaceTexture surface) { releaseBackdropVideo(); return true; }
                        @Override public void onSurfaceTextureUpdated(android.graphics.SurfaceTexture surface) {}
                    });
                } else {
                    android.widget.ImageView iv = new android.widget.ImageView(this);
                    iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                    FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
                    root.addView(iv, 0, ilp);
                    try { iv.setImageURI(android.net.Uri.fromFile(f)); } catch (Exception ignored) {}
                }
            } else {
                wallpaperPlayer = new WallpaperPlayer(this, root, cfg);
            }
        } else {
            wallpaperPlayer = new WallpaperPlayer(this, root, cfg);
        }
        addClockFace(root);
        getWindow().getDecorView().setSystemUiVisibility(0x00000406); // fullscreen-ish
    }

    private void addClockFace(FrameLayout root) {
        android.content.SharedPreferences prefs = getSharedPreferences(Config.SETTINGS_NAME, MODE_PRIVATE);
        String face = prefs.getString("backdrop_clock_face", "digital");
        String fontStyle = prefs.getString("backdrop_clock_font", "default");
        if ("none".equals(face)) return;
        if ("analog".equals(face)) {
            AnalogClockView a = new AnalogClockView(this);
            int size = (int) (Math.min(getResources().getDisplayMetrics().widthPixels, getResources().getDisplayMetrics().heightPixels) * 0.72f);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
            lp.gravity = android.view.Gravity.CENTER;
            root.addView(a, lp);
            analogClock = a;
            return;
        }
        android.widget.LinearLayout box = new android.widget.LinearLayout(this);
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        box.setGravity(android.view.Gravity.CENTER);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = android.view.Gravity.CENTER;
        root.addView(box, lp);

        android.widget.LinearLayout timeRow = new android.widget.LinearLayout(this);
        timeRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        timeRow.setGravity(android.view.Gravity.BOTTOM);
        box.addView(timeRow);

        android.graphics.Typeface tf = resolveBackdropFont(fontStyle, "bold".equals(face));
        digitalClock = new android.widget.TextView(this);
        digitalClock.setTextColor(0xFFFFFFFF);
        digitalClock.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, "bold".equals(face) ? 340 : 280);
        digitalClock.setTypeface(tf);
        digitalClock.setShadowLayer(8, 0, 2, 0xCC000000);
        digitalClock.setIncludeFontPadding(false);
        timeRow.addView(digitalClock);

        digitalAmpm = new android.widget.TextView(this);
        digitalAmpm.setTextColor(0xE6FFFFFF);
        digitalAmpm.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 68);
        digitalAmpm.setTypeface(resolveBackdropFont(fontStyle, false));
        digitalAmpm.setShadowLayer(6, 0, 2, 0xCC000000);
        digitalAmpm.setIncludeFontPadding(false);
        digitalAmpm.setPadding(dp(12), 0, 0, dp(28));
        timeRow.addView(digitalAmpm);

        digitalDate = new android.widget.TextView(this);
        digitalDate.setTextColor(0xE6FFFFFF);
        digitalDate.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 68);
        digitalDate.setTypeface(resolveBackdropFont(fontStyle, false));
        digitalDate.setShadowLayer(6, 0, 2, 0xCC000000);
        digitalDate.setGravity(android.view.Gravity.CENTER);
        box.addView(digitalDate);
    }

    private android.graphics.Typeface resolveBackdropFont(String style, boolean bold) {
        if (style == null || "default".equals(style)) {
            return bold ? android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.BOLD)
                    : android.graphics.Typeface.create("sans-serif-light", android.graphics.Typeface.NORMAL);
        }
        String[] names;
        switch (style) {
            case "fatboy": names = new String[]{"fatboy.ttf","FatBoy.ttf","fatboy.otf"}; break;
            case "harryp": names = new String[]{"harryp.ttf","HARRYP__.TTF","HarryP.ttf","harryp.otf"}; break;
            case "rustic": case "ramen": names = new String[]{"rustic.otf","Rustic.otf","rustic.ttf","japanramen.ttf"}; break;
            case "iceage": case "avengance": names = new String[]{"iceage.ttf","ICE_AGE.ttf","IceAge.ttf","iceage.otf","avengance.ttf"}; break;
            case "got": names = new String[]{"got.ttf","GameOfThrones.ttf","gameofthrones.ttf","got.otf"}; break;
            case "disney": case "residentevil": names = new String[]{"disney.otf","disney.ttf","waltograph42.otf","waltographUI.ttf","NewWaltDisneyFontRegular-BPen.ttf"}; break;
            case "pirates": case "wolverine": names = new String[]{"pirates.ttf","Pieces of Eight.ttf","Pieces of Eight Alt.ttf","pirates.otf","wolverine.ttf"}; break;
            case "tron": names = new String[]{"tron.ttf","TRON.TTF","tron.otf"}; break;
            case "moana": names = new String[]{"moana.ttf","Flatlion Personal Use Only.ttf","moana.otf"}; break;
            case "bighero": names = new String[]{"bighero.ttf","HIROSHT.TTF","bighero.otf"}; break;
            case "insideout": names = new String[]{"insideout.ttf","Cartoonero.ttf","insideout.otf"}; break;
            default: names = new String[]{style + ".ttf", style + ".otf"};
        }
        java.io.File[] dirs = new java.io.File[] {
                getExternalFilesDir("fonts"),
                new java.io.File("/sdcard/Android/data/" + getPackageName() + "/files/fonts"),
                new java.io.File(android.os.Environment.getExternalStorageDirectory(), "Android/data/" + getPackageName() + "/files/fonts")
        };
        for (java.io.File dir : dirs) {
            if (dir == null) continue;
            for (String n : names) {
                java.io.File f = new java.io.File(dir, n);
                if (f.isFile()) { try { return android.graphics.Typeface.createFromFile(f); } catch (Exception ignored) {} }
            }
        }
        for (String n : names) {
            try { return android.graphics.Typeface.createFromAsset(getAssets(), "fonts/" + n); } catch (Exception ignored) {}
        }
        switch (style) {
            case "fatboy": return android.graphics.Typeface.create("sans-serif-black", android.graphics.Typeface.BOLD);
            case "harryp": return android.graphics.Typeface.create("serif", android.graphics.Typeface.BOLD);
            case "rustic": case "ramen": return android.graphics.Typeface.create("serif", android.graphics.Typeface.BOLD);
            case "iceage": return android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.BOLD);
            case "got": return android.graphics.Typeface.create("serif", android.graphics.Typeface.NORMAL);
            case "disney": case "residentevil": return android.graphics.Typeface.create("serif", android.graphics.Typeface.BOLD_ITALIC);
            case "pirates": case "wolverine": return android.graphics.Typeface.create("serif", android.graphics.Typeface.BOLD);
            case "tron": return android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.BOLD);
            case "moana": return android.graphics.Typeface.create("serif", android.graphics.Typeface.BOLD);
            case "bighero": return android.graphics.Typeface.create("sans-serif-black", android.graphics.Typeface.BOLD);
            case "insideout": return android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD);
            default: return android.graphics.Typeface.SANS_SERIF;
        }
    }

    private void playBackdropVideo(android.graphics.SurfaceTexture surface, java.io.File f) {
        releaseBackdropVideo();
        try {
            backdropMediaPlayer = new android.media.MediaPlayer();
            backdropMediaPlayer.setDataSource(f.getAbsolutePath());
            backdropMediaPlayer.setSurface(new android.view.Surface(surface));
            backdropMediaPlayer.setLooping(true);
            backdropMediaPlayer.setVolume(0f, 0f);
            backdropMediaPlayer.setOnPreparedListener(mp -> { try { mp.start(); } catch (Exception ignored) {} });
            backdropMediaPlayer.setOnErrorListener((mp, what, extra) -> { releaseBackdropVideo(); return true; });
            backdropMediaPlayer.prepareAsync();
        } catch (Exception e) {
            releaseBackdropVideo();
        }
    }

    private void releaseBackdropVideo() {
        if (backdropMediaPlayer != null) {
            try { backdropMediaPlayer.stop(); } catch (Exception ignored) {}
            try { backdropMediaPlayer.release(); } catch (Exception ignored) {}
            backdropMediaPlayer = null;
        }
    }

    private void updateClock() {
        if (analogClock instanceof AnalogClockView) { ((AnalogClockView) analogClock).invalidate(); return; }
        if (digitalClock == null) return;
        java.text.SimpleDateFormat tf = new java.text.SimpleDateFormat("h:mm", java.util.Locale.getDefault());
        java.text.SimpleDateFormat af = new java.text.SimpleDateFormat("a", java.util.Locale.getDefault());
        java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("EEEE, MMMM d", java.util.Locale.getDefault());
        java.util.Date now = new java.util.Date();
        digitalClock.setText(tf.format(now));
        if (digitalAmpm != null) digitalAmpm.setText(af.format(now));
        if (digitalDate != null) digitalDate.setText(df.format(now));
    }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    @Override protected void onResume() { super.onResume(); if (wallpaperPlayer != null) wallpaperPlayer.start(); updateClock(); clockHandler.postDelayed(clockTick, 1000); }
    @Override protected void onPause() { clockHandler.removeCallbacks(clockTick); if (wallpaperPlayer != null) wallpaperPlayer.stop(); if (backdropMediaPlayer != null) { try { backdropMediaPlayer.pause(); } catch (Exception ignored) {} } super.onPause(); }
    @Override protected void onDestroy() { releaseBackdropVideo(); if (wallpaperPlayer != null) wallpaperPlayer.close(); super.onDestroy(); }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN) { finish(); return true; }
        return super.dispatchKeyEvent(event);
    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent event) { finish(); return true; }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) { finish(); return true; }
}
