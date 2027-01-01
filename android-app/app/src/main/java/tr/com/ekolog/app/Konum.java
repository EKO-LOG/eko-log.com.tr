package tr.com.ekolog.app;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

// Approximate location to province name. Nothing is stored or sent to Eko-Log.
final class Konum {
    private static final String PROVINCES = " adana adiyaman afyonkarahisar agri aksaray amasya ankara antalya ardahan"
            + " artvin aydin balikesir bartin batman bayburt bilecik bingol bitlis bolu burdur bursa canakkale cankiri"
            + " corum denizli diyarbakir duzce edirne elazig erzincan erzurum eskisehir gaziantep giresun gumushane"
            + " hakkari hatay igdir isparta istanbul izmir kahramanmaras karabuk karaman kars kastamonu kayseri kilis"
            + " kirikkale kirklareli kirsehir kocaeli konya kutahya malatya manisa mardin mersin mugla mus nevsehir"
            + " nigde ordu osmaniye rize sakarya samsun sanliurfa siirt sinop sirnak sivas tekirdag tokat trabzon"
            + " tunceli usak van yalova yozgat zonguldak ";

    // Calls back with the page name part, or null when the province cannot be told.
    @SuppressLint("MissingPermission")
    @SuppressWarnings("deprecation")
    static void province(Activity a, Consumer<String> done) {
        LocationManager manager = a.getSystemService(LocationManager.class);
        List<String> providers = manager.getProviders(true);
        for (String provider : providers) {
            try {
                Location last = manager.getLastKnownLocation(provider);
                if (last != null) {
                    name(a, last, done);
                    return;
                }
            } catch (Exception ignored) { }
        }
        Handler main = new Handler(Looper.getMainLooper());
        boolean[] answered = {false};
        LocationListener listener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                if (answered[0]) return;
                answered[0] = true;
                manager.removeUpdates(this);
                name(a, location, done);
            }

            @Override public void onStatusChanged(String p, int status, Bundle extras) { }
            @Override public void onProviderEnabled(String p) { }
            @Override public void onProviderDisabled(String p) { }
        };
        for (String provider : providers) {
            try {
                manager.requestSingleUpdate(provider, listener, Looper.getMainLooper());
            } catch (Exception ignored) { }
        }
        main.postDelayed(() -> {
            if (answered[0]) return;
            answered[0] = true;
            manager.removeUpdates(listener);
            done.accept(null);
        }, 15000);
    }

    @SuppressWarnings("deprecation")
    private static void name(Activity a, Location at, Consumer<String> done) {
        new Thread(() -> {
            String slug = null;
            try {
                List<Address> found = new Geocoder(a, new Locale("tr", "TR"))
                        .getFromLocation(at.getLatitude(), at.getLongitude(), 1);
                if (found != null && !found.isEmpty()) slug = slug(found.get(0).getAdminArea());
            } catch (Exception ignored) { }
            String result = slug;
            a.runOnUiThread(() -> done.accept(result));
        }).start();
    }

    private static String slug(String name) {
        if (name == null) return null;
        String s = name.toLowerCase(new Locale("tr", "TR")).replace('ç', 'c').replace('ğ', 'g').replace('ı', 'i')
                .replace('ö', 'o').replace('ş', 's').replace('ü', 'u').replace('â', 'a');
        for (String word : s.split("[^a-z]+")) {
            if (word.equals("afyon")) return "afyonkarahisar";
            if (!word.isEmpty() && PROVINCES.contains(" " + word + " ")) return word;
        }
        return null;
    }
}
