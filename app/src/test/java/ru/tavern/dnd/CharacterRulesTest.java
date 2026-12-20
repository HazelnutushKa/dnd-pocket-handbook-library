package ru.tavern.dnd;
import org.junit.Test;
import static org.junit.Assert.*;
public class CharacterRulesTest {
 @Test public void hpForEveryHitDieAndLevel(){
   for(int die:new int[]{6,8,10,12})for(int level=1;level<=20;level++){
     assertEquals(die+(level-1)*(die/2+1)+2*level,CharacterRules.hitPoints(die,level,14,null));
     assertEquals(die-4+(level-1)*Math.max(1,die/2-3),CharacterRules.hitPoints(die,level,3,null));
   }
 }
 @Test public void customRollOnlyAppliesAtItsLevel(){
   int[] rolls={0,0,1,10};
   assertEquals(9,CharacterRules.hitPoints(10,1,8,rolls));
   assertEquals(10,CharacterRules.hitPoints(10,2,8,rolls));
   assertEquals(19,CharacterRules.hitPoints(10,3,8,rolls));
   assertEquals(24,CharacterRules.hitPoints(10,4,8,rolls));
   assertEquals(53,CharacterRules.preserveDamage(35,33,55));
   assertEquals(0,CharacterRules.preserveDamage(35,0,55));
   assertEquals(0,CharacterRules.preserveDamage(55,3,35));
 }
 @Test public void allocationStaysInRangeAndNeverOverspends(){
   int[] a={15,14,13,12,10,8};
   CharacterCreationDraft.swap(a,0,2);
   assertTrue(CharacterRules.standardArray(a));
   CharacterCreationDraft.AbilityMethod buy=CharacterCreationDraft.AbilityMethod.POINT_BUY;
   assertFalse(CharacterCreationDraft.adjust(a,3,1,buy));
   assertFalse(CharacterCreationDraft.adjust(a,5,-1,buy));
   assertTrue(CharacterCreationDraft.adjust(a,2,-1,buy));
   assertFalse(CharacterCreationDraft.validAbilities(buy,a));
   assertTrue(CharacterCreationDraft.adjust(a,0,1,buy));
   assertTrue(CharacterCreationDraft.validAbilities(buy,a));
   int[] rolls={3,18,8,8,8,8};
   assertFalse(CharacterCreationDraft.adjust(rolls,0,-1,CharacterCreationDraft.AbilityMethod.ROLLED));
   assertFalse(CharacterCreationDraft.adjust(rolls,1,1,CharacterCreationDraft.AbilityMethod.ROLLED));
 }

 @Test public void standardArrayMustUseEveryValueOnce(){assertTrue(CharacterRules.standardArray(new int[]{15,14,13,12,10,8}));assertFalse(CharacterRules.standardArray(new int[]{15,15,13,12,10,8}));assertFalse(CharacterRules.standardArray(null));}
 @Test public void pointBuyChargesExtraForFourteenAndFifteen(){assertEquals(27,CharacterRules.pointBuyCost(new int[]{15,15,15,8,8,8}));assertEquals(0,CharacterRules.pointBuyCost(new int[]{8,8,8,8,8,8}));assertThrows(IllegalArgumentException.class,()->CharacterRules.pointBuyCost(new int[]{16,8,8,8,8,8}));}
 @Test public void backgroundBonusRequiresAllowedAbilitiesAndCorrectDistribution(){int[] base={15,8,13,10,14,12};boolean[] eligible={true,false,true,false,true,false};assertTrue(CharacterRules.validBackgroundBonus(base,new int[]{2,0,1,0,0,0},eligible));assertTrue(CharacterRules.validBackgroundBonus(base,new int[]{1,0,1,0,1,0},eligible));assertFalse(CharacterRules.validBackgroundBonus(base,new int[]{0,2,1,0,0,0},eligible));assertFalse(CharacterRules.validBackgroundBonus(base,new int[]{2,0,2,0,0,0},eligible));assertFalse(CharacterRules.validBackgroundBonus(new int[]{20,8,13,10,14,12},new int[]{2,0,1,0,0,0},eligible));}
 @Test public void healthAndProficiencyUseCorrectBoundaries(){assertEquals(10,CharacterRules.startingHitPoints(8,15,false));assertEquals(12,CharacterRules.startingHitPoints(8,15,true));assertEquals(7,CharacterRules.levelHitPoints(8,5,15,false));assertEquals(1,CharacterRules.levelHitPoints(6,1,3,false));assertEquals(2,CharacterRules.proficiency(1));assertEquals(3,CharacterRules.proficiency(5));assertEquals(6,CharacterRules.proficiency(17));assertEquals(-4,CharacterRules.modifier(3));assertThrows(IllegalArgumentException.class,()->CharacterRules.proficiency(21));}
 @Test public void orderBonusUsesWisdomAndHasMinimumOne(){assertEquals(1,CharacterRules.orderSkillBonus("Жрец","Чудотворец","arcana",8));assertEquals(3,CharacterRules.orderSkillBonus("Друид","Волхв","nature",16));assertEquals(0,CharacterRules.orderSkillBonus("Друид","Смотритель","nature",16));assertEquals(0,CharacterRules.orderSkillBonus("Жрец","Чудотворец","nature",16));}
 @Test public void alertAddsProficiencyToInitiative(){assertEquals(4,CharacterRules.initiativeBonus(14,2,true));assertEquals(2,CharacterRules.initiativeBonus(14,2,false));assertEquals(1,CharacterRules.initiativeBonus(8,2,true));}
 @Test public void jackOfAllTradesOnlyAddsHalfToUntrainedSkills(){assertEquals(1,CharacterRules.skillProficiencyBonus(3,0,true));assertEquals(3,CharacterRules.skillProficiencyBonus(3,1,true));assertEquals(6,CharacterRules.skillProficiencyBonus(3,2,true));assertEquals(0,CharacterRules.skillProficiencyBonus(3,0,false));}
}
