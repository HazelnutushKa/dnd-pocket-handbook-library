package ru.tavern.dnd;

import org.junit.Test;
import static org.junit.Assert.*;

public class TabWidthsTest {
    @Test public void wideRowUsesEqualColumns() {
        assertEquals(300, TabWidths.first(600,150,240));
    }

    @Test public void longerTitleGetsMoreSpaceInEitherPosition() {
        assertEquals(135, TabWidths.first(345,130,210));
        assertEquals(210, TabWidths.first(345,210,130));
    }

    @Test public void noOverlapAtDifferentDensitiesAndFontScales() {
        for(int pixels=240;pixels<=3000;pixels++){
            for(int left:new int[]{108,235,396,850}){
                int right=left*3/2;
                int width=TabWidths.first(pixels,left,right);
                assertTrue(width>0 && width<pixels);
                if(left+right<=pixels)assertTrue(width>=left && pixels-width>=right);
            }
        }
    }
}
