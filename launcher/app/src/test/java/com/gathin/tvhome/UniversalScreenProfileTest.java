package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class UniversalScreenProfileTest {
    @Test public void api24FullHdHasUnityScale() {
        UniversalScreenProfile.Layout p = UniversalScreenProfile.forWindow(
                1920,1080,0,0,0,0,100);
        assertEquals(1f, p.scale, 0.0001f);
        assertEquals(960f, p.pxX(960f), 0.001f);
        assertEquals(540f, p.pxY(540f), 0.001f);
    }

    @Test public void asano1366x768LetterboxesSlightly() {
        UniversalScreenProfile.Layout p = UniversalScreenProfile.forWindow(
                1366,768,0,0,0,0,100);
        assertEquals(768f/1080f,p.scale,0.0001f);
        assertEquals(683f,p.pxX(960),0.01f);
        assertEquals(384f,p.pxY(540),0.01f);
    }

    @Test public void fourKAndScaleOptions() {
        UniversalScreenProfile.Layout full = UniversalScreenProfile.forWindow(3840,2160,0,0,0,0,100);
        UniversalScreenProfile.Layout mid = UniversalScreenProfile.forWindow(3840,2160,0,0,0,0,85);
        UniversalScreenProfile.Layout small = UniversalScreenProfile.forWindow(3840,2160,0,0,0,0,70);
        assertEquals(2f,full.scale,0.0001f);
        assertEquals(1.7f,mid.scale,0.0001f);
        assertEquals(1.4f,small.scale,0.0001f);
        assertEquals(1920f,small.pxX(960),0.01f);
        assertEquals(1080f,small.pxY(540),0.01f);
    }

    @Test public void insetsAndCentering() {
        UniversalScreenProfile.Layout p=UniversalScreenProfile.forWindow(1920,1080,50,20,50,40,100);
        assertTrue(p.pxX(0)>=50f);
        assertTrue(p.pxY(0)>=20f);
        assertTrue(p.pxX(1920)<=1870f);
        assertTrue(p.pxY(1080)<=1040f);
    }

    @Test public void scenePixelRoundTrip() {
        UniversalScreenProfile.Layout p=UniversalScreenProfile.forWindow(1366,768,20,10,20,20,85);
        assertEquals(527.4f,p.sceneX(p.pxX(527.4f)),0.005f);
        assertEquals(332.7f,p.sceneY(p.pxY(332.7f)),0.005f);
    }

    @Test public void focusSlotsExceedCardBoundsAtAllScales() {
        for(int percent:new int[]{70,85,100}){
            UniversalScreenProfile.Layout p=UniversalScreenProfile.forWindow(1366,768,0,0,0,0,percent);
            assertTrue(p.focusSlotWidth(232f,18f)>p.pxSize(232f));
            assertTrue(p.focusSlotHeight(181f,18f)>p.pxSize(181f));
        }
    }

    @Test(expected=IllegalArgumentException.class)
    public void rejectImpossibleInsets() {
        UniversalScreenProfile.forWindow(1920,1080,900,0,1100,0,100);
    }

    @Test public void unknownScaleDefaultsToFull() {
        assertEquals(100,UniversalScreenProfile.normalizedScale(200));
    }
}
