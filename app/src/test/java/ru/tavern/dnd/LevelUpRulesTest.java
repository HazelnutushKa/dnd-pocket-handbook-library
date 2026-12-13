package ru.tavern.dnd;
import org.junit.Test;
import static org.junit.Assert.*;
public class LevelUpRulesTest {
 @Test public void fixedAndRolledHitPointsIncludeConstitutionAndExtra() {
  assertEquals(5, LevelUpRules.fixedRoll(8));
  assertEquals(7, LevelUpRules.hitPointIncrease(8,5,14,0));
  assertEquals(9, LevelUpRules.hitPointIncrease(8,5,14,2));
  assertEquals(1, LevelUpRules.hitPointIncrease(8,1,3,0));
  assertThrows(IllegalArgumentException.class, () -> LevelUpRules.hitPointIncrease(8,9,14,0));
 }
 @Test public void spellSlotProgressionPreservesCustomAndMissingExistingValues() {
  assertTrue(LevelUpRules.canUpdateSpellSlots(2, 2, 3));
  assertTrue(LevelUpRules.canUpdateSpellSlots(-1, 0, 2));
  assertFalse(LevelUpRules.canUpdateSpellSlots(4, 2, 3));
  assertFalse(LevelUpRules.canUpdateSpellSlots(-1, 2, 3));
  assertFalse(LevelUpRules.canUpdateSpellSlots(2, 2, 2));
 }
 @Test public void wildShapesMustHaveFourDistinctNames() {
  assertTrue(LevelUpRules.validWildShapeNames(new String[]{"Волк", "Крыса", "Паук", "Ездовая лошадь"}));
  assertFalse(LevelUpRules.validWildShapeNames(new String[]{"Волк", " волк ", "Паук", "Крыса"}));
  assertFalse(LevelUpRules.validWildShapeNames(new String[]{"Волк", "", "Паук", "Крыса"}));
  assertFalse(LevelUpRules.validWildShapeNames(null));
 }
}
