package ru.tavern.dnd;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Progression from the same 2024 tables shown in the class guide. */
final class LevelProgression {
    static Map<String,String> stats(String text) {
        Map<String,String> map=new LinkedHashMap<>();
        for(String line:text.split("\n")){
            int at=line.indexOf("  ");
            if(at>0)map.put(line.substring(0,at),line.substring(at).trim());
        }
        return map;
    }

    private static Map<String,String> at(JSONObject cls,int level){
        JSONObject row=level<1||cls.optJSONArray("levels")==null?null:cls.optJSONArray("levels").optJSONObject(level-1);
        Map<String,String> values=stats(row==null?"":row.optString("stats"));
        String name=cls.optString("name");
        if("Паладин".equals(name)){
            values.put("Возложение рук",String.valueOf(5*level));
            if(level<3)values.put("Проведение божественности","—");
        }
        if("Воин".equals(name)){
            values.put("Всплеск действий",level<2?"—":level<17?"1":"2");
            values.put("Упорный",level<9?"—":level<13?"1":level<17?"2":"3");
        }
        return values;
    }

    static String changes(JSONObject cls,int old,int level){
        if(cls==null||level<=old)return "";
        Map<String,String> before=at(cls,old);
        StringBuilder text=new StringBuilder();
        for(Map.Entry<String,String> stat:at(cls,level).entrySet()){
            String key=stat.getKey(),value=stat.getValue();
            if("Ячейки по уровням".equals(key)||value.equals(before.get(key)))continue;
            text.append("\n").append(key).append("  ").append(before.getOrDefault(key,"—")).append(" → ").append(value);
        }
        return text.toString();
    }

    // Eldritch Knight and Arcane Trickster share the same 2024 progression.
    private static final int[] THIRD_PREPARED={0,0,0,3,4,4,4,5,6,6,7,8,8,9,10,10,11,11,11,12,13};

    static boolean thirdCaster(String sub){
        return "Мистический рыцарь".equals(sub)||"Мистический ловкач".equals(sub);
    }

    static int thirdPrepared(int level){
        return THIRD_PREPARED[level];
    }

    static String thirdChanges(int old,int level){
        if(level<3||level<=old)return "";
        StringBuilder text=new StringBuilder();
        if(thirdPrepared(old)!=thirdPrepared(level))
            text.append("\nПодготовлено  ").append(thirdPrepared(old)).append(" → ").append(thirdPrepared(level));
        if(old<10&&level>=10)text.append("\nЗаговоры  3 → 4");
        if(old<3||((old+2)/3!=(level+2)/3)){
            int tier=(level+2)/3;
            String[] slots={"","2","3","4 · 2","4 · 3","4 · 3 · 2","4 · 3 · 3","4 · 3 · 3 · 1"};
            text.append("\nЯчейки по уровням  ").append(slots[tier]);
        }
        return text.toString();
    }

    static int remaining(int current,int previous,int total){
        return Math.max(0,Math.min(total,total-Math.max(0,previous-current)));
    }

    private static int number(String value){
        try{return Integer.parseInt(value);}catch(NumberFormatException e){return 0;}
    }

    static void apply(JSONObject sheet,JSONObject cls,int old,int level)throws JSONException{
        if(cls==null||sheet==null||old==level)return;
        Map<String,String> before=at(cls,old),after=at(cls,level);
        String[] stats={"Ярость","Очки сосредоточенности","Второе дыхание","Всплеск действий","Упорный",
            "Дикий облик","Проведение божественности","Возложение рук","Избранный враг","Очки чародейства"};
        String[] ids={"barbarian-rage","monk-focus","fighter-second-wind","fighter-action-surge","fighter-indomitable",
            "druid-wild-shape","Паладин".equals(cls.optString("name"))?"paladin-divinity":"cleric-divinity",
            "paladin-lay-on-hands","ranger-favored-enemy","sorcerer-points"};
        JSONObject all=sheet.optJSONObject("resources");
        if(all==null){all=new JSONObject();sheet.put("resources",all);}
        for(int i=0;i<stats.length;i++){
            String key=stats[i],id="grimoire-"+ids[i];
            int previous=number(before.get(key)),total=number(after.get(key));
            if(total==0&&previous==0)continue;
            String name=key;
            JSONObject counter=all.optJSONObject(id);
            if(counter==null){
                if(total==0||level<old)continue;
                boolean custom=false;
                java.util.Iterator<String> keys=all.keys();
                while(keys.hasNext()){
                    JSONObject row=all.optJSONObject(keys.next());
                    if(row!=null&&name.equalsIgnoreCase(row.optString("name")))custom=true;
                }
                if(custom)continue;
                counter=new JSONObject().put("name",name).put("max",previous).put("current",previous);
                all.put(id,counter);
            }
            if(counter.optBoolean("isDeleted")||counter.optInt("max")!=previous)continue;
            counter.put("current",remaining(counter.optInt("current",previous),previous,total)).put("max",total);
        }
    }
}