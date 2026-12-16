package ru.tavern.dnd;

import org.junit.Test;
import static org.junit.Assert.*;

public class UpdateRulesTest {
    private static final String TAG="v0.6.3";
    private static final String URL=UpdateRules.SOURCE+TAG+"/"+UpdateRules.APK;
    private static final String SHA="sha256:"+new String(new char[64]).replace('\0','a');

    @Test public void comparesNumericVersions(){
        assertTrue(UpdateRules.newer("v0.6.10","0.6.9"));
        assertTrue(UpdateRules.newer("v1.0.0","0.9.9"));
        assertFalse(UpdateRules.newer(TAG,"0.6.3"));
        assertFalse(UpdateRules.newer(TAG,"0.7.0"));
    }
    @Test public void acceptsOnlyMatchingRelease(){
        assertTrue(UpdateRules.valid(TAG,URL,100,SHA));
        assertFalse(UpdateRules.valid(TAG,URL.replace("github.com","github.com.invalid"),100,SHA));
        assertFalse(UpdateRules.valid("v0.6.4",URL,100,SHA));
        assertFalse(UpdateRules.valid(TAG,URL,0,SHA));
        assertFalse(UpdateRules.valid(TAG,URL,UpdateRules.LIMIT+1,SHA));
        assertFalse(UpdateRules.valid(TAG,URL,100,SHA.substring(1)));
    }
}
