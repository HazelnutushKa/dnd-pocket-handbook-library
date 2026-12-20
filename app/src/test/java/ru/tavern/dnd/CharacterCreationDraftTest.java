package ru.tavern.dnd;

import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterCreationDraftTest {
    @Test public void abilityMethodChecksItsOwnRules() {
        assertTrue(CharacterCreationDraft.validAbilities(CharacterCreationDraft.AbilityMethod.STANDARD, new int[]{15,14,13,12,10,8}));
        assertFalse(CharacterCreationDraft.validAbilities(CharacterCreationDraft.AbilityMethod.STANDARD, new int[]{15,15,13,12,10,8}));
        assertTrue(CharacterCreationDraft.validAbilities(CharacterCreationDraft.AbilityMethod.POINT_BUY, new int[]{15,15,15,8,8,8}));
        assertFalse(CharacterCreationDraft.validAbilities(CharacterCreationDraft.AbilityMethod.POINT_BUY, new int[]{15,15,14,8,8,8}));
        assertFalse(CharacterCreationDraft.validAbilities(CharacterCreationDraft.AbilityMethod.POINT_BUY, new int[]{15,15,15,9,8,8}));
        assertTrue(CharacterCreationDraft.validAbilities(CharacterCreationDraft.AbilityMethod.ROLLED, new int[]{3,18,9,10,11,12}));
        assertFalse(CharacterCreationDraft.validAbilities(CharacterCreationDraft.AbilityMethod.ROLLED, new int[]{2,18,9,10,11,12}));
    }
    @Test public void classSkillChoicesCannotDuplicateBackgroundOrEachOther() {
        String[] allowed={"athletics","perception","survival"}, background={"athletics","history"};
        assertTrue(CharacterCreationDraft.validSkillChoices(new String[]{"perception","survival"},2,allowed,background));
        assertFalse(CharacterCreationDraft.validSkillChoices(new String[]{"athletics","survival"},2,allowed,background));
        assertFalse(CharacterCreationDraft.validSkillChoices(new String[]{"survival","survival"},2,allowed,background));
        assertFalse(CharacterCreationDraft.validSkillChoices(new String[]{"survival","arcana"},2,allowed,background));
    }

    @Test public void presetsAreCompleteAndIndependent(){
        for(String id:"barbarian bard cleric druid fighter monk paladin ranger rogue sorcerer warlock wizard".split(" ")){
            int[] preset=CharacterCreationDraft.standardFor(id);
            assertTrue(CharacterRules.standardArray(preset));
            assertEquals(27,CharacterRules.pointBuyCost(preset));
            preset[0]=0;
            assertTrue(CharacterRules.standardArray(CharacterCreationDraft.standardFor(id)));
        }
        assertEquals(15,CharacterCreationDraft.standardFor("wizard")[3]);
    }
}
