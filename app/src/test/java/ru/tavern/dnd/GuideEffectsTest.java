package ru.tavern.dnd;

import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;

public class GuideEffectsTest {
    @Test public void tabaxiSkillsHaveSourceAndDoNotStack(){
        GuideEffects e=new GuideEffects(1);
        e.apply("Кошачьи способности",Collections.emptyList(),4);
        e.apply("Обострённые чувства",Collections.singletonList("Восприятие"),5);
        for(String skill:Arrays.asList("stealth","perception")){
            assertEquals(1,(int)e.skills.get(skill));
            assertEquals(4,(int)e.skillSources.get(skill));
        }
        assertEquals(12,e.score("dex",12));
        assertEquals(10,e.score("cha",10));
    }
    @Test public void cappedAndStackedBonuses(){
        GuideEffects e=new GuideEffects(20);
        e.apply("Дикий чемпион",Collections.emptyList());
        e.apply("Увеличение характеристик",Arrays.asList("Сила","Сила"));
        assertEquals(24,e.score("str",19));
        assertEquals(25,e.score("con",22));
        assertEquals(27,e.score("con",27));
        assertEquals(12,e.score("wis",12));
        assertEquals(19,new GuideEffects(20).score("str",19));
    }
    @Test public void expertiseAndTraining(){
        GuideEffects e=new GuideEffects(10);
        e.apply("Экспертность",Arrays.asList("Восприятие","Акробатика"));
        e.apply("Обострённые чувства",Collections.singletonList("Восприятие"));
        e.apply("Божественный орден",Collections.singletonList("Защитник"));
        e.apply("Скользкий ум",Collections.emptyList());
        assertEquals(2,(int)e.skills.get("perception"));
        assertTrue(e.training.contains("weapon-martial"));
        assertTrue(e.training.contains("armor-heavy"));
        assertTrue(e.saves.contains("wis"));
    }
    @Test public void spellsUnlockByLevel(){
        for(int level=1;level<=5;level++){
            GuideEffects e=new GuideEffects(level);
            e.apply("Эльфийская родословная",Arrays.asList("Дроу","Мудрость"));
            assertEquals(level>=5?3:level>=3?2:1,e.spells.size());
            assertEquals(level>=5,e.spells.containsKey("Тьма"));
            assertFalse(e.spells.containsKey("Мудрость"));
        }
    }
    @Test public void independentSources(){
        GuideEffects e=new GuideEffects(5);
        e.apply("Гномья родословная",Collections.singletonList("Лесной гном"));
        e.apply("Говорящий с животными",Collections.emptyList());
        assertEquals(3,e.spells.size());
        GuideEffects remaining=new GuideEffects(5);
        remaining.apply("Говорящий с животными",Collections.emptyList());
        assertTrue(remaining.spells.containsKey("разговор с животными"));
        assertFalse(remaining.spells.containsKey("Малая иллюзия"));
    }
    @Test public void actualBonusBySourceWithCaps(){
        GuideEffects e=new GuideEffects(20);
        e.apply("Дикий чемпион",Collections.emptyList(),9);
        e.apply("Увеличение характеристик",Arrays.asList("Сила","Сила"),3);
        e.apply("Увеличение характеристик",Arrays.asList("Сила","Сила"),5);
        java.util.Map<Integer,Integer> parts=new java.util.LinkedHashMap<>();
        assertEquals(24,e.score("str",17,parts));
        assertEquals(Arrays.asList(3,5,9),new java.util.ArrayList<>(parts.keySet()));
        assertEquals(Arrays.asList(2,1,4),new java.util.ArrayList<>(parts.values()));
        parts.clear();
        assertEquals(25,e.score("str",24,parts));
        assertEquals(Collections.singletonMap(9,1),parts);
    }
}
