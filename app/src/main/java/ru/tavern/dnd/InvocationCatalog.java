package ru.tavern.dnd;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Index the invocation entries already included in the Russian class guide. */
final class InvocationCatalog {
    private static final Pattern ENTRY=Pattern.compile(
        "(?m)^([А-ЯЁа-яё ‑-]+?) (?=Требовани[ея]: Колдун (\\d+)|(?<=Договор гримуара )Сшивая|(?<=Договор клинка )Бонусным|(?<=Договор цепи )Вы|(?<=Доспех теней )Вы|(?<=Мистический разум )Вы)");
    private static final Pattern REQUIRED=Pattern.compile("выше, воззвание (Договор (?:гримуара|клинка|цепи)|Жаждущий клинок)");
    static Map<String,String> available(String text,int level){
        Map<String,String> result=new LinkedHashMap<>();
        Matcher matcher=ENTRY.matcher(text);
        int start=0;
        String previous=null;
        while(matcher.find()){
            if(previous!=null)result.put(previous,text.substring(start,matcher.start()).trim());
            previous=matcher.group(2)==null||Integer.parseInt(matcher.group(2))<=level?matcher.group(1):null;
            start=matcher.end();
        }
        if(previous!=null)result.put(previous,text.substring(start).trim());
        return result;
    }
    private static final String[] ATTACK={"Леденящее прикосновение","Меткий удар","Мистический заряд","Ядовитые брызги"};
    private static final String[] RANGED={"Мистический заряд","Погребальный звон","Расщепление разума","Ядовитые брызги"};
    private static final String[] DAMAGE={"Леденящее прикосновение","Меткий удар","Мистический заряд","Ядовитые брызги",
            "Погребальный звон","Расщепление разума","Раскат грома"};

    private static String[] targets(String invocation){
        switch(invocation){
            case "Мистическое копьё":return RANGED;
            case "Мучительный взрыв":return DAMAGE;
            case "Отталкивающий заряд":return ATTACK;
            default:return null;
        }
    }

    static Map<String,String> variants(Map<String,String> options,java.util.Set<String> known){
        Map<String,String> result=new LinkedHashMap<>();
        for(Map.Entry<String,String> option:options.entrySet()){
            String[] targets=targets(option.getKey());
            if(targets==null)result.put(option.getKey(),option.getValue());
            else for(String spell:targets)if(known.contains(spell))
                result.put(option.getKey()+" · "+spell,option.getValue());
        }
        return result;
    }

    static String boundSpell(String value){
        int pos=value.indexOf(" · ");
        return pos>0&&targets(value.substring(0,pos))!=null?value.substring(pos+3):null;
    }

    static String missing(Map<String,String> options,java.util.List<String> picks){
        for(String name:picks){
            Matcher prerequisite=REQUIRED.matcher(options.getOrDefault(name,""));
            if(prerequisite.find()&&!picks.contains(prerequisite.group(1)))return name+" · требуется "+prerequisite.group(1);
        }
        return "";
    }
}