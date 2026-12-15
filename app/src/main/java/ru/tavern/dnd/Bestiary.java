package ru.tavern.dnd;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;

final class Bestiary {
    static final String[] SORT={"По имени","По опасности","По типу","По размеру"};
    static final String[] GROUP={"Без группировки","По опасности","По типу","По размеру"};
    static final String[] LABELS={"МЕСТНОСТЬ","КЛАСС ОПАСНОСТИ","ТИП СУЩЕСТВА","РАЗМЕР"};
    static final String[] ALL={"Все местности","Все уровни","Все типы","Все размеры"};
    static final String[] KEYS={"hab","cr","type","size"};
    private static final List<String> SIZES=Arrays.asList("Маленький","Небольшой","Средний","Крупный","Огромный","Исполинский");
    final String[][] options=new String[4][];
    final List<Set<Integer>> filters=new ArrayList<>();
    final List<JSONObject> visible=new ArrayList<>();
    private final List<JSONObject> catalog=new ArrayList<>();
    String query="",lastGroup="";
    boolean expanded;
    int sort,group,drawn;

    Bestiary(JSONArray index){
        for(int i=0;i<index.length();i++)catalog.add(index.optJSONObject(i));
        for(int k=0;k<4;k++){
            final int field=k;
            Set<String> values=new TreeSet<>((a,b)->compare(field,a,b));
            for(JSONObject item:catalog){
                if(k==0){
                    JSONArray habitats=item.optJSONArray("hab");
                    for(int i=0;i<habitats.length();i++)values.add(habitats.optString(i));
                }else values.add(item.optString(KEYS[k]));
            }
            List<String> names=new ArrayList<>(values);
            names.add(0,ALL[k]);
            options[k]=names.toArray(new String[0]);
            filters.add(new LinkedHashSet<>());
        }
    }

    private static double rating(String value){
        return value.startsWith("1/")?1.0/Integer.parseInt(value.substring(2)):Integer.parseInt(value);
    }
    private static String normalize(String s){return s.toLowerCase(Locale.ROOT).replace('ё','е');}
    private static int compare(int key,String a,String b){
        if(key==1)return Double.compare(rating(a),rating(b));
        if(key==3)return Integer.compare(SIZES.indexOf(a),SIZES.indexOf(b));
        int result=normalize(a).compareTo(normalize(b));
        return result==0?a.compareTo(b):result;
    }
    private int order(int key,JSONObject a,JSONObject b){
        String field=key==0?"name":KEYS[key];
        return compare(key,a.optString(field),b.optString(field));
    }
    String label(JSONObject item,int key){
        String field=KEYS[key],alt=item.optString(field+"Alt");
        return item.optString(field)+(alt.isEmpty()?"":" или "+alt);
    }
    String heading(JSONObject item){
        if(group==0)return "";
        return (group==1?"КО ":"")+item.optString(KEYS[group]);
    }
    private boolean matches(JSONObject item,int key){
        if(filters.get(key).isEmpty())return true;
        for(int id:filters.get(key)){
            String value=options[key][id];
            if(key==0){
                JSONArray habitats=item.optJSONArray("hab");
                for(int i=0;i<habitats.length();i++)if(value.equals(habitats.optString(i)))return true;
            }else if(value.equals(item.optString(KEYS[key]))||value.equals(item.optString(KEYS[key]+"Alt")))return true;
        }
        return false;
    }
    void update(Set<String> favorites){
        drawn=0;
        lastGroup="";
        visible.clear();
        String needle=normalize(query);
        for(JSONObject item:catalog){
            if(favorites!=null&&!favorites.contains(item.optString("name")))continue;
            if(!needle.isEmpty()&&!normalize(item.optString("name")).contains(needle))continue;
            if(matches(item,0)&&matches(item,1)&&matches(item,2)&&matches(item,3))visible.add(item);
        }
        visible.sort((a,b)->{
            int result=group==0?0:order(group,a,b);
            if(result==0)result=order(sort,a,b);
            return result==0?order(0,a,b):result;
        });
    }
}
