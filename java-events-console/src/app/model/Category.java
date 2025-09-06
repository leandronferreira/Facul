package app.model;

public enum Category {
    FESTA, ESPORTE, SHOW, CULTURAL, FEIRA, TECNOLOGIA, OUTROS;

    public static Category fromString(String s) {
        if (s == null) return OUTROS;
        try {
            return Category.valueOf(s.trim().toUpperCase());
        } catch (Exception e) {
            return OUTROS;
        }
    }

    public static String options() {
        return "[FESTA, ESPORTE, SHOW, CULTURAL, FEIRA, TECNOLOGIA, OUTROS]";
    }
}
