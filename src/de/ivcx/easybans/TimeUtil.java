package de.ivcx.easybans;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class TimeUtil {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss").withZone(ZoneId.systemDefault());

    /**
     * Formatiert eine Dauer in Sekunden zu einem lesbaren String
     * 
     * @param seconds Sekunden
     * @return Formatierter String
     */
    public static String formatDuration(long seconds) {
        if (seconds <= 0) {
            return "0 Sekunden";
        }

        long weeks = seconds / 604800;
        long days = (seconds % 604800) / 86400;
        long hours = (seconds % 86400) / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;

        StringBuilder result = new StringBuilder();

        if (weeks > 0) result.append(weeks).append("w ");
        if (days > 0) result.append(days).append("d ");
        if (hours > 0) result.append(hours).append("h ");
        if (minutes > 0) result.append(minutes).append("m ");
        if (secs > 0) result.append(secs).append("s");

        return result.toString().trim();
    }

    /**
     * Formatiert ein Datum
     * 
     * @param date Datum
     * @return Formatierter String
     */
    public static String formatDate(Date date) {
        return DATE_FORMAT.format(date.toInstant());
    }

    /** Parst z.B. "1d12h30m" (nur ganze Treffer aus \d+[smhdw]); 0 = ungültig, zu groß oder Null. */
    public static long parseTime(String in) {
        if (!java.util.regex.Pattern.matches("(\\d+[smhdw])+", in)) return 0;
        long total = 0;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)([smhdw])").matcher(in);
        while (m.find()) {
            if (m.group(1).length() > 9) return 0;
            long n = Long.parseLong(m.group(1));
            total += n * switch (m.group(2).charAt(0)) { case 's' -> 1L; case 'm' -> 60L; case 'h' -> 3600L; case 'd' -> 86400L; default -> 604800L; };
            if (total > 10L * 365 * 86400) return 0;
        }
        return total;
    }
}
