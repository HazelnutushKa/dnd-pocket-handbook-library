package ru.tavern.dnd;

import org.junit.Test;
import static org.junit.Assert.*;

public class BarbarianProgressionTest {
    @Test public void progressionMatchesLevelThresholds() {
        assertEquals(2, BarbarianProgression.rageUses(2));
        assertEquals(3, BarbarianProgression.rageUses(3));
        assertEquals(4, BarbarianProgression.rageUses(6));
        assertEquals(5, BarbarianProgression.rageUses(12));
        assertEquals(6, BarbarianProgression.rageUses(17));
        assertEquals(3, BarbarianProgression.rageDamage(9));
        assertEquals(4, BarbarianProgression.rageDamage(16));
        assertEquals(3, BarbarianProgression.weaponMasteries(4));
        assertEquals(4, BarbarianProgression.weaponMasteries(10));
        assertEquals(7, BarbarianProgression.zealotDice(17));
        assertThrows(IllegalArgumentException.class, () -> BarbarianProgression.rageUses(21));
    }
    @Test public void abilityIncreaseAndConstitutionHitPoints() {
        assertTrue(BarbarianProgression.validAbilityIncrease(18, 18, true));
        assertFalse(BarbarianProgression.validAbilityIncrease(19, 19, true));
        assertTrue(BarbarianProgression.validAbilityIncrease(19, 19, false));
        assertEquals(4, BarbarianProgression.constitutionHitPointChange(13, 14, 4));
        assertEquals(0, BarbarianProgression.constitutionHitPointChange(14, 15, 4));
    }
}
