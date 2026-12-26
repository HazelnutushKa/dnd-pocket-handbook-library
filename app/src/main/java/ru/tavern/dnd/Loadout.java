package ru.tavern.dnd;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;

final class Loadout {
    static String name(JSONObject row){return row.optString("source",row.optString("label"));}
    static int attuned(JSONArray rows){
        int count=0;
        for(int i=0;rows!=null&&i<rows.length();i++){
            JSONObject row=rows.optJSONObject(i);
            if(row!=null&&row.optBoolean("attuned"))count++;
        }
        return count;
    }

    static boolean weaponReady(JSONObject row){
        return !row.optString("attackId").isEmpty()&&row.optBoolean("wielded",true);
    }

    static JSONObject linked(JSONArray rows,JSONObject weapon){
        String id=weapon.optString("id");
        if(!id.isEmpty())for(int i=0;rows!=null&&i<rows.length();i++){
            JSONObject row=rows.optJSONObject(i);
            if(row!=null&&id.equals(row.optString("attackId")))return row;
        }
        return null;
    }

    static int defense(String name,boolean bare){
        switch(name){
            case "Наручи защиты":return bare?2:0;
            case "Плащ защиты":case "Кольцо защиты":return 1;
            default:return 0;
        }
    }

    static int save(String name){
        return "Камень удачи".equals(name)||"Кольцо защиты".equals(name)||"Плащ защиты".equals(name)?1:0;
    }

    static int check(String name){return "Камень удачи".equals(name)?1:0;}

    final Map<String,Integer> armor=new LinkedHashMap<>(),saves=new LinkedHashMap<>(),checks=new LinkedHashMap<>();
    static int sum(Map<String,Integer> sources){
        int total=0;
        for(int value:sources.values())total+=value;
        return total;
    }
    Loadout(JSONArray rows,boolean bare){
        for(int i=0;rows!=null&&i<rows.length();i++){
            JSONObject row=rows.optJSONObject(i);
            if(row==null||!row.optBoolean("attuned")||!row.optBoolean("worn"))continue;
            String name=name(row);
            if(defense(name,bare)>0)armor.put(name,defense(name,bare));
            if(save(name)>0)saves.put(name,save(name));
            if(check(name)>0)checks.put(name,check(name));
        }
    }
}
