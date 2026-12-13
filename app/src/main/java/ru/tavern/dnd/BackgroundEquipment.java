package ru.tavern.dnd;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A background grants either a listed pack and its gold, or the gold alternative. */
public final class BackgroundEquipment {
    private static final Pattern GOLD = Pattern.compile("(?:,\\s*)?(\\d+)\\s*ЗМ\\.?\\s*$", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    public final String items;
    public final int gold;
    private BackgroundEquipment(String items, int gold) { this.items = items; this.gold = gold; }
    public static BackgroundEquipment fromBook(String text, boolean goldOnly) {
        if (text == null) throw new IllegalArgumentException("equipment");
        int a=text.indexOf("(А)"), b=text.indexOf("(Б)");
        if (a<0 || b<=a) throw new IllegalArgumentException("equipment alternatives");
        String option=goldOnly?text.substring(b+3):text.substring(a+3,b).replaceFirst(";\\s*или\\s*$", "");
        option=option.trim();Matcher match=GOLD.matcher(option);
        if(!match.find())throw new IllegalArgumentException("gold");
        int gold=Integer.parseInt(match.group(1));String items=option.substring(0,match.start()).trim();
        items=items.replace("(выбранные выше)","(выберите вручную)").replace("(выбранный выше)","(выберите вручную)");
        return new BackgroundEquipment(items,gold);
    }
}
