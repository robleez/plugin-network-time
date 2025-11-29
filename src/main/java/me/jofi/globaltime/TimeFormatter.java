package me.jofi.globaltime;

public class TimeFormatter {

    public static String format(long ms) {

        long seconds = ms / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        seconds %= 60;
        minutes %= 60;
        hours %= 24;

        return days + " días, " +
                String.format("%02d", hours) + " horas, " +
                String.format("%02d", minutes) + " minutos, " +
                seconds + " segundos";
    }
}