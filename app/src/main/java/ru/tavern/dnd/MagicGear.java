package ru.tavern.dnd;

import org.json.JSONArray;
import org.json.JSONObject;

final class MagicGear {
    static final String[] SORT={"По названию","По редкости","По типу","По настройке"};
    static final String[] GROUP={"Без группировки","По редкости","По типу","По настройке"};
    int sort=0,group=2,filter=0;

    static int icon(String category){
        switch(category){
            case "Оружие":return R.drawable.ic_nav_arms;
            case "Доспех":return R.drawable.item_armor;
            case "Волшебная палочка":return R.drawable.item_wand;
            case "Жезл":return R.drawable.item_rod;
            case "Зелье":return R.drawable.item_potion;
            case "Кольцо":return R.drawable.item_ring;
            case "Посох":return R.drawable.item_staff;
            case "Свиток":return R.drawable.item_scroll;
            default:return R.drawable.item_relic;
        }
    }

    static boolean attuned(JSONObject item){
        return ReferenceBook.key(item.optString("meta")).contains("настройк");
    }

    static String favoriteKey(JSONObject item,int rank){
        String name=item.optString("name");
        return item.optInt("rarity")==6&&rank>=0&&rank<6?name+" · "+ReferenceBook.RARITIES[rank]:name;
    }

    // Keep old name-only favorites as the unfiltered handbook entry.
    void collectFavorites(JSONObject item,java.util.Set<String> keys,java.util.List<JSONObject> out){
        if(keys.contains(item.optString("name"))&&(filter==0||filter-1==item.optInt("rarity")))out.add(item);
        JSONArray ranks=item.optJSONArray("ranks");
        if(item.optInt("rarity")!=6||ranks==null)return;
        for(int i=0;i<ranks.length();i++){
            int rank=ranks.optInt(i);
            if((filter!=0&&filter-1!=rank)||!keys.contains(favoriteKey(item,rank)))continue;
            try{
                JSONObject variant=new JSONObject();
                java.util.Iterator<String> fields=item.keys();
                while(fields.hasNext()){String field=fields.next();variant.put(field,item.get(field));}
                variant.put("selectedRank",rank);
                out.add(variant);
            }catch(org.json.JSONException impossible){throw new IllegalStateException(impossible);}
        }
    }

    boolean matches(JSONObject item){
        if(filter==0||item.optInt("rarity")==filter-1)return true;
        JSONArray ranks=item.optJSONArray("ranks");
        if(ranks!=null)for(int j=0;j<ranks.length();j++)if(ranks.optInt(j)==filter-1)return true;
        return false;
    }

    int rank(JSONObject item){
        return item.optInt("selectedRank",filter==0?item.optInt("rarity"):filter-1);
    }

    String heading(JSONObject item){
        switch(group){
            case 1:return ReferenceBook.RARITIES[rank(item)];
            case 2:return item.optString("category");
            case 3:return attuned(item)?"Требуется настройка":"Без настройки";
            default:return "";
        }
    }

    private int compareBy(JSONObject a,JSONObject b,int field){
        switch(field){
            case 1:return Integer.compare(rank(a),rank(b));
            case 2:return a.optString("category").compareTo(b.optString("category"));
            case 3:return Boolean.compare(attuned(b),attuned(a));
            default:return ReferenceBook.key(a.optString("name")).compareTo(ReferenceBook.key(b.optString("name")));
        }
    }

    int compare(JSONObject a,JSONObject b){
        int result=group==0?0:compareBy(a,b,group);
        if(result==0)result=compareBy(a,b,sort);
        if(result==0&&sort!=0)result=compareBy(a,b,0);
        return result;
    }
}
