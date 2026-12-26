package ru.tavern.dnd;

import org.json.*;
import java.util.*;
import java.util.regex.Pattern;

final class ReferenceBook {
    static final String[] RARITIES={"Обычный","Необычный","Редкий","Очень редкий","Легендарный","Артефакт","Разная редкость"};
    private static final int[] DAY={0xff595146,0xff276533,0xff185fa0,0xff783691,0xff994609,0xff9e2039,0xff146662};
    private static final int[] NIGHT={0xffd0d5df,0xff80dda0,0xff87c5ff,0xffd0a6ff,0xffffbf63,0xffff8998,0xff75ddd3};
    static int rarityColor(int value,boolean paper){return (paper?DAY:NIGHT)[value];}
    static final String[] CONDITIONS={"Без сознания","Испуганный","Невидимый","Недееспособный","Отравленный","Ослеплённый","Оглушённый","Опутанный","Очарованный","Парализованный","Сбитый с ног","Схваченный","Истощение","Оглохший","Окаменевший"};
    static final String[] CONDITION_KEYS={"unconscious","frightened","invisible","incapacitated","poisoned","blinded","stunned","restrained","charmed","paralyzed","prone","grappled","exhaustion","deafened","petrified"};
    static final int[] ICONS={R.drawable.condition_0,R.drawable.condition_1,R.drawable.condition_2,R.drawable.condition_3,R.drawable.condition_4,R.drawable.condition_5,R.drawable.condition_6,R.drawable.condition_7,R.drawable.condition_8,R.drawable.condition_9,R.drawable.condition_10,R.drawable.condition_11,R.drawable.condition_12,R.drawable.condition_13,R.drawable.condition_14};
    static final Pattern TERMS=Pattern.compile("(?<![а-яё])(?:(без сознания|бессознательн[а-яё]*)|(испуган[а-яё]*|испуг(?:а|ом|е)?)|(невидим[а-яё]*)|(недееспособ[а-яё]*|выведен[а-яё]* из строя)|(отравлен(?:н[а-яё]*|[аоы])?|отравление)|(ослеп(?:л[её]н[а-яё]*|ла|ли|ло)?|слепота)|(оглуш[её]н[а-яё]*|оглушение)|(опутан[а-яё]*|обездвижен[а-яё]*)|(очарован[а-яё]*|обворож[её]н[а-яё]*)|(парализован[а-яё]*|паралич[а-яё]*)|(сбит[а-яё]* с ног|ничком|распластан[а-яё]*|лежащ[а-яё]* плашмя)|(схвачен[а-яё]*|в захвате|захват(?:а|ом)?)|(истощени[а-яё]*|истощ[её]н[а-яё]*)|(оглох[а-яё]*|глухота)|(окаменев[а-яё]*|окаменел[а-яё]*|окаменени[а-яё]*))(?![а-яё])",Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE);

    static String key(String s){return s.trim().toLowerCase(Locale.ROOT).replace('ё','е');}
    // Keys survive rebuilding the index and opening a copy from a character sheet.
    private static final Pattern SPACES=Pattern.compile("[\\s\\p{Z}]+");
    static String cardKey(String kind,String name){
        return kind+":"+SPACES.matcher(key(name).replace('‑','-').replace('–','-')).replaceAll(" ").trim();
    }
    static String hintKey(String title){
        for(String state:CONDITIONS)if(key(state).equals(key(title)))return cardKey("condition",state);
        return cardKey("article",title);
    }
    static String cardKey(JSONObject item){
        String name=item.optString("title",item.optString("name"));
        if(item.has("customKind")||"Свои особенности".equals(item.optString("category")))return cardKey("custom",name);
        if(item.has("descriptionRu"))return cardKey("spell",name);
        if(item.has("cr"))return cardKey("monster",name);
        if(item.has("rarity"))return cardKey("magic",name);
        if(item.has("price")||item.has("weight"))return cardKey("gear",name);
        if(item.has("title"))return cardKey("feature",name);
        if(item.has("features"))return cardKey("group",name);
        return hintKey(name);
    }

    static final class Entry {
        final String name,label,search,cardKey;
        final JSONObject data;
        Entry(String label,JSONObject data){
            this.data=data;
            this.label=label;
            cardKey=ReferenceBook.cardKey(data);
            name=data.optString("title",data.optString("name"));
            search=key(name+" "+label);
        }
    }
    final List<Entry> index=new ArrayList<>();
    final Map<String,List<Entry>> byName=new HashMap<>();
    private static final Pattern CONTEXT=Pattern.compile("(?i).*(?:заклинани[а-яё]+|черты?|умени[а-яё]+|способност[а-яё]+|предмет|действи[а-яё]+|заговор) +$");
    boolean explicitContext(CharSequence text,int start){
        return CONTEXT.matcher(text.subSequence(Math.max(0,start-24),start)).find();
    }
    void add(String section,JSONArray list){
        if(list==null)return;
        for(int i=0;i<list.length();i++){
            JSONObject row=list.optJSONObject(i);
            if(row==null)continue;
            String name=row.optString("name");
            String label=section;
            if(row.has("category"))label+=" · "+row.optString("category");
            if(row.has("cr"))label+=" · "+row.optString("type")+" · КО "+row.optString("cr");
            if(row.has("metaRu"))label+=" · "+row.optString("metaRu");
            if(row.has("rarity"))label+=" · "+RARITIES[row.optInt("rarity")];
            if(!row.has("rules")&&!section.equals("Черты")){
                Entry entry=new Entry(label,row);
                index.add(entry);
                if(!entry.name.isEmpty())byName.computeIfAbsent(key(entry.name),k->new ArrayList<>()).add(entry);
            }
            add("Правила · "+name,row.optJSONArray("rules"));
            add(section+" · "+name,row.optJSONArray("features"));
            add("Подкласс · "+name,row.optJSONArray("subs"));
        }
    }
    List<Entry> find(String query){
        String q=key(query);
        List<Entry> hits=new ArrayList<>();
        if(q.isEmpty())return hits;
        for(Entry item:index)if(item.search.contains(q))hits.add(item);
        hits.sort(Comparator.comparingInt(e->e.search.indexOf(q)));
        return hits;
    }
}
