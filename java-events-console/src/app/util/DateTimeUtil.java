package app.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeUtil {
    public static final String PATTERN = "yyyy-MM-dd HH:mm";
    public static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern(PATTERN);

    public static LocalDateTime parse(String s){
        return LocalDateTime.parse(s.trim(), FMT);
    }

    public static String format(LocalDateTime dt){
        return dt.format(FMT);
    }
}
