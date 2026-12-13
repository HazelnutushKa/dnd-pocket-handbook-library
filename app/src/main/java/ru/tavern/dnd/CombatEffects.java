package ru.tavern.dnd;

import java.util.HashSet;
import java.util.Set;

/** Derived from the current sheet. Never writes bonuses back into the base values. */
final class CombatEffects {
    final int level;
    final String mode;
    final boolean shield;
    final Set<String> traits=new HashSet<>();
    boolean barbarian,monk,dance,draconic,archery,defense,twoWeapons;
    boolean mediumMaster;
    boolean featTough,fortitude,fast,boonSpeed;
    boolean dwarfHp,dragonHp,tough,woodElf;
    CombatEffects(int level,String mode,boolean shield){
        this.level=Math.max(1,Math.min(20,level));
        this.mode=mode;
        this.shield=shield;
    }
    void add(String source,String title,String choice,boolean fromGuide){
        traits.add(title);
        switch(title){
            case "Мастер средних доспехов":mediumMaster|=fromGuide;break;
            case "Крепкий":featTough|=fromGuide;break;
            case "Дар стойкости":fortitude|=fromGuide;break;
            case "Дар скорости":boonSpeed|=fromGuide;break;
            case "Быстрый":fast|=fromGuide;break;
            case "Защита без доспехов":
                barbarian|="Варвар".equals(source);
                monk|="Монах".equals(source);
                break;
            case "Ослепительные фуэте":dance=true;break;
            case "Драконья устойчивость":draconic=true;dragonHp|=fromGuide;break;
            case "Дварфийская крепость":dwarfHp|=fromGuide;break;
            case "Эльфийская родословная":woodElf|=choice.startsWith("Лесной эльф");break;
            case "Универсальность":tough|="Крепкий".equals(choice);break;
            case "Боевой стиль":case "Дополнительный Боевой стиль":style(choice);break;
            default:style(title);
        }
    }
    private void style(String name){
        archery|="Стрельба".equals(name);
        defense|="Оборона".equals(name);
        twoWeapons|="Сражение двумя оружиями".equals(name);
    }
    static int chooseDie(int first,int second,boolean advantage,boolean disadvantage){
        if(advantage==disadvantage)return first;
        return advantage?Math.max(first,second):Math.min(first,second);
    }
    boolean manual(){return "imported".equals(mode)||"custom".equals(mode);}
    boolean bare(){return "unarmored".equals(mode);}
    boolean martialArts(){return bare()&&!shield&&traits.contains("Боевые искусства");}
    boolean canRage(){return traits.contains("Ярость")&&!"heavy".equals(mode);}
    int rageDamage(){return BarbarianProgression.rageDamage(level);}
    int speedBonus(){
        int aura=(traits.contains("Аура рвения")?10:0)+(fast?10:0)+(boonSpeed?30:0);
        if(manual()||"heavy".equals(mode))return aura;
        int feet=traits.contains("Быстрое передвижение")?10:0;
        if(traits.contains("Всепролазность"))feet+=10;
        if(bare()&&!shield&&traits.contains("Движение без доспехов")&&level>=2)
            feet+=10+5*((level-2)/4);
        return feet+aura;
    }
    int hpBonus(int conChange){
        return (fortitude?40:0)+level*(conChange+(dragonHp?1:0)+(dwarfHp?1:0)+(featTough||(tough&&!traits.contains("Крепкий"))?2:0));
    }
    static final class Defense {
        final int value;
        final String formula,source,stat;
        final int bonus;
        Defense(int value,String formula,String source,String stat,int bonus){
            this.value=value;this.formula=formula;this.source=source;this.stat=stat;this.bonus=bonus;
        }
    }
    Defense armor(int base,int dex,int con,int wis,int cha){
        int extra=0;
        String reason="",source="",stat="";
        int agility="heavy".equals(mode)?0:"medium".equals(mode)?Math.min(mediumMaster?3:2,dex):dex;
        if(bare()){
            base=10;
            if(barbarian&&con>extra){extra=con;source="Защита без доспехов";stat="con";reason=" + Тел";}
            if(monk&&!shield&&wis>extra){extra=wis;source="Защита без доспехов";stat="wis";reason=" + Мдр";}
            if((draconic||dance&&!shield)&&cha>extra){extra=cha;source=draconic?"Драконья устойчивость":"Ослепительные фуэте";stat="cha";reason=" + Хар";}
        }else if(defense&&!manual()){extra=1;source="Оборона";reason=" + 1 (Оборона)";}
        String formula=base+("heavy".equals(mode)?"":"medium".equals(mode)?(mediumMaster?" + Лов (до +3)":" + Лов (до +2)"):" + Лов")+reason+(shield?" + 2 (щит)":"");
        return new Defense(base+agility+extra+(shield?2:0),formula,source,stat,extra);
    }
}
