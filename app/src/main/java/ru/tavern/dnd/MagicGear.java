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

    boolean matches(JSONObject item){
        if(filter==0||item.optInt("rarity")==filter-1)return true;
        JSONArray ranks=item.optJSONArray("ranks");
        if(ranks!=null)for(int j=0;j<ranks.length();j++)if(ranks.optInt(j)==filter-1)return true;
        return false;
    }

    int rank(JSONObject item){
        return filter==0?item.optInt("rarity"):filter-1;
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
