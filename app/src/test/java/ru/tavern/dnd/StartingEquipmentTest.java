package ru.tavern.dnd;

import org.junit.Test;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.*;

public class StartingEquipmentTest {
    @Test public void fighterHasTwoKitsAndGold() {
        List<StartingEquipment> kits = StartingEquipment.options(
            "Начальное снаряжение\n(A) Кольчуга, 8 Метательных копий и 4 ЗМ; (Б) Длинный лук, 20 Стрел и 11 ЗМ; или (В) 155 ЗМ");
        assertEquals(3, kits.size());
        assertEquals(4, kits.get(0).gold);
        assertEquals("Длинный лук, 20 Стрел", kits.get(1).items);
        assertEquals("", kits.get(2).items);
        assertEquals(155, kits.get(2).gold);
    }

    @Test public void mergesWeaponsAndCountsAmmunition() {
        Map<String,Integer> rows = StartingEquipment.contents("5 Кинжалов, 20 Стрел, Инструмент на выбор",
            "2 Кинжала, 20 Стрел, Пергамент (10 листов)", "Лира");
        assertEquals(4, rows.size());
        assertEquals(7, (int)rows.get("Кинжал"));
        assertEquals(40, (int)rows.get("Стрелы"));
        assertEquals(10, (int)rows.get("Пергамент"));
        assertTrue(rows.containsKey("Лира"));
    }

    @Test public void goldOnlyHasNoItems() {
        assertTrue(StartingEquipment.contents("", "", "").isEmpty());
    }
}
