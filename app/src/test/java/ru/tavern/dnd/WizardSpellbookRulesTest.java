package ru.tavern.dnd;
import org.junit.Test;
import java.util.HashSet;
import java.util.Arrays;
import java.util.Set;
import static org.junit.Assert.*;
public class WizardSpellbookRulesTest {
 private Set<String> set(String... values){return new HashSet<>(Arrays.asList(values));}
 @Test public void initialPreparedSpellsMustBeInBook(){
  Set<String> cantrips=set("a","b","c"),book=set("1","2","3","4","5","6");
  assertTrue(WizardSpellbookRules.validStartingChoices(cantrips,book,set("1","2","3","4")));
  assertFalse(WizardSpellbookRules.validStartingChoices(cantrips,book,set("1","2","3","7")));
  assertFalse(WizardSpellbookRules.validStartingChoices(cantrips,book,set("1","2","3")));
  assertFalse(WizardSpellbookRules.validStartingChoices(set("a","b"),book,set("1","2","3","4")));
 }
 @Test public void preparationLimitFollowsWizardLevel(){assertEquals(4,WizardSpellbookRules.preparedLimit(1));assertEquals(9,WizardSpellbookRules.preparedLimit(5));assertEquals(25,WizardSpellbookRules.preparedLimit(20));assertThrows(IllegalArgumentException.class,()->WizardSpellbookRules.preparedLimit(21));}
 @Test public void secondLevelAddsTwoNewSpellsAndPreparesOneFromBook(){Set<String> book=set("a","b","c"),prepared=set("a","b");assertTrue(WizardSpellbookRules.validSecondLevelChoices(book,prepared,set("d","e"),set("c")));assertTrue(WizardSpellbookRules.validSecondLevelChoices(book,prepared,set("d","e"),set("d")));assertFalse(WizardSpellbookRules.validSecondLevelChoices(book,prepared,set("a","e"),set("e")));assertFalse(WizardSpellbookRules.validSecondLevelChoices(book,prepared,set("d","e"),set("a")));assertFalse(WizardSpellbookRules.validSecondLevelChoices(book,prepared,set("d","e"),set("z")));}
}
