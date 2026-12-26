package ru.tavern.dnd;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.HashSet;
import java.util.Set;

/** Evaluate a feat against the sheet before the new feat replaces this level's increase. */
final class FeatRequirements {
    final int level;
    final int[] scores=new int[6];
    final Set<String> training=new HashSet<>();
    boolean casting,pact,style;

    FeatRequirements(int level){this.level=level;}

    static FeatRequirements from(JSONObject hero,GuideEffects effects,JSONObject excluded){
        FeatRequirements result=new FeatRequirements(hero.optInt("level",1));
        JSONObject sheet=hero.optJSONObject("sheet");
        JSONObject abilities=sheet==null?null:sheet.optJSONObject("abilities");
        if(abilities!=null)for(int i=0;i<6;i++){
            String key=GuideEffects.STATS[i];
            if(abilities.has(key))result.scores[i]=effects.score(key,abilities.optInt(key));
        }
        result.training.addAll(effects.training);
        JSONObject prof=sheet==null?null:sheet.optJSONObject("proficiencies");
        if(prof!=null)for(String key:new String[]{"armor-light","armor-medium","armor-heavy","armor-label"}){
            JSONObject flag=prof.optJSONObject(key);
            if(flag!=null&&flag.optBoolean("value"))result.training.add(key);
        }
        String cls=hero.optString("class");
        switch(cls){
            case "Друид":case "Волшебник":case "Бард":case "Паладин":case "Следопыт":case "Чародей":case "Жрец":
                result.casting=true;break;
            case "Колдун":result.pact=true;break;
        }
        result.casting|=result.level>=3&&LevelProgression.thirdCaster(hero.optString("subclass"));
        result.style="Воин".equals(cls)||result.level>=2&&("Паладин".equals(cls)||"Следопыт".equals(cls));
        JSONArray features=hero.optJSONArray("features");
        for(int i=0;features!=null&&i<features.length();i++){
            JSONObject row=features.optJSONObject(i);
            if(row==null||row==excluded||row.optBoolean("isDeleted")||row.optInt("level")>result.level)continue;
            String name=row.optString("title").trim();
            result.casting|="Сотворение заклинаний".equalsIgnoreCase(name);
            result.pact|="Магия договора".equalsIgnoreCase(name);
            result.style|="Боевой стиль".equalsIgnoreCase(name);
        }
        return result;
    }

    String missing(int minimum,String description){
        if(level<minimum)return "Нужен уровень "+minimum+"+";
        int start=description.indexOf("Требования: ");
        if(start<0)return "";
        int end=description.indexOf(')',start);
        if(end<0)return "Проверьте требования";
        String rule=description.substring(start+"Требования: ".length(),end);
        if(rule.contains("13+")){
            for(int i=0;i<scores.length;i++)if(rule.contains(GuideEffects.NAMES[i])&&scores[i]>=13)return "";
            int split=Math.max(rule.indexOf("+, "),rule.indexOf("+; "));
            return split<0?rule:rule.substring(split+3);
        }
        if(rule.contains("Сотворение заклинаний")&&!casting){
            if(rule.contains("Магия договора"))return pact?"":"Нужно Сотворение заклинаний или Магия договора";
            return "Нужно Сотворение заклинаний";
        }
        if(rule.contains("Боевой стиль")&&!style)return "Нужно умение «Боевой стиль»";
        if(rule.contains("Лёгкими")&&!training.contains("armor-light"))return "Нужно владение лёгкими доспехами";
        if(rule.contains("Средними")&&!training.contains("armor-medium"))return "Нужно владение средними доспехами";
        if(rule.contains("Тяжёлыми")&&!training.contains("armor-heavy"))return "Нужно владение тяжёлыми доспехами";
        if(rule.contains("Щитами")&&!training.contains("armor-label"))return "Нужно владение щитами";
        return "";
    }
}