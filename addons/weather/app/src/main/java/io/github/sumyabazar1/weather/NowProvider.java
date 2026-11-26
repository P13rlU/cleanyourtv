package io.github.sumyabazar1.weather;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The weather now for the Clean Your TV launcher (its weather_now key): one row with the temperature in the page's
 * unit, the WMO code, day or night and the saved city's name. Read-only and exported without a permission, so any app
 * on the TV can read that name; the coordinates stay private. A query answers from a cache at once; when that is older than
 * {@link Forecast#REFRESH_MS} or was taken for another city, one fetch runs off the binder thread and notifyChange
 * tells the launcher to read again. No service, no alarm: the weather is fetched only while Home asks.
 */
public final class NowProvider extends ContentProvider {
    static final String AUTHORITY = "io.github.sumyabazar1.weather.now";
    static final Uri URI = Uri.parse("content://" + AUTHORITY + "/now");
    static final String[] COLUMNS = {"temp", "unit", "code", "day", "updated_ms", "place"};
    private static final AtomicBoolean FETCHING = new AtomicBoolean();

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] args, String sort) {
        Context ctx = getContext();
        MatrixCursor cursor = new MatrixCursor(COLUMNS, 1);
        if (ctx == null) return cursor;
        SharedPreferences place = ctx.getSharedPreferences("place", Context.MODE_PRIVATE);
        if (!place.contains("lat")) return cursor;  // no city chosen yet: Home shows nothing
        long lat = place.getLong("lat", 0), lon = place.getLong("lon", 0);
        SharedPreferences now = ctx.getSharedPreferences("now", Context.MODE_PRIVATE);
        boolean samePlace = now.getLong("lat", 1) == lat && now.getLong("lon", 1) == lon;
        long updated = samePlace ? now.getLong("updated_ms", 0) : 0;
        long time = System.currentTimeMillis();
        if (time - updated > Forecast.REFRESH_MS && time - now.getLong("tried_ms", 0) > Forecast.RETRY_MS) {
            refresh(ctx, lat, lon);
        }
        if (updated > 0) {
            boolean fahrenheit = ctx.getSharedPreferences("options", Context.MODE_PRIVATE).getBoolean("fahrenheit",
                    "f".equalsIgnoreCase(ctx.getString(R.string.temperature_unit).trim()));
            double tempC = Double.longBitsToDouble(now.getLong("temp_c", 0));
            cursor.addRow(new Object[] {Forecast.degrees(tempC, fahrenheit), fahrenheit ? "F" : "C",
                    now.getInt("code", 3), now.getBoolean("day", true) ? 1 : 0, updated, place.getString("name", "")});
        }
        return cursor;
    }

    /** One fetch at a time; a failure waits {@link Forecast#RETRY_MS} before the next query tries again. */
    private static void refresh(Context ctx, long lat, long lon) {
        if (!FETCHING.compareAndSet(false, true)) return;
        Context app = ctx.getApplicationContext();
        new Thread(() -> {
            SharedPreferences now = app.getSharedPreferences("now", Context.MODE_PRIVATE);
            try {
                Forecast.Report r = Forecast.now(Double.longBitsToDouble(lat), Double.longBitsToDouble(lon));
                now.edit().putLong("temp_c", Double.doubleToRawLongBits(r.tempC)).putInt("code", r.code)
                        .putBoolean("day", r.day).putLong("lat", lat).putLong("lon", lon)
                        .putLong("updated_ms", System.currentTimeMillis()).commit();
                app.getContentResolver().notifyChange(URI, null);
            } catch (Exception e) {
                now.edit().putLong("tried_ms", System.currentTimeMillis()).commit();
            } finally {
                FETCHING.set(false);
            }
        }, "weather-now").start();
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("read-only");
    }

    @Override
    public int delete(Uri uri, String selection, String[] args) {
        throw new UnsupportedOperationException("read-only");
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] args) {
        throw new UnsupportedOperationException("read-only");
    }
}
