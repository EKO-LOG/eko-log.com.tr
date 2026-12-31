package tr.com.ekolog.app;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.CalendarContract;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.TimeZone;

// Opens the phone's calendar with the event filled in. Returns false when that is not possible.
final class Takvim {

    // The .ics file the site builds for an event.
    static boolean fromFile(Context c, String ics) {
        return open(c, line(ics, "SUMMARY"), line(ics, "LOCATION"), line(ics, "DTSTART"), line(ics, "DTEND"));
    }

    // The site's Google Calendar links.
    static boolean fromLink(Context c, Uri u) {
        if (!"calendar.google.com".equals(u.getHost()) || !"TEMPLATE".equals(u.getQueryParameter("action"))) {
            return false;
        }
        String[] dates = String.valueOf(u.getQueryParameter("dates")).split("/");
        if (dates.length != 2) return false;
        return open(c, u.getQueryParameter("text"), u.getQueryParameter("location"), dates[0], dates[1]);
    }

    private static String line(String ics, String key) {
        for (String l : ics.split("\r?\n")) {
            if (l.startsWith(key + ":") || l.startsWith(key + ";")) return l.substring(l.indexOf(':') + 1).trim();
        }
        return "";
    }

    // Dates without a time are whole days, which calendars expect in UTC.
    private static long millis(String value) throws ParseException {
        boolean day = value.length() == 8;
        SimpleDateFormat f = new SimpleDateFormat(day ? "yyyyMMdd" : "yyyyMMdd'T'HHmmss", Locale.US);
        if (day) f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.parse(value).getTime();
    }

    private static boolean open(Context c, String title, String place, String start, String end) {
        try {
            c.startActivity(new Intent(Intent.ACTION_INSERT)
                    .setData(CalendarContract.Events.CONTENT_URI)
                    .putExtra(CalendarContract.Events.TITLE, title)
                    .putExtra(CalendarContract.Events.EVENT_LOCATION, place)
                    .putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, start.length() == 8)
                    .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, millis(start))
                    .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, millis(end)));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
