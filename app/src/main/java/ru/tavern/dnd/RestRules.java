package ru.tavern.dnd;

import org.json.*;
import java.util.*;

final class RestRules {
    static final String PACT="grimoire-warlock-pact-slot";
    static final int LONG=0, ONE=1, FULL=2, MANUAL=3;
    static final String[] LABEL={"Долгий отдых","+1 за короткий · все за долгий","Любой отдых","Вручную"};

    static int recovery(String key,int level){
        switch(key){
            case "grimoire-psi":case "grimoire-barbarian-rage":case "grimoire-fighter-second-wind":
            case "grimoire-cleric-divinity":case "grimoire-paladin-divinity":
            case "grimoire-druid-wild-shape":return ONE;
            case "grimoire-third-eye":case "grimoire-psi-move":case "grimoire-psi-jump":return FULL;
            case "grimoire-flare":return level>=6?FULL:LONG;
            case "grimoire-bard-inspiration":return level>=5?FULL:LONG;
            case "grimoire-monk-focus":case "grimoire-fighter-action-surge":
            case "grimoire-rogue-luck":case "grimoire-superiority":case PACT:return FULL;
            default:return key.startsWith("grimoire-")?LONG:MANUAL;
        }
    }

    static int recover(int now,int max,int rule,boolean full){
        if(rule==MANUAL||max<0||now>=max)return now;
        if(full||rule==FULL)return max;
        return rule==ONE?now+1:now;
    }

    static int healing(int die,int modifier,int missing){
        return Math.min(Math.max(0,missing),Math.max(1,die+modifier));
    }

    static int maximum(JSONObject row,JSONObject sheet){
        return row.optBoolean("autoMaxProficiency")?sheet.optInt("proficiency",2):row.optInt("max",row.optInt("resolvedMax",-1));
    }

    private static void ensure(JSONObject rows,String key,String name,int cap)throws JSONException{
        key="grimoire-"+key;
        JSONObject row=rows.optJSONObject(key);
        if(row==null){
            for(Iterator<String> it=rows.keys();it.hasNext();){
                JSONObject existing=rows.optJSONObject(it.next());
                if(existing!=null&&name.equalsIgnoreCase(existing.optString("name")))return;
            }
            row=new JSONObject().put("name",name).put("max",cap).put("current",cap);
            rows.put(key,row);
        }
        row.remove("inactive");
        int old=row.optInt("max",-1);
        if(old>=0&&old==row.optInt("classMax",-2)&&cap!=old)
            row.put("current",LevelProgression.remaining(row.optInt("current"),old,cap)).put("max",cap);
        if(row.optInt("max")==cap)row.put("classMax",cap);
    }

    static void prepare(JSONObject hero,JSONObject cls,int cha,int wis)throws JSONException{
        JSONObject sheet=hero.getJSONObject("sheet");
        int level=Math.min(20,Math.max(1,hero.optInt("level",1)));
        LevelProgression.apply(sheet,cls,0,level);
        JSONObject rows=sheet.optJSONObject("resources");
        if(rows==null){rows=new JSONObject();sheet.put("resources",rows);}
        // Keep counters from earlier builds, but never restore another class on a rest.
        String role=hero.optString("class");
        if(cls!=null)for(Iterator<String> it=rows.keys();it.hasNext();){
            String key=it.next();
            if(!key.startsWith("grimoire-")||key.equals("grimoire-luck-points"))continue;
            JSONObject row=rows.optJSONObject(key);
            if(row==null)continue;
            if(tableResource(key,role,level))row.remove("inactive");
            else row.put("inactive",true);
        }
        switch(role){
            case "Бард":ensure(rows,"bard-inspiration","Бардовское вдохновение",Math.max(1,cha));break;
            case "Волшебник":ensure(rows,"wizard-recovery","Магическое восстановление",1);break;
            case "Паладин":
                if(level>=2)ensure(rows,"paladin-smite","Божественная кара без ячейки",1);
                if(level>=5)ensure(rows,"paladin-steed","Верный скакун",1);break;
            case "Монах":if(level>=2)ensure(rows,"monk-metabolism","Феноменальный метаболизм",1);break;
            case "Следопыт":
                if(level>=10)ensure(rows,"ranger-tireless","Неутомимый",Math.max(1,wis));
                if(level>=14)ensure(rows,"ranger-veil","Природная завеса",Math.max(1,wis));break;
            case "Плут":if(level>=20)ensure(rows,"rogue-luck","Улыбка фортуны",1);break;
            case "Чародей":
                ensure(rows,"sorcerer-innate","Врождённое чародейство",2);
                if(level>=5)ensure(rows,"sorcerer-recovery","Чародейское восстановление",1);break;
            case "Колдун":
                if(level>=2)ensure(rows,"warlock-cunning","Магическая изворотливость",1);
                for(int tier=6;tier<=9;tier++)if(level>=tier*2-1)
                    ensure(rows,"arcanum-"+tier,"Таинственный арканум · "+tier+" ур.",1);
                break;
            case "Варвар":
                if(level>=15)ensure(rows,"barbarian-persistent-rage","Восстановление Ярости при инициативе",1);
                break;
        }
        if(level<3)return;
        String sub=hero.optString("subclass");
        if(cls!=null&&StartingFeatures.find(cls.optJSONArray("subs"),sub)==null)return;
        cha=Math.max(1,cha);wis=Math.max(1,wis);
        switch(sub){
            case "Путь фанатика":
                ensure(rows,"zealot-dice","Кости воина богов",BarbarianProgression.zealotDice(level));
                if(level>=10)ensure(rows,"zealot-presence","Фанатичное присутствие",1);
                if(level>=14)ensure(rows,"zealot-gods","Ярость богов",1);break;
            case "Путь берсерка":if(level>=14)ensure(rows,"berserker-presence","Пугающее присутствие",1);break;
            case "Мастер боя":
                ensure(rows,"superiority","Кости превосходства",level>=15?6:level>=7?5:4);
                if(level>=7)ensure(rows,"know-enemy","Познай своего врага",1);break;
            case "Пси-воин":case "Клинок душ":
                ensure(rows,"psi","Кости псионической энергии",2*CharacterRules.proficiency(level));
                if("Пси-воин".equals(sub)){
                    ensure(rows,"psi-move","Телекинетическое перемещение",1);
                    if(level>=7)ensure(rows,"psi-jump","Усиленный пси-прыжок",1);
                }
                break;
            case "Коллегия очарования":
                ensure(rows,"charm","Чарующая магия",1);
                if(level>=6)ensure(rows,"mantle","Мантия величия",1);
                if(level>=14)ensure(rows,"majesty","Несокрушимое величие",1);break;
            case "Прорицатель":
                ensure(rows,"portent","Знамение",level>=14?3:2);
                if(level>=10)ensure(rows,"third-eye","Третий глаз",1);break;
            case "Круг звёзд":
                ensure(rows,"star-map","Звёздная карта",wis);
                if(level>=6)ensure(rows,"omen","Космическое знамение",wis);break;
            case "Круг луны":if(level>=10)ensure(rows,"moon","Шаг в лунный свет",wis);break;
            case "Круг земли":
                if(level>=6){
                    ensure(rows,"land","Природное восстановление",1);
                    ensure(rows,"land-free","Заклинание круга без ячейки",1);
                }
                break;
            case "Домен войны":ensure(rows,"priest","Боевой священник",wis);break;
            case "Домен света":ensure(rows,"flare","Защищающая вспышка",wis);break;
            case "Покровительство Архифеи":ensure(rows,"fey-step","Шаги феи",cha);break;
            case "Покровительство Исчадия":if(level>=6)ensure(rows,"dark-luck","Удача Темнейшего",cha);break;
            case "Покровительство Небожителя":ensure(rows,"healing-light","Лечащий свет · к6",level+1);break;
            case "Воин милосердия":
                if(level>=11)ensure(rows,"mercy","Шквал исцеления и боли",wis);
                if(level>=17)ensure(rows,"mercy-hand","Рука абсолютного милосердия",1);break;
            case "Воин открытой ладони":if(level>=6)ensure(rows,"body","Здоровое тело",wis);break;
            case "Клятва славы":if(level>=15)ensure(rows,"glory","Блестящая оборона",cha);break;
            case "Мистический ловкач":if(level>=17)ensure(rows,"thief","Вор заклинаний",1);break;
            case "Странник фей":if(level>=15)ensure(rows,"mist","Странствующий в туманах",wis);break;
            case "Сумрачный охотник":ensure(rows,"ambush","Грозный налётчик",wis);break;
            case "Заводное чародейство":ensure(rows,"balance","Восстановление баланса",cha);break;
            case "Драконье чародейство":if(level>=14)ensure(rows,"wings","Крылья дракона",1);break;
        }
    }

    static boolean tableResource(String key,String role,int level){
        switch(key){
            case "grimoire-barbarian-rage":return "Варвар".equals(role);
            case "grimoire-fighter-second-wind":return "Воин".equals(role);
            case "grimoire-fighter-action-surge":return level>=2&&"Воин".equals(role);
            case "grimoire-fighter-indomitable":return level>=9&&"Воин".equals(role);
            case "grimoire-cleric-divinity":return level>=2&&"Жрец".equals(role);
            case "grimoire-druid-wild-shape":return level>=2&&"Друид".equals(role);
            case "grimoire-monk-focus":return level>=2&&"Монах".equals(role);
            case "grimoire-ranger-favored-enemy":return "Следопыт".equals(role);
            case "grimoire-paladin-divinity":return level>=3&&"Паладин".equals(role);
            case "grimoire-paladin-lay-on-hands":return "Паладин".equals(role);
            case "grimoire-sorcerer-points":return level>=2&&"Чародей".equals(role);
            default:return false;
        }
    }

    static void mergePact(JSONObject sheet,JSONObject slots,int tier)throws JSONException{
        JSONObject rows=sheet.optJSONObject("resources");
        JSONObject old=rows==null?null:rows.optJSONObject(PACT);
        JSONObject slot=slots.optJSONObject("slots-"+tier);
        if(slot==null||old==null||slot.optInt("value")<=0)return;
        if(!old.optBoolean("isDeleted")){
            int spent=old.optInt("max")-old.optInt("current",old.optInt("max"));
            slot.put("filled",Math.min(slot.optInt("value"),Math.max(slot.optInt("filled"),spent)));
        }
        rows.remove(PACT);
    }

    static final class OptionalRecovery {
        final JSONObject charge;
        final JSONObject[] targets=new JSONObject[6];
        final int[] picked=new int[6],limits=new int[6];
        final boolean points;
        final int budget;
        int spent;
        OptionalRecovery(JSONObject hero,int level){
            JSONObject sheet=hero.optJSONObject("sheet"),resources=sheet.optJSONObject("resources"),slots=sheet.optJSONObject("spellSlots");
            String cls=hero.optString("class");
            points="Чародей".equals(cls);
            String key=points?"sorcerer-recovery":"Волшебник".equals(cls)?"wizard-recovery":"Друид".equals(cls)&&"Круг земли".equals(hero.optString("subclass"))?"land":null;
            charge=key==null?null:resources.optJSONObject("grimoire-"+key);
            budget=points?level/2:(level+1)/2;
            if(charge==null||charge.optBoolean("inactive")||charge.optBoolean("isDeleted")||charge.optInt("current")<1)return;
            for(int i=1;i<=Math.min(points?1:5,budget);i++){
                JSONObject target=points?resources.optJSONObject("grimoire-sorcerer-points"):slots.optJSONObject("slots-"+i);
                if(target==null||target.optBoolean("isDeleted")||target.optBoolean("pact"))continue;
                int missing=points?maximum(target,sheet)-target.optInt("current"):target.optInt("filled");
                if(missing>0){targets[i]=target;limits[i]=Math.min(missing,budget/i);}
            }
        }
        boolean can(int tier,int delta){
            int n=picked[tier]+delta;
            return n>=0&&n<=limits[tier]&&spent+tier*delta<=budget;
        }
        void change(int tier,int delta){
            if(can(tier,delta)){picked[tier]+=delta;spent+=tier*delta;}
        }
        void apply()throws JSONException{
            if(spent==0)return;
            for(int i=1;i<=5;i++)if(picked[i]>0){
                JSONObject target=targets[i];
                if(points)target.put("current",target.optInt("current")+picked[i]);
                else target.put("filled",target.optInt("filled")-picked[i]);
            }
            charge.put("current",charge.optInt("current")-1);
        }
    }

    static List<String> restore(JSONObject sheet,int level,boolean full,int hpMax,int rolled,int dice,boolean apply)throws JSONException{
        List<String> lines=new ArrayList<>();
        JSONObject v=sheet.getJSONObject("vitality");
        int hp=v.optInt("hp-current",hpMax),spent=Math.max(0,v.optInt("spentDice"));
        if(hpMax>0&&hp<hpMax&&(full||rolled>0)){
            int after=full?hpMax:Math.min(hpMax,hp+rolled);
            lines.add("Хиты   "+hp+" → "+after);
            if(apply)v.put("hp-current",after);
        }
        int next=full?0:Math.min(level,spent+dice);
        if(next!=spent){
            lines.add("Кости хитов   "+Math.max(0,level-spent)+" → "+(level-next));
            if(apply)v.put("spentDice",next);
        }
        if(full&&v.optInt("hp-temp")>0){
            lines.add("Временные хиты   "+v.optInt("hp-temp")+" → 0");
            if(apply)v.put("hp-temp",0);
        }
        JSONObject slots=sheet.optJSONObject("spellSlots");
        for(int i=1;slots!=null&&i<=9;i++){
            JSONObject row=slots.optJSONObject("slots-"+i);
            if(row==null||row.optInt("filled")<=0||(!full&&!row.optBoolean("pact")))continue;
            lines.add("Ячейки "+i+" ур.   +"+row.optInt("filled"));
            if(apply)row.put("filled",0);
        }
        JSONObject rows=sheet.optJSONObject("resources");
        for(Iterator<String> it=rows.keys();it.hasNext();){
            String key=it.next();JSONObject row=rows.optJSONObject(key);
            if(row==null||row.optBoolean("isDeleted")||row.optBoolean("inactive"))continue;
            int now=row.optInt("current"),after=recover(now,maximum(row,sheet),row.optInt("recovery",recovery(key,level)),full);
            if(now==after)continue;
            lines.add(row.optString("name")+"   "+now+" → "+after);
            if(apply)row.put("current",after);
        }
        return lines;
    }
}
