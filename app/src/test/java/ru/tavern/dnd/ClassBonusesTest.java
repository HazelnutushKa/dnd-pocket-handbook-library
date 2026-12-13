package ru.tavern.dnd;

import org.junit.Test;
import java.util.HashSet;
import static org.junit.Assert.*;

public class ClassBonusesTest {
    private ClassBonuses at(int level) {
        return new ClassBonuses(level,2+(level-1)/4,"Паладин","35",new HashSet<>(),1,2,0,4,2,3);
    }

    @Test public void diceProgression() {
        for(int i=1;i<=20;i++){
            ClassBonuses b=at(i);
            assertEquals((i+1)/2,b.rogueDice());
            assertEquals(i<5?6:i<10?8:i<15?10:12,b.bardDie());
            assertEquals(i<5?6:i<11?8:i<17?10:12,b.monkDie());
            assertEquals(b.monkDie(),b.psionicDie());
            assertEquals(i<10?8:i<18?10:12,b.superiority());
        }
    }

    @Test public void bonusesRequireSourceAndRespectMinimum() {
        ClassBonuses b=at(12);
        assertEquals(0,b.aura());
        assertEquals(0,b.charismaBonus());
        b.traits.add("Аура защиты");
        b.traits.add("Потустороннее очарование");
        assertEquals(3,b.aura());
        assertEquals(2,b.charismaBonus());
        ClassBonuses low=new ClassBonuses(12,4,"Паладин","30",b.traits,0,0,0,0,-1,-2);
        assertEquals(1,low.aura());
        assertEquals(1,low.charismaBonus());
    }

    @Test public void movementAuraInHeavyArmor() {
        CombatEffects c=new CombatEffects(12,"heavy",false);
        c.add("Варвар","Быстрое передвижение","",true);
        assertEquals(0,c.speedBonus());
        c.add("Клятва славы","Аура рвения","",true);
        assertEquals(10,c.speedBonus());
    }

    @Test public void featureHints() {
        assertTrue(at(20).value("Волшебный оберег","","Оградитель").endsWith("44"));
        assertTrue(at(12).value("Коварная атака","","Плут").endsWith("6к6"));
        assertTrue(at(17).value("Аура защиты","","Паладин").endsWith("10 фт"));
        assertTrue(at(18).value("Аура защиты","","Паладин").endsWith("30 фт"));
        assertEquals("",at(12).value("Собственное умение","",""));
    }
}
