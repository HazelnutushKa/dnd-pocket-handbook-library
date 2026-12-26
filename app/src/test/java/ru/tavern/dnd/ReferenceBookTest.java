package ru.tavern.dnd;

import org.junit.Test;
import java.util.regex.Matcher;
import java.util.HashSet;
import static org.junit.Assert.*;

public class ReferenceBookTest {
    @Test public void cardIdentityIgnoresBookTypography(){
        assertEquals(ReferenceBook.cardKey("feature","Боевые искусства"),
                ReferenceBook.cardKey("feature","  БОЕВЫЕ  искусства "));
        assertEquals(ReferenceBook.cardKey("condition","Ослепленный"),
                ReferenceBook.hintKey("Ослеплённый"));
        assertNotEquals(ReferenceBook.cardKey("feature","Невидимость"),
                ReferenceBook.cardKey("spell","Невидимость"));
    }

    @Test public void characterConditionsMatchGuide(){
        assertEquals(ReferenceBook.CONDITIONS.length, ReferenceBook.CONDITION_KEYS.length);
        assertEquals(ReferenceBook.CONDITIONS.length, ReferenceBook.ICONS.length);
        assertEquals(ReferenceBook.CONDITIONS.length, new HashSet<>(java.util.Arrays.asList(ReferenceBook.CONDITION_KEYS)).size());
        assertEquals("Ослеплённый", ReferenceBook.CONDITIONS[java.util.Arrays.asList(ReferenceBook.CONDITION_KEYS).indexOf("blinded")]);
        assertEquals("Без сознания", ReferenceBook.CONDITIONS[java.util.Arrays.asList(ReferenceBook.CONDITION_KEYS).indexOf("unconscious")]);
    }

    @Test public void conditionLinksRecognizeInflectionsAndAliases(){
        for(int i=0;i<ReferenceBook.CONDITIONS.length;i++){
            Matcher match=ReferenceBook.TERMS.matcher(ReferenceBook.CONDITIONS[i]);
            assertTrue(ReferenceBook.CONDITIONS[i],match.matches());
            assertNotNull(match.group(i+1));
        }
        Matcher match=ReferenceBook.TERMS.matcher("Ослеплён, падает ничком и становится недееспособным.");
        for(int i:new int[]{5,10,3}){
            assertTrue(match.find());
            assertNotNull(match.group(i+1));
        }
        assertFalse(match.find());
        assertFalse(ReferenceBook.TERMS.matcher("незахватный переутомление").find());
    }

    @Test public void rarityAndCreatureStylesCoverBothThemes(){
        for(boolean paper:new boolean[]{true,false}){
            HashSet<Integer> colors=new HashSet<>();
            for(int i=0;i<ReferenceBook.RARITIES.length;i++)assertTrue(colors.add(ReferenceBook.rarityColor(i,paper)));
            colors.clear();
            for(String type:new String[]{"Животное","Дракон","Аберрация","Бестия","Великан","Гуманоид","Жижа","Конструкция","Монстр","Небожитель","Нежить","Растение","Фея","Элементаль"}){
                assertNotEquals(0,Seals.icon(type));
                int color=Seals.school(type,paper,0);
                assertNotEquals(0,color);
                assertTrue(colors.add(color));
            }
        }
        assertEquals(ReferenceBook.CONDITIONS.length,ReferenceBook.ICONS.length);
    }

    @Test public void searchNormalizesRussianText(){
        assertEquals("оглушенный",ReferenceBook.key(" Оглушённый "));
    }
}
