package ru.tavern.dnd;

import org.junit.Test;
import static org.junit.Assert.*;

public class CombatEffectsTest {
    @Test public void shieldsAndAlternateDefenses(){
        CombatEffects barbarian=new CombatEffects(4,"unarmored",true);
        barbarian.add("Варвар","Защита без доспехов","",false);
        assertEquals(17,barbarian.armor(10,2,3,4,0).value);
        CombatEffects monk=new CombatEffects(6,"unarmored",true);
        monk.add("Монах","Защита без доспехов","",true);
        monk.add("Монах","Движение без доспехов","",true);
        assertEquals(14,monk.armor(10,2,3,4,0).value);
        assertEquals(0,monk.speedBonus());
    }
    @Test public void onlyOneFormulaApplies(){
        CombatEffects c=new CombatEffects(10,"unarmored",false);
        c.add("Монах","Защита без доспехов","",true);
        c.add("Драконье чародейство","Драконья устойчивость","",true);
        c.add("Монах","Движение без доспехов","",true);
        assertEquals(16,c.armor(10,2,1,3,4).value);
        assertEquals(20,c.speedBonus());
    }
    @Test public void armorAndTraining(){
        CombatEffects c=new CombatEffects(8,"medium",true);
        c.add("Воин","Боевой стиль","Оборона",true);
        c.add("Монах","Защита без доспехов","",true);
        assertEquals(19,c.armor(14,5,1,3,4).value);
        assertEquals(16,c.armor(14,-1,1,3,4).value);
    }
    @Test public void rageAndMovementDependOnArmor(){
        for(String mode:new String[]{"unarmored","light","medium","heavy"}){
            CombatEffects c=new CombatEffects(9,mode,false);
            c.add("Варвар","Быстрое передвижение","",false);
            c.add("Варвар","Ярость","",false);
            assertEquals(!mode.equals("heavy"),c.canRage());
            assertEquals(mode.equals("heavy")?0:10,c.speedBonus());
            assertEquals(3,c.rageDamage());
        }
    }
    @Test public void onlyNewHpBonusesStack(){
        CombatEffects c=new CombatEffects(5,"imported",false);
        c.add("Дварф","Дварфийская крепость","",false);
        assertEquals(0,c.hpBonus(0));
        c.add("Дварф","Дварфийская крепость","",true);
        c.add("Человек","Универсальность","Крепкий",true);
        assertEquals(20,c.hpBonus(1));
        c.add("","Крепкий","",false);
        assertEquals(10,c.hpBonus(1));
        assertTrue(c.manual());
    }
    @Test public void advantageAndDisadvantageCancel(){
        assertEquals(5,CombatEffects.chooseDie(5,17,true,true));
        assertEquals(17,CombatEffects.chooseDie(5,17,true,false));
        assertEquals(5,CombatEffects.chooseDie(17,5,false,true));
        assertEquals(17,CombatEffects.chooseDie(17,5,false,false));
    }
    @Test public void armorSourceMatchesOnlyWinningFormula(){
        CombatEffects c=new CombatEffects(8,"unarmored",false);
        c.add("Монах","Защита без доспехов","",true);
        c.add("Драконье чародейство","Драконья устойчивость","",true);
        CombatEffects.Defense best=c.armor(10,2,1,3,4);
        assertEquals("Драконья устойчивость",best.source);
        assertEquals("cha",best.stat);
        assertEquals(4,best.bonus);
        assertEquals("",c.armor(10,1,0,-1,0).source);
    }
}
