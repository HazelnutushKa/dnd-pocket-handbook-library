package ru.tavern.dnd;

import org.junit.Test;
import static org.junit.Assert.*;

public class InventoryRulesTest {
    @Test public void choicesUseWholeNames() {
        String bases = InventoryRules.bases("Оружие (Боевой молот или Молот), Редкий");
        assertTrue(InventoryRules.accepts(bases,"Молот",""));
        assertTrue(InventoryRules.accepts(bases,"Боевой молот",""));
        assertFalse(InventoryRules.accepts("Боевой молот","Молот",""));
        assertFalse(InventoryRules.accepts("любой Боеприпас","Кинжал",""));
        assertEquals("",InventoryRules.bases("Кольцо, Редкое"));
    }

    @Test public void variantsRespectCategory() {
        assertTrue(InventoryRules.accepts("любое Рукопашное","Кинжал","Простое рукопашное оружие"));
        assertFalse(InventoryRules.accepts("любое Рукопашное","Дротик","Простое дальнобойное оружие"));
        assertTrue(InventoryRules.accepts("любое Простое или Воинское","Дротик","Простое дальнобойное оружие"));
    }

    @Test public void bonusOnlyForBothRolls() {
        assertEquals(2, InventoryRules.bonus("Вы получаете бонус +2 к броскам атаки и урона."));
        assertEquals(0, InventoryRules.bonus("бонус +1 к КД"));
    }

    @Test public void preserveExistingNotes() {
        assertEquals("Щит",InventoryRules.append("","Щит"));
        assertEquals("Сумка\nЩит",InventoryRules.append("Сумка\n","Щит"));
        assertEquals("Сумка\nЩит",InventoryRules.append("Сумка","Щит"));
    }

    @Test public void quantityDoesNotConsumeBonusesOrPackSizes() {
        for (String name : new String[]{"Кинжал +2","Болты × 20 шт.","Язык пламени (Кинжал)"}) {
            assertEquals(1,InventoryRules.quantity(name));
            assertEquals(name,InventoryRules.label(InventoryRules.line(name,4)));
            assertEquals(4,InventoryRules.quantity(InventoryRules.line(name,4)));
        }
        assertEquals(5,InventoryRules.quantity("5 кинжалов"));
        assertEquals("кинжалов",InventoryRules.label("5 кинжалов"));
    }

    @Test public void matchingRespectsWeaponBase() {
        assertTrue(InventoryRules.matchesAttack("Кинжал","кинжал",""));
        assertTrue(InventoryRules.matchesAttack("Язык пламени (Серп)","Язык пламени","Серп"));
        assertFalse(InventoryRules.matchesAttack("Язык пламени (Серп)","Язык пламени","Кинжал"));
        assertFalse(InventoryRules.matchesAttack("Кинжал +1","Кинжал",""));
    }
}
