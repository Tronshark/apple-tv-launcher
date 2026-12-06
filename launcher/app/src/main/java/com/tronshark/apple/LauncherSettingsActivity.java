package com.tronshark.apple;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Remote-friendly settings owned by the launcher; system settings stay one row away. */
public final class LauncherSettingsActivity extends Activity {
    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(LauncherLocale.wrap(base));   // locale
    }

    static final String EXTRA_REORDER = "com.tronshark.apple.extra.REORDER_FROM_SETTINGS";
    private static final int REQ_PICK_WALLPAPER = 41;
    private SharedPreferences choices;
    private final TextView[] columnChoices = new TextView[4];
    private final TextView[] rowChoices = new TextView[4];
    private static final int[] DOCK_OPACITIES = {100, 70, 50, 30};
    private final TextView[] dockChoices = new TextView[DOCK_OPACITIES.length];
    private static final String[] CLOCK_FORMATS = {"system", "12", "24"};
    private final TextView[] clockChoices = new TextView[CLOCK_FORMATS.length];
    private static final String[] GLOW_MODES = {"off", "radial", "horizon"};
    private final TextView[] glowChoices = new TextView[GLOW_MODES.length];
    private static final String[] FONT_STYLES = {"default", "fatboy", "harryp", "rustic", "iceage", "got", "disney", "pirates", "tron", "moana", "bighero", "insideout"};
    private final TextView[] fontChoices = new TextView[FONT_STYLES.length];
    private static final int[] BACKDROP_TIMERS = {0, 10, 15, 20, 30, 60, 120, 300, 600, 900, 1800};
    private final TextView[] backdropTimerChoices = new TextView[BACKDROP_TIMERS.length];
    private static final String[] CLOCK_FACES = {"digital", "bold", "analog", "none"};
    private final TextView[] clockFaceChoices = new TextView[CLOCK_FACES.length];
    private String backdropClockFace = "digital";
    private static final String[] BACKDROP_FONTS = {"default", "fatboy", "harryp", "rustic", "iceage", "got", "disney", "pirates", "tron", "moana", "bighero", "insideout"};
    private final TextView[] backdropFontChoices = new TextView[BACKDROP_FONTS.length];
    private String backdropClockFont = "default";
    private TextView wallpaperChoice;
    private TextView clockBackdropChoice;
    private boolean pickingClockBackdrop = false;
    private TextView animationsChoice;
    private TextView advancedChoice;
    private TextView followThemeChoice;
    private TextView openOnStartChoice;
    private int columns;
    private int rowsBelowDock;
    private int dockOpacity;
    private String clockFormat;
    private String glowMode;
    private String fontStyle;

    private android.graphics.Typeface typefaceForStyle(String style) {
        if (style == null || "default".equals(style)) return android.graphics.Typeface.DEFAULT;
        String[] names;
        switch (style) {
            case "fatboy": names = new String[]{"fatboy.ttf","FatBoy.ttf","fatboy.otf"}; break;
            case "harryp": names = new String[]{"harryp.ttf","HARRYP__.TTF","HarryP.ttf","harryp.otf"}; break;
            case "rustic": case "ramen": names = new String[]{"rustic.otf","Rustic.otf","rustic.ttf","japanramen.ttf"}; break;
            case "iceage": case "avengance": names = new String[]{"iceage.ttf","ICE_AGE.ttf","IceAge.ttf","iceage.otf","avengance.ttf"}; break;
            case "got": names = new String[]{"got.ttf","GameOfThrones.ttf","gameofthrones.ttf","got.otf"}; break;
            case "disney": case "residentevil": names = new String[]{"disney.otf","disney.ttf","waltograph42.otf","waltographUI.ttf"}; break;
            case "pirates": case "wolverine": names = new String[]{"pirates.ttf","Pieces of Eight.ttf","Pieces of Eight Alt.ttf","pirates.otf"}; break;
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
            case "iceage": case "avengance": return android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.BOLD);
            case "got": return android.graphics.Typeface.create("serif", android.graphics.Typeface.NORMAL);
            case "disney": case "residentevil": return android.graphics.Typeface.create("serif", android.graphics.Typeface.BOLD_ITALIC);
            case "pirates": case "wolverine": return android.graphics.Typeface.create("serif", android.graphics.Typeface.BOLD);
            case "tron": return android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.BOLD);
            case "moana": return android.graphics.Typeface.create("serif", android.graphics.Typeface.BOLD);
            case "bighero": return android.graphics.Typeface.create("sans-serif-black", android.graphics.Typeface.BOLD);
            case "insideout": return android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD);
            default: return android.graphics.Typeface.DEFAULT;
        }
    }
    private int backdropIdleSeconds;
    private boolean animations;
    private boolean advancedEffects;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_launcher_settings);
        choices = getSharedPreferences(Config.SETTINGS_NAME, MODE_PRIVATE);
        Config config = Config.load(this);
        View reorderChoice = findViewById(R.id.reorderChoice);
        reorderChoice.setVisibility(config.launcherSettingsButton ? View.VISIBLE : View.GONE);
        reorderChoice.setOnClickListener(v -> {
            setResult(RESULT_OK, new Intent().putExtra(EXTRA_REORDER, true));
            finish();
        });
        columns = config.columns;
        rowsBelowDock = config.rowsBelowDock;
        dockOpacity = config.dockOpacity;
        clockFormat = config.clockFormat;
        glowMode = config.ambientGlow ? Config.glowStyle(config.glowStyle) : "off";
        fontStyle = choices.getString(Config.FONT_STYLE_KEY, "default");
        backdropIdleSeconds = choices.getInt("backdrop_idle_seconds", 0);
        backdropClockFace = choices.getString("backdrop_clock_face", "digital");
        backdropClockFont = choices.getString("backdrop_clock_font", "default");
        animations = config.animations;
        advancedEffects = config.animations && config.advancedEffects;

        int[] ids = {R.id.columns4, R.id.columns5, R.id.columns6, R.id.columns7};
        for (int i = 0; i < ids.length; i++) {
            final int value = i + 4;
            columnChoices[i] = findViewById(ids[i]);
            columnChoices[i].setOnClickListener(v -> {
                if (columns == value) return;
                columns = value;
                choices.edit().putInt("columns", value).apply();
                changed();
                refresh();
            });
        }
        int[] rowIds = {R.id.rows0, R.id.rows1, R.id.rows2, R.id.rows3};
        for (int i = 0; i < rowIds.length; i++) {
            final int value = i;
            rowChoices[i] = findViewById(rowIds[i]);
            rowChoices[i].setOnClickListener(v -> {
                if (rowsBelowDock == value) return;
                rowsBelowDock = value;
                choices.edit().putInt(Config.ROWS_BELOW_DOCK_KEY, value).apply();
                changed();
                refresh();
            });
        }
        int[] dockIds = {R.id.dock100, R.id.dock70, R.id.dock50, R.id.dock30};
        for (int i = 0; i < dockIds.length; i++) {
            final int value = DOCK_OPACITIES[i];
            dockChoices[i] = findViewById(dockIds[i]);
            dockChoices[i].setOnClickListener(v -> {
                if (dockOpacity == value) return;
                dockOpacity = value;
                choices.edit().putInt(Config.DOCK_OPACITY_KEY, value).apply();
                changed();
                refresh();
            });
        }
        int[] clockIds = {R.id.clockSystem, R.id.clock12, R.id.clock24};
        for (int i = 0; i < clockIds.length; i++) {
            final String value = CLOCK_FORMATS[i];
            clockChoices[i] = findViewById(clockIds[i]);
            clockChoices[i].setOnClickListener(v -> {
                if (value.equals(clockFormat)) return;
                clockFormat = value;
                choices.edit().putString(Config.CLOCK_FORMAT_KEY, value).apply();
                changed();
                refresh();
            });
        }
        int[] glowIds = {R.id.glowOff, R.id.glowSoft, R.id.glowTop};
        for (int i = 0; i < glowIds.length; i++) {
            final String value = GLOW_MODES[i];
            glowChoices[i] = findViewById(glowIds[i]);
            glowChoices[i].setOnClickListener(v -> {
                if (value.equals(glowMode)) return;
                glowMode = value;
                boolean on = !"off".equals(value);
                choices.edit().putBoolean(Config.AMBIENT_GLOW_KEY, on)
                        .putString(Config.GLOW_STYLE_KEY, on ? value : Config.GLOW_RADIAL).apply();
                changed();
                refresh();
            });
        }
        int[] fontIds = {R.id.fontDefault, R.id.fontFatboy, R.id.fontHarryP, R.id.fontRustic, R.id.fontIceAge, R.id.fontGOT, R.id.fontDisney, R.id.fontPirates, R.id.fontTron, R.id.fontMoana, R.id.fontBigHero, R.id.fontInsideOut};
        for (int i = 0; i < fontIds.length; i++) {
            final String value = FONT_STYLES[i];
            View v = findViewById(fontIds[i]);
            if (!(v instanceof TextView)) continue;
            fontChoices[i] = (TextView) v;
            try { fontChoices[i].setTypeface(typefaceForStyle(value)); fontChoices[i].setIncludeFontPadding(true); } catch (Exception ignored) {}
            fontChoices[i].setOnClickListener(x -> {
                if (value.equals(fontStyle)) return;
                fontStyle = value;
                choices.edit().putString(Config.FONT_STYLE_KEY, value).apply();
                changed();
                refresh();
            });
        }
        int[] timerIds = {R.id.backdropTimerOff, R.id.backdropTimer10s, R.id.backdropTimer15s, R.id.backdropTimer20s, R.id.backdropTimer30s, R.id.backdropTimer1m, R.id.backdropTimer2m, R.id.backdropTimer5m, R.id.backdropTimer10m, R.id.backdropTimer15m, R.id.backdropTimer30m};
        for (int i = 0; i < timerIds.length; i++) {
            final int value = BACKDROP_TIMERS[i];
            View v = findViewById(timerIds[i]);
            if (!(v instanceof TextView)) continue;
            backdropTimerChoices[i] = (TextView) v;
            backdropTimerChoices[i].setOnClickListener(x -> {
                if (backdropIdleSeconds == value) return;
                backdropIdleSeconds = value;
                choices.edit().putInt("backdrop_idle_seconds", value).apply();
                changed();
                refresh();
            });
        }

        int[] faceIds = {R.id.clockFaceDigital, R.id.clockFaceBold, R.id.clockFaceAnalog, R.id.clockFaceNone};
        for (int i = 0; i < faceIds.length; i++) {
            final String value = CLOCK_FACES[i];
            View v = findViewById(faceIds[i]);
            if (!(v instanceof TextView)) continue;
            clockFaceChoices[i] = (TextView) v;
            clockFaceChoices[i].setOnClickListener(x -> {
                if (value.equals(backdropClockFace)) return;
                backdropClockFace = value;
                choices.edit().putString("backdrop_clock_face", value).apply();
                changed();
                refresh();
            });
        }

        int[] bFontIds = {R.id.backdropFontDefault, R.id.backdropFontFatboy, R.id.backdropFontHarryP, R.id.backdropFontRustic, R.id.backdropFontIceAge, R.id.backdropFontGOT, R.id.backdropFontDisney, R.id.backdropFontPirates, R.id.backdropFontTron, R.id.backdropFontMoana, R.id.backdropFontBigHero, R.id.backdropFontInsideOut};
        for (int i = 0; i < bFontIds.length; i++) {
            final String value = BACKDROP_FONTS[i];
            View v = findViewById(bFontIds[i]);
            if (!(v instanceof TextView)) continue;
            backdropFontChoices[i] = (TextView) v;
            try { backdropFontChoices[i].setTypeface(typefaceForStyle(value)); backdropFontChoices[i].setIncludeFontPadding(true); } catch (Exception ignored) {}
            backdropFontChoices[i].setOnClickListener(x -> {
                if (value.equals(backdropClockFont)) return;
                backdropClockFont = value;
                choices.edit().putString("backdrop_clock_font", value).apply();
                changed();
                refresh();
            });
        }
        // Mirror text alignment without globally opting the launcher into RTL. Numeric rows
        // still need explicit ordering in Android's no-supportsRtl compatibility mode.
        if (getResources().getBoolean(R.bool.rtl_menu_bar))
            findViewById(android.R.id.content).setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        if (getResources().getBoolean(R.bool.rtl_app_grid)) {
            reverseRow(columnChoices);
            reverseRow(rowChoices);
            reverseRow(dockChoices);
            reverseRow(clockChoices);
            reverseRow(glowChoices);
        }
        wallpaperChoice = findViewById(R.id.wallpaperChoice);
        wallpaperChoice.setOnClickListener(v -> showWallpaperPicker());
        clockBackdropChoice = findViewById(R.id.clockBackdropChoice);
        if (clockBackdropChoice != null) clockBackdropChoice.setOnClickListener(v -> showClockBackdropPicker());
        animationsChoice = findViewById(R.id.animationsChoice);
        animationsChoice.setOnClickListener(v -> {
            animations = !animations;
            if (!animations) advancedEffects = false;
            choices.edit().putBoolean("animations", animations)
                    .putBoolean("advanced_effects", advancedEffects).apply();
            changed();
            refresh();
        });
        advancedChoice = findViewById(R.id.advancedChoice);
        advancedChoice.setOnClickListener(v -> {
            if (advancedEffects) {
                setAdvanced(false);
            } else {
                new AlertDialog.Builder(this)
                        .setTitle(R.string.advanced_effects)
                        .setMessage(R.string.advanced_effects_warning)
                        .setPositiveButton(R.string.enable, (dialog, which) -> setAdvanced(true))
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
            }
        });
        openOnStartChoice = findViewById(R.id.openOnStartChoice);
        if (config.openOnStartChoice) {
            openOnStartChoice.setVisibility(View.VISIBLE);
            openOnStartChoice.setOnClickListener(v -> showOpenOnStartPicker());
        }
        followThemeChoice = findViewById(R.id.followThemeChoice);
        followThemeChoice.setOnClickListener(v -> {
            if (!hasOnTvChoices()) return;
            choices.edit().remove("columns").remove(Config.ROWS_BELOW_DOCK_KEY).remove("animations")
                    .remove("advanced_effects").remove(Config.WALLPAPER_CHOICE_KEY)
                    .remove(Config.DOCK_OPACITY_KEY).remove(Config.CLOCK_FORMAT_KEY).remove(OpenOnStart.KEY)
                    .remove(Config.AMBIENT_GLOW_KEY).remove(Config.GLOW_STYLE_KEY).commit();
            Config current = Config.load(this);
            columns = current.columns;
            rowsBelowDock = current.rowsBelowDock;
            dockOpacity = current.dockOpacity;
            clockFormat = current.clockFormat;
            glowMode = current.ambientGlow ? Config.glowStyle(current.glowStyle) : "off";
            animations = current.animations;
            advancedEffects = current.animations && current.advancedEffects;
            changed();
            refresh();
        });
        findViewById(R.id.defaultHomeChoice).setOnClickListener(v ->
                open(new Intent(this, HomeSettingsActivity.class)));
        findViewById(R.id.tvSettingsChoice).setOnClickListener(v ->
                open(SystemSettings.intent(this, Settings.ACTION_SETTINGS)));

        TextView aboutVersion = findViewById(R.id.aboutVersion);
        if (aboutVersion != null) {
            String vName = "1.0";
            try { vName = getPackageManager().getPackageInfo(getPackageName(), 0).versionName; } catch (Exception ignored) {}
            aboutVersion.setText(getString(R.string.about_version, vName));
        }
        View aboutGithub = findViewById(R.id.aboutGithub);
        if (aboutGithub != null) {
            aboutGithub.setOnClickListener(v -> {
                try {
                    Intent i = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(getString(R.string.about_github_url)));
                    startActivity(i);
                } catch (Exception ignored) {}
            });
        }
        refresh();
        if (config.launcherSettingsButton) reorderChoice.requestFocus();
        else columnChoices[Math.max(0, Math.min(columns - 4, 3))].requestFocus();
    }

    private void reverseRow(TextView[] views) {
        LinearLayout row = (LinearLayout) views[0].getParent();
        row.removeAllViews();
        for (int i = views.length - 1; i >= 0; i--) row.addView(views[i]);
    }

    private void showWallpaperPicker() {
        String[] options = new String[] {
                getString(R.string.wallpaper_pick_media),
                getString(R.string.wallpaper_none),
                getString(R.string.wallpaper_theme_default)
        };
        new AlertDialog.Builder(this)
                .setTitle(R.string.wallpaper_label)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        pickWallpaperMedia();
                        return;
                    } else if (which == 1) {
                        choices.edit().putString(Config.WALLPAPER_CHOICE_KEY, "none").apply();
                    } else {
                        choices.edit().remove(Config.WALLPAPER_CHOICE_KEY).apply();
                    }
                    changed();
                    Toast.makeText(this, R.string.wallpaper_applied, Toast.LENGTH_SHORT).show();
                    refresh();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private List<File> findMediaFiles() {
        ArrayList<File> out = new ArrayList<>();
        ArrayList<File> roots = new ArrayList<>();
        File sd = android.os.Environment.getExternalStorageDirectory();
        if (sd != null) roots.add(sd);
        roots.add(new File("/storage"));
        roots.add(new File("/mnt/media_rw"));
        // common USB mounts
        File storage = new File("/storage");
        if (storage.isDirectory()) {
            File[] kids = storage.listFiles();
            if (kids != null) for (File k : kids) if (k.isDirectory()) roots.add(k);
        }
        for (File root : roots) scanMedia(root, out, 2);
        // de-dupe by name+size
        ArrayList<File> uniq = new ArrayList<>();
        for (File f : out) {
            boolean seen = false;
            for (File u : uniq) if (u.getName().equals(f.getName()) && u.length() == f.length()) { seen = true; break; }
            if (!seen) uniq.add(f);
        }
        return uniq;
    }

    private void scanMedia(File dir, List<File> out, int depth) {
        if (dir == null || !dir.exists() || depth < 0 || out.size() > 60) return;
        File[] kids = dir.listFiles();
        if (kids == null) return;
        for (File f : kids) {
            if (f == null) continue;
            String n = f.getName();
            if (n.startsWith(".")) continue;
            if (f.isDirectory()) { scanMedia(f, out, depth - 1); continue; }
            String ln = n.toLowerCase(java.util.Locale.ROOT);
            if (ln.endsWith(".jpg") || ln.endsWith(".jpeg") || ln.endsWith(".png") || ln.endsWith(".webp") || ln.endsWith(".mp4")) {
                out.add(f);
            }
            if (out.size() > 60) return;
        }
    }

    private File copyToDir(File src, File dir) {
        try {
            if (!dir.exists()) dir.mkdirs();
            String name = src.getName().replaceAll("[^A-Za-z0-9._-]", "_");
            File out = new File(dir, name);
            if (out.exists() && out.length() == src.length()) return out;
            try (InputStream in = new java.io.FileInputStream(src); OutputStream os = new FileOutputStream(out)) {
                byte[] buf = new byte[8192]; int n;
                while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
            }
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean containsFile(List<File> files, File f) {
        for (File x : files) if (x.getName().equals(f.getName())) return true;
        return false;
    }

    private void pickWallpaperMedia() {
        pickingClockBackdrop = false;
        // TV-safe: built-in storage browser (no DocumentsUI/SAF dependency), like the original app.
        if (checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE}, 43);
            return;
        }
        File start = new File("/storage");
        File[] kids = start.listFiles();
        if (kids == null || kids.length == 0) start = android.os.Environment.getExternalStorageDirectory();
        if (start == null) start = new File("/sdcard");
        showMediaBrowser(start);
    }

    private void showClockBackdropPicker() {
        String[] options = new String[] { getString(R.string.wallpaper_pick_media), getString(R.string.clock_backdrop_none), getString(R.string.clock_backdrop_home) };
        new AlertDialog.Builder(this)
                .setTitle(R.string.clock_backdrop_label)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        pickingClockBackdrop = true;
                        if (checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                            requestPermissions(new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE}, 43);
                            return;
                        }
                        File start = new File("/storage");
                        File[] kids = start.listFiles();
                        if (kids == null || kids.length == 0) start = android.os.Environment.getExternalStorageDirectory();
                        if (start == null) start = new File("/sdcard");
                        showMediaBrowser(start);
                        return;
                    } else if (which == 1) {
                        choices.edit().putString("clock_backdrop_video", "none").apply();
                    } else {
                        choices.edit().remove("clock_backdrop_video").apply();
                    }
                    changed(); refresh();
                    Toast.makeText(this, R.string.clock_backdrop_applied, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 43) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (pickingClockBackdrop) showClockBackdropPicker(); else pickWallpaperMedia();
            } else Toast.makeText(this, R.string.wallpaper_pick_failed, Toast.LENGTH_LONG).show();
        }
    }

    private void showMediaBrowser(final File dir) {
        File[] raw = null;
        try { raw = dir.listFiles(); } catch (SecurityException ignored) {}
        ArrayList<File> dirs = new ArrayList<>();
        ArrayList<File> files = new ArrayList<>();
        if (raw != null) {
            for (File f : raw) {
                if (f == null || f.isHidden()) continue;
                String name = f.getName();
                if (f.isDirectory()) {
                    if ("/storage".equals(dir.getAbsolutePath()) && "self".equals(name)) {
                        continue; // avoid duplicate internal storage entries
                    }
                    if ("/storage".equals(dir.getAbsolutePath()) && "emulated".equals(name)) {
                        File emu = android.os.Environment.getExternalStorageDirectory();
                        if (emu != null && emu.isDirectory()) f = emu;
                    }
                    boolean dup = false;
                    for (File d : dirs) if (d.getAbsolutePath().equals(f.getAbsolutePath())) { dup = true; break; }
                    if (!dup) dirs.add(f);
                } else {
                    String ln = name.toLowerCase(java.util.Locale.ROOT);
                    if (ln.endsWith(".jpg") || ln.endsWith(".jpeg") || ln.endsWith(".png") || ln.endsWith(".webp") || ln.endsWith(".mp4")) {
                        files.add(f);
                    }
                }
            }
        }
        Collections.sort(dirs, (a,b) -> a.getName().compareToIgnoreCase(b.getName()));
        Collections.sort(files, (a,b) -> a.getName().compareToIgnoreCase(b.getName()));
        final ArrayList<File> items = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        File parent = dir.getParentFile();
        if (parent != null) { items.add(parent); labels.add(".."); }
        for (File d : dirs) { items.add(d); labels.add(displayName(d) + "/"); }
        for (File f : files) { items.add(f); labels.add(f.getName() + (f.length() > 0 ? "  (" + Math.max(1L, f.length()/1048576L) + " MB)" : "")); }
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle(dir.getAbsolutePath())
                .setNegativeButton(android.R.string.cancel, null);
        if (labels.isEmpty()) b.setMessage(R.string.wallpaper_photo_empty);
        else b.setItems(labels.toArray(new String[0]), (dialog, which) -> {
            File picked = items.get(which);
            if (picked.isDirectory()) { showMediaBrowser(picked); return; }
            if (!picked.isFile() || picked.length() == 0) { Toast.makeText(this, R.string.wallpaper_pick_failed, Toast.LENGTH_LONG).show(); return; }
            File dir2 = Config.dir(this);
            File use = picked;
            if (dir2 != null && picked.getParentFile() != null && !picked.getParentFile().equals(dir2)) {
                File copied = copyToDir(picked, dir2);
                if (copied != null) use = copied;
            }
            if (pickingClockBackdrop) {
                choices.edit().putString("clock_backdrop_video", use.getAbsolutePath()).apply();
                changed();
                refresh();
                Toast.makeText(this, R.string.clock_backdrop_applied, Toast.LENGTH_SHORT).show();
            } else {
                choices.edit().putString(Config.WALLPAPER_CHOICE_KEY, use.getName()).apply();
                changed();
                refresh();
                Toast.makeText(this, R.string.wallpaper_pick_saved, Toast.LENGTH_SHORT).show();
            }
        });
        b.show();
    }

    private String displayName(File d) {
        String n = d.getName();
        String p = d.getAbsolutePath();
        File emu = android.os.Environment.getExternalStorageDirectory();
        if (emu != null && p.equals(emu.getAbsolutePath())) return getString(R.string.wallpaper_video_internal);
        if (n.matches("[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}")) return getString(R.string.wallpaper_video_usb) + " (" + n + ")";
        return n;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_PICK_WALLPAPER || resultCode != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null) { Toast.makeText(this, R.string.wallpaper_pick_failed, Toast.LENGTH_LONG).show(); return; }
        try {
            String type = getContentResolver().getType(uri);
            String name = nameFromUri(uri, type);
            File dir = Config.dir(this);
            if (dir == null) { Toast.makeText(this, R.string.wallpaper_pick_failed, Toast.LENGTH_LONG).show(); return; }
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, name);
            try (InputStream in = getContentResolver().openInputStream(uri); OutputStream os = new FileOutputStream(out)) {
                if (in == null) throw new java.io.IOException("no input");
                byte[] buf = new byte[8192]; int n;
                while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
            }
            choices.edit().putString(Config.WALLPAPER_CHOICE_KEY, out.getName()).apply();
            changed();
            refresh();
            Toast.makeText(this, R.string.wallpaper_pick_saved, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, R.string.wallpaper_pick_failed, Toast.LENGTH_LONG).show();
        }
    }

    private String nameFromUri(Uri uri, String type) {
        String name = "wallpaper-picked";
        String last = uri.getLastPathSegment();
        if (last != null) {
            int slash = last.lastIndexOf('/');
            if (slash >= 0) last = last.substring(slash + 1);
            if (!last.trim().isEmpty()) name = last.trim();
        }
        String lower = name.toLowerCase(java.util.Locale.ROOT);
        boolean hasExt = lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") || lower.endsWith(".webp") || lower.endsWith(".mp4");
        if (!hasExt) {
            if (type != null && type.startsWith("video")) name = "wallpaper-video.mp4";
            else name = "wallpaper-image.jpg";
        }
        // sanitize
        name = name.replaceAll("[^A-Za-z0-9._-]", "_");
        return name;
    }

    /** Off, then every app with a TV entry point by name. Saved at once; it is read on the next boot. */
    private void showOpenOnStartPicker() {
        PackageManager pm = getPackageManager();
        List<String[]> apps = new ArrayList<>();
        Intent tv = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        for (ResolveInfo r : pm.queryIntentActivities(tv, 0)) {
            String pkg = r.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            boolean seen = false;
            for (String[] a : apps) seen |= a[1].equals(pkg);
            if (!seen) apps.add(new String[]{r.loadLabel(pm).toString(), pkg});
        }
        Collections.sort(apps, (a, b) -> a[0].compareToIgnoreCase(b[0]));
        String[] labels = new String[apps.size() + 1];
        labels[0] = getString(R.string.off);
        String current = choices.getString(OpenOnStart.KEY, "");
        int checked = 0;
        for (int i = 0; i < apps.size(); i++) {
            labels[i + 1] = apps.get(i)[0];
            if (apps.get(i)[1].equals(current)) checked = i + 1;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.open_on_start_label)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    if (which == 0) choices.edit().remove(OpenOnStart.KEY).apply();
                    else {
                        OpenOnStart.skipThisBoot(this);
                        choices.edit().putString(OpenOnStart.KEY, apps.get(which - 1)[1]).apply();
                    }
                    refresh();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /** The picked app's name, its package when it is gone, or Off. */
    private String openOnStartLabel() {
        String pkg = choices.getString(OpenOnStart.KEY, "");
        if (pkg.isEmpty()) return getString(R.string.off);
        try {
            PackageManager pm = getPackageManager();
            return pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return pkg;
        }
    }

    private static int indexOf(List<File> images, String name) {
        if (name == null) return -1;
        for (int i = 0; i < images.size(); i++) {
            if (images.get(i).getName().equals(name)) return i;
        }
        return -1;
    }

    /**
     * A choice was saved. Home rebuilds when it next resumes because the change count moved, whether these
     * settings are left with Back or with the remote's Home button (which cancels the activity result).
     */
    private void changed() {
        setResult(RESULT_OK);
        choices.edit().putLong(Config.SETTINGS_REVISION_KEY,
                choices.getLong(Config.SETTINGS_REVISION_KEY, 0) + 1).apply();
    }

    private void setAdvanced(boolean enabled) {
        advancedEffects = enabled;
        choices.edit().putBoolean("advanced_effects", enabled).apply();
        changed();
        refresh();
    }

    private void refresh() {
        for (int i = 0; i < columnChoices.length; i++) {
            columnChoices[i].setSelected(columns == i + 4);
        }
        for (int i = 0; i < rowChoices.length; i++) {
            rowChoices[i].setSelected(rowsBelowDock == i);
        }
        for (int i = 0; i < dockChoices.length; i++) {
            dockChoices[i].setSelected(dockOpacity == DOCK_OPACITIES[i]);
        }
        for (int i = 0; i < clockChoices.length; i++) {
            clockChoices[i].setSelected(CLOCK_FORMATS[i].equals(clockFormat));
        }
        for (int i = 0; i < glowChoices.length; i++) {
            glowChoices[i].setSelected(GLOW_MODES[i].equals(glowMode));
        }
        for (int i = 0; i < fontChoices.length; i++) {
            if (fontChoices[i] != null) fontChoices[i].setSelected(FONT_STYLES[i].equals(fontStyle));
        }
        for (int i = 0; i < backdropTimerChoices.length; i++) {
            if (backdropTimerChoices[i] != null) backdropTimerChoices[i].setSelected(BACKDROP_TIMERS[i] == backdropIdleSeconds);
        }
        for (int i = 0; i < clockFaceChoices.length; i++) {
            if (clockFaceChoices[i] != null) clockFaceChoices[i].setSelected(CLOCK_FACES[i].equals(backdropClockFace));
        }
        for (int i = 0; i < backdropFontChoices.length; i++) {
            if (backdropFontChoices[i] != null) backdropFontChoices[i].setSelected(BACKDROP_FONTS[i].equals(backdropClockFont));
        }
        animationsChoice.setText(getString(R.string.animations_state,
                getString(animations ? R.string.on : R.string.off)));
        advancedChoice.setText(getString(R.string.advanced_effects_state,
                getString(advancedEffects ? R.string.on : R.string.off)));
        advancedChoice.setEnabled(animations);
        advancedChoice.setAlpha(animations ? 1f : 0.5f);
        String wallpaperCurrent = choices.getString(Config.WALLPAPER_CHOICE_KEY, null);
        wallpaperChoice.setText(getString(R.string.wallpaper_state,
                "none".equals(wallpaperCurrent) ? getString(R.string.wallpaper_none)
                        : wallpaperCurrent != null ? wallpaperCurrent
                        : getString(R.string.wallpaper_theme_default)));
        if (clockBackdropChoice != null) {
            String cb = choices.getString("clock_backdrop_video", null);
            String cbLabel = "none".equals(cb) ? getString(R.string.clock_backdrop_none)
                    : (cb == null || cb.isEmpty() || "home".equals(cb)) ? getString(R.string.clock_backdrop_home)
                    : new File(cb).getName();
            clockBackdropChoice.setText(getString(R.string.clock_backdrop_state, cbLabel));
        }
        openOnStartChoice.setText(getString(R.string.open_on_start_state, openOnStartLabel()));
        followThemeChoice.setSelected(!hasOnTvChoices());
    }

    private boolean hasOnTvChoices() {
        return choices.contains("columns") || choices.contains(Config.ROWS_BELOW_DOCK_KEY)
                || choices.contains("animations") || choices.contains("advanced_effects")
                || choices.contains(Config.WALLPAPER_CHOICE_KEY) || choices.contains(Config.DOCK_OPACITY_KEY)
                || choices.contains(Config.CLOCK_FORMAT_KEY) || choices.contains(OpenOnStart.KEY)
                || choices.contains(Config.AMBIENT_GLOW_KEY) || choices.contains(Config.GLOW_STYLE_KEY);
    }

    private void open(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this, R.string.not_available, Toast.LENGTH_LONG).show();
        }
    }
}

