package ru.tavern.dnd;

import org.junit.Test;
import java.util.regex.Matcher;
import static org.junit.Assert.*;

public class HandbookTest {
    @Test public void diceInDescriptions(){
        Matcher m=WeaponDamage.INLINE.matcher("Урон 2к6 + 4, затем 1d10 − 2 или 3к8.");
        assertTrue(m.find()); assertEquals("2к6 + 4",m.group());
        assertTrue(m.find()); assertEquals(-2,WeaponDamage.parse(m.group()).modifier);
        assertTrue(m.find()); assertEquals("3к8",m.group());
        assertFalse(m.find());
    }
    @Test public void separatePools(){
        Matcher m=WeaponDamage.INLINE.matcher("2к6 + 1к8 + 5");
        assertTrue(m.find()); assertEquals("2к6",m.group());
        assertTrue(m.find()); assertEquals("1к8 + 5",m.group());
        assertFalse(m.find());
    }
    @Test public void boundedRolls(){
        assertFalse(WeaponDamage.INLINE.matcher("abc12d20x").find());
        assertNull(WeaponDamage.parse("999к8"));
        assertEquals(3,WeaponDamage.parse("2к6 + 3").modifier);
    }
    @Test public void armorBases(){
        String meta="Доспех (любой Средний или Тяжёлый, кроме Шкурного), Необычный";
        assertTrue(ArmorRules.accepts(meta,"Кираса","Средний доспех"));
        assertFalse(ArmorRules.accepts(meta,"Шкурный","Средний доспех"));
        assertFalse(ArmorRules.accepts(meta,"Кожаный","Лёгкий доспех"));
        assertFalse(ArmorRules.accepts(meta,"Щит","Щит"));
        assertTrue(ArmorRules.accepts("Доспех (Латы или Полулаты)","Полулаты","Средний доспех"));
    }
    @Test public void permanentArmorBonuses(){
        assertEquals(0,ArmorRules.bonus("Ловящий стрелы щит","Ловящий стрелы щит"));
        assertEquals(2,ArmorRules.bonus("Щит кавалериста","Щит кавалериста"));
        assertEquals(3,ArmorRules.bonus("Доспех +1, +2, +3","Доспех +3"));
        assertEquals(1,ArmorRules.bonus("Щит +1, +2, +3","Щит +1"));
    }
    @Test public void singleWordReferencesNeedContext(){
        ReferenceBook book=new ReferenceBook();
        assertTrue(book.explicitContext("заклинание Щит",11));
        assertFalse(book.explicitContext("Подними Щит",8));
    }
}
