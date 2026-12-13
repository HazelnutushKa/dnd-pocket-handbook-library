package ru.tavern.dnd;
import org.junit.Test;
import static org.junit.Assert.*;
public class BackgroundEquipmentTest {
 @Test public void extractsItemsAndGoldWithoutDuplicatingCoins(){
  String text="Выберите вариант А или Б: (А) Набор травника, Масло (3 фляги), 16 ЗМ; или (Б) 50 ЗМ.";
  BackgroundEquipment pack=BackgroundEquipment.fromBook(text,false),gold=BackgroundEquipment.fromBook(text,true);
  assertEquals("Набор травника, Масло (3 фляги)",pack.items);assertEquals(16,pack.gold);
  assertEquals("",gold.items);assertEquals(50,gold.gold);
 }
 @Test public void missingAlternativesAreRejected(){assertThrows(IllegalArgumentException.class,()->BackgroundEquipment.fromBook("неизвестно",false));}
}
