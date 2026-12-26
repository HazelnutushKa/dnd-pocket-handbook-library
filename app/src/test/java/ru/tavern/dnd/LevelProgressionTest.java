package ru.tavern.dnd;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class LevelProgressionTest {
    @Test public void spentUsesSurviveGrowth(){
        assertEquals(2, LevelProgression.remaining(1,2,3));
        assertEquals(1, LevelProgression.remaining(0,2,3));
        assertEquals(0, LevelProgression.remaining(1,4,2));
        assertEquals(4, LevelProgression.remaining(3,3,4));
    }
    @Test public void readsClassRowsWithoutSplittingSlotCounts(){
        Map<String,String> stats=LevelProgression.stats("Второе дыхание  3\nЯчейки по уровням  4 · 3\nСкорость  +10 фт");
        assertEquals("3",stats.get("Второе дыхание"));
        assertEquals("4 · 3",stats.get("Ячейки по уровням"));
    }
    @Test public void repeatableInvocationsAreBoundToEligibleCantrips(){
        Map<String,String> rules=new java.util.LinkedHashMap<>();
        for(String name:Arrays.asList("Мистическое копьё","Мучительный взрыв","Отталкивающий заряд","Договор цепи"))rules.put(name,"");
        Map<String,String> variants=InvocationCatalog.variants(rules,new java.util.HashSet<>(
                Arrays.asList("Мистический заряд","Раскат грома","Дружба","Погребальный звон")));
        assertEquals(7,variants.size());
        assertTrue(variants.containsKey("Мистическое копьё · Погребальный звон"));
        assertTrue(variants.containsKey("Мучительный взрыв · Раскат грома"));
        assertFalse(variants.containsKey("Отталкивающий заряд · Погребальный звон"));
        assertEquals("Мистический заряд",InvocationCatalog.boundSpell("Отталкивающий заряд · Мистический заряд"));
        assertNull(InvocationCatalog.boundSpell("Договор цепи"));
    }
    @Test public void invocationLevelsAndDependencies(){
        String rules="Договор клинка Бонусным действием...\n\nЖаждущий клинок Требование: Колдун 5‑го уровня и выше, воззвание Договор клинка Атака.";
        assertEquals(1,InvocationCatalog.available(rules,4).size());
        Map<String,String> all=InvocationCatalog.available(rules,5);
        assertEquals(2,all.size());
        assertFalse(InvocationCatalog.missing(all,Collections.singletonList("Жаждущий клинок")).isEmpty());
        assertTrue(InvocationCatalog.missing(all,Arrays.asList("Договор клинка","Жаждущий клинок")).isEmpty());
    }
    @Test public void thirdCasterSlotsAndKnownSpells(){
        assertEquals(3,LevelProgression.thirdPrepared(3));
        assertEquals(13,LevelProgression.thirdPrepared(20));
        assertTrue(LevelProgression.thirdChanges(6,7).contains("4 · 2"));
        assertTrue(LevelProgression.thirdChanges(18,19).contains("4 · 3 · 3 · 1"));
        assertTrue(LevelProgression.thirdChanges(9,10).contains("Заговоры"));
        assertEquals("",LevelProgression.thirdChanges(4,5));
    }
}
