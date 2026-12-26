package ru.tavern.dnd;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class StartingEquipment {
    private static final Pattern OPTION = Pattern.compile("\\(([AАБВ])\\)\\s+(?:([^;]+?) и )?(\\d+) ЗМ(?=;|$)");
    final String items, title;
    final int gold;

    private StartingEquipment(String letter, String items, int gold) {
        this.items = items;
        this.gold = gold;
        String pack = items.isEmpty() ? "" : items.startsWith("Кольчуга,") ? "кольчуга" :
                items.startsWith("Проклёпанный") && "Б".equals(letter) ? "длинный лук" : "набор";
        title = letter + " — " + (pack.isEmpty() ? "" : pack + " и ") + gold + " ЗМ";
    }

    static ArrayList<StartingEquipment> options(String basics) {
        ArrayList<StartingEquipment> options = new ArrayList<>();
        Matcher matcher = OPTION.matcher(basics.substring(Math.max(0, basics.lastIndexOf("Начальное снаряжение"))).trim());
        while (matcher.find()) {
            String items = matcher.group(2) == null ? "" : matcher.group(2)
                    .replace("Музыкальный инструмент по вашему выбору", "Инструмент на выбор")
                    .replace("Ремесленные инструменты или Музыкальный инструмент, выбранный в строке «Владение инструментами» выше", "Инструмент на выбор");
            options.add(new StartingEquipment(matcher.group(1).replace('A','А'), items, Integer.parseInt(matcher.group(3))));
        }
        return options;
    }

    static LinkedHashMap<String,Integer> contents(String items, String background, String tool) {
        LinkedHashMap<String,Integer> result = new LinkedHashMap<>();
        for (String line : (items.replace("Инструмент на выбор", tool) + ", " + background).split(", ")) {
            if (line.isEmpty()) continue;
            int quantity = InventoryRules.quantity(line);
            String name = InventoryRules.label(line);
            switch (name) {
                case "Кинжала": case "Кинжалов": name="Кинжал"; break;
                case "Одноручных топора": name="Одноручный топор"; break;
                case "Метательных копий": name="Метательное копьё"; break;
                case "Кошеля": name="Кошель"; break;
                case "Костюма": name="Костюм"; break;
                case "Стрел": name="Стрелы"; break;
                case "болтов": name="Болты"; break;
                case "Масло (3 фляги)": name="Масло"; quantity=3; break;
                case "Магическая фокусировка (Боевой посох)":
                case "Фокусировка друидов (Боевой посох)": name="Боевой посох"; break;
                case "Набор исследователя": name="Набор путешественника"; break;
                case "Набор целителя": name="Комплект целителя"; break;
                case "Одежда путешественника": name="Дорожная одежда"; break;
            }
            if (name.startsWith("Пергамент (")) {
                quantity=Integer.parseInt(name.substring(11, name.indexOf(' ',11)));
                name="Пергамент";
            }
            result.put(name, result.getOrDefault(name,0) + quantity);
        }
        return result;
    }

    static String source(String name) {
        switch (name) {
            case "Дорожная одежда": return "Одежда, дорожная";
            case "Отличная одежда": return "Одежда, отличная";
            case "Железный горшок": return "Горшок, железный";
            case "Закрытый фонарь": return "Фонарь, закрытый";
            case "Друидическая фокусировка (веточка омелы)": return "Фокусировка друидов";
            default: return name.replace(" доспех","").split(" \\(",2)[0];
        }
    }

    void apply(JSONObject sheet, BackgroundEquipment background, String tool, JSONArray catalog, JSONObject training) throws JSONException {
        JSONObject notes=sheet.getJSONObject("notes"), armor=new JSONObject();
        JSONArray rows=new JSONArray(), attacks=new JSONArray();
        StringBuilder text=new StringBuilder();
        for (java.util.Map.Entry<String,Integer> entry : contents(items,background.items,tool).entrySet()) {
            String label=entry.getKey(), source=source(label);
            JSONObject row=new JSONObject().put("label",label).put("source",source).put("count",entry.getValue());
            rows.put(row);
            if (text.length()>0) text.append('\n');
            text.append(InventoryRules.line(label,entry.getValue()));
            for(int i=0;i<catalog.length();i++){
                JSONObject item=catalog.getJSONObject(i);
                if(!source.equals(item.optString("name"))) continue;
                String category=item.optString("category");
                if(item.has("damage")){
                    boolean trained=category.startsWith("Простое") ? training.optBoolean("simple") :
                            training.optBoolean("martial") || (training.optBoolean("partialMartial") &&
                            (item.optString("properties").contains("Фехтовальное") || item.optString("properties").contains("Лёгкое")));
                    String id=UUID.randomUUID().toString();
                    attacks.put(new JSONObject().put("id",id).put("name",new JSONObject().put("value",source))
                            .put("damageMode","auto").put("isProf",trained));
                    row.put("attackId",id);
                } else if(item.has("armor")){
                    String id=UUID.randomUUID().toString();
                    row.put("wearId",id);
                    if("Щит".equals(category)){
                        armor.put("shield",true).put("shieldName",label).put("shieldId",id);
                    }else{
                        String mode=category.startsWith("Лёгкий")?"light":category.startsWith("Средний")?"medium":"heavy";
                        armor.put("mode",mode).put("name",label).put("baseName",source).put("armorId",id)
                                .put("base",Integer.parseInt(item.getString("armor").split(" ")[0]));
                    }
                }
                break;
            }
        }
        sheet.put("armor",armor).put("weapons",attacks);
        notes.put("inventory",rows).put("equipment",text.toString());
        sheet.getJSONObject("coins").getJSONObject("gp").put("value",gold+background.gold);
    }
}
