package ru.tavern.dnd;
import org.junit.Test;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import static org.junit.Assert.*;
public class WarlockInvocationRulesTest {
 private Set<String> s(String... values){return new HashSet<>(Arrays.asList(values));}
 @Test public void tomeRequiresFiveDifferentUnpreparedSpells(){assertTrue(WarlockInvocationRules.validStartingChoice(WarlockInvocationRules.TOME,s("a"),s("x"),s("b","c","d"),s("y","z")));assertFalse(WarlockInvocationRules.validStartingChoice(WarlockInvocationRules.TOME,s("a"),s("x"),s("a","c","d"),s("y","z")));assertFalse(WarlockInvocationRules.validStartingChoice(WarlockInvocationRules.TOME,s("a"),s("x"),s("b","c","d"),s("x","z")));assertFalse(WarlockInvocationRules.validStartingChoice(WarlockInvocationRules.TOME,s(),s(),s("b","c"),s("y","z")));}
 @Test public void firstLevelOnlyOffersAllowedInvocations(){assertTrue(WarlockInvocationRules.validStartingChoice(WarlockInvocationRules.BLADE,s(),s(),s(),s()));assertFalse(WarlockInvocationRules.validStartingChoice("Дьявольский взгляд",s(),s(),s(),s()));assertFalse(WarlockInvocationRules.validStartingChoice(WarlockInvocationRules.BLADE,s(),s(),s("x"),s()));}
 @Test public void bondedWeaponMayUseCharisma(){assertEquals("cha",WarlockInvocationRules.bestBondedAbility("str",10,16));assertEquals("dex",WarlockInvocationRules.bestBondedAbility("dex",18,16));assertEquals("str",WarlockInvocationRules.bestBondedAbility("str",14,15));assertThrows(IllegalArgumentException.class,()->WarlockInvocationRules.bestBondedAbility("wis",10,16));}
}
