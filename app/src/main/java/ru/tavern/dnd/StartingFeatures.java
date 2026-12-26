package ru.tavern.dnd;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Materialize only the selected sources. Never modify the shared handbook. */
final class StartingFeatures {
    static JSONObject find(JSONArray list,String name) {
        for(int i=0;list!=null&&i<list.length();i++){
            JSONObject row=list.optJSONObject(i);
            if(row!=null&&row.optString("name").equalsIgnoreCase(name))return row;
        }
        return null;
    }

    static boolean selectable(JSONObject feature){
        String title=feature.optString("title");
        return feature.has("choices")||title.equals("Избранный враг")||title.equals("Заклинания Круга земли")
            ||title.equals("Сотворение заклинаний")||title.equals("Магия договора")||title.equals("Железный разум");
    }

    static String id(JSONObject source,JSONObject f,String category){
        return category+"/"+source.optString("name")+"/"+f.optString("title")+"/"+f.optInt("level");
    }

    static JSONObject lookup(JSONObject source,String id,String category){
        JSONArray entries=source.optJSONArray("features");
        for(int i=0;i<entries.length();i++){
            JSONObject f=entries.optJSONObject(i);
            if(id.equals(id(source,f,category)))return f;
        }
        return null;
    }

    static void setChoice(JSONObject row,JSONArray values,JSONArray spells)throws JSONException{
        String label=android.text.TextUtils.join(", ",toList(values));
        if(spells.length()>0)label+=(label.isEmpty()?"":" · ")+android.text.TextUtils.join(", ",toList(spells));
        row.put("guideChoice",label).put("guideValues",values).put("guideSpells",spells);
        if(!label.isEmpty())row.put("description","Выбрано — "+label+"\n\n"+row.optString("description"));
    }

    private static java.util.List<String> toList(JSONArray values){
        java.util.List<String> names=new java.util.ArrayList<>();
        for(int i=0;i<values.length();i++)names.add(values.optString(i));
        return names;
    }

    static void add(JSONArray out,JSONObject source,String category,int level,String heritage,
                    String order,JSONObject sheet,String extraCantrip,String land)throws JSONException{
        JSONArray entries=source.getJSONArray("features");
        for(int i=0;i<entries.length();i++){
            JSONObject f=entries.getJSONObject(i);
            String title=f.getString("title");
            if(f.optInt("level")>level||f.optBoolean("subclassLink")||f.has("parentTitle"))continue;
            if(source.optBoolean("selectOne")&&!title.equals(heritage))continue;
            String description=f.optString("description");
            if(!f.has("choices"))for(int j=0;j<entries.length();j++){
                JSONObject part=entries.getJSONObject(j);
                if(title.equals(part.optString("parentTitle")))
                    description+="\n\n"+part.getString("title")+". "+part.optString("description");
            }
            JSONObject row=new JSONObject().put("source","guide-2024").put("category",category)
                .put("guideId",id(source,f,category)).put("level",f.optInt("level"))
                .put("title",title).put("description",description);
            JSONArray values=new JSONArray(),spells=new JSONArray();
            if(title.equals("Божественный орден")||title.equals("Первозданный орден")){
                if(!order.isEmpty())values.put(order);
                if(!extraCantrip.isEmpty())spells.put(extraCantrip);
            }
            if(title.equals("Заклинания Круга земли")&&!land.isEmpty())values.put(land);
            if(title.equals("Таинственные воззвания")&&sheet.has("pactInvocation"))values.put(sheet.getString("pactInvocation"));
            if(title.equals("Искусное владение оружием")&&sheet.has("weaponMasteries")){
                JSONArray weapons=sheet.getJSONArray("weaponMasteries");
                for(int j=0;j<weapons.length();j++)values.put(weapons.getJSONObject(j).getString("name"));
            }
            if(values.length()>0)setChoice(row,values,spells);
            if(level==1&&(title.equals("Сотворение заклинаний")||title.equals("Магия договора")))row.put("starterSpellList",true);
            if(selectable(f)&&!f.optBoolean("optionalChoice")&&!title.equals("Железный разум")
                    &&values.length()==0&&!row.optBoolean("starterSpellList"))
                row.put("needsChoice",true);
            out.put(row);
        }
    }

    static JSONArray build(JSONObject hero,JSONObject cls,JSONObject folk,JSONObject sheet,
                           String order,String extraCantrip)throws JSONException{
        JSONArray out=new JSONArray();
        int level=hero.getInt("level");
        add(out,cls,"Класс",level,"",order,sheet,extraCantrip,"");
        if(level>=3){
            JSONObject sub=find(cls.getJSONArray("subs"),hero.getString("subclass"));
            if(sub==null)throw new JSONException("Не найден подкласс");
            add(out,sub,"Подкласс",level,"","",sheet,"",hero.optString("land"));
        }
        add(out,folk,"Раса",level,hero.optString("subspecies"),"",sheet,"","");
        return out;
    }

    static boolean active(JSONObject row,int level){
        return ("Черты".equals(row.optString("category"))&&!row.has("advancementId"))||(!row.has("guideId")&&!"level-up-2024".equals(row.optString("source")))||row.optInt("level")<=level;
    }

    static boolean exists(JSONArray rows,JSONObject feature){
        String title=feature.optString("title");
        for(int i=0;i<rows.length();i++){
            JSONObject row=rows.optJSONObject(i);
            if(row==null||row.optBoolean("isDeleted"))continue;
            if(row.has("guideId")){
                if(feature.optString("guideId").equals(row.optString("guideId"))||feature.optString("guideId").equals(row.optString("advancementId")))return true;
            }else if(row.optInt("level",feature.optInt("level"))==feature.optInt("level")){
                String old=row.optString("title").trim();
                if(old.equalsIgnoreCase(title)||old.startsWith(title+":")||old.equals(title+" ("+feature.optInt("level")+")"))return true;
            }
        }
        return false;
    }

    // Only grant newly crossed levels. Keep earlier manual deletions and dormant choices intact.
    static JSONArray unlock(JSONObject hero,int oldLevel,JSONArray classes,JSONArray races)throws JSONException{
        return unlock(hero,oldLevel,classes,races,false);
    }

    static JSONArray unlock(JSONObject hero,int oldLevel,JSONArray classes,JSONArray races,boolean firstSubclass)throws JSONException{
        int level=hero.getInt("level");
        JSONArray added=new JSONArray();
        if(level<=oldLevel&&!firstSubclass)return added;
        JSONObject cls=find(classes,hero.optString("class")),race=find(races,hero.optString("species"));
        JSONArray rows=hero.optJSONArray("features"),possible=new JSONArray();
        if(rows==null){rows=new JSONArray();hero.put("features",rows);}
        JSONObject sheet=hero.optJSONObject("sheet");
        if(sheet==null)sheet=new JSONObject();
        if(cls!=null){
            add(possible,cls,"Класс",level,"","",sheet,"","");
            JSONObject sub=find(cls.optJSONArray("subs"),hero.optString("subclass"));
            if(sub!=null&&level>=3)add(possible,sub,"Подкласс",level,"","",sheet,"",hero.optString("land"));
        }
        if(race!=null)add(possible,race,"Раса",level,hero.optString("subspecies"),"",sheet,"","");
        for(int i=0;i<possible.length();i++){
            JSONObject row=possible.getJSONObject(i);
            boolean includeEarlier=firstSubclass&&"Подкласс".equals(row.optString("category"));
            if((!includeEarlier&&row.optInt("level")<=oldLevel)||exists(rows,row))continue;
            rows.put(row);
            added.put(row);
        }
        return added;
    }

    static void normalizeLegacyLevels(JSONArray heroes){
        for(int i=0;i<heroes.length();i++){
            JSONObject hero=heroes.optJSONObject(i);
            JSONArray rows=hero==null?null:hero.optJSONArray("features");
            for(int j=0;rows!=null&&j<rows.length();j++){
                JSONObject row=rows.optJSONObject(j);
                if(row==null||!"guide-2024".equals(row.optString("source")))continue;
                String id=row.optString("guideId");
                int level;
                switch(id){
                    case "Раса/Аасимар/Небесное откровение/0":level=3;break;
                    case "Раса/Гибрид Симиков/Второе усиление/0":
                    case "Раса/Голиаф/Большой размер/0":
                    case "Раса/Драконорождённый/Драконий полёт/0":level=5;break;
                    default:continue;
                }
                try{row.put("guideId",id.substring(0,id.length()-1)+level).put("level",level);}
                catch(JSONException ignored){}
            }
        }
    }
}
