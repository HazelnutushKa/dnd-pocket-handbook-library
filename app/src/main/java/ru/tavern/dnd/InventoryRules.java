package ru.tavern.dnd;

import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class InventoryRules {
    private static final Pattern BONUS = Pattern.compile("бонус \\+([123]) к броскам атаки и урона");

    static String bases(String meta) {
        if (!meta.startsWith("Оружие (")) return "";
        int end = meta.indexOf(')');
        return end < 0 ? "" : meta.substring("Оружие (".length(), end);
    }

    static boolean accepts(String bases, String name, String category) {
        if (bases.equals("любое Простое или Воинское")) return true;
        if (bases.startsWith("любое Рукопашное")) return category.contains("рукопаш");
        return Arrays.asList(bases.split(", | или ")).contains(name);
    }

    static int bonus(String description) {
        Matcher match = BONUS.matcher(description);
        return match.find() ? Integer.parseInt(match.group(1)) : 0;
    }

    static String append(String previous, String entry) {
        return previous + (previous.isEmpty() || previous.endsWith("\n") ? "" : "\n") + entry;
    }

    private static final Pattern COUNT = Pattern.compile("^(.+?)\\s+[×xх]\\s*([1-9][0-9]{0,8})$");
    private static final Pattern PREFIX = Pattern.compile("^([1-9][0-9]{0,8})\\s+([^,:;]+)$");

    static String label(String line) {
        Matcher suffix = COUNT.matcher(line);
        if (suffix.matches()) return suffix.group(1).trim();
        Matcher prefix = PREFIX.matcher(line);
        return prefix.matches() ? prefix.group(2).trim() : line;
    }

    static int quantity(String line) {
        Matcher suffix = COUNT.matcher(line);
        if (suffix.matches()) return Integer.parseInt(suffix.group(2));
        Matcher prefix = PREFIX.matcher(line);
        return prefix.matches() ? Integer.parseInt(prefix.group(1)) : 1;
    }

    static String line(String label, int quantity) {
        return quantity == 1 ? label : label + " × " + quantity;
    }

    static boolean matchesAttack(String label, String name, String base) {
        if (name.isEmpty()) return false;
        return label.equalsIgnoreCase(name) || (!base.isEmpty() && label.equalsIgnoreCase(name+" ("+base+")"));
    }
}
