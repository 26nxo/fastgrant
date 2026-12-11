package dev.nxo26.fastgrant.util;

public final class TimeUtils {

    private TimeUtils() {
    }

    public static String formatIntoDetailedString(int seconds) {
        if (seconds <= 0) {
            return "0 seconds";
        }
        int days = seconds / 86400;
        int hours = (seconds % 86400) / 3600;
        int minutes = (seconds % 3600) / 60;
        int remaining = seconds % 60;

        StringBuilder builder = new StringBuilder();
        if (days > 0) {
            builder.append(days).append(days == 1 ? Lang.get("timeutils.day") : Lang.get("timeutils.days"));
        }
        if (hours > 0) {
            builder.append(hours).append(hours == 1 ? Lang.get("timeutils.hour") : Lang.get("timeutils.hours"));
        }
        if (minutes > 0) {
            builder.append(minutes).append(minutes == 1 ? Lang.get("timeutils.minute") : Lang.get("timeutils.minutes"));
        }
        if (remaining > 0) {
            builder.append(remaining).append(remaining == 1 ? Lang.get("timeutils.second") : Lang.get("timeutils.seconds"));
        }
        return builder.toString().trim();
    }
}
