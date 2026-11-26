package com.gathin.tvhome;

import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.database.ContentObserver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;

import java.util.function.Consumer;

/**
 * weather_now (config.xml or a theme): the weather now ("⛅ 12°") above Home's date and under the screensaver's
 * clock, from an add-on such as Weather. As with game_day (GameDay), the launcher only reads what the add-on
 * publishes and stays offline; the add-on does the fetching when asked.
 */
final class WeatherNow {
    static final String META = "com.gathin.tvhome.weather";
    private static final String[] COLUMNS = {"temp", "code", "day", "place"};

    private final Context ctx;
    private final Uri uri;
    private final Handler main;
    private final Consumer<String> onText;
    private final ContentObserver observer;
    private boolean watching;

    private WeatherNow(Context ctx, Uri uri, Handler main, Consumer<String> onText) {
        this.ctx = ctx;
        this.uri = uri;
        this.main = main;
        this.onText = onText;
        observer = new ContentObserver(main) {
            @Override
            public void onChange(boolean selfChange) {
                read();
            }
        };
    }

    /**
     * Null when the key is empty, the package is not installed, or it names no provider of its own in a
     * {@value #META} meta-data. Naming the package is the owner's opt-in.
     */
    static WeatherNow create(Context ctx, String pkg, Handler main, Consumer<String> onText) {
        if (pkg == null || pkg.trim().isEmpty()) return null;
        try {
            PackageManager pm = ctx.getPackageManager();
            ApplicationInfo info = pm.getApplicationInfo(pkg.trim(), PackageManager.GET_META_DATA);
            String authority = info.metaData == null ? null : info.metaData.getString(META);
            if (authority == null || authority.trim().isEmpty()) return null;
            // The provider must be the named package's own, not another app's that claims the authority.
            ProviderInfo provider = pm.resolveContentProvider(authority.trim(), 0);
            if (provider == null || !pkg.trim().equals(provider.packageName)) return null;
            Uri uri = new Uri.Builder().scheme(ContentResolver.SCHEME_CONTENT).authority(authority.trim()).appendPath("now").build();
            return new WeatherNow(ctx, uri, main, onText);
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    /** On screen: read now and watch for the add-on's notifyChange after it fetched. */
    void start() {
        if (!watching) {
            try {
                ctx.getContentResolver().registerContentObserver(uri, false, observer);
                watching = true;
            } catch (SecurityException e) {
                // The add-on's provider went away; the line keeps what it had.
            }
        }
        read();
    }

    void stop() {
        if (watching) ctx.getContentResolver().unregisterContentObserver(observer);
        watching = false;
    }

    /** One query on a short-lived thread (the provider lives in the add-on's process); null text hides the line. */
    void read() {
        new Thread(() -> {
            String text = null;
            try (Cursor c = ctx.getContentResolver().query(uri, COLUMNS, null, null, null)) {
                // By name: a provider may ignore the projection and answer with its own column order.
                if (c != null && c.moveToFirst()) {
                    int place = c.getColumnIndex("place");   // optional: an add-on may publish no name
                    text = text(c.getInt(c.getColumnIndexOrThrow("temp")), c.getInt(c.getColumnIndexOrThrow("code")),
                            c.getInt(c.getColumnIndexOrThrow("day")) == 1, place < 0 ? null : c.getString(place));
                }
            } catch (RuntimeException gone) {
                return;   // uninstalled or crashed mid-query: keep what is on screen
            }
            String shown = text;
            main.post(() -> onText.accept(shown));
        }, "weather-now").start();
    }

    /** "⛅  12° - Roma", or without " - place" when the add-on names none. */
    static String text(int degrees, int code, boolean day, String place) {
        String line = emoji(code, day) + "  " + degrees + "°";
        return place == null || place.trim().isEmpty() ? line : line + " - " + place.trim();
    }

    /** A WMO weather code as one emoji, drawn by the system's colour emoji font. */
    static String emoji(int code, boolean day) {
        switch (code) {
            case 0: return day ? "☀️" : "🌙";        // sun, moon
            case 1: return day ? "🌤️" : "🌙";  // sun behind a small cloud, moon
            case 2: return day ? "⛅" : "☁️";               // sun behind a cloud, cloud
            case 45: case 48: return "🌫️";              // fog
            case 51: case 53: case 55: case 56: case 57:
            case 61: case 63: case 65: case 66: case 67:
            case 80: case 81: case 82: return "🌧️";      // rain
            case 71: case 73: case 75: case 77: case 85: case 86: return "🌨️";   // snow
            default: return code >= 95 ? "⛈️" : "☁️";   // thunderstorm, cloud
        }
    }
}
