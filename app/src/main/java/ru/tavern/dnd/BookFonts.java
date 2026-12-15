package ru.tavern.dnd;

import android.content.res.Resources;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.style.MetricAffectingSpan;

final class BookFonts {
    final Typeface ui,uiBold,body,title,heading,label,labelBold,folio;

    BookFonts(Resources resources){
        ui=resources.getFont(R.font.book_ui);
        uiBold=Typeface.create(ui,Typeface.BOLD);
        body=resources.getFont(R.font.book_body);
        title=resources.getFont(R.font.alegreya_sc_bold);
        heading=resources.getFont(R.font.alegreya_sc_regular);
        label=resources.getFont(R.font.alegreya_sans_sc_regular);
        labelBold=resources.getFont(R.font.alegreya_sans_sc_bold);
        folio=resources.getFont(R.font.spectral_sc_regular);
    }

    Typeface face(String value,int size,boolean bold){
        if(!bold)return ui;
        if(value!=null&&!value.isEmpty()&&Character.isLetter(value.charAt(0))){
            if(size>=20)return title;
            if(size>=15)return heading;
            if(size<=12)return labelBold;
        }
        return uiBold;
    }

    // TypefaceSpan(Typeface) requires API 28. Keep mixed styles on API 26 too.
    static final class FaceSpan extends MetricAffectingSpan {
        private final Typeface face;
        FaceSpan(Typeface face){this.face=face;}
        @Override public void updateMeasureState(TextPaint paint){paint.setTypeface(face);}
        @Override public void updateDrawState(TextPaint paint){paint.setTypeface(face);}
    }
}
