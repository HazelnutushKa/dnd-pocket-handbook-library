package ru.tavern.dnd;

import java.util.HashSet;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

final class WizardBook {
    static boolean requiresBook(String title){
        return "Мастерство заклинателя".equals(title)||"Фирменные заклинания".equals(title);
    }

    static boolean managed(JSONObject hero){
        JSONObject sheet=hero.optJSONObject("sheet");
        return "Волшебник".equals(hero.optString("class"))&&sheet!=null&&sheet.optBoolean("spellbookManaged");
    }

    static Set<String> entries(JSONObject hero,Set<String> additions){
        Set<String> names=new HashSet<>(additions);
        JSONArray spells=hero.optJSONArray("spells");
        for(int i=0;spells!=null&&i<spells.length();i++){
            JSONObject row=spells.optJSONObject(i);
            if(row==null||row.optBoolean("isDeleted"))continue;
            String list=row.optString("list");
            if("book".equals(list)||"prepared".equals(list))
                names.add(row.optString("catalogName",row.optString("title")));
        }
        JSONArray features=hero.optJSONArray("features");
        for(int i=0;features!=null&&i<features.length();i++){
            JSONObject row=features.optJSONObject(i);
            if(row==null||row.optBoolean("isDeleted")||!row.optString("title").startsWith("Специалист школы "))continue;
            JSONArray values=row.optJSONArray("guideValues");
            for(int j=0;values!=null&&j<values.length();j++)names.add(values.optString(j));
        }
        return names;
    }

    // Recheck the newly granted features if the player changed the book afterwards.
    static String missingChoice(JSONObject hero,Set<String> additions,int prior){
        Set<String> book=entries(hero,additions);
        JSONArray features=hero.optJSONArray("features");
        for(int i=prior;features!=null&&i<features.length();i++){
            JSONObject row=features.optJSONObject(i);
            if(row==null||row.optBoolean("isDeleted")||!requiresBook(row.optString("title")))continue;
            JSONArray values=row.optJSONArray("guideValues");
            for(int j=0;values!=null&&j<values.length();j++)
                if(!book.contains(values.optString(j)))return values.optString(j);
        }
        return null;
    }
}
