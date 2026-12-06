package com.tronshark.apple;

import android.service.dreams.DreamService;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.util.TypedValue;
import android.graphics.Typeface;
import android.os.Handler;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Screensaver: launcher backdrop (video/image) + selectable clock face.
 */
public class ClockDream extends DreamService {

    private WallpaperPlayer wallpaperPlayer;
    private android.media.MediaPlayer backdropMediaPlayer;
    private final Handler clockHandler = new Handler();
    private TextView digitalClock;
    private TextView digitalAmpm;
    private TextView digitalDate;
    private View analogClock;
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
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        setScreenBright(false);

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
            // black backdrop
        } else if (backdrop != null && !backdrop.isEmpty() && !"home".equals(backdrop)) {
            File f = new File(backdrop);
            if (f.exists()) {
                String lower = f.getName().toLowerCase();
                if (lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".webm") || lower.endsWith(".3gp")) {
                    android.view.TextureView tv = new android.view.TextureView(this);
                    FrameLayout.LayoutParams vlp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
                    root.addView(tv, 0, vlp);
                    final File vf = f;
                    tv.setSurfaceTextureListener(new android.view.TextureView.SurfaceTextureListener() {
                        @Override public void onSurfaceTextureAvailable(android.graphics.SurfaceTexture surface, int width, int height) { playBackdropVideo(surface, vf); }
                        @Override public void onSurfaceTextureSizeChanged(android.graphics.SurfaceTexture surface, int width, int height) {}
                        @Override public boolean onSurfaceTextureDestroyed(android.graphics.SurfaceTexture surface) { releaseBackdropVideo(); return true; }
                        @Override public void onSurfaceTextureUpdated(android.graphics.SurfaceTexture surface) {}
                    });
                } else {
                    ImageView iv = new ImageView(this);
                    iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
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
            lp.gravity = Gravity.CENTER;
            root.addView(a, lp);
            analogClock = a;
            return;
        }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.CENTER;
        root.addView(box, lp);

        LinearLayout timeRow = new LinearLayout(this);
        timeRow.setOrientation(LinearLayout.HORIZONTAL);
        timeRow.setGravity(Gravity.BOTTOM);
        box.addView(timeRow);

        Typeface tf = resolveBackdropFont(fontStyle, "bold".equals(face));
        digitalClock = new TextView(this);
        digitalClock.setTextColor(0xFFFFFFFF);
        digitalClock.setTextSize(TypedValue.COMPLEX_UNIT_SP, "bold".equals(face) ? 340 : 280);
        digitalClock.setTypeface(tf);
        digitalClock.setShadowLayer(8, 0, 2, 0xCC000000);
        digitalClock.setIncludeFontPadding(false);
        timeRow.addView(digitalClock);

        digitalAmpm = new TextView(this);
        digitalAmpm.setTextColor(0xE6FFFFFF);
        digitalAmpm.setTextSize(TypedValue.COMPLEX_UNIT_SP, 68);
        digitalAmpm.setTypeface(resolveBackdropFont(fontStyle, false));
        digitalAmpm.setShadowLayer(6, 0, 2, 0xCC000000);
        digitalAmpm.setIncludeFontPadding(false);
        digitalAmpm.setPadding(dp(12), 0, 0, dp(28));
        timeRow.addView(digitalAmpm);

        digitalDate = new TextView(this);
        digitalDate.setTextColor(0xE6FFFFFF);
        digitalDate.setTextSize(TypedValue.COMPLEX_UNIT_SP, 68);
        digitalDate.setTypeface(resolveBackdropFont(fontStyle, false));
        digitalDate.setShadowLayer(6, 0, 2, 0xCC000000);
        digitalDate.setGravity(Gravity.CENTER);
        box.addView(digitalDate);
    }

    private Typeface resolveBackdropFont(String style, boolean bold) {
        if (style == null || "default".equals(style)) {
            return bold ? Typeface.create("sans-serif-condensed", Typeface.BOLD)
                    : Typeface.create("sans-serif-light", Typeface.NORMAL);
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
        File[] dirs = new File[] {
                getExternalFilesDir("fonts"),
                new File("/sdcard/Android/data/" + getPackageName() + "/files/fonts"),
                new File(android.os.Environment.getExternalStorageDirectory(), "Android/data/" + getPackageName() + "/files/fonts")
        };
        for (File dir : dirs) {
            if (dir == null) continue;
            for (String n : names) {
                File f = new File(dir, n);
                if (f.isFile()) { try { return Typeface.createFromFile(f); } catch (Exception ignored) {} }
            }
        }
        for (String n : names) {
            try { return Typeface.createFromAsset(getAssets(), "fonts/" + n); } catch (Exception ignored) {}
        }
        switch (style) {
            case "fatboy": return Typeface.create("sans-serif-black", Typeface.BOLD);
            case "harryp": return Typeface.create("serif", Typeface.BOLD);
            case "rustic": case "ramen": return Typeface.create("serif", Typeface.BOLD);
            case "iceage": return Typeface.create("sans-serif-condensed", Typeface.BOLD);
            case "got": return Typeface.create("serif", Typeface.NORMAL);
            case "disney": case "residentevil": return Typeface.create("serif", Typeface.BOLD_ITALIC);
            case "pirates": case "wolverine": return Typeface.create("serif", Typeface.BOLD);
            case "tron": return Typeface.create("sans-serif-condensed", Typeface.BOLD);
            case "moana": return Typeface.create("serif", Typeface.BOLD);
            case "bighero": return Typeface.create("sans-serif-black", Typeface.BOLD);
            case "insideout": return Typeface.create("sans-serif-medium", Typeface.BOLD);
            default: return Typeface.SANS_SERIF;
        }
    }

    private void playBackdropVideo(android.graphics.SurfaceTexture surface, File f) {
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
        SimpleDateFormat tf = new SimpleDateFormat("h:mm", Locale.getDefault());
        SimpleDateFormat af = new SimpleDateFormat("a", Locale.getDefault());
        SimpleDateFormat df = new SimpleDateFormat("EEEE, MMMM d", Locale.getDefault());
        Date now = new Date();
        digitalClock.setText(tf.format(now));
        if (digitalAmpm != null) digitalAmpm.setText(af.format(now));
        if (digitalDate != null) digitalDate.setText(df.format(now));
    }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    @Override
    public void onDreamingStarted() {
        super.onDreamingStarted();
        if (wallpaperPlayer != null) wallpaperPlayer.start();
        updateClock();
        clockHandler.postDelayed(clockTick, 1000);
    }

    @Override
    public void onDreamingStopped() {
        clockHandler.removeCallbacks(clockTick);
        if (wallpaperPlayer != null) wallpaperPlayer.stop();
        if (backdropMediaPlayer != null) { try { backdropMediaPlayer.pause(); } catch (Exception ignored) {} }
        super.onDreamingStopped();
    }

    @Override
    public void onDetachedFromWindow() {
        clockHandler.removeCallbacks(clockTick);
        releaseBackdropVideo();
        if (wallpaperPlayer != null) wallpaperPlayer.close();
        super.onDetachedFromWindow();
    }
}
