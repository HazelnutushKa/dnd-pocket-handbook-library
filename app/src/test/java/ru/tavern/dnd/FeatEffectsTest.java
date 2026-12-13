package ru.tavern.dnd;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class FeatEffectsTest {
    @Test public void mediumLimitDoesNotStackWithItselfOrAffectOtherArmor(){
        for(String mode:Arrays.asList("medium","light","heavy")){
            CombatEffects c=new CombatEffects(8,mode,false);
            c.add("Боевые стили","Оборона","",true);
            for(int dex=-1;dex<=5;dex++){
                CombatEffects trained=new CombatEffects(8,mode,false);
                trained.add("Боевые стили","Оборона","",true);
                for(int i=0;i<2;i++)trained.add("Универсальные черты","Мастер средних доспехов","",true);
                int extra="medium".equals(mode)&&dex>=3?1:0;
                assertEquals(c.armor(14,dex,0,0,0).value+extra,trained.armor(14,dex,0,0,0).value);
            }
        }
    }

    @Test public void expertiseResolvesAfterTrainingRegardlessOfOrder(){
        for(boolean first:new boolean[]{false,true}){
            GuideEffects e=new GuideEffects(8);
            if(first)e.applyFeat("Острый ум",Arrays.asList("Интеллект","История"),2);
            e.applyFeat("Одарённый",Collections.singletonList("История"),1);
            if(!first)e.applyFeat("Острый ум",Arrays.asList("Интеллект","История"),2);
            e.resolveUpgrades(Collections.emptyMap());
            assertEquals(Integer.valueOf(2),e.skills.get("history"));
            assertEquals(Integer.valueOf(2),e.skillSources.get("history"));
            assertEquals(Integer.valueOf(1),e.initialTraining.get("history"));
        }
    }

    @Test public void untrainedAndManuallyTrainedSkills(){
        for(int base=0;base<=1;base++){
            GuideEffects e=new GuideEffects(8);
            e.applyFeat("Внимательный",Arrays.asList("Мудрость","Восприятие"),5);
            e.resolveUpgrades(Collections.singletonMap("perception",base));
            assertEquals(Integer.valueOf(base+1),e.skills.get("perception"));
            assertEquals(Integer.valueOf(5),e.skillSources.get("perception"));
        }
    }

    @Test public void sourceIndexAndStatCap(){
        GuideEffects e=new GuideEffects(19);
        e.applyFeat("Дар умелости",Arrays.asList("Сила","История"),3);
        e.applyFeat("Устойчивый",Collections.singletonList("Сила"),7);
        Map<Integer,Integer> applied=new LinkedHashMap<>();
        assertEquals(21,e.score("str",19,applied));
        assertEquals(Arrays.asList(7,3),new ArrayList<>(applied.keySet()));
        assertEquals(Integer.valueOf(7),e.saveSources.get("str"));
        assertEquals(18,e.skills.size());
        assertEquals(Integer.valueOf(2),e.skills.get("history"));
    }

    @Test public void sameSkillCanReceiveBothRanks(){
        GuideEffects e=new GuideEffects(8);
        e.applyFeat("Эксперт в навыке",Arrays.asList("Сила","Атлетика","Атлетика"),4);
        assertEquals(Integer.valueOf(2),e.skills.get("athletics"));
        assertEquals(Integer.valueOf(4),e.skillSources.get("athletics"));
    }

    @Test public void spellsAndSpeedHaveIndependentSources(){
        GuideEffects e=new GuideEffects(8);
        e.applyFeat("Посвящённый в магию",Arrays.asList("Посвящённый в магию (Жрец)","Харизма"),2);
        assertEquals(14,e.score("cha",14));
        e.applyFeat("Затронутый феями",Collections.singletonList("Харизма"),0);
        e.applyFeat("Телепат",Collections.singletonList("Мудрость"),1);
        assertEquals("Затронутый феями",e.spells.get("Туманный шаг"));
        assertEquals("Телепат",e.spells.get("Обнаружение мыслей"));
        CombatEffects c=new CombatEffects(20,"heavy",true);
        for(String name:Arrays.asList("Быстрый","Дар скорости","Налётчик","Дар стойкости","Крепкий"))c.add("",name,"",true);
        assertEquals(40,c.speedBonus());
        assertEquals(80,c.hpBonus(0));
    }
}
