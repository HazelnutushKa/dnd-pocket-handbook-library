package ru.tavern.dnd;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.util.UUID;

public class MainActivity extends Activity {
    private int BG=0xff1d202a, PANEL=0xff222b40, GOLD=0xff90b1f5, TEXT=0xffedf0fa, MUTED=0xff94a2bc, LINE=0xff364766, HEADER=0xff27334f, PRIMARY=0xff405d96;
    private static final int DEFAULT_THEME=4; // Книга игрока
    private int selectedTheme=DEFAULT_THEME;
    private final String[] themeNames={"Лунная ночь","Изумрудный лес","Багровые сумерки","Аметистовая тайна","Книга игрока","AMOLED","Морская бездна","Кузня титанов","Дневник странника"};
    private static final String[] themeNotes={"Сапфир · Philosopher","Хвоя · Kurale","Бордо · Yeseva One","Аметист · Gabriela","Пергамент · Alegreya SC","Лёд · Play","Бирюза · Alice","Медь · Russo One","Шалфей · Neucha"};
    private static final int[] themeFonts={R.font.philosopher,R.font.kurale,R.font.yesevaone,R.font.gabriela,
        R.font.alegreya_sc_bold,R.font.play,R.font.alice,R.font.russoone,R.font.neucha};
    private Typeface displayFace;
    private final int[][] themeColors={
        {0xff1d202a,0xff222b40,0xff90b1f5,0xffedf0fa,0xff94a2bc,0xff364766,0xff27334f,0xff405d96},
        {0xff19241f,0xff21362c,0xffa4d5b4,0xffeef7ef,0xffa9bfb0,0xff405e4d,0xff2a4738,0xff417359},
        {0xff251d25,0xff392a34,0xffedaec2,0xfffaedf1,0xffc7adb7,0xff644555,0xff4b3341,0xff8a5069},
        {0xff211d2b,0xff30283f,0xffcbb6f4,0xfff3effa,0xffb8abc9,0xff55466b,0xff403453,0xff6c578c},
        {0xfff4ead5,0xfffff9ea,0xff882d21,0xff32251e,0xff655343,0xffcfb890,0xffeddebd,0xffe6c690},
        {0xff000000,0xff101215,0xff9ee4ed,0xfff2f7fa,0xffadbcc4,0xff36414b,0xff1a2129,0xff20454f},
        {0xff061d25,0xff0d303c,0xff6ee4ce,0xffe6f9fa,0xffa0c6ce,0xff295965,0xff164450,0xff11645e},
        {0xff201c1a,0xff302926,0xffffb16d,0xfffff1de,0xffd0b9a5,0xff694838,0xff483429,0xff87441f},
        {0xffe3ebdf,0xfff9fbf2,0xff285c46,0xff1d3129,0xff516657,0xffa1b7a4,0xffd2e3d1,0xffb7d6bf}
    };
    private LinearLayout root, body, navigation, headingRow, topRow;
    private JSONArray characters = new JSONArray();
    private JSONObject current;
    private String imagePath = "";
    private TextView imageLabel;
    private int selectedTab=-1, slideDirection=0;
    private boolean tabsVisible=false;
    private float downX, downY;
    private boolean filterGesture;
    private final java.util.ArrayList<HorizontalScrollView> filterScrolls=new java.util.ArrayList<>();
    private JSONArray spellData;
    private JSONArray actionData, equipmentData;
    private final java.util.ArrayList<JSONObject> visibleSpells=new java.util.ArrayList<>(), visibleEquipment=new java.util.ArrayList<>();
    private int spellDrawn=0,equipmentDrawn=0;
    private boolean personalExtrasDrawn=false;
    private String lastSpellGroup=null;
    private final java.util.Set<String> openEquipmentSections=new java.util.HashSet<>();
    private final java.util.Set<String> collapsedEquipmentSearch=new java.util.HashSet<>();
    private LinearLayout equipmentTable;
    private final android.os.Handler referenceHandler=new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable pendingReferenceSearch;
    private JSONArray ruleSections, subclassData, subclassSpellData;
    private final java.util.Set<String> expandedRuleSections=new java.util.HashSet<>();
    private JSONObject equipmentHints;
    private JSONObject equipmentVariants;
    private final java.util.Set<String> expandedEquipment=new java.util.HashSet<>();
    private String rulesQuery="", equipmentQuery="";
    private String spellQuery="";
    private boolean searchExpanded=false, mySpells=true;
    private String expandedAbility="";
    private int sheetPage=0;
    private final java.util.Set<String> expandedSheetSections=new java.util.HashSet<>();
    private LinearLayout spellResults;
    private final android.os.Handler searchHandler=new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable pendingSearch;
    private final java.util.LinkedHashSet<Integer> selectedClasses=new java.util.LinkedHashSet<>(), selectedLevels=new java.util.LinkedHashSet<>(), selectedSchools=new java.util.LinkedHashSet<>(), selectedSubclasses=new java.util.LinkedHashSet<>();
    private int sortBy=0, groupBy=1;
    private final String[] paladinSubclasses={"Все подклассы","Клятва возмездия","Клятва древних","Клятва преданности","Клятва славы"};
    private final String[] druidSubclasses={"Все подклассы","Круг луны"};
    private final String[][] paladinSubclassSpells={{},{"Метка охотника","Порча","Туманный шаг","Удержание личности","Защита от энергии","Ускорение","Изгнание","Переносящая дверь","Наблюдение","Удержание чудовища"},{"Опутывающий удар","Разговор с животными","Лунный луч","Туманный шаг","Защита от энергии","Рост растений","Град","Каменная кожа","Древесный путь","Общение с природой"},{"Защита от добра и зла","Щит веры","Область истины","Подмога","Маяк надежды","Рассеивание магии","Свобода перемещения","Страж веры","Общение","Небесный огонь"},{"Героизм","Направляющий снаряд","Магическое оружие","Улучшение характеристики","Защита от энергии","Ускорение","Принуждение","Свобода перемещения","Знание легенд","Царственное величие Йоланды"}};
    private final String[] moonSpells={"Звёздный светлячок","Лечение ран","Лунный луч","Призыв животных","Источник лунного света","Множественное лечение ран"};
    private String filterCharacterId="";
    private boolean animateTab=false;
    private final String[] classFilters={"Все классы","Бард","Жрец","Друид","Паладин","Следопыт","Чародей","Колдун","Волшебник","Варвар","Воин","Монах","Плут"};
    private final String[] classKeys={"","bard","cleric","druid","paladin","ranger","sorcerer","warlock","wizard","barbarian","fighter","monk","rogue"};
    private final String[] sortFilters={"По имени","По уровню","По школе"};
    private final String[] groupFilters={"Без групп","По уровню","По школе"};
    private final String[] schoolFilters={"Все школы","Ограждение","Вызов","Прорицание","Очарование","Воплощение","Иллюзия","Некромантия","Преобразование"};
    private final String[] schoolKeys={"","abjuration","conjuration","divination","enchantment","evocation","illusion","necromancy","transmutation"};
    private final String[] levelFilters={"Все уровни","Заговор","1 уровень","2 уровень","3 уровень","4 уровень","5 уровень","6 уровень","7 уровень","8 уровень","9 уровень"};
    private final String[] classes={"Варвар","Бард","Воин","Волшебник","Друид","Жрец","Колдун","Монах","Паладин","Плут","Следопыт","Чародей"};

    private final String[] backgrounds={"Прислужник", "Ремесленник", "Шарлатан", "Преступник", "Артист", "Фермер", "Стражник", "Проводник", "Отшельник", "Торговец", "Благородный", "Мудрец", "Моряк", "Писец", "Солдат", "Скиталец"};
    private final String[] backgroundNotes={"Служение в храме и знание религиозных обрядов.","Обучение ремеслу и работа в мастерской.","Искусство обмана, подделок и перевоплощения.","Жизнь на грани закона и опыт подпольного мира.","Выступления перед публикой и жизнь на сцене.","Труд на земле и жизнь в сельской общине.","Дозор и служба по охране людей или места.","Путешествия по дикой местности и поиск пути.","Уединение вдали от привычной жизни общества.","Торговля товарами и заключение сделок.","Воспитание среди знати и придворные связи.","Учёба, исследования и поиск знаний.","Служба на корабле и жизнь в море.","Работа с письменными документами и книгами.","Военная служба и опыт боевой подготовки.","Жизнь в пути и умение выживать без дома."};

    @Override public void onCreate(Bundle state) { super.onCreate(state); readDisplay(); applyTheme(getSharedPreferences("MainActivity",MODE_PRIVATE).getInt("theme",DEFAULT_THEME)); enableLegacyLaunchers(); updatePinnedIcon(true); getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG); load();
        Object retained=getLastNonConfigurationInstance();
        if(retained instanceof PageState)reopen((PageState)retained);
        else{home();checkForUpdates(false);}
    }
    // Configuration changes retain only data. Never retain the Activity, views or dialogs.
    private static final class PageState {
        int hero=-1;
        int selectedTab,sheetPage,guideTab,sortBy,groupBy;
        boolean mySpells,guideVisited,favoritesOnly,magicGear,itemsVisited,savedItemsOnly,searchExpanded;
        String guideClass,guideRace,stateQuery,featQuery,rulesQuery,equipmentQuery,itemQuery,otherItemQuery,spellQuery,filterCharacterId;
        MagicGear gear,otherGear;
        Bestiary allBeasts,savedBeasts;
        JSONArray guideClasses,guideRaces;
        java.util.Set<Integer> selectedClasses,selectedLevels,selectedSchools,selectedSubclasses;
        java.util.Set<String> expandedRuleSections,expandedEquipment,expandedSheetSections,openEquipmentSections,collapsedEquipmentSearch,collapsedSearchRules;
        java.util.Map<String,Integer> offsets;
        java.util.Map<String,Boolean> folds;
        String[] queries;
        boolean[] searches;
    }

    @Override public Object onRetainNonConfigurationInstance(){
        if(!tabsVisible||selectedTab<0)return null;
        rememberPage();
        PageState p=new PageState();
        if(current!=null){
            for(int i=0;i<characters.length();i++)if(characters.optJSONObject(i)==current){p.hero=i;break;}
            if(p.hero<0)return null;
        }
        p.selectedTab=selectedTab;
        p.sheetPage=sheetPage;
        p.guideTab=guideTab;
        p.sortBy=sortBy;
        p.groupBy=groupBy;
        p.mySpells=mySpells;
        p.guideVisited=guideVisited;
        p.favoritesOnly=favoritesOnly;
        p.magicGear=magicGear;
        p.itemsVisited=itemsVisited;
        p.savedItemsOnly=savedItemsOnly;
        p.searchExpanded=searchExpanded;
        p.guideClass=guideClass;
        p.guideRace=guideRace;
        p.stateQuery=stateQuery;
        p.featQuery=featQuery;
        p.rulesQuery=rulesQuery;
        p.equipmentQuery=equipmentQuery;
        p.itemQuery=itemQuery;
        p.otherItemQuery=otherItemQuery;
        p.spellQuery=spellQuery;
        p.filterCharacterId=filterCharacterId;
        p.gear=gear;
        p.otherGear=otherGear;
        p.allBeasts=allBeasts;
        p.savedBeasts=savedBeasts;
        p.guideClasses=guideClasses;
        p.guideRaces=guideRaces;
        p.selectedClasses=new java.util.LinkedHashSet<>(selectedClasses);
        p.selectedLevels=new java.util.LinkedHashSet<>(selectedLevels);
        p.selectedSchools=new java.util.LinkedHashSet<>(selectedSchools);
        p.selectedSubclasses=new java.util.LinkedHashSet<>(selectedSubclasses);
        p.expandedRuleSections=new java.util.LinkedHashSet<>(expandedRuleSections);
        p.expandedEquipment=new java.util.LinkedHashSet<>(expandedEquipment);
        p.expandedSheetSections=new java.util.LinkedHashSet<>(expandedSheetSections);
        p.openEquipmentSections=new java.util.LinkedHashSet<>(openEquipmentSections);
        p.collapsedEquipmentSearch=new java.util.LinkedHashSet<>(collapsedEquipmentSearch);
        p.collapsedSearchRules=new java.util.LinkedHashSet<>(collapsedSearchRules);
        p.offsets=new java.util.HashMap<>(pageOffsets);
        p.folds=new java.util.HashMap<>(guideFolds);
        p.queries=spellQueries.clone();
        p.searches=spellSearchOpen.clone();
        return p;
    }

    private void reopen(PageState p){
        current=p.hero<0?null:characters.optJSONObject(p.hero);
        if(p.hero>=0&&current==null){home();return;}
        selectedTab=p.selectedTab;
        sheetPage=p.sheetPage;
        guideTab=p.guideTab;
        sortBy=p.sortBy;
        groupBy=p.groupBy;
        mySpells=p.mySpells;
        guideVisited=p.guideVisited;
        favoritesOnly=p.favoritesOnly;
        magicGear=p.magicGear;
        itemsVisited=p.itemsVisited;
        savedItemsOnly=p.savedItemsOnly;
        searchExpanded=p.searchExpanded;
        guideClass=p.guideClass;
        guideRace=p.guideRace;
        stateQuery=p.stateQuery;
        featQuery=p.featQuery;
        rulesQuery=p.rulesQuery;
        equipmentQuery=p.equipmentQuery;
        itemQuery=p.itemQuery;
        otherItemQuery=p.otherItemQuery;
        spellQuery=p.spellQuery;
        filterCharacterId=p.filterCharacterId;
        gear=p.gear;
        otherGear=p.otherGear;
        allBeasts=p.allBeasts;
        savedBeasts=p.savedBeasts;
        guideClasses=p.guideClasses;
        guideRaces=p.guideRaces;
        selectedClasses.addAll(p.selectedClasses);
        selectedLevels.addAll(p.selectedLevels);
        selectedSchools.addAll(p.selectedSchools);
        selectedSubclasses.addAll(p.selectedSubclasses);
        expandedRuleSections.addAll(p.expandedRuleSections);
        expandedEquipment.addAll(p.expandedEquipment);
        expandedSheetSections.addAll(p.expandedSheetSections);
        openEquipmentSections.addAll(p.openEquipmentSections);
        collapsedEquipmentSearch.addAll(p.collapsedEquipmentSearch);
        collapsedSearchRules.addAll(p.collapsedSearchRules);
        pageOffsets.putAll(p.offsets);
        guideFolds.putAll(p.folds);
        System.arraycopy(p.queries,0,spellQueries,0,spellQueries.length);
        System.arraycopy(p.searches,0,spellSearchOpen,0,spellSearchOpen.length);
        if(allBeasts!=null)readFavorites();
        if(selectedTab==0)sheet();else reference(selectedTab);
        restorePage();
    }

    private void load() { try { characters=new JSONArray(getSharedPreferences("MainActivity",MODE_PRIVATE).getString("characters", "[]")); StartingFeatures.normalizeLegacyLevels(characters); } catch(Exception e) { characters=new JSONArray(); } }
    private void save() { wornEffects=null; combat=null;combatOwner=null;guideProjection=null;guideOwner=null;getSharedPreferences("MainActivity",MODE_PRIVATE).edit().putString("characters",characters.toString()).apply(); }
    private int dp(int n) { return (int)(n*getResources().getDisplayMetrics().density+.5f); }
    private GradientDrawable shape(int color, int radius) { GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); if(color==PANEL)d.setStroke(dp(1),LINE);else if(paper()&&(color==HEADER||color==PRIMARY))d.setStroke(dp(1),color==PRIMARY&&bookTheme()?0xffb28449:LINE); return d; }
    private BookFonts bookFonts;
    private BookFonts bookFonts(){
        if(bookFonts==null)bookFonts=new BookFonts(getResources());
        return bookFonts;
    }

    private EditText inputField(){
        EditText input=new EditText(this);
        input.setOnFocusChangeListener((v,focused)->{
            if(focused&&v.isShown()&&android.animation.ValueAnimator.areAnimatorsEnabled()){
                android.view.animation.AlphaAnimation fade=new android.view.animation.AlphaAnimation(.72f,1f);
                fade.setDuration(155);v.startAnimation(fade);
            }
        });
        if(paper())input.setTypeface(bookFonts().ui);
        return input;
    }

    private TextView text(String s,int size,int color,boolean bold) {
        TextView t=new TextView(this){
            @Override public void setPressed(boolean pressed){
                boolean changed=isPressed()!=pressed;
                super.setPressed(pressed);
                if(changed&&isClickable())pressFade(this,pressed);
            }
        };
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        if(bookTheme()){
            Typeface font=bookFonts().face(s,size,bold);
            t.setTypeface(font);
            if(font==bookFonts().heading)t.setTextSize(size+1);
        }
        else if(bold&&size>=15&&s!=null&&!s.isEmpty()&&Character.isLetter(s.charAt(0)))t.setTypeface(displayFace);
        else if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        return t;
    }
    private LinearLayout column() { LinearLayout l=new LinearLayout(this){
            @Override public void setVisibility(int visibility){
                boolean appear=visibility==VISIBLE&&getVisibility()!=VISIBLE&&isAttachedToWindow();
                super.setVisibility(visibility);
                if(appear&&isShown())revealChange(this);
                if(visibility!=VISIBLE)clearAnimation();
            }
            @Override public void setPressed(boolean pressed){
                boolean changed=isPressed()!=pressed;
                super.setPressed(pressed);
                if(changed&&isClickable())pressFade(this,pressed);
            }
        }; l.setOrientation(LinearLayout.VERTICAL); return l; }
    private void space(LinearLayout l,int h) { Space s=new Space(this); l.addView(s,new LinearLayout.LayoutParams(1,spacing(h))); }
    private void pressFade(View view,boolean down){
        if(view.getTag(R.id.scale_press)!=null)return;
        if(!android.animation.ValueAnimator.areAnimatorsEnabled()||!view.isShown()){view.clearAnimation();return;}
        android.view.animation.AlphaAnimation fade=new android.view.animation.AlphaAnimation(down?1f:.86f,down?.86f:1f);
        fade.setDuration(down?90:145);
        fade.setFillAfter(down);
        view.startAnimation(fade);
    }

    private void pressAnimation(View v) { v.setTag(R.id.scale_press,Boolean.TRUE); v.setOnTouchListener((view,event)->{ switch(event.getActionMasked()){ case MotionEvent.ACTION_DOWN: view.animate().scaleX(.96f).scaleY(.96f).setDuration(100).start(); break; case MotionEvent.ACTION_CANCEL: case MotionEvent.ACTION_UP: view.animate().scaleX(1f).scaleY(1f).setDuration(150).start(); break; } return false; }); }
    private class ThemedScrollView extends ScrollView {
        private final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private boolean dragging;
        private int pendingOffset=-1;
        int rememberedOffset(){return pendingOffset>=0?pendingOffset:getScrollY();}
        void cancelRestore(){pendingOffset=-1;removeCallbacks(resumePosition);}
        void restorePosition(int y){
            cancelRestore();
            if(y<=0||getChildAt(0)!=body)return;
            pendingOffset=y;
            postOnAnimation(resumePosition);
        }
        // Paging invalidates layout. Wait for the new height before clamping the destination.
        private final Runnable resumePosition=new Runnable(){
            @Override public void run(){
                if(pendingOffset<0||!isAttachedToWindow()||getChildAt(0)!=body)return;
                if(!isLaidOut()||isLayoutRequested()||body.isLayoutRequested()){
                    postOnAnimation(this);
                    return;
                }
                if(body.getHeight()-extent()<pendingOffset){
                    if(!loadNextPage()){finish();return;}
                    postOnAnimation(this);
                }else finish();
            }
            private void finish(){
                int target=pendingOffset;
                pendingOffset=-1;
                scrollTo(0,target);
            }
        };
        @Override public boolean dispatchTouchEvent(MotionEvent event){
            if(event.getActionMasked()==MotionEvent.ACTION_DOWN)cancelRestore();
            return super.dispatchTouchEvent(event);
        }
        private boolean fastLoading;
        private float fastY;
        ThemedScrollView(){super(MainActivity.this);setVerticalScrollBarEnabled(false);}
        private int extent(){return Math.max(0,getHeight()-getPaddingTop()-getPaddingBottom());}
        private int maxScroll(){return getChildCount()==0?0:Math.max(0,getChildAt(0).getHeight()-extent());}
        private float thumbHeight(){int h=extent();return Math.min(h,Math.max(dp(42),h*(float)h/Math.max(1,h+maxScroll())));}
        @Override protected void dispatchDraw(android.graphics.Canvas canvas){super.dispatchDraw(canvas);int max=maxScroll(),h=extent();if(max<=0||h<=0)return;float thumb=thumbHeight(),top=getScrollY()+getPaddingTop(),left=getWidth()-dp(6);paint.setColor((LINE&0x00ffffff)|0x88000000);canvas.drawRoundRect(left,top,left+dp(4),top+h,dp(2),dp(2),paint);float y=top+(h-thumb)*getScrollY()/max;paint.setColor(GOLD);canvas.drawRoundRect(left-dp(1),y,left+dp(5),y+thumb,dp(3),dp(3),paint);}
        private void seek(float y){int h=extent(),max=maxScroll();float available=h-thumbHeight();if(max>0&&available>0)scrollTo(0,Math.round(max*Math.max(0,Math.min(1,(y-getPaddingTop()-thumbHeight()/2)/available))));}
        private void loadFast(){
            if(fastLoading||fastY<getHeight()-getPaddingBottom()-dp(90))return;
            fastLoading=true;
            postDelayed(loadBatch,80);
        }
        private final Runnable resumeDrag=()->{
            if(dragging&&isAttachedToWindow()){seek(fastY);loadFast();}
        };
        private final Runnable loadBatch=()->{
            fastLoading=false;
            if(!isAttachedToWindow()||!dragging||getChildAt(0)!=body||fastY<getHeight()-getPaddingBottom()-dp(90))return;
            if(loadNextPage())postOnAnimation(resumeDrag);
        };
        private boolean loadNextPage(){
            if(selectedTab==1&&spellDrawn<visibleSpells.size())appendSpells();
            else if(selectedTab==3&&equipmentDrawn<visibleEquipment.size())appendEquipment();
            else if(selectedTab==4&&beasts.drawn<beasts.visible.size())appendMonsters();
            else return false;
            return true;
        }
        void stopPageWork(){
            cancelRestore();
            dragging=fastLoading=false;
            removeCallbacks(loadBatch);
            removeCallbacks(resumeDrag);
        }
        @Override protected void onDetachedFromWindow(){
            stopPageWork();
            super.onDetachedFromWindow();
        }
        @Override public boolean onInterceptTouchEvent(android.view.MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN&&maxScroll()>0&&e.getX()>=getWidth()-dp(24)&&e.getY()>=getPaddingTop()&&e.getY()<=getHeight()-getPaddingBottom()){dragging=true;getParent().requestDisallowInterceptTouchEvent(true);fastY=e.getY();seek(fastY);loadFast();return true;}return super.onInterceptTouchEvent(e);}
        @Override public boolean onTouchEvent(android.view.MotionEvent e){if(dragging){if(e.getActionMasked()==MotionEvent.ACTION_MOVE||e.getActionMasked()==MotionEvent.ACTION_DOWN){fastY=e.getY();seek(fastY);loadFast();}if(e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL){dragging=false;performClick();}return true;}return super.onTouchEvent(e);}
        @Override public boolean performClick(){super.performClick();return true;}
    }
    private TextView button(String title, Runnable action, boolean primary) { TextView t=text(title,14,TEXT,true); t.setGravity(Gravity.CENTER); t.setMinHeight(dp(46+5*(densityMode-1)));int pad=dp(narrow()?6:12);t.setPadding(pad,spacing(6),pad,spacing(6)); t.setBackground(shape(primary?PRIMARY:PANEL,6)); pressAnimation(t); t.setOnClickListener(v->action.run()); return t; }
    // Page offsets, filters and fold choices live independently of the view hierarchy.
    private void releasePage(){
        if(pendingSearch!=null)searchHandler.removeCallbacks(pendingSearch);
        if(pendingReferenceSearch!=null)referenceHandler.removeCallbacks(pendingReferenceSearch);
        pendingSearch=pendingReferenceSearch=null;
        if(body!=null&&body.getParent() instanceof ThemedScrollView){
            ThemedScrollView scroll=(ThemedScrollView)body.getParent();
            scroll.setOnScrollChangeListener(null);
            scroll.stopPageWork();
        }
        guideButtons.clear();
        filterScrolls.clear();
        visibleSpells.clear();
        visibleEquipment.clear();
        if(beasts!=null)beasts.visible.clear();
        if(navigation!=null)navigation.removeAllViews();
        spellResults=equipmentTable=navigation=null;
        imageLabel=null;
        tabsVisible=false;
    }

    // Do not keep dismissed panels alive, but detach visible windows before a rotation.
    private final java.util.Set<Dialog> openPanels=java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private final java.util.Set<PopupWindow> popups=java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    private void popupMotion(PopupWindow popup){
        if(!android.animation.ValueAnimator.areAnimatorsEnabled())return;
        android.transition.TransitionSet enter=new android.transition.TransitionSet();
        enter.addTransition(new android.transition.Fade(android.transition.Fade.IN));
        enter.addTransition(new android.transition.ChangeBounds());
        popup.setEnterTransition(enter.setDuration(165));
        popup.setExitTransition(new android.transition.Fade(android.transition.Fade.OUT).setDuration(125));
    }
    private void showPopup(PopupWindow popup,View anchor,int offset){
        if(!anchor.isAttachedToWindow()||isFinishing()||isDestroyed())return;
        popupMotion(popup);popups.add(popup);
        popup.showAsDropDown(anchor,0,dp(offset));
    }

    @Override protected void onDestroy(){
        for(PopupWindow popup:new java.util.ArrayList<>(popups))if(popup.isShowing())popup.dismiss();
        for(Dialog dialog:new java.util.ArrayList<>(openPanels))if(dialog.isShowing()){
            dialog.setOnDismissListener(null);
            dialog.dismiss();
        }
        releasePage();
        updateCheckId++;
        updateHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private int widthDp(){return getResources().getConfiguration().screenWidthDp;}
    private boolean lowWide(){return widthDp()>=540&&getResources().getConfiguration().screenHeightDp<540;}
    private boolean narrow(){return widthDp()<360;}
    private boolean shortWindow(){return getResources().getConfiguration().screenHeightDp<620;}
    private boolean stackDetails(){
        return widthDp()<350||widthDp()<340*getResources().getConfiguration().fontScale;
    }
    private int pageGutter(){return dp(widthDp()<360?10:widthDp()<400?14:widthDp()>=480?24:18);}
    private int dialogWidth(){
        return Math.min(getResources().getDisplayMetrics().widthPixels-dp(narrow()?16:32),dp(480));
    }
    private void fitAction(TextView label,int maxSp){
        label.setSingleLine(true);
        label.setHorizontallyScrolling(false);
        label.setAutoSizeTextTypeUniformWithConfiguration(dp(8),Math.max(dp(10),
                Math.round(android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,maxSp,
                getResources().getDisplayMetrics()))),1,android.util.TypedValue.COMPLEX_UNIT_PX);
    }

    // Keep actions visible by shrinking a dialog's main list before scrolling the entire form.
    private final class DialogViewport extends ScrollView {
        private final LinearLayout content;
        DialogViewport(LinearLayout content){
            super(MainActivity.this);
            this.content=content;
            setOverScrollMode(OVER_SCROLL_IF_CONTENT_SCROLLS);
        }
        @Override protected void onMeasure(int w,int h){
            int limit=Math.max(dp(120),getResources().getDisplayMetrics().heightPixels-dp(72));
            if(MeasureSpec.getMode(h)!=MeasureSpec.UNSPECIFIED)limit=Math.min(limit,MeasureSpec.getSize(h));
            int bound=MeasureSpec.makeMeasureSpec(limit,MeasureSpec.AT_MOST);
            super.onMeasure(w,bound);
            int overflow=getChildAt(0).getMeasuredHeight()-limit;
            if(overflow<=0)return;
            for(int i=0;i<content.getChildCount();i++){
                View list=content.getChildAt(i);
                if(!(list instanceof ScrollView||list instanceof android.widget.ListView)||list.getMeasuredHeight()<=dp(120))continue;
                android.view.ViewGroup.LayoutParams lp=list.getLayoutParams();
                int original=lp.height;
                lp.height=Math.max(dp(120),list.getMeasuredHeight()-overflow);
                try{content.forceLayout();getChildAt(0).forceLayout();super.onMeasure(w,bound);}
                finally{lp.height=original;}
                break;
            }
        }
    }

    private void start(String eyebrow,String title,String subtitle) {
        releasePage();
        boolean attach=root==null||root.getParent()==null;
        if(attach)root=column();
        else{
            root.clearFocus();
            root.removeAllViews();
            root.setFocusableInTouchMode(false);
        }
        root.setClipToPadding(false);int gutter=pageGutter(),above=dp(shortWindow()?5:16),below=dp(shortWindow()?4:10);root.setPadding(gutter,above,gutter,below); root.setOnApplyWindowInsetsListener((view,insets)->{int top=insets.getSystemWindowInsetTop();int bottom=insets.getSystemWindowInsetBottom();view.setPadding(gutter+insets.getSystemWindowInsetLeft(),above+top,gutter+insets.getSystemWindowInsetRight(),below+bottom);return insets.consumeSystemWindowInsets();}); root.setBackgroundColor(BG); if(attach)setContentView(root); root.requestApplyInsets();
        topRow=new LinearLayout(this); topRow.setGravity(Gravity.CENTER_VERTICAL); boolean isReference=eyebrow.startsWith("Справочник"); TextView e=text(isReference?title+"  /  D&D 2024":eyebrow.toUpperCase(),isReference?18:11,isReference?TEXT:GOLD,true); if(isReference)e.setTypeface(displayFace);else if(bookTheme())e.setTypeface(bookFonts().folio); e.setLetterSpacing(isReference?.025f:paper()?.035f:.085f);
        if(!isReference){e.setPadding(0,0,dp(6),0);fitAction(e,11);}if(isReference){e.setPadding(0,0,dp(8),0);e.setTextColor(paper()?GOLD:TEXT);e.setMaxLines(1);fitLabel(e,getResources().getDisplayMetrics().widthPixels-dp(96));}
         topRow.addView(e,new LinearLayout.LayoutParams(0,-2,1));
        if(isReference){
            fitAction(e,18);
            ImageView searchAll=new ImageView(this);
            searchAll.setImageResource(R.drawable.ic_search);
            searchAll.setColorFilter(GOLD);
            searchAll.setContentDescription("Поиск по справочнику");
            searchAll.setScaleType(ImageView.ScaleType.CENTER);
            searchAll.setOnClickListener(v->globalSearch());
            topRow.addView(searchAll,new LinearLayout.LayoutParams(dp(46),dp(46)));
        }
        if(!eyebrow.startsWith("Новый герой")){ TextView menu=text("☰",24,TEXT,false); menu.setGravity(Gravity.CENTER); menu.setContentDescription("Открыть меню"); menu.setBackground(shape(PANEL,6)); topRow.addView(menu,new LinearLayout.LayoutParams(dp(46),dp(46))); pressAnimation(menu); menu.setOnClickListener(v->showMenu(menu)); } root.addView(topRow);
        if(paper()){
            View rule=new View(this){
                final android.graphics.Paint ink=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                @Override protected void onDraw(android.graphics.Canvas canvas){
                    float y=getHeight()/2f,x=getWidth()/2f;
                    ink.setColor(bookTheme()?0xffb38750:LINE);ink.setStrokeWidth(dp(1));
                    canvas.drawLine(0,y,x-dp(7),y,ink);canvas.drawLine(x+dp(7),y,getWidth(),y,ink);
                    canvas.save();canvas.rotate(45,x,y);ink.setColor(GOLD);
                    canvas.drawRect(x-dp(2),y-dp(2),x+dp(2),y+dp(2),ink);canvas.restore();
                }
            };
            root.addView(rule,new LinearLayout.LayoutParams(-1,dp(11)));
        }else space(root,7);
        headingRow=new LinearLayout(this);headingRow.setGravity(Gravity.CENTER_VERTICAL);TextView heading=text(title,29,TEXT,true); heading.setTypeface(displayFace); headingRow.addView(heading,new LinearLayout.LayoutParams(0,-2,1));boolean inlineHero=!isReference&&lowWide()&&selectedTab==0;
        if(inlineHero){e.setText(title+"   ·   "+subtitle);fitAction(e,16);}
        if(!isReference&&!inlineHero){heading.setMaxLines(2);heading.setEllipsize(android.text.TextUtils.TruncateAt.END);if(shortWindow())heading.setTextSize(22);root.addView(headingRow);} if(!inlineHero&&!isReference&&!subtitle.isEmpty()) { space(root,5); root.addView(text(subtitle,13,MUTED,false)); }
        space(root,shortWindow()?4:isReference?8:18); ScrollView scroll=new ThemedScrollView(); scroll.setFillViewport(false); body=column(); scroll.addView(body); LinearLayout.LayoutParams scrollParams=new LinearLayout.LayoutParams(-1,0,1);scrollParams.rightMargin=-dp(10);scroll.setPadding(0,0,dp(10),0);root.addView(scroll,scrollParams); if(slideDirection!=0){ scroll.setTranslationX(dp(32)*slideDirection); scroll.animate().withLayer().translationX(0).setDuration(215).setInterpolator(new android.view.animation.DecelerateInterpolator()).start(); slideDirection=0; }
    }
    private Dialog panelDialog(String title, LinearLayout content) { Dialog dialog=new Dialog(this); dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); LinearLayout panel=column(); int inset=dp(narrow()||shortWindow()?12:20);panel.setPadding(inset,inset,inset,inset); panel.setBackground(shape(PANEL,12)); TextView heading=text(title,21,TEXT,true); heading.setTypeface(displayFace); panel.addView(heading); space(panel,shortWindow()?8:16); panel.addView(content); DialogViewport viewport=new DialogViewport(content);viewport.addView(panel);dialog.setContentView(viewport); Window window=dialog.getWindow(); if(window!=null){window.setBackgroundDrawableResource(android.R.color.transparent); window.setLayout(dialogWidth(),WindowManager.LayoutParams.WRAP_CONTENT); window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND); window.setDimAmount(.65f); window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);} return dialog; }
    private void showDialog(Dialog dialog) { if(isFinishing()||isDestroyed())return;openPanels.add(dialog);if(dialog.getWindow()!=null)dialog.getWindow().setWindowAnimations(R.style.PanelMotion);dialog.show(); Window window=dialog.getWindow(); if(window!=null){window.setLayout(dialogWidth(),WindowManager.LayoutParams.WRAP_CONTENT);openPanel(window);} }
    private void showInfo(String title,String message) { LinearLayout content=column(); content.addView(text(message,14,MUTED,false)); space(content,18); Dialog dialog=panelDialog(title,content); content.addView(button("Понятно",dialog::dismiss,true)); showDialog(dialog); }
    private void showMenu(View anchor) { LinearLayout content=column(); Dialog dialog=panelDialog("Меню",content);
        content.addView(button("Поиск по справочнику",()->{dialog.dismiss();globalSearch();},false));space(content,9);
        content.addView(button("Недавние карточки",()->{dialog.dismiss();recentCards();},false));space(content,9);
        content.addView(button("Свои материалы",()->{dialog.dismiss();libraryDialog();},false));space(content,9);
        content.addView(button("Список персонажей",()->{dialog.dismiss();home();},false)); space(content,9); content.addView(button("Настройки",()->{dialog.dismiss();settings();},false)); space(content,9); content.addView(button("Закрыть",dialog::dismiss,false)); showDialog(dialog); }
    private void fitLabel(TextView view,int pixels){
        float measured=view.getPaint().measureText(view.getText().toString());
        if(measured>pixels&&pixels>0)view.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,
                view.getTextSize()*pixels/measured);
    }

    private boolean paper(){return selectedTheme==DEFAULT_THEME||selectedTheme==8;}
    private boolean bookTheme(){return selectedTheme==DEFAULT_THEME;}
    private void barContrast(){
        View decor=getWindow().getDecorView();
        int flags=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        int old=decor.getSystemUiVisibility();
        decor.setSystemUiVisibility(paper()?old|flags:old&~flags);
    }

    private void seal(View view,String key,int base,int size,int radius,boolean top){
        int res=Seals.icon(key);
        if(res==0)return;
        int ink=Seals.school(key,paper(),GOLD);
        boolean school=ink!=GOLD;
        int fill=base;
        if(school&&base==PANEL){
            fill=Color.rgb((Color.red(base)*94+Color.red(ink)*6)/100,
                    (Color.green(base)*94+Color.green(ink)*6)/100,
                    (Color.blue(base)*94+Color.blue(ink)*6)/100);
        }
        GradientDrawable panel=shape(fill,radius);
        if(school)panel.setStroke(dp(1),(ink&0xffffff)|0x55000000);
        android.graphics.drawable.Drawable art=getDrawable(res).mutate();
        art.setTint(ink);
        art.setAlpha(school?200:base==PRIMARY?196:165);
        android.graphics.drawable.LayerDrawable layers=new android.graphics.drawable.LayerDrawable(
                new android.graphics.drawable.Drawable[]{panel,art});
        layers.setLayerSize(1,dp(size),dp(size));
        layers.setLayerGravity(1,Gravity.RIGHT|(top?Gravity.TOP:Gravity.CENTER_VERTICAL));
        layers.setLayerInset(1,0,top?dp(12):0,dp(11),0);
        view.setBackground(layers);
    }

    private void sealOption(TextView option,String key,boolean active){
        if(Seals.icon(key)==0)return;
        option.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        option.setMinHeight(dp(48));
        option.setPadding(dp(15),spacing(10),dp(57),spacing(10));
        seal(option,key,active?PRIMARY:PANEL,36,7,false);
    }

    private void applyTheme(int value){selectedTheme=value>=0&&value<themeColors.length?value:DEFAULT_THEME;displayFace=getResources().getFont(themeFonts[selectedTheme]);int[] c=themeColors[selectedTheme];BG=c[0];PANEL=c[1];GOLD=c[2];TEXT=c[3];MUTED=c[4];LINE=c[5];HEADER=c[6];PRIMARY=c[7];barContrast();}
    private void changeTheme(int value){if(value==selectedTheme){showThemes();return;}int oldScroll=body!=null&&body.getParent() instanceof ScrollView?((ScrollView)body.getParent()).getScrollY():0;applyTheme(value);getSharedPreferences("MainActivity",MODE_PRIVATE).edit().putInt("theme",selectedTheme).apply();getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);updatePinnedIcon(false);int tab=selectedTab;if(tab==0){if(current==null)guestSheet();else sheet();}else if(tab==1)spellCatalog();else if(tab==2)reference(2);else if(tab==3||tab==4)reference(tab);else home();if(body!=null&&body.getParent() instanceof ScrollView){ScrollView scroll=(ScrollView)body.getParent();if(tab==1)scroll.post(()->restoreSpellScroll(scroll,oldScroll));else if(tab==4)scroll.post(()->((ThemedScrollView)scroll).restorePosition(oldScroll));else if(tab==3)scroll.post(()->restoreEquipmentScroll(scroll,oldScroll));else scroll.post(()->scroll.scrollTo(0,oldScroll));}showThemes();}
    private void showThemes(){
        LinearLayout wrapper=column(),content=settingsList(wrapper);
        Dialog dialog=panelDialog("Темы оформления",wrapper);
        int[] symbols={R.drawable.sigil_moon,R.drawable.sigil_oak,R.drawable.sigil_flame,
            R.drawable.item_gem,R.drawable.sigil_tome,R.drawable.sigil_spark,
            R.drawable.sigil_trident,R.drawable.sigil_helm,R.drawable.sigil_compass};
        for(int i=0;i<themeNames.length;i++){
            int index=i;
            int[] colors=themeColors[i];
            boolean active=i==selectedTheme;
            LinearLayout row=new LinearLayout(this);
            row.setBaselineAligned(false);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10),spacing(10),dp(8),spacing(10));
            GradientDrawable surface=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{colors[6],colors[1]});
            surface.setCornerRadius(dp(10));
            surface.setStroke(dp(active?2:1),colors[active?2:5]);
            row.setBackground(surface);
            ImageView icon=new ImageView(this);
            icon.setImageResource(symbols[i]);
            icon.setColorFilter(colors[2]);
            row.addView(icon,new LinearLayout.LayoutParams(dp(32),dp(32)));
            LinearLayout labels=column();
            labels.setPadding(dp(10),0,0,0);
            TextView title=text(themeNames[i],18,colors[3],true);
            title.setTypeface(getResources().getFont(themeFonts[i]));
            labels.addView(title);
            TextView note=text(themeNotes[i],12,colors[4],false);
            note.setTypeface(Typeface.DEFAULT);
            labels.addView(note);
            row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
            TextView marker=text(active?"✓":"›",20,colors[2],true);
            marker.setGravity(Gravity.CENTER);
            row.addView(marker,new LinearLayout.LayoutParams(dp(24),dp(38)));
            row.setContentDescription(themeNames[i]+(active?", выбрана":""));
            row.setSelected(active);
            row.setOnClickListener(v->{dialog.dismiss();changeTheme(index);});
            pressAnimation(row);
            content.addView(row,new LinearLayout.LayoutParams(-1,-2));
            space(content,7);
            if(active)row.post(()->row.requestRectangleOnScreen(new android.graphics.Rect(0,0,row.getWidth(),row.getHeight()),true));
        }
        space(wrapper,6);
        wrapper.addView(button("Готово",()->{dialog.dismiss();settings();},false));
        showDialog(dialog);
    }
    private void enableLegacyLaunchers(){android.content.pm.PackageManager pm=getPackageManager();for(String name:new String[]{".LauncherBlue",".LauncherGreen",".LauncherRed",".LauncherPurple"})try{android.content.ComponentName component=new android.content.ComponentName(this,getPackageName()+name);int state=pm.getComponentEnabledSetting(component);if(state==android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED||state==android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER)pm.setComponentEnabledSetting(component,android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED,android.content.pm.PackageManager.DONT_KILL_APP);}catch(IllegalArgumentException e){android.util.Log.w("Grimuar","Launcher unavailable",e);}}
    private android.content.pm.ShortcutInfo homeShortcut(){int[] icons={R.mipmap.icon_blue,R.mipmap.icon_green,R.mipmap.icon_red,R.mipmap.icon_purple,R.mipmap.icon_book,R.mipmap.icon_amoled,R.mipmap.icon_sea,R.mipmap.icon_forge,R.mipmap.icon_diary};Intent open=new Intent(this,MainActivity.class);open.setAction(Intent.ACTION_VIEW);return new android.content.pm.ShortcutInfo.Builder(this,"grimuar-home").setShortLabel(getString(R.string.app_name)).setLongLabel(getString(R.string.app_name)).setIcon(android.graphics.drawable.Icon.createWithResource(this,icons[selectedTheme])).setIntent(open).setActivity(new android.content.ComponentName(this,getPackageName()+".LauncherBlue")).build();}
    private void updatePinnedIcon(boolean onlyRename){try{android.content.pm.ShortcutManager manager=getSystemService(android.content.pm.ShortcutManager.class);if(manager==null)return;for(android.content.pm.ShortcutInfo item:manager.getPinnedShortcuts())if("grimuar-home".equals(item.getId())){if(onlyRename&&getString(R.string.app_name).contentEquals(String.valueOf(item.getShortLabel())))break;manager.updateShortcuts(java.util.Collections.singletonList(homeShortcut()));break;}}catch(Exception e){android.util.Log.w("Grimuar","Could not update pinned shortcut",e);}}
    private void pinHomeShortcut(){android.content.pm.ShortcutManager manager=getSystemService(android.content.pm.ShortcutManager.class);if(manager==null||!manager.isRequestPinShortcutSupported()){showInfo("Ярлык","Этот рабочий стол не поддерживает добавление ярлыков из приложения.");return;}try{if(!manager.requestPinShortcut(homeShortcut(),null))showInfo("Ярлык","Не удалось добавить ярлык на рабочий стол.");}catch(Exception e){showInfo("Ярлык","Не удалось добавить ярлык на рабочий стол.");}}
    private void settings(){LinearLayout content=column();Dialog dialog=panelDialog("Настройки",content);content.addView(button("Темы · "+themeNames[selectedTheme],()->{dialog.dismiss();showThemes();},false));space(content,9);
        content.addView(button("Текст и плотность",()->{dialog.dismiss();displaySettings();},false));space(content,9);
        content.addView(button("Порядок вкладок",()->{dialog.dismiss();orderSettings(false);},false));space(content,9);
        content.addView(button("Лист персонажа",()->{dialog.dismiss();orderSettings(true);},false));space(content,9);
        content.addView(button("Добавить ярлык на рабочий стол",()->{dialog.dismiss();pinHomeShortcut();},false));space(content,9);content.addView(button("Проверить обновления",()->{dialog.dismiss();checkForUpdates(true);},false));space(content,9);content.addView(button("Создать резервную копию",()->{dialog.dismiss();Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT);intent.addCategory(Intent.CATEGORY_OPENABLE);intent.setType("application/json");intent.putExtra(Intent.EXTRA_TITLE,"DND-Pocket-Handbook-backup.json");startActivityForResult(intent,43);},false));space(content,9);content.addView(button("Восстановить из копии",()->{dialog.dismiss();Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);intent.addCategory(Intent.CATEGORY_OPENABLE);intent.setType("application/json");startActivityForResult(intent,44);},false));space(content,9);content.addView(button("Закрыть",dialog::dismiss,false));showDialog(dialog);}
    private SharedPreferences store(){return getSharedPreferences("MainActivity",MODE_PRIVATE);}
    private static final int BACKUP_LIMIT=30*1024*1024;
    private void backupTask(java.util.concurrent.Callable<String> task,boolean restore){
        LinearLayout wrap=column();
        Dialog progress=panelDialog(restore?"Восстановление":"Создание копии",wrap);
        wrap.addView(text("Обработка файла…",14,TEXT,false));
        progress.setCancelable(false);
        showDialog(progress);
        new Thread(()->{
            String result;
            try{result=task.call();}
            catch(Exception e){result=null;}
            String message=result;
            runOnUiThread(()->{
                if(isDestroyed())return;
                progress.dismiss();
                if(message==null){
                    showInfo("Ошибка", "Проверьте доступ к файлу и формат копии. Максимальный размер — 30 МБ, до 10 МБ на изображение.");
                    return;
                }
                if(restore){
                    current=null;selectedTab=-1;load();
                    android.widget.Toast.makeText(this,message,android.widget.Toast.LENGTH_LONG).show();
                    recreate();
                }else showInfo("Сохранено",message);
            });
        },"handbook-backup").start();
    }
    private byte[] readLimited(InputStream in,int limit)throws IOException{
        try(InputStream input=in;ByteArrayOutputStream out=new ByteArrayOutputStream()){
            if(input==null)throw new IOException();
            byte[] buf=new byte[8192];int count;
            while((count=input.read(buf))!=-1){
                if(out.size()+count>limit)throw new IOException();
                out.write(buf,0,count);
            }
            return out.toByteArray();
        }
    }
    private void exportCharacters(Uri uri){
        backupTask(()->{
            SharedPreferences prefs=store();
            JSONArray copy=new JSONArray(prefs.getString("characters","[]"));
            int bytes=0;
            for(int i=0;i<copy.length();i++){
                JSONObject p=copy.getJSONObject(i);
                String path=p.optString("image");p.remove("image");
                if(path.isEmpty())continue;
                File image=new File(path).getCanonicalFile();
                if(!getFilesDir().getCanonicalFile().equals(image.getParentFile()))throw new IOException();
                byte[] raw=readLimited(new FileInputStream(image),10*1024*1024);
                bytes+=raw.length;
                if(bytes>BACKUP_LIMIT*3/4)throw new IOException();
                p.put("imageBase64",android.util.Base64.encodeToString(raw,android.util.Base64.NO_WRAP));
            }
            JSONObject backup=new JSONObject().put("format","tavern-characters").put("version",2)
                .put("characters",copy).put("theme",prefs.getInt("theme",DEFAULT_THEME))
                .put("appearance",new JSONObject(displayPrefs().getAll()))
                .put("customLibrary",new JSONArray(prefs.getString("customLibrary","[]")));
            for(String key:new String[]{FAVORITE_ITEMS,FAVORITE_CREATURES})
                backup.put(key,new JSONArray(prefs.getStringSet(key,java.util.Collections.emptySet())));
            byte[] data=backup.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
            if(data.length>BACKUP_LIMIT)throw new IOException();
            try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){
                if(out==null)throw new IOException();
                out.write(data);
            }
            return "В копии сохранены персонажи ("+copy.length()+"), изображения, избранное, свои материалы и настройки.";
        },false);
    }
    private void importCharacters(Uri uri){
        LinearLayout wrap=column();Dialog dialog=panelDialog("Восстановить копию?",wrap);
        wrap.addView(text("Новые персонажи, избранное и свои материалы добавятся к текущим. Персонажи с тем же ID и материалы с тем же названием сохранятся без изменений. Настройки оформления заменятся, если они есть в файле.",14,TEXT,false));
        space(wrap,10);
        wrap.addView(button("Восстановить",()->{dialog.dismiss();backupTask(()->restoreBackup(uri),true);},true));
        space(wrap,6);wrap.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);
    }
    private String restoreBackup(Uri uri)throws Exception{
        JSONObject backup=new JSONObject(new String(readLimited(getContentResolver().openInputStream(uri),BACKUP_LIMIT),java.nio.charset.StandardCharsets.UTF_8));
        int version=backup.getInt("version");
        if(!"tavern-characters".equals(backup.optString("format"))||(version!=1&&version!=2))throw new IOException();
        SharedPreferences prefs=store();
        SharedPreferences.Editor edit=prefs.edit(),display=displayPrefs().edit();
        JSONArray merged=new JSONArray(prefs.getString("characters","[]")),list=backup.getJSONArray("characters");
        java.util.Set<String> ids=new java.util.HashSet<>();
        for(int i=0;i<merged.length();i++)ids.add(merged.getJSONObject(i).getString("id"));
        int added=0;
        if(version==2){
            JSONObject appearance=backup.getJSONObject("appearance");
            display.clear();
            for(String key:new String[]{"text","density","first","hidden"})if(appearance.has(key))display.putInt(key,appearance.getInt(key));
            for(String key:new String[]{"metrics","tabs"})if(appearance.has(key))display.putString(key,appearance.getString(key));
            edit.putInt("theme",backup.getInt("theme"));
            for(String key:new String[]{FAVORITE_ITEMS,FAVORITE_CREATURES}){
                java.util.Set<String> names=new java.util.HashSet<>(prefs.getStringSet(key,java.util.Collections.emptySet()));
                JSONArray values=backup.getJSONArray(key);
                for(int i=0;i<values.length();i++)names.add(values.getString(i));
                edit.putStringSet(key,names);
            }
            JSONArray custom=new JSONArray(prefs.getString("customLibrary","[]")),incoming=backup.getJSONArray("customLibrary");
            java.util.Set<String> keys=new java.util.HashSet<>();
            for(JSONArray source:new JSONArray[]{custom,incoming})for(int i=0;i<source.length();i++){
                JSONObject row=source.getJSONObject(i);
                String key=row.getInt("customKind")+"/"+ReferenceBook.key(row.getString("name"));
                if(keys.add(key)&&source==incoming)custom.put(row);
            }
            edit.putString("customLibrary",custom.toString());
        }
        java.util.List<File> created=new java.util.ArrayList<>();
        try{
            for(int i=0;i<list.length();i++){
                JSONObject p=list.getJSONObject(i);
                String id=p.getString("id");
                if(id.isEmpty()||!ids.add(id))continue;
                if(!p.has("name")||!p.has("class"))throw new IOException();
                String encoded=p.optString("imageBase64");p.remove("imageBase64");p.put("image","");
                if(!encoded.isEmpty()){
                    byte[] data=android.util.Base64.decode(encoded,android.util.Base64.DEFAULT);
                    if(data.length>10*1024*1024)throw new IOException();
                    File image=new File(getFilesDir(),UUID.randomUUID()+".img");created.add(image);
                    try(FileOutputStream file=new FileOutputStream(image)){file.write(data);}
                    p.put("image",image.getAbsolutePath());
                }
                merged.put(p);added++;
            }
            if(!edit.putString("characters",merged.toString()).commit())throw new IOException();
        }catch(Exception e){for(File image:created)image.delete();throw e;}
        if(version==2)display.apply();
        return "Копия восстановлена. Добавлено персонажей: "+added;
    }

    private int updateCheckId;
    private final android.os.Handler updateHandler=new android.os.Handler(android.os.Looper.getMainLooper());
    private boolean foreground,watching,awaitPermission;
    private Dialog updatePanel;
    private AppUpdate readyUpdate;
    private Runnable pendingUpdateUi;

    @Override protected void onResume(){
        super.onResume();
        foreground=true;
        if(pendingUpdateUi!=null){
            Runnable next=pendingUpdateUi;pendingUpdateUi=null;next.run();
        }else if(awaitPermission){
            awaitPermission=false;
            if(readyUpdate!=null&&getPackageManager().canRequestPackageInstalls())installUpdate(readyUpdate);
        }else if(!watching&&readyUpdate==null&&AppUpdate.id(this)>=0)watchUpdate(false,false);
    }
    @Override protected void onPause(){foreground=false;super.onPause();}
    private void updateUi(int id,Runnable action){
        if(id!=updateCheckId||isFinishing()||isDestroyed())return;
        if(foreground)action.run();else pendingUpdateUi=action;
    }
    private int resetUpdateUi(){
        updateCheckId++;
        updateHandler.removeCallbacksAndMessages(null);
        pendingUpdateUi=null;
        if(updatePanel!=null)updatePanel.dismiss();
        updatePanel=null;watching=false;readyUpdate=null;
        return updateCheckId;
    }
    private void checkForUpdates(boolean manual){
        if(AppUpdate.id(this)>=0||watching){
            if(manual)watchUpdate(true,false);
            return;
        }
        int id=resetUpdateUi();
        if(manual)Toast.makeText(this,"Проверяем обновления…",Toast.LENGTH_SHORT).show();
        updateHandler.postDelayed(()->{
            if(id!=updateCheckId)return;
            int timeout=++updateCheckId;
            if(manual)updateUi(timeout,()->showInfo("Обновление","Проверка заняла больше 10 секунд. Попробуйте позже."));
        },10000);
        new Thread(()->{
            try{
                AppUpdate u=AppUpdate.latest();
                String current=AppUpdate.installed(this);
                updateHandler.post(()->{
                    if(id!=updateCheckId)return;
                    updateHandler.removeCallbacksAndMessages(null);
                    updateUi(id,()->{
                        if(!UpdateRules.newer(u.tag,current)){
                            if(manual)showInfo("Обновление","Установлена актуальная версия "+current+".");
                        }else if(manual||!u.tag.equals(AppUpdate.prefs(this).getString("skipped","")))offerUpdate(u,current);
                    });
                });
            }catch(Exception e){
                updateHandler.post(()->{
                    if(id!=updateCheckId)return;
                    updateHandler.removeCallbacksAndMessages(null);
                    if(manual)updateUi(id,()->showInfo("Обновление","Не удалось проверить обновления. Проверьте подключение и повторите попытку."));
                });
            }
        },"update-check").start();
    }
    private String megabytes(long bytes){return String.format(java.util.Locale.getDefault(),"%.1f МБ",bytes/1048576.0);}
    private void offerUpdate(AppUpdate u,String current){
        LinearLayout box=column();
        Dialog d=panelDialog("Доступно обновление",box);
        updatePanel=d;
        box.addView(text(current+"  →  "+u.tag+"   ·   "+megabytes(u.size),15,GOLD,true));
        if(!u.notes.isEmpty()){
            space(box,10);
            TextView notes=text(u.notes,14,TEXT,false);
            notes.setMaxHeight(dp(190));
            notes.setMovementMethod(android.text.method.ScrollingMovementMethod.getInstance());
            box.addView(notes);
        }
        space(box,12);
        box.addView(button("Скачать обновление",()->{
            AppUpdate.IO.execute(()->{
                try{u.begin(getApplicationContext());}catch(Exception ignored){}
            });
            watchUpdate(true,true);
        },true));
        space(box,6);
        box.addView(button("Позже",d::dismiss,false));
        space(box,6);
        box.addView(button("Пропустить эту версию",()->{
            AppUpdate.prefs(this).edit().putString("skipped",u.tag).apply();d.dismiss();
        },false));
        showDialog(d);
    }
    private void discardUpdate(){
        resetUpdateUi();
        android.content.Context c=getApplicationContext();
        AppUpdate.IO.execute(()->AppUpdate.clean(c,AppUpdate.id(c)));
    }
    private void watchUpdate(boolean visible,boolean starting){
        int id=resetUpdateUi();
        watching=true;
        LinearLayout box=column();
        Dialog d=panelDialog("Загрузка обновления",box);
        updatePanel=d;
        TextView status=text(starting?"Начинаем загрузку…":"Проверяем файл…",14,TEXT,true);
        box.addView(status);space(box,10);
        View track=new View(this);
        track.setBackground(shape(HEADER,4));
        android.graphics.drawable.ClipDrawable bar=new android.graphics.drawable.ClipDrawable(
                shape(GOLD,4),Gravity.LEFT,android.graphics.drawable.ClipDrawable.HORIZONTAL);
        track.setForeground(bar);
        box.addView(track,new LinearLayout.LayoutParams(-1,dp(8)));
        space(box,14);
        box.addView(button("Свернуть",d::dismiss,true));space(box,6);
        box.addView(button("Отменить загрузку",this::discardUpdate,false));
        if(visible)showDialog(d);
        pollUpdate(id,status,bar);
    }
    private void pollUpdate(int id,TextView status,android.graphics.drawable.ClipDrawable bar){
        if(id!=updateCheckId)return;
        if(!foreground){pendingUpdateUi=()->pollUpdate(id,status,bar);return;}
        android.content.Context c=getApplicationContext();
        AppUpdate.IO.execute(()->{
            long job=AppUpdate.id(c);
            boolean verifying=false;
            try{
                AppUpdate u=AppUpdate.pending(c);
                if(!UpdateRules.newer(u.tag,AppUpdate.installed(c))){
                    AppUpdate.clean(c,job);
                    updateHandler.post(()->updateUi(id,()->{resetUpdateUi();checkForUpdates(false);}));
                    return;
                }
                AppUpdate.Progress p=AppUpdate.progress(c,job);
                updateHandler.post(()->updateUi(id,()->{
                    int percent=(int)Math.min(100,p.bytes*100/u.size);
                    bar.setLevel(percent*100);
                    status.setText(p.complete?"Проверяем файл и подпись…":
                        (p.paused?"Ожидание сети · ":"")+percent+"%   ·   "+megabytes(p.bytes)+" / "+megabytes(u.size));
                    if(!p.complete)updateHandler.postDelayed(()->pollUpdate(id,status,bar),400);
                }));
                if(p.complete){
                    verifying=true;
                    u.verify(c,job);
                    updateHandler.post(()->updateUi(id,()->showReadyUpdate(u)));
                }
            }catch(Exception error){
                AppUpdate.clean(c,job);
                String message=verifying?"Не удалось подтвердить целостность и подпись APK. Файл удалён.":
                    "Загрузка прервана. Проверьте подключение и свободное место, затем повторите попытку в настройках.";
                updateHandler.post(()->updateUi(id,()->{resetUpdateUi();showInfo("Обновление",message);}));
            }
        });
    }
    private void showReadyUpdate(AppUpdate u){
        resetUpdateUi();
        readyUpdate=u;
        LinearLayout box=column();
        Dialog d=panelDialog("Обновление "+u.tag,box);
        updatePanel=d;
        box.addView(text("Файл и подпись проверены. Подтвердите обновление в окне Android.",14,TEXT,false));
        if(!getPackageManager().canRequestPackageInstalls()){
            space(box,8);
            box.addView(text("При первой установке разрешите этому приложению устанавливать APK и вернитесь назад.",14,MUTED,false));
        }
        space(box,12);
        box.addView(button("Установить",()->installUpdate(u),true));space(box,6);
        box.addView(button("Позже",d::dismiss,false));space(box,6);
        box.addView(button("Удалить файл",this::discardUpdate,false));
        showDialog(d);
    }
    private void installUpdate(AppUpdate u){
        try{
            if(!getPackageManager().canRequestPackageInstalls()){
                awaitPermission=true;
                startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())));
            }else if(UpdateProvider.file(this).length()!=u.size)watchUpdate(true,false);
            else startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(UpdateProvider.uri(this),UpdateProvider.MIME)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
        }catch(Exception e){
            awaitPermission=false;
            showInfo("Обновление","Не удалось открыть установщик. Проверьте разрешение на установку приложений из этого источника.");
        }
    }

    private void chooseLssImport(){Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);intent.addCategory(Intent.CATEGORY_OPENABLE);intent.setType("application/json");intent.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/json","text/plain"});try{startActivityForResult(intent,46);}catch(Exception e){showInfo("Импорт","Не удалось открыть выбор файла.");}}
    private void importLssCharacter(Uri uri){LinearLayout content=column();content.addView(text("Читаем файл персонажа…",14,TEXT,false));Dialog progress=panelDialog("Импорт",content);progress.setCancelable(false);showDialog(progress);new Thread(()->{try(InputStream in=getContentResolver().openInputStream(uri);ByteArrayOutputStream out=new ByteArrayOutputStream()){if(in==null)throw new IOException();byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(out.size()+n>10*1024*1024)throw new IOException("Файл слишком большой.");out.write(b,0,n);}String json=out.toString("UTF-8").replaceFirst("^\\uFEFF","");JSONObject source=new JSONObject(json);JSONArray catalog=readAsset("spells_ru.json"),index=readAsset("lss_spell_index.json");JSONObject imported=LssImporter.convert(source,catalog,index);runOnUiThread(()->{if(isFinishing()||isDestroyed())return;progress.dismiss();characters.put(imported);save();current=imported;sheet();JSONArray spells=imported.optJSONArray("spells");int missing=0;if(spells!=null)for(int j=0;j<spells.length();j++)if(spells.optJSONObject(j).optBoolean("unresolved"))missing++;showInfo("Персонаж импортирован",missing>0?"Импортирован "+imported.optString("name")+". Не найдены в справочнике: "+missing+" заклинаний; их исходные данные сохранены в листе.":"Импортирован "+imported.optString("name")+". Проверьте характеристики и особенности персонажа.");});}catch(Exception e){String message=e.getMessage();runOnUiThread(()->{if(isFinishing()||isDestroyed())return;progress.dismiss();showInfo("Не удалось импортировать",message!=null&&message.startsWith("Поддерживается")?message:"Проверьте, что это JSON персонажа Long Story Short с именем, классом и данными листа.");});}},"lss-import").start();}
    // IDs are stable page keys. Visual order also drives swipe direction.
    private static final String[] TAB_NAMES={"Персонаж","Магия","Справочник","Снаряжение","Бестиарий"};
    private static final String[] SHEET_NAMES={"Навыки","Атаки","Умения","Вещи","Профиль"};
    private static final String[] METRICS={"Класс доспеха","Скорость","Владение","Инициатива","Хиты","Состояния","Вдохновение"};
    private static final String[] SPACING={"Компактный","Стандартный","Крупный"};
    private final int[] navOrder={2,1,0,3,4},metricOrder={0,1,2,3,4,5};
    private int densityMode=1,textPercent=100,firstSheet=0,hiddenMetrics=0;
    private SharedPreferences displayPrefs(){return getSharedPreferences("appearance",MODE_PRIVATE);}

    @Override protected void attachBaseContext(Context base){
        super.attachBaseContext(base);
        SharedPreferences pref=base.getSharedPreferences("appearance",MODE_PRIVATE);
        textPercent=Math.max(85,Math.min(130,pref.getInt("text",100)));
        if(textPercent!=100){
            android.content.res.Configuration config=new android.content.res.Configuration();
            config.fontScale=base.getResources().getConfiguration().fontScale*textPercent/100f;
            applyOverrideConfiguration(config);
        }
    }

    private void readDisplay(){
        SharedPreferences pref=displayPrefs();
        densityMode=Math.max(0,Math.min(2,pref.getInt("density",1)));
        firstSheet=Math.max(0,Math.min(4,pref.getInt("first",0)));
        hiddenMetrics=pref.getInt("hidden",0);
        restoreOrder(navOrder,pref.getString("tabs",""));
        restoreOrder(metricOrder,pref.getString("metrics",""));
    }

    private void restoreOrder(int[] order,String code){
        if(code.length()!=order.length)return;
        for(int i=0;i<order.length;i++)if(code.indexOf('0'+i)<0)return;
        for(int i=0;i<order.length;i++)order[i]=code.charAt(i)-'0';
    }
    private String orderCode(int[] order){
        StringBuilder out=new StringBuilder();
        for(int v:order)out.append(v);
        return out.toString();
    }
    private int spacing(int size){
        return dp(Math.round(size*(densityMode==0?.68f:densityMode==2?1.32f:1f)));
    }
    private LinearLayout settingsList(LinearLayout wrapper){
        LinearLayout items=column();
        ScrollView scroll=new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(items);
        wrapper.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        return items;
    }
    private void settingActions(LinearLayout wrapper,Dialog d,Runnable save){
        space(wrapper,10);
        LinearLayout line=new LinearLayout(this);
        line.addView(button("Отмена",d::dismiss,false),new LinearLayout.LayoutParams(0,-2,1));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
        lp.leftMargin=dp(8);
        line.addView(button("Применить",()->{d.dismiss();save.run();},true),lp);
        wrapper.addView(line);
    }
    private SeekBar slider(LinearLayout box,String title,int max,int value,java.util.function.IntConsumer onChange){
        SeekBar bar=new SeekBar(this);
        bar.setContentDescription(title);
        bar.setMax(max);bar.setProgress(value);
        GradientDrawable track=shape(HEADER,3);
        android.graphics.drawable.ClipDrawable fill=new android.graphics.drawable.ClipDrawable(
            shape(GOLD,3),Gravity.START,android.graphics.drawable.ClipDrawable.HORIZONTAL);
        android.graphics.drawable.LayerDrawable layers=new android.graphics.drawable.LayerDrawable(
            new android.graphics.drawable.Drawable[]{track,fill});
        layers.setId(0,android.R.id.background);layers.setId(1,android.R.id.progress);
        layers.setLayerHeight(0,dp(5));layers.setLayerHeight(1,dp(5));
        layers.setLayerGravity(0,Gravity.CENTER_VERTICAL|Gravity.FILL_HORIZONTAL);
        layers.setLayerGravity(1,Gravity.CENTER_VERTICAL|Gravity.FILL_HORIZONTAL);
        bar.setProgressDrawable(layers);
        GradientDrawable thumb=shape(GOLD,12);
        thumb.setSize(dp(22),dp(22));thumb.setStroke(dp(3),PANEL);
        bar.setThumb(thumb);bar.setThumbOffset(dp(11));bar.setSplitTrack(false);
        bar.setPadding(dp(13),0,dp(13),0);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int n,boolean user){onChange.accept(n);}
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){}
        });
        box.addView(bar,new LinearLayout.LayoutParams(-1,dp(46)));
        return bar;
    }
    private void displaySettings(){
        LinearLayout wrap=column(),box=settingsList(wrap);
        Dialog dialog=panelDialog("Текст и плотность",wrap);
        TextView sample=text("Магическая рука",18,TEXT,true);
        TextView example=text("В воздухе появляется призрачная рука.",14,MUTED,false);
        LinearLayout preview=column();
        preview.setBackground(shape(HEADER,10));
        // Reserve the largest sample height so the slider stays under the finger.
        preview.setGravity(Gravity.CENTER_VERTICAL);
        preview.setMinimumHeight(dp(68)+Math.round(android.util.TypedValue.applyDimension(
            android.util.TypedValue.COMPLEX_UNIT_SP,82f*100/textPercent,getResources().getDisplayMetrics())));
        preview.addView(sample);preview.addView(example);
        box.addView(preview);space(box,14);
        TextView size=text("",14,GOLD,true),mode=text("",14,GOLD,true);
        int[] values={textPercent,densityMode};
        Runnable refresh=()->{
            size.setText("Размер текста  ·  "+values[0]+"%");
            mode.setText("Плотность  ·  "+SPACING[values[1]]);
            sample.setTextSize(18f*values[0]/textPercent);
            example.setTextSize(14f*values[0]/textPercent);
            int pad=dp(9+values[1]*5);
            preview.setPadding(dp(12),pad,dp(12),pad);
            example.setPadding(0,pad/2,0,0);
        };
        box.addView(size);
        SeekBar font=slider(box,"Размер текста",9,(textPercent-85)/5,n->{values[0]=85+n*5;refresh.run();});
        box.addView(mode);
        SeekBar density=slider(box,"Плотность интерфейса",2,densityMode,n->{values[1]=n;refresh.run();});
        refresh.run();
        box.addView(button("По умолчанию",()->{font.setProgress(3);density.setProgress(1);},false));
        settingActions(wrap,dialog,()->{
            if(values[0]==textPercent&&values[1]==densityMode)return;
            displayPrefs().edit().putInt("text",values[0]).putInt("density",values[1]).apply();
            recreate();
        });
        showDialog(dialog);
    }

    private void orderRows(LinearLayout box,String[] names,int[] order,int[] hidden){
        box.removeAllViews();
        for(int pos=0;pos<order.length;pos++){
            int at=pos,key=order[pos];
            LinearLayout row=new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);row.setBaselineAligned(false);
            if(hidden!=null)row.addView(metricToggle(key,hidden),new LinearLayout.LayoutParams(dp(42),dp(46)));
            row.addView(text(names[key],14,TEXT,true),new LinearLayout.LayoutParams(0,-2,1));
            for(int step:new int[]{-1,1}){
                int to=at+step;
                TextView arrow=button(step<0?"↑":"↓",()->{
                    order[at]=order[to];order[to]=key;
                    orderRows(box,names,order,hidden);
                    box.getChildAt(to).setAlpha(.45f);
                    box.getChildAt(to).animate().alpha(1).setDuration(180).start();
                },false);
                arrow.setTextSize(19);
                arrow.setContentDescription(names[key]+(step<0?" выше":" ниже"));
                if(to<0||to>=order.length){arrow.setEnabled(false);arrow.setAlpha(.25f);}
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(44),dp(46));
                lp.leftMargin=dp(4);row.addView(arrow,lp);
            }
            box.addView(row);space(box,5);
        }
    }
    private TextView metricToggle(int key,int[] hidden){
        TextView mark=text("",20,GOLD,true);
        mark.setGravity(Gravity.CENTER);
        Runnable draw=()->{
            boolean visible=(hidden[0]&(1<<key))==0;
            mark.setText(visible?"●":"○");mark.setTextColor(visible?GOLD:MUTED);
            mark.setContentDescription(METRICS[key]+(visible?", показано":", скрыто"));
        };
        draw.run();
        mark.setOnClickListener(v->{hidden[0]^=1<<key;draw.run();});
        return mark;
    }
    private void orderSettings(boolean sheetOptions){
        LinearLayout wrap=column(),box=settingsList(wrap),rows=column();
        Dialog dialog=panelDialog(sheetOptions?"Лист персонажа":"Порядок вкладок",wrap);
        int[] order=(sheetOptions?metricOrder:navOrder).clone(),hidden={hiddenMetrics},first={firstSheet};
        String[] names=sheetOptions?METRICS:TAB_NAMES;
        LinearLayout pages=column();
        Runnable pageChoices=()->{
            pages.removeAllViews();
            for(int i=0;i<SHEET_NAMES.length;i++){
                int pageIndex=i;
                TextView page=button(SHEET_NAMES[i],()->{
                    first[0]=pageIndex;
                    for(int j=0;j<pages.getChildCount();j++){
                        View other=pages.getChildAt(j);
                        other.setSelected(j==pageIndex);
                        other.setBackground(shape(j==pageIndex?PRIMARY:PANEL,6));
                    }
                },false);
                page.setSelected(first[0]==i);
                page.setBackground(shape(first[0]==i?PRIMARY:PANEL,6));
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(4);
                pages.addView(page,lp);
            }
        };
        LinearLayout inspiration=new LinearLayout(this);
        Runnable draw=()->{
            orderRows(rows,names,order,sheetOptions?hidden:null);
            if(sheetOptions){
                inspiration.removeAllViews();
                inspiration.addView(metricToggle(6,hidden),new LinearLayout.LayoutParams(dp(42),dp(46)));
                inspiration.addView(text(METRICS[6],14,TEXT,true));
                pageChoices.run();
            }
        };
        box.addView(text(sheetOptions?"Кружок скрывает или возвращает показатель. Стрелки меняют порядок для всех персонажей.":"Сверху вниз — порядок кнопок слева направо. Свайпы следуют за кнопками.",13,MUTED,false));
        space(box,10);box.addView(rows);
        if(sheetOptions){
            inspiration.setGravity(Gravity.CENTER_VERTICAL);box.addView(inspiration);
            space(box,10);box.addView(text("СТАРТОВЫЙ РАЗДЕЛ",12,GOLD,true));space(box,6);box.addView(pages);
        }
        draw.run();space(box,8);
        box.addView(button("По умолчанию",()->{
            int[] defaults=sheetOptions?new int[]{0,1,2,3,4,5}:new int[]{2,1,0,3,4};
            System.arraycopy(defaults,0,order,0,order.length);
            hidden[0]=0;first[0]=0;draw.run();
        },false));
        settingActions(wrap,dialog,()->{
            SharedPreferences.Editor edit=displayPrefs().edit();
            if(sheetOptions){
                edit.putInt("first",first[0]).putInt("hidden",hidden[0]).putString("metrics",orderCode(order));
                sheetPage=first[0];
            }else edit.putString("tabs",orderCode(order));
            edit.apply();recreate();
        });
        showDialog(dialog);
    }



    private int tabPosition(int tab){
        for(int i=0;i<navOrder.length;i++)if(navOrder[i]==tab)return i;
        return -1;
    }

    private LinearLayout tabTile(String title,int drawable,boolean active,boolean hero,boolean compact){
        boolean sideways=lowWide()&&!compact;
        int ink=active?TEXT:hero?GOLD:MUTED;
        LinearLayout tile=column();
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(1),dp(3),dp(1),dp(2));
        tile.setContentDescription(title);
        tile.setSelected(active);
        tile.setFocusable(true);
        GradientDrawable background=shape(active?PRIMARY:PANEL,hero?10:6);
        if(hero)background.setStroke(dp(active?2:1),GOLD);
        tile.setBackground(background);
        int size=sideways?(hero?25:20):compact?21:hero?29:active?25:22;
        ImageView icon=new ImageView(this);
        icon.setImageResource(drawable);
        icon.setColorFilter(active&&paper()?GOLD:ink);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        if(hero&&!sideways){
            LinearLayout emblem=new LinearLayout(this);
            emblem.setGravity(Gravity.CENTER);
            for(int i=0;i<3;i++){
                if(i==1)emblem.addView(icon,new LinearLayout.LayoutParams(dp(size),dp(size)));
                else{
                    View jewel=new View(this);
                    jewel.setBackgroundColor(GOLD);
                    jewel.setRotation(45);
                    LinearLayout.LayoutParams jp=new LinearLayout.LayoutParams(dp(4),dp(4));
                    jp.setMargins(dp(4),0,dp(4),0);
                    emblem.addView(jewel,jp);
                }
            }
            tile.addView(emblem,new LinearLayout.LayoutParams(-2,-2));
        }else tile.addView(icon,new LinearLayout.LayoutParams(dp(size),dp(size)));
        if(!sideways)space(tile,compact?2:3);
        TextView label=text(title,11,ink,active);
        label.setGravity(Gravity.CENTER);
        label.setSingleLine(true);
        label.setHorizontallyScrolling(false);
        label.setTypeface(bookTheme()?(active?bookFonts().labelBold:bookFonts().label):Typeface.create("sans-serif",active?Typeface.BOLD:Typeface.NORMAL));
        fitAction(label,compact||active?11:10);
        label.setIncludeFontPadding(false);
        label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        if(sideways){
            tile.setOrientation(LinearLayout.HORIZONTAL);
            tile.setBaselineAligned(false);
            tile.setPadding(dp(4),0,dp(4),0);
            LinearLayout.LayoutParams caption=new LinearLayout.LayoutParams(0,-1,1);
            caption.leftMargin=dp(3);
            tile.addView(label,caption);
        }else tile.addView(label,new LinearLayout.LayoutParams(-1,dp(16)));
        if(!compact&&!sideways){
            space(tile,2);
            View indicator=new View(this);
            indicator.setBackground(shape(active?GOLD:0x00000000,2));
            tile.addView(indicator,new LinearLayout.LayoutParams(dp(22),dp(3)));
        }
        pressAnimation(tile);
        return tile;
    }

    // Only the ten small navigation tiles are reusable. Detach them on every page change
    // so they cannot retain an old scroll container or character sheet.
    private final LinearLayout[] tabTiles=new LinearLayout[10];
    private int tileTheme=-1,tileDensity=-1,tileText=-1;
    private boolean catalogsStarted;
    private JSONArray beastIndex;

    private void warmCatalogs(){
        if(catalogsStarted)return;
        catalogsStarted=true;
        boolean spells=spellData==null,items=equipmentData==null,monsters=allBeasts==null;
        new Thread(()->{
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
            JSONArray magic=spells?readAsset("spells_ru.json"):null;
            JSONArray equipment=items?readAsset("equipment.json"):null;
            JSONArray index=monsters?readAsset("bestiary/index.json"):null;
            runOnUiThread(()->{
                if(isDestroyed()||isFinishing())return;
                if(spellData==null&&magic!=null&&magic.length()>0)spellData=includeCustom(magic,0);
                if(equipmentData==null&&equipment!=null&&equipment.length()>0)equipmentData=includeCustom(equipment,1);
                if(allBeasts==null&&index!=null&&index.length()>0)beastIndex=index;
            });
        },"handbook-data").start();
    }

    private void nav(){
        warmCatalogs();
        if(tileTheme!=selectedTheme||tileDensity!=densityMode||tileText!=textPercent){
            java.util.Arrays.fill(tabTiles,null);
            tileTheme=selectedTheme;tileDensity=densityMode;tileText=textPercent;
        }
        tabsVisible=true;
        navigation=new LinearLayout(this);
        navigation.setBaselineAligned(false);navigation.setGravity(Gravity.BOTTOM);
        navigation.setPadding(0,dp(6),0,0);
        String[] labels=TAB_NAMES;
        int[] icons={R.drawable.ic_nav_hero,R.drawable.ic_nav_magic,R.drawable.ic_nav_book,R.drawable.ic_nav_arms,R.drawable.ic_nav_beast};
        for(int tab:navOrder){
            boolean active=tab==selectedTab,hero=tab==0;
            int slot=tab*2+(active?1:0);
            LinearLayout tile=tabTiles[slot];
            if(tile==null){
                tile=tabTile(labels[tab],icons[tab],active,hero,false);
                tabTiles[slot]=tile;
                tile.setOnClickListener(v->goTab(tab));
            }else{
                tile.animate().cancel();tile.clearAnimation();
                tile.setScaleX(1f);tile.setScaleY(1f);tile.setAlpha(1f);
            }
            int height=hero?(active?71:67):(active?63:56);if(lowWide())height=hero?48:44;else if(shortWindow())height-=4;
            LinearLayout.LayoutParams item=new LinearLayout.LayoutParams(0,dp(height),hero?1.08f:(tab==1||tab==4)?.90f:1.06f);
            item.setMargins(dp(2),0,dp(2),0);
            navigation.addView(tile,item);
            if(active&&animateTab){
                tile.setScaleX(.88f);tile.setScaleY(.88f);tile.setAlpha(.6f);
                tile.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(240)
                        .setInterpolator(new android.view.animation.OvershootInterpolator()).start();
            }
        }
        root.addView(navigation);
        animateTab=false;
    }
    // Only keep the navigation state. Rebuild content from the current character on return.
    private final java.util.Map<String,Integer> pageOffsets=new java.util.HashMap<>();
    private final java.util.Map<String,Boolean> guideFolds=new java.util.HashMap<>();
    private final java.util.Set<String> collapsedSearchRules=new java.util.HashSet<>();
    private final String[] spellQueries={"",""};
    private final boolean[] spellSearchOpen=new boolean[2];
    private boolean guideVisited;

    private void resetPages(){
        beasts=allBeasts=savedBeasts=null;
        magicGear=false;itemsVisited=false;savedItemsOnly=false;
        gear=new MagicGear();otherGear=new MagicGear();otherGear.group=0;
        stateQuery=itemQuery=otherItemQuery="";
        pageOffsets.clear();
        guideFolds.clear();
        guideVisited=false;
        sheetPage=firstSheet;
        expandedSheetSections.clear();
        expandedRuleSections.clear();
        collapsedSearchRules.clear();
        expandedEquipment.clear();
        openEquipmentSections.clear();
        collapsedEquipmentSearch.clear();
        rulesQuery=equipmentQuery=featQuery=spellQuery="";
        filterCharacterId="";
        mySpells=true;
        searchExpanded=false;
        java.util.Arrays.fill(spellQueries,"");
        java.util.Arrays.fill(spellSearchOpen,false);
    }

    private String pageKey(){
        switch(selectedTab){
            case 0:return "sheet/"+sheetPage;
            case 1:return mySpells?"magic/mine":"magic/all";
            case 2:return "guide/"+guideTab+"/"+(guideTab==0?guideClass:guideTab==1?guideRace:"");
            case 4:return favoritesOnly?"bestiary/saved":"bestiary/all";
            default:return !magicGear?"equipment":savedItemsOnly?"equipment/favorites":"equipment/magic";
        }
    }

    private void rememberPage(){
        if(!tabsVisible||selectedTab<0||body==null||!(body.getParent() instanceof ScrollView))return;
        ScrollView scroll=(ScrollView)body.getParent();
        if(scroll instanceof ThemedScrollView)pageOffsets.put(pageKey(),((ThemedScrollView)scroll).rememberedOffset());
        if(selectedTab==1){
            int index=mySpells?0:1;
            spellQueries[index]=spellQuery;
            spellSearchOpen[index]=searchExpanded;
        }
    }

    private void restorePage(){
        if(body!=null&&body.getParent() instanceof View&&((View)body.getParent()).getTranslationX()==0)revealChange((View)body.getParent());
        int y=pageOffsets.getOrDefault(pageKey(),0);
        if(y<=0)return;
        ((ThemedScrollView)body.getParent()).restorePosition(y);
    }

    private void switchSpellList(boolean mine){
        if(mine==mySpells){goTab(1);return;}
        rememberPage();
        mySpells=mine;
        spellQuery=spellQueries[mine?0:1];
        searchExpanded=spellSearchOpen[mine?0:1];
        spellCatalog();
        restorePage();
    }

    private void goTab(int n){
        if(n==selectedTab){
            if(body!=null&&body.getParent() instanceof ScrollView){
                ScrollView scroll=(ScrollView)body.getParent();
                ((ThemedScrollView)scroll).cancelRestore();
                scroll.smoothScrollTo(0,0);
            }
            return;
        }
        rememberPage();
        animateTab=true;
        slideDirection=tabPosition(n)>tabPosition(selectedTab)?1:-1;
        if(n==0)sheet();
        else if(n==2&&!guideVisited)enterGuide();
        else reference(n);
        restorePage();
    }
    @Override public boolean dispatchTouchEvent(MotionEvent event) { if(event.getActionMasked()==MotionEvent.ACTION_UP&&root!=null){lastTap=android.os.SystemClock.uptimeMillis();tapX=event.getX()/Math.max(1,root.getWidth());tapY=event.getY()/Math.max(1,root.getHeight());} if(tabsVisible && selectedTab>=0){ if(event.getActionMasked()==MotionEvent.ACTION_DOWN){downX=event.getX();downY=event.getY();filterGesture=false;android.graphics.Rect bounds=new android.graphics.Rect();for(HorizontalScrollView row:filterScrolls)if(row.getGlobalVisibleRect(bounds)&&bounds.contains((int)event.getRawX(),(int)event.getRawY())){filterGesture=true;break;}} else if(event.getActionMasked()==MotionEvent.ACTION_UP&&!filterGesture){ float dx=event.getX()-downX, dy=event.getY()-downY; if(Math.abs(dx)>dp(90)&&Math.abs(dx)>Math.abs(dy)*1.5f){ int next=tabPosition(selectedTab)+(dx<0?1:-1); if(next>=0&&next<navOrder.length){ goTab(navOrder[next]); return true; } } } } return super.dispatchTouchEvent(event); }
    private LinearLayout card(LinearLayout parent) { LinearLayout c=column(); int inset=dp(narrow()?9:15),vertical=spacing(narrow()?9:15);c.setPadding(inset,vertical,inset,vertical); c.setBackground(shape(PANEL,14)); parent.addView(c,new LinearLayout.LayoutParams(-1,-2)); space(parent,10); return c; }
    private void animateIn(View v,int delay) { v.setAlpha(0f); v.setTranslationY(dp(12)); v.animate().alpha(1f).translationY(0).setStartDelay(delay).setDuration(280).start(); }
    private void home() { resetPages();selectedTab=-1; start(getString(R.string.app_name)+"   /   D&D 2024", "Мои персонажи", "Ваши герои и их истории");
        LinearLayout bar=new LinearLayout(this); bar.setGravity(Gravity.CENTER_VERTICAL); bar.setPadding(dp(14),spacing(12),dp(14),spacing(12)); bar.setBackground(shape(HEADER,8)); TextView count=text("ПЕРСОНАЖИ  ·  "+characters.length(),11,TEXT,true); count.setLetterSpacing(.08f); bar.addView(count,new LinearLayout.LayoutParams(0,-2,1)); body.addView(bar); space(body,16);
        if(characters.length()==0) { LinearLayout c=card(body); c.addView(text("Ваши истории начинаются здесь",18,TEXT,true)); space(c,8); c.addView(text("Создайте персонажа или откройте справочник без него.",14,MUTED,false)); animateIn(c,30); }
        else { body.addView(text("ВЫБЕРИТЕ ПЕРСОНАЖА",11,GOLD,true));space(body,9);HorizontalScrollView carousel=new HorizontalScrollView(this);carousel.setHorizontalScrollBarEnabled(false);carousel.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);carousel.setFillViewport(false);LinearLayout cards=new LinearLayout(this);carousel.addView(cards);for(int i=0;i<characters.length();i++){JSONObject p=characters.optJSONObject(i);if(p==null)continue;LinearLayout c=column();c.setPadding(dp(14),spacing(14),dp(14),spacing(14));c.setBackground(shape(PANEL,10));LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(dp(narrow()?174:190),-2);params.setMargins(0,0,dp(10),0);cards.addView(c,params);String path=p.optString("image");if(!path.isEmpty()&&new File(path).exists()){ImageView portrait=new ImageView(this);portrait.setImageURI(Uri.fromFile(new File(path)));portrait.setScaleType(ImageView.ScaleType.CENTER_CROP);portrait.setBackground(shape(HEADER,6));c.addView(portrait,new LinearLayout.LayoutParams(-1,dp(shortWindow()?92:130)));}else{TextView avatar=text("✦",42,GOLD,true);avatar.setGravity(Gravity.CENTER);avatar.setBackground(shape(HEADER,6));c.addView(avatar,new LinearLayout.LayoutParams(-1,dp(shortWindow()?92:130)));}space(c,12);TextView name=text(p.optString("name"),18,TEXT,true);name.setMaxLines(2);name.setEllipsize(android.text.TextUtils.TruncateAt.END);if(name.getText().length()<=18&&name.getPaint().measureText(name.getText().toString())<=dp(narrow()?210:238))fitLabel(name,dp(narrow()?144:160));c.addView(name);space(c,5);TextView summary=text(p.optString("species")+"\n"+p.optString("class")+" · ур. "+p.optInt("level"),13,MUTED,false);c.addView(summary);c.setContentDescription("Выбрать персонажа "+p.optString("name"));c.setOnClickListener(v->{current=p;sheet();});pressAnimation(c);animateIn(c,Math.min(i*60,300));}body.addView(carousel);space(body,14); }
        TextView add=button("＋   Создать персонажа",()->create(),false); body.addView(add); animateIn(add,120); space(body,12); TextView importButton=button("Импорт персонажа из JSON",this::chooseLssImport,false);body.addView(importButton);space(body,12); TextView guest=button("Войти без персонажа  →",()->{current=null;mySpells=true;reference(1);},false); body.addView(guest); animateIn(guest,180); }
    private EditText field(LinearLayout parent,String label,String hint) { parent.addView(text(label,13,TEXT,true)); space(parent,6); EditText e=inputField(); e.setSingleLine(true); e.setTextColor(TEXT); e.setHintTextColor(MUTED); e.setHint(hint); e.setTextSize(15); e.setPadding(dp(12),spacing(8),dp(12),spacing(8)); e.setBackground(shape(PANEL,9)); parent.addView(e,new LinearLayout.LayoutParams(-1,dp(48))); space(parent,15); return e; }
    private void revealChange(View view){
        if(!android.animation.ValueAnimator.areAnimatorsEnabled())return;
        android.view.animation.AnimationSet set=new android.view.animation.AnimationSet(true);
        set.addAnimation(new android.view.animation.AlphaAnimation(.45f,1f));
        set.addAnimation(new android.view.animation.TranslateAnimation(0,0,dp(5),0));
        set.setDuration(190);
        set.setInterpolator(new android.view.animation.DecelerateInterpolator());
        view.startAnimation(set);
    }

    private void infoRow(LinearLayout parent,TextView main,String name,Runnable action){
        LinearLayout row=new LinearLayout(this);
        row.setBaselineAligned(false);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(main,new LinearLayout.LayoutParams(0,-2,1));
        TextView info=button("ⓘ",action,false);
        info.setTextSize(20);info.setTextColor(GOLD);info.setPadding(0,0,0,0);
        info.setContentDescription("Описание · "+name);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(46),dp(48));
        p.leftMargin=dp(6);
        row.addView(info,p);parent.addView(row);
    }

    private void backgroundDetails(int index,Choice choice,Dialog picker){
        String name=backgrounds[index];
        JSONObject rule=creationData("character_backgrounds_2024.json",name);
        if(rule==null){showInfo(name,backgroundNotes[index]);return;}
        LinearLayout panel=column(),details=column();
        ScrollView scroll=new ScrollView(this);scroll.addView(details);
        panel.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(368),getResources().getDisplayMetrics().heightPixels/2)));
        TextView intro=text(backgroundNotes[index],14,TEXT,true);
        sealOption(intro,name,false);details.addView(intro);
        java.util.List<String> stats=new java.util.ArrayList<>(),skills=new java.util.ArrayList<>();
        for(String key:jsonStrings(rule.optJSONArray("abilities")))stats.add(spellAbilityName(key));
        for(String key:jsonStrings(rule.optJSONArray("skills")))skills.add(creationSkillName(key));
        String[] titles={"Характеристики","Черта происхождения","Навыки","Инструменты","Стартовое снаряжение"};
        String[] values={android.text.TextUtils.join(", ",stats),rule.optString("feat"),android.text.TextUtils.join(", ",skills),
            rule.optString("tool"),rule.optString("equipment").replace("Выберите вариант А или Б: ","").replace("; или ","\n")};
        for(int i=0;i<titles.length;i++){
            space(details,10);details.addView(text(titles[i],12,GOLD,true));
            details.addView(text(values[i],14,TEXT,false));
        }
        Dialog dialog=panelDialog(name,panel);space(panel,10);
        if(choice!=null){
            panel.addView(button("Выбрать · "+name,()->{
                dialog.dismiss();if(picker!=null)picker.dismiss();
                choice.selected=index;choice.refresh();choice.listener.accept(index);
            },true));space(panel,6);
        }
        panel.addView(button("Закрыть",dialog::dismiss,false));showDialog(dialog);
    }

    private Choice backgroundPicker(LinearLayout parent){
        Choice choice=new Choice(parent,"Предыстория",backgrounds,true);
        infoRow(parent,choice.view,"предыстория",()->backgroundDetails(choice.selected,null,null));
        choice.view.setOnClickListener(v->{
            LinearLayout panel=column(),list=column();ScrollView scroll=new ScrollView(this);
            scroll.addView(list);panel.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(416),getResources().getDisplayMetrics().heightPixels/2)));
            Dialog dialog=panelDialog("Предыстория",panel);
            for(int i=0;i<backgrounds.length;i++){
                final int index=i;
                boolean active=i==choice.selected;
                String name=backgrounds[i];
                TextView option=button((active?"✓  ":"")+name,()->{
                    choice.selected=index;choice.refresh();dialog.dismiss();choice.listener.accept(index);
                },active);
                sealOption(option,name,active);
                infoRow(list,option,name,()->backgroundDetails(index,choice,dialog));space(list,6);
            }
            space(panel,8);panel.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);
        });
        return choice;
    }

    private class Choice { String[] items; int selected=0; java.util.function.IntConsumer listener; TextView view; Choice(LinearLayout parent,String label,String[] values){this(parent,label,values,false);}
        Choice(LinearLayout parent,String label,String[] values,boolean inline){items=values; parent.addView(text(label,13,TEXT,true)); space(parent,6); view=button("",this::open,false); view.setGravity(Gravity.CENTER_VERTICAL); if(!inline){parent.addView(view,new LinearLayout.LayoutParams(-1,dp(48)));space(parent,15);}refresh();} void refresh(){view.setText(items[selected]+"    ▾");view.setBackground(shape(PANEL,6));view.setPadding(dp(12),0,dp(12),0);sealOption(view,items[selected],false);if(view.isShown())revealChange(view);} void setItems(String[] values){items=values;selected=0;refresh();} Object getSelectedItem(){return items[selected];} int getSelectedItemPosition(){return selected;} void onChange(java.util.function.IntConsumer l){listener=l; l.accept(selected);} void open(){LinearLayout content=column(); ScrollView scroll=new ScrollView(MainActivity.this); LinearLayout options=column(); scroll.addView(options); content.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(items.length*56),dp(360)))); Dialog dialog=panelDialog("Выберите вариант",content); for(int i=0;i<items.length;i++){ final int index=i; TextView option=button((i==selected?"✓  ":"    ")+items[i],()->{selected=index;refresh();dialog.dismiss();if(listener!=null)listener.accept(index);},i==selected); option.setGravity(Gravity.CENTER_VERTICAL); sealOption(option,items[i],i==selected); options.addView(option); space(options,5); } space(content,10); content.addView(button("Отмена",dialog::dismiss,false)); showDialog(dialog); } }
    private Choice select(LinearLayout parent,String label,String[] items) { return new Choice(parent,label,items); }
    private String[] subclassOptions(String cls){if(subclassData==null)subclassData=readAsset("subclasses.json");for(int i=0;i<subclassData.length();i++){JSONObject group=subclassData.optJSONObject(i);if(group!=null&&cls.equals(group.optString("name"))){JSONArray arr=group.optJSONArray("subclasses");String[] options=new String[arr.length()+1];options[0]="Выберите подкласс";for(int j=0;j<arr.length();j++)options[j+1]=arr.optString(j);return options;}}return new String[]{"Выберите подкласс"};}
    private JSONArray subclassSpells(String subclass,int level){if(subclassSpellData==null)subclassSpellData=readAsset("subclass_spells.json");JSONArray result=new JSONArray();for(int i=0;i<subclassSpellData.length();i++){JSONObject group=subclassSpellData.optJSONObject(i);if(group==null||!group.optString("name").equalsIgnoreCase(subclass))continue;JSONObject levels=group.optJSONObject("levels");for(int n=3;n<=level;n++){JSONArray spells=levels.optJSONArray(String.valueOf(n));if(spells!=null)for(int j=0;j<spells.length();j++){JSONObject entry=new JSONObject();try{entry.put("name",spells.optString(j));entry.put("level",n);}catch(JSONException ignored){}result.put(entry);}}break;}return result;}
    private void create() { imagePath=""; start("Новый герой  /  D&D 2024","Создание персонажа","Основные сведения можно дополнить позже.");
        EditText name=field(body,"Имя персонажа","Например, Аэлла"); Choice cls=classChoice(body); Choice race=folkChoice(body); Choice background=backgroundPicker(body); TextView backgroundInfo=text("",13,MUTED,false); backgroundInfo.setPadding(dp(4),0,dp(4),dp(14)); body.addView(backgroundInfo); background.onChange(pos->{backgroundInfo.setText(backgroundNotes[pos]);if(backgroundInfo.isShown())revealChange(backgroundInfo);});
        String[] levels=new String[20]; for(int i=0;i<20;i++)levels[i]=String.valueOf(i+1); Choice level=select(body,"Уровень",levels); Choice subclass=select(body,"Подкласс",subclassOptions(cls.getSelectedItem().toString()));subclass.view.setEnabled(false);subclass.view.setAlpha(.45f);LinearLayout landGroup=column();body.addView(landGroup);Choice land=select(landGroup,"Тип земли после отдыха",new String[]{"Выберите тип земли","Засушливая","Полярная","Умеренная","Тропическая"});landGroup.setVisibility(View.GONE);TextView landNote=text("Тип земли выбирается после продолжительного отдыха.",12,MUTED,false);landGroup.addView(landNote);space(landGroup,12);
        cls.onChange(pos->{subclass.setItems(subclassOptions(cls.getSelectedItem().toString()));landGroup.setVisibility(View.GONE);});subclass.onChange(pos->landGroup.setVisibility(pos>0&&subclass.getSelectedItem().equals("Круг земли")?View.VISIBLE:View.GONE));level.onChange(pos->{subclass.view.setEnabled(pos>=2);subclass.view.setAlpha(pos>=2?1f:.45f);if(pos<2){subclass.selected=0;subclass.refresh();landGroup.setVisibility(View.GONE);}});
        imageLabel=button("+  Добавить изображение",()->{ Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT); intent.setType("image/*"); intent.addCategory(Intent.CATEGORY_OPENABLE); startActivityForResult(intent,42); },false); body.addView(imageLabel); space(body,16);
        final TextView[] next={null};next[0]=button("Далее: характеристики",()->{ String n=name.getText().toString().trim(); String bg=background.getSelectedItem().toString(); if(n.isEmpty()||(level.getSelectedItemPosition()>=2&&subclass.getSelectedItemPosition()==0)||(landGroup.getVisibility()==View.VISIBLE&&land.getSelectedItemPosition()==0)) { showInfo("Заполните поля","Укажите имя и подкласс для уровня 3+."); return; } try { JSONObject p=new JSONObject(); p.put("id",UUID.randomUUID().toString()); p.put("name",n); p.put("class",cls.getSelectedItem()); p.put("species",race.getSelectedItem()); p.put("background",bg); p.put("level",level.getSelectedItemPosition()+1); p.put("subclass",level.getSelectedItemPosition()>=2?subclass.getSelectedItem().toString():""); p.put("land",landGroup.getVisibility()==View.VISIBLE?land.getSelectedItem().toString():""); p.put("image",imagePath); p.put("features",new JSONArray()); p.put("spells",new JSONArray()); loadCreationChoices(p,next[0]); } catch(JSONException ex){ showInfo("Ошибка","Не удалось подготовить персонажа."); } },true);body.addView(next[0]); space(body,10); body.addView(button("Отмена",()->home(),false)); }
    private static final String[] CREATION_ABILITY_KEYS={"str","dex","con","int","wis","cha"};
    private static final String[] CREATION_ABILITY_NAMES={"Сила","Ловкость","Телосложение","Интеллект","Мудрость","Харизма"};
    private static final String[] CREATION_SKILL_KEYS={"acrobatics","animal handling","arcana","athletics","deception","history","insight","intimidation","investigation","medicine","nature","perception","performance","persuasion","religion","sleight of hand","stealth","survival"};
    private static final String[] CREATION_SKILL_NAMES={"Акробатика","Уход за животными","Тайная магия","Атлетика","Обман","История","Проницательность","Запугивание","Расследование","Медицина","Природа","Восприятие","Выступление","Убеждение","Религия","Ловкость рук","Скрытность","Выживание"};
    private JSONObject creationData(String asset,String name){JSONArray data=readAsset(asset);for(int i=0;i<data.length();i++){JSONObject item=data.optJSONObject(i);if(item!=null&&name.equals(item.optString("name")))return item;}return null;}
    private String[] jsonStrings(JSONArray values){if(values==null)return new String[0];String[] result=new String[values.length()];for(int i=0;i<values.length();i++)result[i]=values.optString(i);return result;}
    private String creationSkillName(String key){for(int i=0;i<CREATION_SKILL_KEYS.length;i++)if(CREATION_SKILL_KEYS[i].equals(key))return CREATION_SKILL_NAMES[i];return key;}
    private void loadCreationChoices(JSONObject draft,TextView next){
        next.setEnabled(false);next.setText("Подготавливаем правила…");
        new Thread(()->{
            JSONObject cls=creationData("character_classes_2024.json",draft.optString("class"));
            JSONArray speciesRules=readAsset("guide_species.json");
            JSONObject speciesEntry=StartingFeatures.find(speciesRules,draft.optString("species"));
            JSONObject background=creationData("character_backgrounds_2024.json",draft.optString("background"));
            JSONArray startingRules=readAsset("guide_classes.json");JSONArray originRules=readAsset("background_feats_simple_2024.json");
            java.util.ArrayList<JSONObject> startingSpells=new java.util.ArrayList<>();final JSONArray[] loadedCatalog={null};final JSONArray invocations="Колдун".equals(draft.optString("class"))?readAsset("warlock_invocations_2024.json"):new JSONArray();final java.util.ArrayList<JSONObject> tomeCantrips=new java.util.ArrayList<>(),tomeRituals=new java.util.ArrayList<>();String id=cls==null?"":cls.optString("id");
            if(draft.optInt("level",1)==1&&(id.equals("bard")||id.equals("sorcerer")||id.equals("ranger")||id.equals("paladin")||id.equals("cleric")||id.equals("druid")||id.equals("wizard")||id.equals("warlock"))){JSONArray catalog=readAsset("spells_ru.json");loadedCatalog[0]=catalog;for(int i=0;i<catalog.length();i++){JSONObject spell=catalog.optJSONObject(i);if(spell==null||spell.optInt("level",-1)>1||spell.optInt("level",-1)<0||((id.equals("ranger")&&spell.optString("name").equalsIgnoreCase("Метка охотника"))||(id.equals("druid")&&spell.optString("name").equalsIgnoreCase("Разговор с животными"))))continue;String[] classes=jsonStrings(spell.optJSONArray("classes"));if(id.equals("warlock")&&classes.length>0){if(spell.optInt("level",-1)==0)tomeCantrips.add(spell);else if(spell.optInt("level",-1)==1&&spell.optString("casting").toLowerCase(java.util.Locale.ROOT).contains("ритуал"))tomeRituals.add(spell);}for(String c:classes)if(c.equals(id)){startingSpells.add(spell);break;}}java.text.Collator collator=java.text.Collator.getInstance(new java.util.Locale("ru"));java.util.Collections.sort(startingSpells,(a,b)->collator.compare(a.optString("name"),b.optString("name")));java.util.Collections.sort(tomeCantrips,(a,b)->collator.compare(a.optString("name"),b.optString("name")));java.util.Collections.sort(tomeRituals,(a,b)->collator.compare(a.optString("name"),b.optString("name")));}
            runOnUiThread(()->{if(isFinishing()||isDestroyed()||!next.isAttachedToWindow())return;next.setEnabled(true);next.setText("Далее: характеристики");if(spellData==null&&loadedCatalog[0]!=null&&loadedCatalog[0].length()>0)spellData=loadedCatalog[0];guideRaces=speciesRules;creationAbilities(draft,cls,background,speciesEntry,startingRules,originRules,startingSpells,invocations,tomeCantrips,tomeRituals);});
        },"character-rules-loader").start();
    }
    private Runnable creationSpellPicker(LinearLayout parent,String label,java.util.List<JSONObject> spells,java.util.function.IntSupplier limit,java.util.LinkedHashSet<String> selected){return creationSpellPicker(parent,label,spells,limit,selected,null,null);}
    private Runnable creationSpellPicker(LinearLayout parent,String label,java.util.List<JSONObject> spells,java.util.function.IntSupplier limit,java.util.LinkedHashSet<String> selected,java.util.Set<String> allowed,Runnable onChange){
        TextView open=button("",()->{},false);
        TextView picked=text("",12,MUTED,false);
        Runnable refresh=()->{
            open.setText(label+" · "+selected.size()+" / "+limit.getAsInt()+"  ▾");
            picked.setText(android.text.TextUtils.join(", ",selected));
            picked.setVisibility(selected.isEmpty()?View.GONE:View.VISIBLE);
        };
        refresh.run();open.setOnClickListener(v->{
            if(allowed!=null&&allowed.isEmpty()){showInfo("Книга заклинаний","Сначала выберите заклинания для книги.");return;}
            LinearLayout content=column();TextView count=text("",12,MUTED,false);content.addView(count);space(content,6);
            EditText search=inputField();search.setTextColor(TEXT);search.setHintTextColor(MUTED);search.setTextSize(14);
            search.setHint("Название или уровень");search.setSingleLine(true);search.setBackground(shape(HEADER,6));
            search.setPadding(dp(9),0,dp(9),0);
            LinearLayout line=new LinearLayout(this);line.setBaselineAligned(false);
            line.addView(search,new LinearLayout.LayoutParams(0,dp(46),1));
            line.addView(searchClear(search,GOLD),new LinearLayout.LayoutParams(dp(42),dp(46)));
            content.addView(line);space(content,7);
            android.widget.ListView rows=new android.widget.ListView(this);
            rows.setDivider(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));rows.setDividerHeight(dp(4));
            rows.setSelector(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            content.addView(rows,new LinearLayout.LayoutParams(-1,Math.min(dp(325),Math.max(dp(116),getResources().getDisplayMetrics().heightPixels-dp(360)))));
            Dialog dialog=panelDialog(label,content);
            java.util.List<JSONObject> visible=new java.util.ArrayList<>();
            Runnable updateCount=()->count.setText("Выбрано · "+selected.size()+" / "+limit.getAsInt()+"     Найдено · "+visible.size());
            android.widget.BaseAdapter adapter=new android.widget.BaseAdapter(){
                public int getCount(){return visible.size();}
                public JSONObject getItem(int i){return visible.get(i);}
                public long getItemId(int i){return i;}
                public View getView(int i,View recycled,android.view.ViewGroup parent){
                    LinearLayout row=(LinearLayout)recycled;
                    if(row==null){
                        row=new LinearLayout(MainActivity.this);row.setGravity(Gravity.CENTER_VERTICAL);row.setBaselineAligned(false);
                        TextView option=button("",()->{},false);option.setGravity(Gravity.CENTER_VERTICAL);
                        row.addView(option,new LinearLayout.LayoutParams(0,-2,1));
                        row.addView(button("ⓘ",()->{},false),new LinearLayout.LayoutParams(dp(46),dp(48)));
                    }
                    JSONObject spell=getItem(i);
                    String name=spell.optString("name");
                    int level=spell.optInt("level");
                    TextView option=(TextView)row.getChildAt(0),info=(TextView)row.getChildAt(1);
                    option.clearAnimation();info.clearAnimation();
                    option.setText((level==0?"Заговор":level+" ур.")+" · "+name);
                    option.setBackground(shape(selected.contains(name)?PRIMARY:PANEL,6));
                    option.setOnClickListener(w->{
                        if(!selected.remove(name)){
                            if(selected.size()>=limit.getAsInt()){showInfo("Достигнут предел","Сначала уберите одно из выбранных заклинаний.");return;}
                            selected.add(name);
                        }
                        option.setBackground(shape(selected.contains(name)?PRIMARY:PANEL,6));
                        updateCount.run();refresh.run();if(onChange!=null)onChange.run();
                    });
                    info.setContentDescription("Описание заклинания "+name);
                    info.setOnClickListener(w->showLongInfo(name,spell.optString("metaRu")+"\n\n"+spell.optString("descriptionRu")));
                    return row;
                }
            };
            rows.setAdapter(adapter);
            Runnable filter=()->{
                String q=guideKey(search.getText().toString().trim());
                visible.clear();
                for(JSONObject spell:spells){
                    String name=spell.optString("name");
                    if(allowed!=null&&!allowed.contains(name))continue;
                    if(q.isEmpty()||guideKey(name).contains(q)||String.valueOf(spell.optInt("level")).equals(q))visible.add(spell);
                }
                adapter.notifyDataSetChanged();rows.setSelection(0);updateCount.run();
            };
            search.addTextChangedListener(new android.text.TextWatcher(){
                public void beforeTextChanged(CharSequence s,int a,int b,int c){}
                public void onTextChanged(CharSequence s,int a,int b,int c){filter.run();}
                public void afterTextChanged(android.text.Editable s){}
            });
            filter.run();
            space(content,8);content.addView(button("Готово",dialog::dismiss,true));showDialog(dialog);
        });
        open.setMinHeight(dp(48));parent.addView(open);parent.addView(picked);space(parent,10);return refresh;
    }
    private boolean invocationKnown(JSONObject sheet,String name){
        if(name.equals(sheet.optString("pactInvocation")))return true;
        for(String known:jsonStrings(sheet.optJSONArray("pactInvocations")))if(name.equals(known))return true;
        return false;
    }
    private boolean hasPactTome(){if(current==null||!"Колдун".equalsIgnoreCase(current.optString("class")))return false;JSONObject sheet=current.optJSONObject("sheet");return sheet!=null&&invocationKnown(sheet,WarlockInvocationRules.TOME);}
    private void editPactTome(){
        if(!hasPactTome())return;loadSpells();final JSONObject owner=current,sheet=current.optJSONObject("sheet");final java.util.LinkedHashSet<String> classCantrips=new java.util.LinkedHashSet<>(),classSpells=new java.util.LinkedHashSet<>(),cantrips=new java.util.LinkedHashSet<>(),rituals=new java.util.LinkedHashSet<>(),allowedCantrips=new java.util.LinkedHashSet<>(),allowedRituals=new java.util.LinkedHashSet<>();
        JSONArray known=current.optJSONArray("spells");if(known!=null)for(int i=0;i<known.length();i++){JSONObject item=known.optJSONObject(i);if(item==null)continue;String name=item.optString("catalogName",item.optString("title"));JSONObject spell=findSpell(name);if(spell!=null){if(spell.optInt("level",-1)==0)classCantrips.add(spell.optString("name"));else classSpells.add(spell.optString("name"));}}
        java.util.ArrayList<JSONObject> cantripOptions=new java.util.ArrayList<>(),ritualOptions=new java.util.ArrayList<>();for(int i=0;i<spellData.length();i++){JSONObject spell=spellData.optJSONObject(i);if(spell==null||jsonStrings(spell.optJSONArray("classes")).length==0)continue;String name=spell.optString("name");int level=spell.optInt("level",-1);if(level==0&&!classCantrips.contains(name)){cantripOptions.add(spell);allowedCantrips.add(name);}else if(level==1&&!classSpells.contains(name)&&spell.optString("casting").toLowerCase(java.util.Locale.ROOT).contains("ритуал")){ritualOptions.add(spell);allowedRituals.add(name);}}
        java.text.Collator collator=java.text.Collator.getInstance(new java.util.Locale("ru"));java.util.Collections.sort(cantripOptions,(a,b)->collator.compare(a.optString("name"),b.optString("name")));java.util.Collections.sort(ritualOptions,(a,b)->collator.compare(a.optString("name"),b.optString("name")));for(String name:jsonStrings(sheet.optJSONArray("pactTomeSpells"))){if(allowedCantrips.contains(name))cantrips.add(name);else if(allowedRituals.contains(name))rituals.add(name);}
        LinearLayout content=column();content.addView(text("После Короткого или Долгого отдыха выберите три заговора и два ритуала 1-го уровня, которые ещё не подготовлены вами.",12,MUTED,false));space(content,8);creationSpellPicker(content,"Заговоры книги теней",cantripOptions,()->3,cantrips,allowedCantrips,null);creationSpellPicker(content,"Ритуалы книги теней",ritualOptions,()->2,rituals,allowedRituals,null);Dialog dialog=panelDialog("Книга теней",content);content.addView(button("Сохранить выбор",()->{if(!WarlockInvocationRules.validStartingChoice(WarlockInvocationRules.TOME,classCantrips,classSpells,cantrips,rituals)){showInfo("Проверьте выбор","Выберите три заговора и два ритуала без повторения ваших заклинаний.");return;}if(current!=owner||!hasPactTome()){dialog.dismiss();showInfo("Лист изменился","Откройте книгу теней заново.");return;}try{JSONArray updated=new JSONArray();for(String name:cantrips)updated.put(name);for(String name:rituals)updated.put(name);sheet.put("pactTomeSpells",updated);save();dialog.dismiss();spellCatalog();}catch(JSONException e){showInfo("Ошибка","Не удалось сохранить выбор.");}},true));space(content,6);content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);
    }
    private JSONArray barbarianMasteryWeapons(){JSONArray result=new JSONArray();JSONArray items=equipmentData==null?readAsset("equipment.json"):equipmentData;for(int i=0;i<items.length();i++){JSONObject item=items.optJSONObject(i);if(item!=null&&item.has("damage")&&!item.optString("mastery").isEmpty()&&!"—".equals(item.optString("mastery"))&&(item.optString("category").startsWith("Простое")||item.optString("category").startsWith("Воинское")))result.put(item);}return result;}
    private String[] masteryLabels(JSONArray options){String[] labels=new String[options.length()+1];labels[0]="Выберите оружие";for(int i=0;i<options.length();i++){JSONObject w=options.optJSONObject(i);labels[i+1]=w.optString("name")+" · "+w.optString("mastery");}return labels;}
    private JSONArray chosenMasteries(Choice[] choices,JSONArray options){JSONArray chosen=new JSONArray();java.util.HashSet<String> names=new java.util.HashSet<>();for(Choice choice:choices){if(choice.selected==0)return null;JSONObject source=options.optJSONObject(choice.selected-1);if(source==null||!names.add(source.optString("name").toLowerCase(java.util.Locale.ROOT)))return null;JSONObject entry=new JSONObject();try{entry.put("name",source.optString("name"));entry.put("mastery",source.optString("mastery"));}catch(JSONException ex){return null;}chosen.put(entry);}return chosen;}
    private static final String[] SKILL_USES={
        "Удержаться на ногах на скользком настиле, пройти по канату или выполнить акробатический трюк.",
        "Успокоить испуганного скакуна, понять намерения зверя или управлять животным в опасной ситуации.",
        "Вспомнить сведения о заклинаниях, магических предметах, символах и других планах существования.",
        "Забраться на отвесную стену, переплыть бурную реку или преодолеть препятствие в прыжке.",
        "Убедительно солгать, скрыть намерения или выдать себя за другого.",
        "Вспомнить события прошлого, легенды, обычаи и историю королевств.",
        "Распознать ложь и понять мотивы собеседника по его поведению и речи.",
        "Добиться уступки с помощью угроз или демонстрации силы.",
        "Сопоставить улики, понять устройство ловушки или выяснить, как открывается тайная дверь.",
        "Определить причину ранения, распознать болезнь или стабилизировать умирающего.",
        "Узнать растение или животное, вспомнить свойства местности и особенности погоды.",
        "Услышать тихие шаги, заметить засаду или разглядеть скрытую деталь.",
        "Увлечь зрителей песней, танцем, актёрской игрой или рассказом.",
        "Договориться о помощи, убедить стражника или разрешить спор с помощью аргументов.",
        "Распознать священный символ, вспомнить обряды, догматы и предания о божествах.",
        "Незаметно спрятать предмет в ладони, подменить вещь или обчистить карман.",
        "Прокрасться мимо охраны, спрятаться от противника или незаметно следовать за целью.",
        "Идти по следам, найти пищу, сориентироваться в лесу или предвидеть природную опасность."
    };
    private static final int[] SKILL_STAT={1,4,3,0,5,3,4,5,3,4,3,4,5,5,3,1,1,4};

    private final class ScorePicker {
        final Choice method,distribution,first,second;
        final int[][] sets={{15,14,13,12,10,8},{8,8,8,8,8,8},{10,10,10,10,10,10}};
        final int[] bonus=new int[6],indices=new int[3];
        final TextView[] values=new TextView[6],minus=new TextView[6],plus=new TextView[6],titles=new TextView[6];
        final TextView hint,summary,roll,reset;
        final int die,level,additional;
        final LinearLayout pair;
        Runnable changed=()->{};
        int[] scores(){return sets[method.selected];}
        CharacterCreationDraft.AbilityMethod kind(){return CharacterCreationDraft.AbilityMethod.values()[method.selected];}
        boolean valid(){return CharacterCreationDraft.validAbilities(kind(),scores());}
        int total(int i){return scores()[i]+bonus[i];}
        ScorePicker(LinearLayout view,JSONObject draft,JSONObject cls,JSONObject background,String[] keys,String[] names)throws JSONException{
            die=cls.getInt("hitDie");level=draft.getInt("level");
            sets[0]=CharacterCreationDraft.standardFor(cls.optString("id"));
            additional=level*(("Крепкий".equals(background.optString("feat"))?2:0)+("Дварф".equals(draft.optString("species"))?1:0)
                +(level>=3&&"Драконье чародейство".equals(draft.optString("subclass"))?1:0));
            for(int i=0;i<3;i++)indices[i]=java.util.Arrays.asList(CREATION_ABILITY_KEYS).indexOf(keys[i]);
            method=select(view,"Способ распределения",new String[]{"Стандартный набор","Покупка за 27 очков","Броски или ручной ввод"});
            hint=text("",13,GOLD,true);view.addView(hint);space(view,6);
            roll=button("Бросить 4к6 для каждой характеристики",()->{
                java.util.Random rng=new java.util.Random();
                for(int i=0;i<6;i++){
                    int sum=0,min=6;
                    for(int j=0;j<4;j++){int n=1+rng.nextInt(6);sum+=n;min=Math.min(n,min);}
                    sets[2][i]=sum-min;
                }
                paint();
            },false);view.addView(roll);
            for(int i=0;i<6;i++){
                final int pos=i;
                LinearLayout row=new LinearLayout(MainActivity.this);
                row.setGravity(Gravity.CENTER_VERTICAL);row.setBaselineAligned(false);
                titles[i]=text("",13,TEXT,true);
                row.addView(titles[i],new LinearLayout.LayoutParams(0,-2,1));
                minus[i]=button("−",()->step(pos,-1),false);
                plus[i]=button("+",()->step(pos,1),false);
                values[i]=button("",()->pick(pos),false);
                for(TextView b:new TextView[]{minus[i],values[i],plus[i]}){
                    b.setGravity(Gravity.CENTER);b.setPadding(dp(2),0,dp(2),0);
                    LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(b==values[i]?58:40),dp(44));
                    p.leftMargin=dp(3);row.addView(b,p);
                }
                view.addView(row);space(view,5);
            }
            reset=button("По рекомендации класса",()->{
                sets[method.selected]=CharacterCreationDraft.standardFor(cls.optString("id"));paint();
            },false);view.addView(reset);
            space(view,10);view.addView(text("ПРЕДЫСТОРИЯ · "+draft.optString("background"),12,GOLD,true));space(view,6);
            distribution=select(view,"Бонусы",new String[]{"+2 и +1","+1 к каждой из трёх"});
            pair=column();view.addView(pair);
            first=select(pair,"Прибавить 2",names);second=select(pair,"Прибавить 1",names);
            second.selected=1;second.refresh();
            summary=text("",14,GOLD,true);view.addView(summary);
            first.onChange(n->resolve(first,second));second.onChange(n->resolve(second,first));
            distribution.onChange(n->paint());method.onChange(n->paint());
        }
        void resolve(Choice edited,Choice other){
            if(edited.selected==other.selected){
                int previous=bonus[indices[0]]==(edited==first?2:1)?0:bonus[indices[1]]==(edited==first?2:1)?1:2;
                other.selected=previous;other.refresh();
            }
            paint();
        }
        boolean can(int pos,int delta){
            return CharacterCreationDraft.adjust(scores().clone(),pos,delta,kind());
        }
        void step(int pos,int delta){
            if(CharacterCreationDraft.adjust(scores(),pos,delta,kind()))paint();
        }
        void pick(int pos){
            LinearLayout content=column(),rows=column();
            ScrollView scroll=new ScrollView(MainActivity.this);scroll.addView(rows);
            content.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(330),getResources().getDisplayMetrics().heightPixels/2)));
            Dialog dialog=panelDialog(CREATION_ABILITY_NAMES[pos],content);
            int min=method.selected==0?0:method.selected==1?8:3,max=method.selected==0?5:method.selected==1?15:18;
            for(int i=min;i<=max;i++){
                final int n=i;
                boolean swap=method.selected==0;
                int[] copy=scores().clone();copy[pos]=n;
                if(method.selected==1&&CharacterRules.pointBuyCost(copy)>27)continue;
                String label=swap?scores()[n]+"  ·  "+CREATION_ABILITY_NAMES[n]:String.valueOf(n);
                rows.addView(button(label,()->{
                    if(swap)CharacterCreationDraft.swap(scores(),pos,n);else scores()[pos]=n;
                    dialog.dismiss();paint();
                },swap?n==pos:n==scores()[pos]));space(rows,4);
            }
            space(content,7);content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);
        }
        void paint(){
            java.util.Arrays.fill(bonus,0);
            if(distribution.selected==0){bonus[indices[first.selected]]=2;bonus[indices[second.selected]]=1;}
            else for(int i:indices)bonus[i]=1;
            pair.setVisibility(distribution.selected==0?View.VISIBLE:View.GONE);
            boolean standard=method.selected==0;
            hint.setText(standard?"Нажмите на число, чтобы поменять две характеристики местами.":method.selected==1?
                "Осталось очков: "+(27-CharacterRules.pointBuyCost(scores()))+" из 27 · значения от 8 до 15. Повышение до 14 и 15 стоит по 2 очка.":
                "Значения от 3 до 18. При броске отбрасывается наименьшая кость.");
            roll.setVisibility(method.selected==2?View.VISIBLE:View.GONE);
            reset.setVisibility(method.selected==2?View.GONE:View.VISIBLE);
            for(int i=0;i<6;i++){
                titles[i].setText(CREATION_ABILITY_NAMES[i]+"\n"+total(i)+"  ("+signed(abilityModifier(total(i)))+")"+(bonus[i]>0?"  ·  +"+bonus[i]:""));
                values[i].setText(scores()[i]+(standard?"  ⇄":""));
                for(TextView b:new TextView[]{minus[i],plus[i]}){
                    b.setVisibility(standard?View.GONE:View.VISIBLE);
                    b.setEnabled(can(i,b==minus[i]?-1:1));b.setAlpha(b.isEnabled()?1f:.3f);
                }
            }
            summary.setText("Хиты · "+(CharacterRules.hitPoints(die,level,total(2),null)+additional)+"   /   Кость хитов · к"+die);
            changed.run();
        }
    }

    private void creationAbilities(JSONObject draft,JSONObject cls,JSONObject background,JSONObject speciesEntry,JSONArray startingRules,JSONArray originRules,java.util.List<JSONObject> startingSpells,JSONArray invocations,java.util.List<JSONObject> tomeCantrips,java.util.List<JSONObject> tomeRituals){
        JSONObject classEntry=StartingFeatures.find(startingRules,draft.optString("class"));
        if(classEntry==null||speciesEntry==null||cls==null||background==null){showInfo("Ошибка данных","Не удалось загрузить правила класса или предыстории. Персонаж не сохранён.");return;}
        guideClasses=startingRules;
        LinearLayout content=column();ScrollView scroll=new ScrollView(this);LinearLayout form=column();scroll.addView(form);content.addView(scroll,new LinearLayout.LayoutParams(-1,Math.max(dp(160),Math.min(dp(490),getResources().getDisplayMetrics().heightPixels-dp(250)))));
        LinearLayout scoresPage=column(),skillsPage=column();
        String[] bonusKeys=jsonStrings(background.optJSONArray("abilities"));if(bonusKeys.length!=3){showInfo("Ошибка данных","Не удалось загрузить бонусы предыстории. Персонаж не сохранён.");return;}String[] bonusNames=new String[bonusKeys.length];for(int i=0;i<bonusKeys.length;i++){bonusNames[i]=bonusKeys[i];for(int j=0;j<CREATION_ABILITY_KEYS.length;j++)if(CREATION_ABILITY_KEYS[j].equals(bonusKeys[i]))bonusNames[i]=CREATION_ABILITY_NAMES[j];}
        ScorePicker picker;
        try{picker=new ScorePicker(scoresPage,draft,cls,background,bonusKeys,bonusNames);}
        catch(JSONException error){showInfo("Ошибка","Не удалось загрузить характеристики.");return;}
        GuideEffects folkSkills=new GuideEffects(1);
        JSONArray folkTraits=speciesEntry.optJSONArray("features");
        Choice heritage;
        if(folkTraits!=null&&speciesEntry.optBoolean("selectOne")){
            String[] options=new String[folkTraits.length()+1];
            options[0]="Выберите вариант";
            for(int i=0;i<folkTraits.length();i++)options[i+1]=folkTraits.optJSONObject(i).optString("title");
            heritage=select(skillsPage,"Происхождение · "+speciesEntry.optString("name"),options);
            TextView detail=text("",13,MUTED,false);
            skillsPage.addView(detail);space(skillsPage,8);
            heritage.onChange(which->detail.setText(which==0?"":folkTraits.optJSONObject(which-1).optString("description")));
        }else heritage=null;
        for(int i=0;folkTraits!=null&&i<folkTraits.length();i++)
            folkSkills.apply(folkTraits.optJSONObject(i).optString("title"),java.util.Collections.emptyList());
        String[] backgroundSkills=jsonStrings(background.optJSONArray("skills"));String[] classSkills=jsonStrings(cls.optJSONArray("skills"));java.util.ArrayList<String> available=new java.util.ArrayList<>();for(String skill:classSkills){
            if(java.util.Arrays.asList(backgroundSkills).contains(skill))continue;
            if(folkSkills.skills.containsKey(skill))continue;
            available.add(skill);
        }
        int count=cls.optInt("skillChoiceCount");if(bonusKeys.length!=3||count<0||available.size()<count){showInfo("Ошибка данных","Не удалось загрузить доступные навыки. Персонаж не сохранён.");return;}
        java.util.LinkedHashSet<String> selectedSkills=new java.util.LinkedHashSet<>();
        skillsPage.addView(text("Нажмите на навык, чтобы выбрать его. Значок ⓘ открывает описание. Владения от предыстории и расы уже учтены.",13,MUTED,false));
        space(skillsPage,8);
        java.util.List<Runnable> paints=new java.util.ArrayList<>();
        Runnable skillPaint=()->{for(Runnable update:paints)update.run();};
        for(int pass=0;pass<2;pass++){
            if(pass==1){space(skillsPage,8);skillsPage.addView(text("УЖЕ ПОЛУЧЕНЫ",12,GOLD,true));space(skillsPage,6);}
            for(int i=0;i<CREATION_SKILL_KEYS.length;i++){
                final int at=i;
                String key=CREATION_SKILL_KEYS[i],label=CREATION_SKILL_NAMES[i];
                boolean fromRace=folkSkills.skills.containsKey(key),automatic=fromRace||java.util.Arrays.asList(backgroundSkills).contains(key);
                if(pass==0?!available.contains(key):!automatic)continue;
                LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setBaselineAligned(false);
                TextView tile=button(label,()->{
                    if(!selectedSkills.remove(key)&&selectedSkills.size()<count)selectedSkills.add(key);
                    skillPaint.run();
                },false);
                tile.setGravity(Gravity.CENTER_VERTICAL);tile.setSingleLine(false);
                row.addView(tile,new LinearLayout.LayoutParams(0,-2,1));
                TextView info=button("ⓘ",()->showInfo(label,CREATION_ABILITY_NAMES[SKILL_STAT[at]]+"\n\n"+SKILL_USES[at]),false);
                info.setPadding(0,0,0,0);info.setGravity(Gravity.CENTER);info.setTextSize(19);
                info.setContentDescription("Описание навыка "+label);
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(44),dp(44));p.leftMargin=dp(5);row.addView(info,p);
                if(automatic)tile.setOnClickListener(v->info.performClick());
                paints.add(()->{
                    boolean on=automatic||selectedSkills.contains(key);
                    int value=abilityModifier(picker.total(SKILL_STAT[at]))+(on?CharacterRules.proficiency(draft.optInt("level",1)):0);
                    tile.setText((on?"✓  ":"")+label+"  "+signed(value)+(automatic?"\n"+(fromRace?"Раса":"Предыстория"):""));
                    tile.setBackground(shape(on?PRIMARY:HEADER,7));
                    tile.setEnabled(on||selectedSkills.size()<count);
                    tile.setAlpha(tile.isEnabled()?1f:.5f);
                });
                skillsPage.addView(row);space(skillsPage,5);
            }
        }
        final JSONArray masteryWeapons;final Choice[] startingMasteries;
        if("Варвар".equals(draft.optString("class"))&&draft.optInt("level",1)==1){masteryWeapons=barbarianMasteryWeapons();if(masteryWeapons.length()<2){showInfo("Ошибка данных","Не удалось загрузить список оружия для искусности.");return;}form.addView(text("ИСКУСНОЕ ВЛАДЕНИЕ ОРУЖИЕМ",11,GOLD,true));form.addView(text("Выберите два разных типа оружия. Вы сможете изменить их после Долгого отдыха.",12,MUTED,false));space(form,6);startingMasteries=new Choice[]{select(form,"Первый тип оружия",masteryLabels(masteryWeapons)),select(form,"Второй тип оружия",masteryLabels(masteryWeapons))};}else{masteryWeapons=null;startingMasteries=null;}
        final java.util.LinkedHashSet<String> chosenCantrips=new java.util.LinkedHashSet<>(),chosenBook=new java.util.LinkedHashSet<>(),chosenPrepared=new java.util.LinkedHashSet<>();
        final boolean hasStartingSpells=draft.optInt("level",1)==1&&(cls.optString("id").equals("bard")||cls.optString("id").equals("sorcerer")||cls.optString("id").equals("ranger")||cls.optString("id").equals("paladin")||cls.optString("id").equals("cleric")||cls.optString("id").equals("druid")||cls.optString("id").equals("wizard")||cls.optString("id").equals("warlock"));
        final int cantripCount=hasStartingSpells?cls.optJSONArray("levels").optJSONObject(0).optInt("cantrips"):0,preparedCount=hasStartingSpells?cls.optJSONArray("levels").optJSONObject(0).optInt("prepared"):0;
        final boolean isWizard=hasStartingSpells&&cls.optString("id").equals("wizard"),isWarlock=hasStartingSpells&&cls.optString("id").equals("warlock");
        final Choice orderChoice;final boolean isCleric=hasStartingSpells&&cls.optString("id").equals("cleric"),isDruid=hasStartingSpells&&cls.optString("id").equals("druid");
        final TextView orderNote;
        if(isCleric||isDruid){orderChoice=select(form,isCleric?"Божественный орден":"Первозданный орден",isCleric?new String[]{"Выберите орден","Чудотворец","Защитник"}:new String[]{"Выберите орден","Волхв","Смотритель"});orderNote=text("Выберите роль, чтобы увидеть её преимущества.",12,MUTED,false);form.addView(orderNote);space(form,8);}else{orderChoice=null;orderNote=null;}
        final Choice invocationChoice;final TextView invocationNote;final LinearLayout tomeGroup=column();final java.util.LinkedHashSet<String> selectedTomeCantrips=new java.util.LinkedHashSet<>(),selectedTomeRituals=new java.util.LinkedHashSet<>(),allowedTomeCantrips=new java.util.LinkedHashSet<>(),allowedTomeRituals=new java.util.LinkedHashSet<>();final Runnable[] refreshTomeLabels={()->{},()->{}};
        if(isWarlock){if(invocations.length()!=5||tomeCantrips.size()<3||tomeRituals.size()<2){showInfo("Ошибка данных","Не удалось загрузить воззвания и заклинания Колдуна. Персонаж не сохранён.");return;}String[] names=new String[invocations.length()+1];names[0]="Выберите воззвание";for(int i=0;i<invocations.length();i++)names[i+1]=invocations.optJSONObject(i).optString("name");invocationChoice=select(form,"Таинственное воззвание",names);invocationNote=text("Выберите одно воззвание; его описание появится здесь.",12,MUTED,false);form.addView(invocationNote);space(form,8);}else{invocationChoice=null;invocationNote=null;}
        Runnable updateTomeOptions=()->{allowedTomeCantrips.clear();for(JSONObject spell:tomeCantrips){String name=spell.optString("name");if(!chosenCantrips.contains(name))allowedTomeCantrips.add(name);}allowedTomeRituals.clear();for(JSONObject spell:tomeRituals){String name=spell.optString("name");if(!chosenPrepared.contains(name))allowedTomeRituals.add(name);}selectedTomeCantrips.retainAll(allowedTomeCantrips);selectedTomeRituals.retainAll(allowedTomeRituals);refreshTomeLabels[0].run();refreshTomeLabels[1].run();};
        final java.util.function.IntSupplier cantripLimit=()->cantripCount+(orderChoice!=null&&orderChoice.selected==1?1:0);
        if(hasStartingSpells){java.util.ArrayList<JSONObject> cantrips=new java.util.ArrayList<>(),prepared=new java.util.ArrayList<>();for(JSONObject spell:startingSpells)if(spell.optInt("level",-1)==0)cantrips.add(spell);else if(spell.optInt("level",-1)==1)prepared.add(spell);if(cantrips.size()<cantripCount||prepared.size()<(isWizard?6:preparedCount)){showInfo("Ошибка данных","Не удалось загрузить список заклинаний класса. Персонаж не сохранён.");return;}form.addView(text("ЗАКЛИНАНИЯ КЛАССА",11,GOLD,true));space(form,5);form.addView(text(isWizard?"Выберите три заговора, шесть заклинаний для книги и четыре подготовленных заклинания из неё. Описание открывается по ⓘ.":cantripCount>0?"Выберите заговоры и подготовленные заклинания. Нажмите ⓘ рядом с названием, чтобы прочитать описание.":"Выберите подготовленные заклинания. Нажмите ⓘ рядом с названием, чтобы прочитать описание.",12,MUTED,false));space(form,8);if(cantripCount>0){Runnable refreshCantrips=isWarlock?creationSpellPicker(form,"Заговоры",cantrips,cantripLimit,chosenCantrips,null,updateTomeOptions):creationSpellPicker(form,"Заговоры",cantrips,cantripLimit,chosenCantrips);if(orderChoice!=null)orderChoice.onChange(n->{refreshCantrips.run();orderNote.setText(n==0?"Выберите роль, чтобы увидеть её преимущества.":n==1?(isCleric?"Дополнительный заговор Жреца и бонус Мудрости к Тайной магии и Религии (минимум +1).":"Дополнительный заговор Друида и бонус Мудрости к Тайной магии и Природе (минимум +1)."):isCleric?"Владение воинским оружием и тяжёлыми доспехами.":"Владение воинским оружием и средними доспехами.");});}if(isWizard){final Runnable[] refreshPrepared={()->{}};creationSpellPicker(form,"В книге заклинаний",prepared,()->6,chosenBook,null,()->{chosenPrepared.retainAll(chosenBook);refreshPrepared[0].run();});refreshPrepared[0]=creationSpellPicker(form,"Подготовлено из книги",prepared,()->preparedCount,chosenPrepared,chosenBook,null);}else if(isWarlock)creationSpellPicker(form,"Заклинания 1-го уровня",prepared,()->preparedCount,chosenPrepared,null,updateTomeOptions);else creationSpellPicker(form,"Заклинания 1-го уровня",prepared,()->preparedCount,chosenPrepared);if(cls.optString("id").equals("ranger")||isDruid){form.addView(text(isDruid?"Разговор с животными всегда подготовлен и не входит в число выбранных заклинаний.":"Метка охотника всегда подготовлена и не входит в число выбранных заклинаний.",12,MUTED,false));space(form,7);}}
        if(isWarlock){form.addView(tomeGroup);tomeGroup.addView(text("КНИГА ТЕНЕЙ",11,GOLD,true));space(tomeGroup,5);tomeGroup.addView(text("Выберите три дополнительных заговора и два ритуала 1-го уровня из списков любых классов. Они не должны дублировать подготовленные заклинания.",12,MUTED,false));space(tomeGroup,7);refreshTomeLabels[0]=creationSpellPicker(tomeGroup,"Заговоры книги теней",tomeCantrips,()->3,selectedTomeCantrips,allowedTomeCantrips,null);refreshTomeLabels[1]=creationSpellPicker(tomeGroup,"Ритуалы книги теней",tomeRituals,()->2,selectedTomeRituals,allowedTomeRituals,null);updateTomeOptions.run();invocationChoice.onChange(n->{boolean tome=n>0&&WarlockInvocationRules.TOME.equals(invocationChoice.getSelectedItem());tomeGroup.setVisibility(tome?View.VISIBLE:View.GONE);if(!tome){selectedTomeCantrips.clear();selectedTomeRituals.clear();refreshTomeLabels[0].run();refreshTomeLabels[1].run();}invocationNote.setText(n==0?"Выберите одно воззвание; его описание появится здесь.":invocations.optJSONObject(n-1).optString("description"));});}
        BackgroundEquipment pack,goldOnly;try{pack=BackgroundEquipment.fromBook(background.optString("equipment"),false);goldOnly=BackgroundEquipment.fromBook(background.optString("equipment"),true);}catch(IllegalArgumentException ex){showInfo("Ошибка данных","Не удалось загрузить снаряжение предыстории. Персонаж не сохранён.");return;}
        java.util.ArrayList<StartingEquipment> kits=StartingEquipment.options(classEntry.optString("basics"));
        if(kits.size()!=("Воин".equals(draft.optString("class"))?3:2)){
            showInfo("Снаряжение","Не удалось загрузить комплекты класса.");return;
        }
        String[] kitNames=new String[kits.size()];
        for(int i=0;i<kits.size();i++)kitNames[i]=kits.get(i).title;
        form.addView(text("СНАРЯЖЕНИЕ КЛАССА",11,GOLD,true));space(form,5);
        Choice kitChoice=select(form,draft.optString("class"),kitNames);
        TextView kitDetails=text("",13,TEXT,false);form.addView(kitDetails);space(form,10);
        LinearLayout tools=column();form.addView(tools);
        String[] toolNames=null;
        if(kits.get(0).items.contains("Инструмент на выбор")){
            JSONArray traits=classEntry.optJSONArray("features");
            for(int i=0;i<traits.length();i++){
                JSONObject trait=traits.optJSONObject(i);
                if("Владение инструментами".equals(trait.optString("title")))
                    toolNames=jsonStrings(trait.optJSONArray("choices").optJSONObject(0).optJSONArray("options"));
            }
        }
        Choice kitTool=toolNames==null?null:select(tools,"Инструмент в наборе",toolNames);
        form.addView(text("СНАРЯЖЕНИЕ ПРЕДЫСТОРИИ",11,GOLD,true));space(form,5);Choice equipmentChoice=select(form,"Выберите вариант",new String[]{"Выберите вариант","А — набор и "+pack.gold+" ЗМ","Б — "+goldOnly.gold+" ЗМ"});TextView equipmentDetails=text("Выберите набор предметов или золото.",12,MUTED,false);form.addView(equipmentDetails);space(form,8);equipmentChoice.onChange(n->equipmentDetails.setText(n==1?pack.items+"\nЗолото: "+pack.gold+" ЗМ":n==2?"Золото: "+goldOnly.gold+" ЗМ":"Выберите набор предметов или золото."));
        TextView gearTotal=text("",13,GOLD,true);form.addView(gearTotal);space(form,8);
        Runnable refreshGear=()->{
            StartingEquipment kit=kits.get(kitChoice.selected);
            tools.setVisibility(kit.items.isEmpty()?View.GONE:View.VISIBLE);
            if(kitDetails.isShown())revealChange(kitDetails);
            kitDetails.setText(kit.items.isEmpty()?"Только золото от класса.":kit.items);
            gearTotal.setText(equipmentChoice.selected==0?"":"Всего золота · "+(kit.gold+(equipmentChoice.selected==1?pack.gold:goldOnly.gold))+" ЗМ");
        };
        kitChoice.onChange(n->refreshGear.run());
        java.util.function.IntConsumer updatePack=equipmentChoice.listener;
        equipmentChoice.onChange(n->{updatePack.accept(n);refreshGear.run();});
        form.addView(text("Оружие появится в атаках. Доспех и щит будут надеты сразу.",12,MUTED,false));space(form,6);
        form.addView(text("Умения класса, подкласса и расы появятся в листе. В разделе «Умения» откройте карточки с пометкой «Выбрать». Хиты рассчитываются автоматически.",12,MUTED,false));space(form,8);
        TextView recap=text("",13,GOLD,true);
        recap.setPadding(0,0,0,dp(9));form.addView(recap,0);
        scroll.removeView(form);
        Dialog dialog=panelDialog("Создание персонажа",content);
        TextView progress=text("",13,GOLD,true),next=button("",()->{},true),back=button("Назад",()->{},false);
        content.addView(progress,0);space(content,8);
        LinearLayout actions=new LinearLayout(this);actions.setBaselineAligned(false);
        actions.addView(back,new LinearLayout.LayoutParams(0,-2,1));LinearLayout.LayoutParams action=new LinearLayout.LayoutParams(0,-2,2);action.leftMargin=dp(6);
        actions.addView(next,action);content.addView(actions);
        LinearLayout[] pages={scoresPage,skillsPage,form};
        int[] page={0};
        String[] headings={"Характеристики","Навыки","Подготовка"};
        Runnable status=()->{
            boolean ok=page[0]==0?picker.valid():page[0]!=1||selectedSkills.size()==count&&(heritage==null||heritage.selected>0);
            progress.setText((page[0]+1)+" / 3  ·  "+headings[page[0]]+(page[0]==1?"  ·  "+selectedSkills.size()+" из "+count:"")+
                (page[0]==0&&picker.method.selected==1?"  ·  "+CharacterRules.pointBuyCost(picker.scores())+" / 27":""));
            next.setEnabled(ok);next.setAlpha(ok?1f:.5f);
        };
        paints.add(status);picker.changed=status;
        if(heritage!=null){
            java.util.function.IntConsumer previous=heritage.listener;
            heritage.onChange(i->{previous.accept(i);status.run();});
        }
        Runnable display=()->{
            scroll.removeAllViews();scroll.addView(pages[page[0]]);if(scroll.isShown())revealChange(pages[page[0]]);
            if(page[0]==1)skillPaint.run();
            if(page[0]==2){
                StringBuilder details=new StringBuilder(picker.summary.getText());
                String[] names={"СИЛ","ЛОВ","ТЕЛ","ИНТ","МДР","ХАР"};
                for(int i=0;i<6;i++)details.append(i%3==0?"\n":"    ").append(names[i]).append(" ").append(picker.total(i));
                recap.setText(details);
            }
            next.setText(page[0]==2?"Создать героя":"Далее");
            status.run();scroll.post(()->scroll.scrollTo(0,0));
        };
        display.run();
        back.setOnClickListener(v->{if(page[0]==0)dialog.dismiss();else{page[0]--;display.run();}});
        next.setOnClickListener(v->{
            if(page[0]<2){page[0]++;display.run();return;}
            try{
                int[] base=picker.scores(),bonus=picker.bonus;
                if(!picker.valid()){page[0]=0;display.run();return;}
                boolean[] eligible=new boolean[6];for(String key:bonusKeys)for(int i=0;i<6;i++)if(CREATION_ABILITY_KEYS[i].equals(key))eligible[i]=true;
                if(!CharacterRules.validBackgroundBonus(base,bonus,eligible)){showInfo("Проверьте бонусы","Распределите бонусы предыстории между разрешёнными характеристиками.");return;}
                if(heritage!=null&&heritage.selected==0){showInfo("Происхождение","Выберите вариант происхождения для своего народа.");return;}
                String[] chosen=selectedSkills.toArray(new String[0]);
                if(!CharacterCreationDraft.validSkillChoices(chosen,count,classSkills,backgroundSkills)){showInfo("Проверьте навыки","Выберите разные навыки, которыми персонаж ещё не владеет благодаря предыстории.");return;}
                final JSONArray startingMasterySelection;if(startingMasteries!=null){startingMasterySelection=chosenMasteries(startingMasteries,masteryWeapons);if(startingMasterySelection==null){showInfo("Выберите оружие","Выберите два разных типа оружия для искусного владения.");return;}}else startingMasterySelection=null;
                if(isWarlock&&(invocationChoice.selected==0||!WarlockInvocationRules.validStartingChoice(String.valueOf(invocationChoice.getSelectedItem()),chosenCantrips,chosenPrepared,selectedTomeCantrips,selectedTomeRituals))){showInfo("Выберите воззвание","Выберите воззвание. Для Договора гримуара также выберите три дополнительных заговора и два ритуала без повторений.");return;}
                if(orderChoice!=null&&orderChoice.selected==0){showInfo("Выберите орден","Выберите роль персонажа, прежде чем сохранять лист.");return;}
                if(isWizard&&!WizardSpellbookRules.validStartingChoices(chosenCantrips,chosenBook,chosenPrepared)){showInfo("Проверьте книгу заклинаний","Выберите три заговора, шесть заклинаний для книги и четыре подготовленных заклинания из неё.");return;}
                if(hasStartingSpells&&!isWizard&&(chosenCantrips.size()!=cantripLimit.getAsInt()||chosenPrepared.size()!=preparedCount)){showInfo("Выберите заклинания","Выберите заговоры и заклинания в указанном количестве.");return;}
                if(equipmentChoice.selected==0){showInfo("Выберите снаряжение","Выберите набор предыстории или золото.");return;}BackgroundEquipment chosenEquipment=equipmentChoice.selected==1?pack:goldOnly;
                JSONObject sheet=new JSONObject(),abilities=new JSONObject(),skills=new JSONObject(),saves=new JSONObject(),vitality=new JSONObject(),proficiencies=new JSONObject();
                if(startingMasterySelection!=null)sheet.put("weaponMasteries",startingMasterySelection);
                for(int i=0;i<6;i++)abilities.put(CREATION_ABILITY_KEYS[i],base[i]+bonus[i]);
                for(String key:backgroundSkills){JSONObject entry=new JSONObject();entry.put("isProf",1);skills.put(key,entry);}for(String key:chosen){JSONObject entry=new JSONObject();entry.put("isProf",1);skills.put(key,entry);}for(String key:jsonStrings(cls.optJSONArray("saves"))){JSONObject entry=new JSONObject();entry.put("isProf",true);saves.put(key,entry);}
                JSONObject armor=cls.optJSONObject("armor");String[] armorKeys={"light","medium","heavy","shield"},sheetKeys={"armor-light","armor-medium","armor-heavy","armor-label"};for(int i=0;i<armorKeys.length;i++){JSONObject entry=new JSONObject();entry.put("value",armor!=null&&armor.optBoolean(armorKeys[i]));proficiencies.put(sheetKeys[i],entry);}
                JSONObject weapons=cls.optJSONObject("weapons");String[] weaponKeys={"simple","martial","partialMartial"},weaponSheetKeys={"weapon-simple","weapon-martial","weapon-other"};for(int i=0;i<weaponKeys.length;i++){JSONObject entry=new JSONObject();entry.put("value",weapons!=null&&weapons.optBoolean(weaponKeys[i]));proficiencies.put(weaponSheetKeys[i],entry);}
                String extraCantrip="";
                if(hasStartingSpells){JSONArray spellSelections=new JSONArray();draft.put("spells",spellSelections);int number=0;for(String spell:chosenCantrips){if(orderChoice!=null&&++number>cantripCount){extraCantrip=spell;continue;}JSONObject item=new JSONObject();item.put("title",spell);item.put("catalogName",spell);item.put("source","class-creation-2024");if(isWizard)item.put("list","cantrip");spellSelections.put(item);}for(String spell:isWizard?chosenBook:chosenPrepared){JSONObject item=new JSONObject();item.put("title",spell);item.put("catalogName",spell);item.put("source","class-creation-2024");if(isWizard)item.put("list",chosenPrepared.contains(spell)?"prepared":"book");spellSelections.put(item);}if(isWizard)sheet.put("spellbookManaged",true);if(!isWarlock){JSONObject slots=new JSONObject(),firstSlot=new JSONObject();firstSlot.put("value",cls.optJSONArray("levels").optJSONObject(0).optJSONArray("slots").optInt(0));firstSlot.put("filled",0);slots.put("slots-1",firstSlot);sheet.put("spellSlots",slots);}else{sheet.put("pactInvocation",String.valueOf(invocationChoice.getSelectedItem()));JSONArray tomeSpells=new JSONArray();for(String name:selectedTomeCantrips)tomeSpells.put(name);for(String name:selectedTomeRituals)tomeSpells.put(name);sheet.put("pactTomeSpells",tomeSpells);}}
                JSONObject notes=new JSONObject(),coins=new JSONObject(),gp=new JSONObject();String tool=background.optString("tool");if(!tool.isEmpty())notes.put("prof","Инструменты: "+tool);coins.put("gp",gp);sheet.put("notes",notes);sheet.put("coins",coins);
                StartingEquipment selectedKit=kits.get(kitChoice.selected);
                String selectedTool=kitTool==null||selectedKit.items.isEmpty()?"":String.valueOf(kitTool.getSelectedItem());
                if(equipmentData==null)equipmentData=includeCustom(readAsset("equipment.json"),1);
                selectedKit.apply(sheet,chosenEquipment,selectedTool,equipmentData,weapons);
                if("Друид".equals(draft.optString("class"))||"Плут".equals(draft.optString("class"))){
                    String classTool="Друид".equals(draft.optString("class"))?"Набор травника":"Воровские инструменты";
                    if(!classTool.equalsIgnoreCase(tool))notes.put("prof",tool.isEmpty()?"Инструменты: "+classTool:notes.optString("prof")+", "+classTool);
                }
                int level=draft.optInt("level",1);sheet.put("abilities",abilities);sheet.put("autoInitiative",true);sheet.put("skills",skills);sheet.put("saves",saves);sheet.put("proficiencies",proficiencies);sheet.put("proficiency",CharacterRules.proficiency(level));
                sheet.put("vitality",vitality);
                String casting=cls.optString("castingAbility");if(!casting.isEmpty()){JSONObject castingData=new JSONObject(),castingBase=new JSONObject();castingBase.put("code",casting);castingBase.put("value",spellAbilityName(casting));castingData.put("base",castingBase);sheet.put("casting",castingData);}
                if(heritage!=null)draft.put("subspecies",String.valueOf(heritage.getSelectedItem()));
                JSONArray startingFeatures=StartingFeatures.build(draft,classEntry,speciesEntry,sheet,
                        orderChoice==null?"":String.valueOf(orderChoice.getSelectedItem()),extraCantrip);
                if(!selectedTool.isEmpty()&&"Монах".equals(draft.optString("class"))){
                    for(int i=0;i<startingFeatures.length();i++){
                        JSONObject feature=startingFeatures.getJSONObject(i);
                        if("Владение инструментами".equals(feature.optString("title"))){
                            StartingFeatures.setChoice(feature,new JSONArray().put(selectedTool),new JSONArray());
                            feature.remove("needsChoice");
                        }
                    }
                }
                draft.put("features",startingFeatures);
                String backgroundFeat=background.optString("feat");for(int i=0;i<originRules.length();i++){JSONObject source=originRules.optJSONObject(i);if(source!=null&&backgroundFeat.equals(source.optString("name"))){JSONObject feat=new JSONObject();feat.put("title",source.optString("name"));feat.put("description",source.optString("description"));feat.put("category","Черты");feat.put("source","background-2024");startingFeatures.put(feat);break;}}
                if("Крепкий".equals(background.optString("feat"))){JSONObject feat=new JSONObject();feat.put("title","Крепкий");feat.put("description","Ваш максимум хитов увеличивается на 2 за каждый имеющийся уровень персонажа. При каждом последующем повышении уровня максимум хитов увеличивается ещё на 2.");feat.put("category","Черты");feat.put("source","background-2024");startingFeatures.put(feat);}
                if(level==1&&draft.optString("class").equals("Варвар")){JSONObject resources=new JSONObject(),rage=new JSONObject();rage.put("name","Ярость");rage.put("current",2);rage.put("max",2);rage.put("notes","Одно использование восстанавливается после Короткого отдыха; все — после Долгого.");resources.put("grimoire-barbarian-rage",rage);sheet.put("resources",resources);}

                if(level==1&&isWizard){JSONObject resources=new JSONObject(),recovery=new JSONObject();recovery.put("name","Магическое восстановление");recovery.put("current",1);recovery.put("max",1);recovery.put("notes","Использование восстанавливается после Долгого отдыха.");resources.put("grimoire-wizard-recovery",recovery);sheet.put("resources",resources);}
                if(level==1&&"Воин".equals(draft.optString("class")))addLevelResource(sheet,"grimoire-fighter-second-wind","Второе дыхание",2,"Одно использование восстанавливается после Короткого отдыха; все — после Долгого отдыха.");
                if(level==1&&"Чародей".equals(draft.optString("class")))addLevelResource(sheet,"grimoire-sorcerer-innate","Врождённое чародейство",2,"Использования восстанавливаются после Долгого отдыха.");
                if(level==1&&(draft.optString("class").equals("Следопыт")||draft.optString("class").equals("Паладин"))){boolean ranger=draft.optString("class").equals("Следопыт");JSONObject resources=new JSONObject(),resource=new JSONObject();resource.put("name",ranger?"Избранный враг":"Возложение рук");resource.put("current",ranger?2:5);resource.put("max",ranger?2:5);resource.put("notes",ranger?"Бесплатные сотворения Метки охотника восстанавливаются после Долгого отдыха.":"Очки целительной силы восстанавливаются после Долгого отдыха.");resources.put(ranger?"grimoire-ranger-favored-enemy":"grimoire-paladin-lay-on-hands",resource);sheet.put("resources",resources);}
                if("Везунчик".equals(backgroundFeat)){JSONObject resources=sheet.optJSONObject("resources");if(resources==null){resources=new JSONObject();sheet.put("resources",resources);}JSONObject luck=new JSONObject();int maximum=CharacterRules.proficiency(level);luck.put("name","Очки удачи");luck.put("current",maximum);luck.put("max",maximum);luck.put("autoMaxProficiency",true);luck.put("notes","Восстанавливаются после Долгого отдыха. Максимум равен Бонусу владения.");resources.put("grimoire-luck-points",luck);}
                draft.put("sheet",sheet);updateHeroHp(draft,cls,0,0);characters.put(draft);current=draft;save();dialog.dismiss();sheetPage=2;sheet();
            }catch(NumberFormatException ex){showInfo("Проверьте характеристики","Введите числовые значения всех характеристик.");}catch(JSONException|IllegalArgumentException ex){showInfo("Ошибка","Не удалось создать персонажа. Проверьте данные и повторите попытку.");}
        });showDialog(dialog);
    }

    @Override protected void onActivityResult(int request,int result,Intent data) { super.onActivityResult(request,result,data); if(result!=RESULT_OK||data==null||data.getData()==null)return; if(request==43){exportCharacters(data.getData());return;}if(request==44){importCharacters(data.getData());return;}if(request==46){importLssCharacter(data.getData());return;}if(request!=42)return; try { File f=new File(getFilesDir(),UUID.randomUUID()+".img"); try(InputStream in=getContentResolver().openInputStream(data.getData()); OutputStream out=new FileOutputStream(f)){ byte[] buf=new byte[8192]; int n; while((n=in.read(buf))!=-1)out.write(buf,0,n); } imagePath=f.getAbsolutePath(); if(imageLabel!=null)imageLabel.setText("✓  Изображение добавлено"); }catch(Exception e){showInfo("Ошибка","Не удалось открыть изображение.");} }
    private void guestSheet() { selectedTab=0; start("Лист персонажа  /  D&D 2024","Персонаж","Вы пока не выбрали героя"); LinearLayout c=card(body); c.addView(text("Выберите персонажа",18,TEXT,true)); space(c,8); c.addView(text("Откройте существующего героя или создайте нового.",14,MUTED,false)); space(body,6); body.addView(button("Выбрать персонажа",()->home(),true)); nav(); }
    private void chooseLand(){LinearLayout content=column();Dialog dialog=panelDialog("Тип земли",content);content.addView(text("Выбирается после продолжительного отдыха.",13,MUTED,false));space(content,12);for(String land:new String[]{"Засушливая","Полярная","Умеренная","Тропическая"}){content.addView(button(land,()->{try{current.put("land",land);save();dialog.dismiss();sheet();}catch(JSONException ignored){}},false));space(content,7);}content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);}
    private JSONObject characterSection(String name){try{JSONObject sheet=current.optJSONObject("sheet");if(sheet==null){sheet=new JSONObject();current.put("sheet",sheet);}JSONObject section=sheet.optJSONObject(name);if(section==null){section=new JSONObject();sheet.put(name,section);}return section;}catch(JSONException e){return new JSONObject();}}
    private int abilityModifier(int value){return (int)Math.floor((value-10)/2.0);}
    private String signed(int value){return value>=0?"+"+value:String.valueOf(value);}
    private boolean hasNamedFeature(String title){if(current==null)return false;JSONArray features=current.optJSONArray("features");if(features!=null)for(int i=0;i<features.length();i++){JSONObject f=features.optJSONObject(i);if(f!=null&&!f.optBoolean("isDeleted")&&f.optInt("level")<=current.optInt("level",1)&&title.equalsIgnoreCase(f.optString("title").trim()))return true;}return false;}
    private Integer initiativeValue(){if(current==null)return null;JSONObject sheet=current.optJSONObject("sheet");if(sheet==null)return null;JSONObject vitality=sheet.optJSONObject("vitality");if(sheet.optBoolean("autoInitiative")){JSONObject abilities=effectiveAbilities();if(abilities==null||!abilities.has("dex"))return null;int prof=sheet.optInt("proficiency",CharacterRules.proficiency(Math.max(1,Math.min(20,current.optInt("level",1)))));return Loadout.sum(gear().checks)+CharacterRules.initiativeBonus(abilities.optInt("dex"),prof,hasNamedFeature("Бдительный")||effects().alert)+(combat().traits.contains("Грозный налётчик")&&abilities.has("wis")?Math.max(0,abilityModifier(abilities.optInt("wis"))):0);}if(vitality==null||!vitality.has("initiative"))return null;try{return Integer.valueOf(vitality.optString("initiative").trim());}catch(NumberFormatException e){return null;}}
    private String initiativeDisplay(){JSONObject sheet=current==null?null:current.optJSONObject("sheet");if(sheet!=null&&!sheet.optBoolean("autoInitiative")){JSONObject vitality=sheet.optJSONObject("vitality");return vitality==null?"—":vitality.optString("initiative","—");}Integer value=initiativeValue();return value==null?"—":signed(value);}
    private void editManualInitiative(){JSONObject sheet=current.optJSONObject("sheet"),vitality=characterSection("vitality");Integer existing=initiativeValue();LinearLayout content=column();content.addView(text("Укажите бонус инициативы вручную.",12,MUTED,false));space(content,7);EditText input=editorInput(existing==null?"0":String.valueOf(existing),false);content.addView(numberStepper(input,-100,100),new LinearLayout.LayoutParams(-1,dp(48)));space(content,10);hintLines(content,"Совместный танец","Воровские рефлексы");Dialog dialog=panelDialog("Инициатива",content);content.addView(button("Сохранить",()->{try{int value=Integer.parseInt(input.getText().toString().trim());if(value< -100||value>100)throw new NumberFormatException();vitality.put("initiative",value);sheet.put("autoInitiative",false);save();dialog.dismiss();redrawSheetKeepingScroll();}catch(NumberFormatException e){showInfo("Проверьте значение","Введите число от −100 до 100.");}catch(JSONException ignored){}},true));space(content,6);content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);}
    private void showInitiativeActions(){JSONObject sheet=current.optJSONObject("sheet"),abilities=sheet==null?null:effectiveAbilities();Integer value=initiativeValue();LinearLayout content=column();content.addView(text("Бонус инициативы: "+(value==null?"не указан":signed(value))+(sheet!=null&&sheet.optBoolean("autoInitiative")?" · автоматически":" · вручную"),14,TEXT,true));if(sheet!=null&&sheet.optBoolean("autoInitiative")&&value!=null){
            modifierLines(content,"dex");
            if(hasNamedFeature("Бдительный")||effects().alert)
                bonusLine(content,bonusFeature(hasNamedFeature("Бдительный")?"Бдительный":"Универсальность",""),signed(sheet.optInt("proficiency",CharacterRules.proficiency(combat().level))));
            int wisdom=abilityModifier(abilities.optInt("wis",10));
            if(wisdom>0)bonusLine(content,bonusFeature("Грозный налётчик",""),signed(wisdom));
        }space(content,10);Dialog dialog=panelDialog("Инициатива",content);if(value!=null){content.addView(button("Бросить к20",()->{dialog.dismiss();rollD20("Инициатива",value);},true));space(content,6);}content.addView(button("Указать вручную",()->{dialog.dismiss();editManualInitiative();},false));space(content,6);if(abilities!=null&&abilities.has("dex")){content.addView(button("Рассчитывать автоматически",()->{try{sheet.put("autoInitiative",true);save();dialog.dismiss();redrawSheetKeepingScroll();}catch(JSONException ignored){}},false));space(content,6);}content.addView(button("Закрыть",dialog::dismiss,false));showDialog(dialog);}

    private final class ProficiencyMark extends View {private int level;private final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);ProficiencyMark(int value){super(MainActivity.this);level=value;setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);}void setLevel(int value){level=value;invalidate();}@Override protected void onDraw(android.graphics.Canvas canvas){super.onDraw(canvas);float cx=getWidth()/2f,cy=getHeight()/2f;paint.setColor(GOLD);paint.setStrokeWidth(dp(2));if(level==0){paint.setStyle(android.graphics.Paint.Style.STROKE);canvas.drawCircle(cx,cy,dp(8),paint);}else{paint.setStyle(android.graphics.Paint.Style.FILL);canvas.drawCircle(cx,cy,level>1?dp(6):dp(8),paint);if(level>1){paint.setStyle(android.graphics.Paint.Style.STROKE);canvas.drawCircle(cx,cy,dp(10),paint);}}}}
    private LinearLayout proficiencyRow(String label,ProficiencyMark mark){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(0,0,dp(5),0);row.addView(mark,new LinearLayout.LayoutParams(dp(40),dp(48)));TextView title=text(label,14,TEXT,false);title.setGravity(Gravity.CENTER_VERTICAL|Gravity.LEFT);row.addView(title,new LinearLayout.LayoutParams(0,-1,1));return row;}
    private LinearLayout numberStepper(EditText input,int min,int max){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);input.setGravity(Gravity.CENTER);input.setTextSize(18);input.setSingleLine(true);input.setBackground(shape(HEADER,6));input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|(min<0?android.text.InputType.TYPE_NUMBER_FLAG_SIGNED:0));for(int delta:new int[]{-1,0,1}){if(delta==0){LinearLayout.LayoutParams middle=new LinearLayout.LayoutParams(0,-1,1);middle.setMargins(dp(6),0,dp(6),0);row.addView(input,middle);continue;}TextView control=text(delta<0?"−":"+",24,delta<0?0xffffa4a4:0xff9be3b0,true);control.setGravity(Gravity.CENTER);control.setBackground(shape(delta<0?0xff56363d:0xff355b48,6));control.setContentDescription(delta<0?"Уменьшить на 1":"Увеличить на 1");control.setOnClickListener(v->{long current;try{current=Long.parseLong(input.getText().toString().trim());}catch(NumberFormatException e){current=min;}long next=Math.max((long)min,Math.min((long)max,current+delta));input.setText(String.valueOf(next));input.setSelection(input.length());});row.addView(control,new LinearLayout.LayoutParams(dp(48),-1));}return row;}
    private void editCoinAmount(String label,JSONObject coin){LinearLayout content=column();content.addView(text(label,13,MUTED,false));space(content,8);EditText input=editorInput(coin.optString("value","0"),false);content.addView(numberStepper(input,0,999999999),new LinearLayout.LayoutParams(-1,dp(48)));space(content,12);Dialog dialog=panelDialog("Изменить значение",content);content.addView(button("Сохранить",()->{try{long number=Long.parseLong(input.getText().toString().trim());if(number<0||number>999999999)throw new NumberFormatException();coin.put("value",number);save();dialog.dismiss();redrawSheetKeepingScroll();}catch(NumberFormatException e){showInfo("Проверьте значение","Введите число от 0 до 999999999.");}catch(JSONException ignored){}},true));space(content,8);content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);}
    private void editCharacterNumber(String label,JSONObject section,String key,int min,int max){LinearLayout form=column();form.addView(text(label,13,MUTED,false));space(form,8);EditText input=inputField();input.setSingleLine(true);input.setTextSize(17);input.setTextColor(TEXT);input.setHintTextColor(MUTED);input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|(min<0?android.text.InputType.TYPE_NUMBER_FLAG_SIGNED:0));input.setPadding(dp(12),spacing(8),dp(12),spacing(8));input.setBackground(shape(HEADER,6));String original=section.optString(key,"");input.setText(original);input.setSelectAllOnFocus(true);form.addView(input,new LinearLayout.LayoutParams(-1,dp(48)));space(form,12);Dialog dialog=panelDialog("Изменить значение",form);form.addView(button("Сохранить",()->{try{String v=input.getText().toString().trim();if(v.isEmpty()){section.remove(key);}else{int value=Integer.parseInt(v);if(value<min||value>max)throw new NumberFormatException();section.put(key,value);}save();dialog.dismiss();redrawSheetKeepingScroll();}catch(Exception e){showInfo("Проверьте значение","Введите число от "+min+" до "+max+" или оставьте поле пустым.");}},true));space(form,8);form.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);}
    private void rollD20(String label,int modifier){int die=1+new java.security.SecureRandom().nextInt(20);rollResult(label,"к20: "+die+"  "+signed(modifier)+"  =  "+(die+modifier),die+modifier,null);}
    private void abilityActions(String label,String key){JSONObject abilities=characterSection("abilities");LinearLayout content=column();Dialog dialog=panelDialog(label,content);if(abilities.has(key)){int score=abilities.optInt(key),mod=abilityModifier(score);content.addView(text("Значение: "+score+"  ·  модификатор "+signed(mod),14,MUTED,false));space(content,12);content.addView(button("Бросить проверку к20",()->{dialog.dismiss();rollD20(label,mod);},true));space(content,8);}content.addView(button("Изменить характеристику",()->{dialog.dismiss();editCharacterNumber(label,abilities,key,1,30);},false));space(content,8);content.addView(button("Закрыть",dialog::dismiss,false));showDialog(dialog);}
    private TextView smallCounter(String label,Runnable action){TextView v=text(label,20,GOLD,true);v.setGravity(Gravity.CENTER);v.setBackground(shape(HEADER,6));v.setMinWidth(dp(38));v.setMinHeight(dp(38));pressAnimation(v);v.setOnClickListener(w->action.run());return v;}
    private void adjustHitPoints(int delta){JSONObject v=characterSection("vitality");if(!v.has("hp-current")){editCharacterNumber("Текущие хиты",v,"hp-current",0,9999);return;}int hp=v.optInt("hp-current",0),max=hpLimit(v);try{v.put("hp-current",Math.max(0,Math.min(max,Math.min(max,hp)+delta)));save();redrawSheetKeepingScroll();}catch(JSONException ignored){}}
    private void redrawSheetKeepingScroll(){int y=body!=null&&body.getParent() instanceof ScrollView?((ScrollView)body.getParent()).getScrollY():0;sheet();ScrollView scroll=(ScrollView)body.getParent();scroll.post(()->scroll.scrollTo(0,y));}
    private void changeCounter(JSONObject entry,String key,int delta,int minimum,int maximum){try{int now=entry.optInt(key,0);entry.put(key,Math.max(minimum,Math.min(maximum,now+delta)));save();redrawSheetKeepingScroll();}catch(JSONException ignored){}}
    private JSONArray slotClasses;
    private JSONObject prepareSlots(){
        JSONObject slots=characterSection("spellSlots");
        String cls=current.optString("class"),sub=current.optString("subclass");
        int level=Math.max(1,Math.min(20,current.optInt("level",1)));
        boolean third=("Воин".equals(cls)&&"Мистический рыцарь".equals(sub))
            ||("Плут".equals(cls)&&"Мистический ловкач".equals(sub));
        if(third&&level>=3){cls="Волшебник";level=(level+2)/3;}
        if(slotClasses==null)slotClasses=readAsset("character_classes_2024.json");
        JSONObject rule=null;
        for(int i=0;i<slotClasses.length();i++){
            JSONObject row=slotClasses.optJSONObject(i);
            if(cls.equals(row.optString("name"))){rule=row.optJSONArray("levels").optJSONObject(level-1);break;}
        }
        if(rule==null)return slots;
        JSONArray table=rule.optJSONArray("slots");
        boolean imported=current.has("lssOriginal");
        boolean hasValues=false;
        for(int n=1;n<=9;n++){
            JSONObject row=slots.optJSONObject("slots-"+n);
            if(row!=null&&row.optInt("value")>0&&!row.has("autoTotal")&&!row.optBoolean("manual"))hasValues=true;
        }
        try{
            int carried=0;
            for(int n=1;n<=9;n++){
                JSONObject row=slots.optJSONObject("slots-"+n);
                if(row!=null&&row.optBoolean("pact"))carried+=row.optInt("filled");
            }
            for(int n=1;n<=9;n++){
                String key="slots-"+n;
                JSONObject row=slots.optJSONObject(key);
                if(row!=null&&row.optBoolean("manual"))continue;
                if(imported&&hasValues&&(row==null||!row.has("autoTotal")))continue;
                boolean pact=rule.optInt("pactLevel")==n;
                int total=pact?rule.optInt("pactSlots"):table==null?0:table.optInt(n-1);
                if(row!=null&&!row.has("autoTotal")&&row.optInt("value")>0&&row.optInt("value")!=total)continue;
                if(row==null&&total==0)continue;
                if(row==null){row=new JSONObject();slots.put(key,row);}
                int used=pact?Math.max(carried,row.optInt("filled")):row.optInt("filled");
                row.put("autoTotal",total).put("value",total).put("pact",pact)
                    .put("filled",Math.max(0,Math.min(total,used)));
            }
            if(rule.optInt("pactLevel")>0){
                int tier=rule.optInt("pactLevel");
                JSONObject pact=slots.optJSONObject("slots-"+tier);
                if(pact!=null)pact.put("pact",true);
                RestRules.mergePact(current.getJSONObject("sheet"),slots,tier);
            }
        }catch(JSONException ignored){}
        return slots;
    }
    private void concentrationBar(LinearLayout parent){
        JSONObject sheet=current.optJSONObject("sheet");
        String active=sheet.optString("concentration");
        if(active.isEmpty())return;
        TextView bar=button("◈  Концентрация · "+active,()->{
            LinearLayout panel=column();Dialog dialog=panelDialog("Концентрация",panel);
            panel.addView(text(active,16,GOLD,true));space(panel,8);loadSpells();
            JSONObject spell=findSpell(active);
            if(spell!=null){
                panel.addView(text(spell.optString("durationRu"),13,MUTED,false));space(panel,8);
                panel.addView(button("Открыть заклинание",()->{dialog.dismiss();spellDetail(spell);},false));space(panel,6);
            }
            panel.addView(button("Прекратить концентрацию",()->{
                sheet.remove("concentration");save();dialog.dismiss();refreshPlayPage();
            },true));space(panel,6);panel.addView(button("Назад",dialog::dismiss,false));showDialog(dialog);
        },false);
        bar.setTextSize(13);bar.setTextColor(GOLD);parent.addView(bar);space(parent,6);
    }

    private void playFeedback(String message){
        if(root==null||!root.isAttachedToWindow())return;
        TextView label=text(message,13,TEXT,true);label.setBackground(shape(PANEL,10));
        label.setPadding(dp(16),dp(10),dp(16),dp(10));label.setGravity(Gravity.CENTER);
        label.setMaxWidth(getResources().getDisplayMetrics().widthPixels-dp(40));
        PopupWindow popup=new PopupWindow(label,-2,-2,false);
        popup.setTouchable(false);popup.setElevation(dp(6));popupMotion(popup);popups.add(popup);
        popup.showAtLocation(root,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL,0,dp(106));
        label.postDelayed(popup::dismiss,1650);
    }

    private void refreshPlayPage(){
        if(selectedTab==1)refreshCatalog();
        else if(selectedTab==0)redrawSheetKeepingScroll();
    }

    private void castOptions(JSONObject spell,Dialog card){
        int minimum=spell.optInt("level");
        String name=spell.optString("name");
        boolean focus=spell.optString("durationRu").toLowerCase(java.util.Locale.ROOT).contains("концентраци");
        JSONObject sheet=current.optJSONObject("sheet"),slots=prepareSlots();
        LinearLayout panel=column();Dialog dialog=panelDialog(name,panel);
        if(focus){
            String old=sheet.optString("concentration");
            panel.addView(text(old.isEmpty()?"Начнётся концентрация.":old.equals(name)?"Концентрация начнётся заново.":"Заменит концентрацию на «"+old+"».",14,GOLD,true));space(panel,7);
        }
        panel.addView(text(minimum>0?"Выберите ячейку. Числа показывают остаток до сотворения.":"Заговор не расходует ячейки.",13,MUTED,false));
        space(panel,8);
        LinearLayout choices=settingsList(panel);
        java.util.function.Consumer<JSONObject> cast=slot->{
            if(!dialog.isShowing()||current==null||current.optJSONObject("sheet")!=sheet)return;
            try{
                if(slot!=null){
                    if(slot.optInt("filled")>=slot.optInt("value"))return;
                    slot.put("filled",slot.optInt("filled")+1);
                }
                if(focus)sheet.put("concentration",name);
                save();dialog.dismiss();card.dismiss();refreshPlayPage();
                playFeedback(slot==null?"Без расхода ячейки":"Осталось ячеек этого уровня · "+(slot.optInt("value")-slot.optInt("filled")));
            }catch(JSONException error){showInfo("Магия","Не удалось записать расход.");}
        };
        if(minimum>0)for(int tier=minimum;tier<=9;tier++){
            JSONObject row=slots.optJSONObject("slots-"+tier);
            if(row==null||row.optInt("value")<1)continue;
            int max=row.optInt("value"),left=max-row.optInt("filled");
            TextView spend=button(tier+" ур."+(row.optBoolean("pact")?" · Договор":"")+"    "+left+" / "+max,()->cast.accept(row),left>0);
            spend.setEnabled(left>0);spend.setAlpha(left>0?1f:.5f);
            choices.addView(spend);space(choices,5);
        }
        if(minimum>0&&choices.getChildCount()==0)choices.addView(text("Нет ячеек подходящего уровня.",13,GOLD,false));
        if(minimum>0)choices.addView(text("Для ритуала или особого умения, если это разрешено правилами",12,MUTED,false));
        space(choices,5);
        choices.addView(button(minimum==0?"Начать концентрацию":"Без ячейки",()->cast.accept(null),minimum==0));
        space(panel,8);panel.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);
    }

    private void slotButton(){
        concentrationBar(body);
        JSONObject slots=prepareSlots();
        TextView trigger=button("",()->{},false);
        Runnable summary=()->{
            int total=0,used=0;
            for(int n=1;n<=9;n++){
                JSONObject row=slots.optJSONObject("slots-"+n);
                if(row!=null){total+=row.optInt("value");used+=row.optInt("filled");}
            }
            trigger.setTag(total==0);
            trigger.setText(total==0?"Настроить ячейки заклинаний":"Ячейки заклинаний   "+(total-used)+" / "+total+"   ▾");
        };
        summary.run();
        trigger.setOnClickListener(v->slotPanel(slots,summary,Boolean.TRUE.equals(trigger.getTag())));
        space(body,8);body.addView(trigger);
    }
    private void slotPanel(JSONObject slots,Runnable summary,boolean edit){
        LinearLayout wrap=column();
        Dialog dialog=panelDialog(edit?"Количество ячеек":"Ячейки заклинаний",wrap);
        wrap.addView(text(edit?"Изменения сохраняются сразу. Уменьшение лимита также ограничивает число потраченных ячеек.":"− потратить   ·   + вернуть",13,MUTED,false));
        LinearLayout list=settingsList(wrap);
        int visible=0;
        for(int n=1;n<=9;n++){
            String key="slots-"+n;
            JSONObject existing=slots.optJSONObject(key);
            if(!edit&&(existing==null||existing.optInt("value")<=0))continue;
            visible++;
            JSONObject slot=existing==null?new JSONObject():existing;
            LinearLayout row=new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(text(n+" ур."+(slot.optBoolean("pact")?" · Договор":""),14,TEXT,true),new LinearLayout.LayoutParams(0,-2,1));
            TextView counter=text("",15,GOLD,true);counter.setGravity(Gravity.CENTER);
            Runnable refresh=()->{
                int max=slot.optInt("value");
                counter.setText(edit?String.valueOf(max):(max-slot.optInt("filled"))+" / "+max);
            };
            refresh.run();
            java.util.function.IntConsumer adjust=delta->{
                int max=slot.optInt("value"),used=slot.optInt("filled");
                if(edit)max=Math.max(0,Math.min(99,max+delta));else used-=delta;
                used=Math.max(0,Math.min(max,used));
                if(max==slot.optInt("value")&&used==slot.optInt("filled"))return;
                try{
                    if(edit){slot.put("manual",true);}
                    slots.put(key,slot.put("value",max).put("filled",used));
                    save();refresh.run();summary.run();
                }catch(JSONException ignored){}
            };
            row.addView(smallCounter("−",()->adjust.accept(-1)),new LinearLayout.LayoutParams(dp(42),dp(44)));
            row.addView(counter,new LinearLayout.LayoutParams(dp(74),dp(44)));
            row.addView(smallCounter("+",()->adjust.accept(1)),new LinearLayout.LayoutParams(dp(42),dp(44)));
            list.addView(row);space(list,6);
        }
        if(edit){
            list.addView(button("По таблице класса",()->{
                LinearLayout panel=column();
                Dialog confirm=panelDialog("Пересчитать ячейки?",panel);
                panel.addView(text("Это заменит ручные и импортированные лимиты таблицей текущего класса. Расход сохранится в пределах новых лимитов.",14,TEXT,false));
                space(panel,10);
                panel.addView(button("Пересчитать",()->{
                    try{
                        for(int i=1;i<=9;i++){
                            JSONObject row=slots.optJSONObject("slots-"+i);
                            if(row==null)continue;
                            row.remove("manual");row.put("autoTotal",0);
                        }
                        prepareSlots();save();summary.run();
                        confirm.dismiss();dialog.dismiss();slotPanel(slots,summary,false);
                    }catch(JSONException ignored){}
                },true));
                space(panel,6);panel.addView(button("Отмена",confirm::dismiss,false));showDialog(confirm);
            },false));space(list,6);
        }
        if(visible==0)list.addView(text("Для этого персонажа ячейки пока не заданы.",14,MUTED,false));
        if(!edit&&visible>0){
            wrap.addView(button("Восстановить все",()->{
                LinearLayout question=column();Dialog ask=panelDialog("Вернуть все ячейки?",question);
                question.addView(text("Изменятся только ячейки заклинаний. Хиты и остальные ресурсы останутся прежними.",14,MUTED,false));space(question,8);
                question.addView(button("Восстановить",()->{
                try{
                    for(int i=1;i<=9;i++){
                        JSONObject slot=slots.optJSONObject("slots-"+i);
                        if(slot!=null)slot.put("filled",0);
                    }
                    save();summary.run();ask.dismiss();dialog.dismiss();
                }catch(JSONException ignored){}
                },true));space(question,6);question.addView(button("Отмена",ask::dismiss,false));showDialog(ask);
            },false));space(wrap,6);
        }
        wrap.addView(button(edit?"Готово":"Изменить количество",()->{
            dialog.dismiss();slotPanel(slots,summary,!edit);
        },edit));
        space(wrap,6);wrap.addView(button("Закрыть",dialog::dismiss,!edit));showDialog(dialog);
    }

    private void showConditions(){
        JSONObject sheet=current.optJSONObject("sheet");
        if(sheet==null)return;
        java.util.LinkedHashSet<String> selected=new java.util.LinkedHashSet<>();
        JSONArray original=sheet.optJSONArray("conditions");
        if(original!=null)for(int i=0;i<original.length();i++)selected.add(original.optString(i));
        LinearLayout content=column(),options=column();
        ScrollView scroll=new ScrollView(this);
        scroll.addView(options);
        content.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(420),getResources().getDisplayMetrics().heightPixels/2)));
        Dialog dialog=panelDialog("Состояния",content);
        java.util.Set<String> extras=new java.util.LinkedHashSet<>(selected);
        for(int i=0;i<ReferenceBook.CONDITIONS.length;i++){
            String title=ReferenceBook.CONDITIONS[i],key=ReferenceBook.CONDITION_KEYS[i];
            String stored=selected.contains(title)?title:key;
            extras.remove(stored);
            LinearLayout row=new LinearLayout(this);
            row.setBaselineAligned(false);
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView option=button(title,()->{},false);
            option.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            option.setPadding(dp(9),spacing(8),dp(5),spacing(8));
            option.setMinHeight(dp(50));
            stateIcon(option,i);
            option.setCompoundDrawablePadding(dp(8));
            Runnable display=()->{
                boolean active=selected.contains(stored);
                option.setSelected(active);
                option.setText(active?title+"  ✓":title);
                option.setBackground(shape(active?PRIMARY:HEADER,6));
                option.setContentDescription(title+(active?", выбрано":", не выбрано"));
            };
            display.run();
            option.setOnClickListener(v->{
                if(!selected.add(stored))selected.remove(stored);
                display.run();
            });
            row.addView(option,new LinearLayout.LayoutParams(0,-2,1));
            TextView info=text("ⓘ",23,GOLD,true);
            info.setGravity(Gravity.CENTER);
            info.setContentDescription("Описание состояния: "+title);
            info.setBackground(shape(HEADER,6));
            pressAnimation(info);
            int index=i;
            info.setOnClickListener(v->{
                JSONObject state=states().optJSONObject(index);
                if(state!=null)equipmentHint(row,title,state.optString("description"));
            });
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(48),-1);
            lp.leftMargin=dp(5);
            row.addView(info,lp);
            options.addView(row);
            space(options,6);
        }
        for(String extra:extras){
            TextView option=button("✓  "+extra+" · из файла",()->{},true);
            option.setOnClickListener(v->{selected.remove(extra);v.setVisibility(View.GONE);});
            options.addView(option);
            space(options,5);
        }
        space(content,8);
        content.addView(button("Применить",()->{
            try{
                sheet.put("conditions",new JSONArray(selected));
                save();
                dialog.dismiss();
                redrawSheetKeepingScroll();
            }catch(JSONException error){showInfo("Состояния","Не удалось сохранить состояния.");}
        },true));
        space(content,8);
        content.addView(button("Отмена",dialog::dismiss,false));
        showDialog(dialog);
    }
    private void renderConditions(){JSONObject sheet=current.optJSONObject("sheet");if(sheet==null)return;JSONArray conditions=sheet.optJSONArray("conditions");int count=conditions==null?0:conditions.length();boolean inspiration=sheet.optBoolean("inspiration",false);LinearLayout row=new LinearLayout(this);TextView condition=button("Состояния · "+(count==0?"нет":count),this::showConditions,false);row.addView(condition,new LinearLayout.LayoutParams(0,dp(48),1));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(48),1);p.setMargins(dp(7),0,0,0);TextView inspire=button(inspiration?"✦ Вдохновение":"Вдохновение",()->{try{sheet.put("inspiration",!sheet.optBoolean("inspiration",false));save();redrawSheetKeepingScroll();}catch(JSONException ignored){}},inspiration);inspire.setContentDescription(inspiration?"Вдохновение есть, нажмите чтобы потратить":"Вдохновения нет, нажмите чтобы добавить");row.addView(inspire,p);body.addView(row);space(body,10);}
    private String spellAbilityKey(String raw){String v=raw==null?"":raw.trim().toLowerCase(java.util.Locale.ROOT).replace('ё','е');String[] keys={"str","dex","con","int","wis","cha"},names={"сила","ловкость","телосложение","интеллект","мудрость","харизма"},english={"strength","dexterity","constitution","intelligence","wisdom","charisma"},shorts={"сил","лов","тел","инт","мдр","хар"};for(int i=0;i<keys.length;i++)if(v.equals(keys[i])||v.equals(names[i])||v.equals(english[i])||v.equals(shorts[i]))return keys[i];return "";}
    private String spellAbilityName(String key){String[] keys={"str","dex","con","int","wis","cha"},names={"Сила","Ловкость","Телосложение","Интеллект","Мудрость","Харизма"};for(int i=0;i<keys.length;i++)if(keys[i].equals(key))return names[i];return "";}
    private void renderCastingInfo(){JSONObject casting=characterSection("casting"),abilities=effectiveAbilities(),sheet=current.optJSONObject("sheet");JSONObject base=casting.optJSONObject("base");String original=base==null?"":base.optString("value");String key=spellAbilityKey(original);if(key.isEmpty()&&base!=null)key=spellAbilityKey(base.optString("code"));if(key.isEmpty()&&combat().traits.contains("Врождённое чародейство"))key="cha";String name=spellAbilityName(key);if(name.isEmpty()&&!original.isEmpty())name=original;int proficiency=sheet.optInt("proficiency",2+(current.optInt("level",1)-1)/4);boolean available=!key.isEmpty()&&abilities.has(key);int modifier=available?abilityModifier(abilities.optInt(key)):0;LinearLayout c=card(body);editableHeading(c,"МАГИЯ",()->editCasting(casting));space(c,2);c.addView(text("Характеристика: "+(name.isEmpty()?"не выбрана":name),13,TEXT,true));space(c,8);String[] labels={"МОДИФИКАТОР","СЛ СПАСБРОСКА","БОНУС АТАКИ"},values={available?signed(modifier):"—",available?String.valueOf(8+modifier+proficiency+(sorceryActive()?1:0)):"—",available?signed(modifier+proficiency):"—"};LinearLayout row=new LinearLayout(this);for(int i=0;i<labels.length;i++){LinearLayout cell=column();cell.setGravity(Gravity.CENTER);cell.setBackground(shape(HEADER,6));TextView v=text(values[i],16,TEXT,true);v.setGravity(Gravity.CENTER);cell.addView(v);TextView label=text(labels[i],9,GOLD,true);label.setGravity(Gravity.CENTER);label.setSingleLine(true);label.setHorizontallyScrolling(false);label.setAutoSizeTextTypeUniformWithConfiguration(7,9,1,android.util.TypedValue.COMPLEX_UNIT_SP);cell.addView(label,new LinearLayout.LayoutParams(-1,-2));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(54),1);if(i>0)p.setMargins(dp(5),0,0,0);row.addView(cell,p);}c.addView(row);if(!available){space(c,5);c.addView(text("Выберите характеристику и укажите её значение.",11,MUTED,false));}spellBonusLines(c);if(sorceryActive())bonusLine(c,bonusFeature("Врождённое чародейство",""),"+1 · СЛ");
        if(available){
            final String castingKey=key;
            space(c,6);
            c.addView(button("Бросок атаки заклинанием",()->attackRoll("Атака заклинанием",modifier+proficiency,panel->{
                panel.addView(text(spellAbilityName(castingKey)+" "+signed(modifier)+"  ·  Владение "+signed(proficiency),12,MUTED,false));
                modifierLines(panel,castingKey);hintLines(panel,"Направленный удар","Непревзойдённый навык");
            }),false));
        }
        String savedDc=wrappedValue(casting,"save"),savedAttack=wrappedValue(casting,"mod");if(!savedDc.isEmpty()||!savedAttack.isEmpty()){space(c,5);c.addView(text("Значения из листа: "+(savedDc.isEmpty()?"":"СЛ "+savedDc)+(savedDc.isEmpty()||savedAttack.isEmpty()?"":" · ")+(savedAttack.isEmpty()?"":"атака "+savedAttack),11,MUTED,false));}space(c,5);c.addView(text("Учтены изменения характеристик от особенностей. Для отдельных заклинаний характеристика может отличаться.",11,MUTED,false));}
    private void renderCharacterOverview(){JSONObject abilities=effectiveAbilities(),vitality=characterSection("vitality");LinearLayout grid=card(body);grid.addView(text("ХАРАКТЕРИСТИКИ",11,GOLD,true));space(grid,9);String[] keys={"str","dex","con","int","wis","cha"},shorts={"СИЛ","ЛОВ","ТЕЛ","ИНТ","МДР","ХАР"},labels={"Сила","Ловкость","Телосложение","Интеллект","Мудрость","Харизма"};for(int row=0;row<2;row++){LinearLayout rowView=new LinearLayout(this);for(int col=0;col<3;col++){int n=row*3+col;LinearLayout cell=column();cell.setGravity(Gravity.CENTER);cell.setPadding(dp(4),spacing(7),dp(4),spacing(7));cell.setBackground(shape(HEADER,7));cell.addView(text(shorts[n]+(expandedAbility.equals(keys[n])?"  ▴":"  ▾"),11,GOLD,true));space(cell,3);boolean present=abilities.has(keys[n]);cell.addView(text(present?signed(abilityModifier(abilities.optInt(keys[n]))):"—",20,TEXT,true));cell.addView(text(present?String.valueOf(abilities.optInt(keys[n])):"задать",11,MUTED,false));cell.setContentDescription(labels[n]+(present?", "+abilities.optInt(keys[n]):", не задана"));cell.setOnClickListener(w->{expandedAbility=expandedAbility.equals(keys[n])?"":keys[n];redrawSheetKeepingScroll();});pressAnimation(cell);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(78),1);if(col>0)p.setMargins(dp(6),0,0,0);rowView.addView(cell,p);}grid.addView(rowView);for(int col=0;col<3;col++){int n=row*3+col;if(expandedAbility.equals(keys[n]))renderAbilityDetails(grid,keys[n],labels[n]);}if(row==0)space(grid,6);}
        LinearLayout battle=card(body);LinearLayout hp=new LinearLayout(this);hp.setGravity(Gravity.CENTER_VERTICAL);LinearLayout hpLabel=column();hpLabel.addView(text("ХИТЫ",11,GOLD,true));String currentHp=vitality.optString("hp-current","—"),maxHp=vitality.optString("hp-max","—");hpLabel.addView(text(currentHp+" / "+maxHp,21,TEXT,true));hpLabel.setContentDescription("Хиты "+currentHp+" из "+maxHp+", изменить");hpLabel.setOnClickListener(v->editCharacterNumber("Текущие хиты",vitality,"hp-current",0,9999));hp.addView(hpLabel,new LinearLayout.LayoutParams(0,-2,1));TextView minus=smallCounter("−",()->adjustHitPoints(-1));minus.setContentDescription("Уменьшить хиты на один");hp.addView(minus,new LinearLayout.LayoutParams(dp(42),dp(42)));LinearLayout.LayoutParams plusP=new LinearLayout.LayoutParams(dp(42),dp(42));plusP.setMargins(dp(7),0,0,0);TextView plus=smallCounter("+",()->adjustHitPoints(1));plus.setContentDescription("Увеличить хиты на один");hp.addView(plus,plusP);battle.addView(hp);space(battle,10);LinearLayout metrics=new LinearLayout(this);String[] metricKeys={"hp-max","hp-temp","speed","initiative"},metricLabels={"МАКС","ВРЕМ.","СКОР.","ИНИЦ."},metricNames={"Максимум хитов","Временные хиты","Скорость в футах","Инициатива"};for(int i=0;i<metricKeys.length;i++){final int index=i;LinearLayout cell=column();cell.setGravity(Gravity.CENTER);cell.setPadding(dp(2),dp(5),dp(2),dp(5));cell.setBackground(shape(HEADER,5));cell.addView(text(metricLabels[i],9,GOLD,true));space(cell,2);cell.addView(text(i==3?initiativeDisplay():vitality.optString(metricKeys[i],"—"),14,TEXT,true));cell.setContentDescription(metricNames[i]+", изменить");cell.setOnClickListener(w->{if(index==3)showInitiativeActions();else editCharacterNumber(metricNames[index],vitality,metricKeys[index],0,9999);});LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(50),1);if(i>0)p.setMargins(dp(4),0,0,0);metrics.addView(cell,p);}battle.addView(metrics);}
    private int orderSkillBonus(JSONObject sheet,String skill){if(sheet==null||current==null)return 0;JSONObject choices=sheet.optJSONObject("creationChoices"),abilities=effectiveAbilities();if(abilities==null||!abilities.has("wis"))return 0;return CharacterRules.orderSkillBonus(current.optString("class"),effects().order.isEmpty()?(choices==null?"":choices.optString("order")):effects().order,skill,abilities.optInt("wis"));}
    private int skillProficiency(int proficiency,int mastery){return CharacterRules.skillProficiencyBonus(proficiency,mastery,hasNamedFeature("Мастер на все руки")||current!=null&&"Бард".equals(current.optString("class"))&&current.optInt("level",1)>=2);}
    private int proficiencyMultiplier(JSONObject object){if(object==null)return 0;Object value=object.opt("isProf");if(value instanceof Boolean)return (Boolean)value?1:0;return Math.max(0,Math.min(2,object.optInt("isProf",0)));}
    private void renderSkills(){JSONObject sheet=current.optJSONObject("sheet");if(sheet==null)return;JSONObject abilities=sheet.optJSONObject("abilities"),skills=sheet.optJSONObject("skills"),saves=sheet.optJSONObject("saves");if(abilities==null||abilities.length()==0)return;int proficiency=sheet.optInt("proficiency",2+(current.optInt("level",1)-1)/4);LinearLayout group=card(body);LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.addView(text("НАВЫКИ И СПАСБРОСКИ",11,GOLD,true),new LinearLayout.LayoutParams(0,-2,1));TextView arrow=text("▾",18,GOLD,true);header.addView(arrow);group.addView(header);Fold content=new Fold();content.setVisibility(View.GONE);group.addView(content);header.setContentDescription("Развернуть навыки и спасброски");header.setOnClickListener(w->{boolean show=!foldedOpen(content);unfold(content,show,null);arrow.setText(show?"▴":"▾");header.setContentDescription((show?"Свернуть":"Развернуть")+" навыки и спасброски");});String[] keys={"acrobatics","animal handling","arcana","athletics","deception","history","insight","intimidation","investigation","medicine","nature","perception","performance","persuasion","religion","sleight of hand","stealth","survival"},labels={"Акробатика","Уход за животными","Тайная магия","Атлетика","Обман","История","Проницательность","Запугивание","Расследование","Медицина","Природа","Восприятие","Выступление","Убеждение","Религия","Ловкость рук","Скрытность","Выживание"},bases={"dex","wis","int","str","cha","int","wis","cha","int","wis","int","wis","cha","cha","int","dex","dex","wis"};space(content,8);content.addView(text("Бонус мастерства: "+signed(proficiency)+" · нажмите для броска",12,MUTED,false));for(int i=0;i<keys.length;i++){final int n=i;String base=bases[i];if(!abilities.has(base))continue;JSONObject skill=skills==null?null:skills.optJSONObject(keys[i]);int mult=proficiencyMultiplier(skill),modifier=abilityModifier(abilities.optInt(base))+skillProficiency(proficiency,mult);TextView item=text((mult>0?"◆  ":"◇  ")+labels[i]+"    "+signed(modifier),13,TEXT,false);item.setPadding(dp(5),spacing(8),dp(5),spacing(8));item.setOnClickListener(w->rollD20(labels[n],modifier));content.addView(item);}space(content,6);content.addView(text("СПАСБРОСКИ",11,GOLD,true));String[] akeys={"str","dex","con","int","wis","cha"},anames={"Сила","Ловкость","Телосложение","Интеллект","Мудрость","Харизма"};for(int i=0;i<akeys.length;i++){final int n=i;if(!abilities.has(akeys[i]))continue;JSONObject entry=saves==null?null:saves.optJSONObject(akeys[i]);int mult=proficiencyMultiplier(entry),modifier=abilityModifier(abilities.optInt(akeys[i]))+proficiency*mult;TextView item=text((mult>0?"◆  ":"◇  ")+anames[i]+"    "+signed(modifier),13,TEXT,false);item.setPadding(dp(5),spacing(8),dp(5),spacing(8));item.setOnClickListener(w->rollD20("Спасбросок: "+anames[n],modifier));content.addView(item);}content.addView(text("Бонусы предметов и эффектов пока не учитываются автоматически.",11,MUTED,false));}

    private LinearLayout expandable(String key,String title){LinearLayout box=card(body);LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);TextView name=text(title,13,GOLD,true);header.addView(name,new LinearLayout.LayoutParams(0,-2,1));TextView arrow=text(expandedSheetSections.contains(key)?"▴":"▾",20,GOLD,true);header.addView(arrow);header.setPadding(0,dp(6),0,dp(6));box.addView(header);Fold content=new Fold();box.addView(content);content.setVisibility(expandedSheetSections.contains(key)?View.VISIBLE:View.GONE);header.setOnClickListener(v->{boolean open=!foldedOpen(content);if(open)expandedSheetSections.add(key);else expandedSheetSections.remove(key);unfold(content,open,null);arrow.setText(open?"▴":"▾");});return content;}
    private void renderAbilityDetails(LinearLayout grid,String key,String label){JSONObject sheet=current.optJSONObject("sheet"),abilities=effectiveAbilities(),skills=sheet.optJSONObject("skills"),saves=sheet.optJSONObject("saves");LinearLayout area=column();area.setPadding(dp(9),spacing(8),dp(9),spacing(8));area.setBackground(shape(PANEL,6));grid.addView(area);area.addView(button(label+" · бросок / изменить",()->abilityActions(label,key),false));if(!abilities.has(key)){area.addView(text("Задайте характеристику для расчёта.",12,MUTED,false));return;}int prof=sheet.optInt("proficiency",2+(current.optInt("level",1)-1)/4),base=abilityModifier(abilities.optInt(key));JSONObject save=saves==null?null:saves.optJSONObject(key);int saveMult=proficiencyMultiplier(save),saveBonus=base+prof*saveMult+protection();TextView saving=text((saveMult>0?"◆  ":"◇  ")+"Спасбросок  "+signed(saveBonus),13,TEXT,true);saving.setPadding(dp(4),spacing(10),dp(4),spacing(10));saving.setOnClickListener(v->rollD20("Спасбросок: "+label,saveBonus));area.addView(saving);String[] keys={"acrobatics","animal handling","arcana","athletics","deception","history","insight","intimidation","investigation","medicine","nature","perception","performance","persuasion","religion","sleight of hand","stealth","survival"},labels={"Акробатика","Уход за животными","Тайная магия","Атлетика","Обман","История","Проницательность","Запугивание","Расследование","Медицина","Природа","Восприятие","Выступление","Убеждение","Религия","Ловкость рук","Скрытность","Выживание"},bases={"dex","wis","int","str","cha","int","wis","cha","int","wis","int","wis","cha","cha","int","dex","dex","wis"};for(int i=0;i<keys.length;i++){if(!key.equals(bases[i]))continue;JSONObject entry=skills==null?null:skills.optJSONObject(keys[i]);int mult=proficiencyMultiplier(entry),bonus=base+charm(key)+skillProficiency(prof,mult)+orderSkillBonus(sheet,keys[i]);String skillName=labels[i];TextView item=text((mult>0?"◆  ":"◇  ")+skillName+"  "+signed(bonus),13,TEXT,false);item.setPadding(dp(4),spacing(9),dp(4),spacing(9));item.setOnClickListener(v->rollD20(skillName,bonus));area.addView(item);}area.addView(text("Бонус мастерства "+signed(prof)+"; эффекты предметов не учтены.",11,MUTED,false));}

    private void chooseArmor(){JSONObject state=characterSection("armor");if(equipmentData==null)equipmentData=includeCustom(readAsset("equipment.json"),1);LinearLayout content=column();ScrollView scroll=new ScrollView(this);LinearLayout options=column();scroll.addView(options);content.addView(scroll,new LinearLayout.LayoutParams(-1,dp(320)));Dialog dialog=panelDialog("Доспех",content);content.addView(text("Щит учитывается при выборе обычного доспеха. КД из листа вводится целиком.",11,MUTED,false));Runnable chooseManual=()->{try{state.put("mode","imported");clearWorn(state);state.put("name","КД из листа");save();dialog.dismiss();redrawSheetKeepingScroll();}catch(JSONException ignored){}};options.addView(button("КД из листа / особая защита",chooseManual,false));space(options,5);options.addView(button("Без доспеха · авторасчёт",()->setArmor(state,dialog,"unarmored","Без доспеха",10),false));space(options,5);for(int i=0;i<equipmentData.length();i++){JSONObject item=equipmentData.optJSONObject(i);if(item==null||!item.has("armor")||item.optString("category").equals("Щит"))continue;String category=item.optString("category"),mode=category.startsWith("Лёгкий")?"light":category.startsWith("Средний")?"medium":"heavy",name=item.optString("name"),raw=item.optString("armor");int base;try{base=Integer.parseInt(raw.split(" ")[0]);}catch(Exception e){continue;}options.addView(button(name+" · "+raw,()->setArmor(state,dialog,mode,name,base),false));space(options,5);}space(content,8);boolean shield=state.optBoolean("shield");content.addView(button(shield?"✓ "+state.optString("shieldName","Щит")+" (+"+(2+state.optInt("shieldBonus"))+")":"Щит не надет",()->{try{state.put("shield",!state.optBoolean("shield"));state.remove("shieldBonus");state.remove("shieldId");state.remove("shieldName");save();dialog.dismiss();redrawSheetKeepingScroll();chooseArmor();}catch(JSONException ignored){}},shield));space(content,6);content.addView(button("Закрыть",dialog::dismiss,false));showDialog(dialog);}
    private void setArmor(JSONObject state,Dialog dialog,String mode,String name,int base){
        state.remove("armorId");state.remove("armorBonus");state.remove("baseName");
        applyArmor(state,dialog,mode,name,base);
    }
    private void applyArmor(JSONObject state,Dialog dialog,String mode,String name,int base){try{state.put("mode",mode);state.put("name",name);state.put("base",base);state.remove("formula");save();dialog.dismiss();redrawSheetKeepingScroll();}catch(JSONException ignored){}}
    private String featureGroup(JSONObject item){String category=item.optString("category");if(!category.isEmpty())return category;String block=item.optString("lssBlock"),label=item.optString("lssLabel").toLowerCase(java.util.Locale.ROOT);if(label.contains("рас"))return "Раса";if(label.contains("класс"))return "Класс";if(label.contains("предыстор"))return "Предыстория";if(block.equals("feats"))return "Черты";return item.optString("source").equals("lss")?"Не определено":"Свои особенности";}
    private void enrichFeatureOrigins(){JSONObject original=current.optJSONObject("lssOriginal");JSONArray features=current.optJSONArray("features");if(original==null||features==null)return;boolean needed=false;for(int i=0;i<features.length();i++){JSONObject f=features.optJSONObject(i);if(f!=null&&f.optString("source").equals("lss")&&!f.has("lssBlock")){needed=true;break;}}if(!needed)return;try{JSONObject data=original.optJSONObject("data");if(data==null&&original.opt("data") instanceof String)data=new JSONObject(original.optString("data"));JSONObject blocks=data==null?null:data.optJSONObject("text");if(blocks==null)return;for(int i=0;i<features.length();i++){JSONObject f=features.optJSONObject(i);if(f==null||!f.optString("source").equals("lss")||f.has("lssBlock"))continue;String title=f.optString("title").toLowerCase(java.util.Locale.ROOT);for(String key:new String[]{"features","traits","allies","feats","attacks","items"}){JSONObject block=blocks.optJSONObject(key);if(block==null||title.isEmpty()||!LssImporter.textBlock(blocks,key).toLowerCase(java.util.Locale.ROOT).contains(title))continue;f.put("lssBlock",key);f.put("lssLabel",block.optString("customLabel"));break;}if(!f.has("lssBlock"))f.put("lssBlock","");}save();}catch(Exception ignored){}}
    private void renderFeatures(){loadGuideData();enrichFeatureOrigins();JSONArray arr=current.optJSONArray("features");if(arr==null){arr=new JSONArray();try{current.put("features",arr);}catch(JSONException ignored){}}final JSONArray features=arr;LinearLayout box=card(body);LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);top.addView(text("ОСОБЕННОСТИ",12,GOLD,true),new LinearLayout.LayoutParams(0,-2,1));TextView add=editIcon("Добавить особенность",()->editFeature(null,features,-1));add.setText("+");top.addView(add,new LinearLayout.LayoutParams(dp(42),dp(42)));box.addView(top);if(features.length()==0)box.addView(text("Особенностей пока нет.",13,MUTED,false));for(String group:new String[]{"Класс","Подкласс","Раса","Предыстория","Черты","Свои особенности","Не определено"}){boolean has=false;for(int i=0;i<features.length();i++){JSONObject f=features.optJSONObject(i);if(f!=null&&StartingFeatures.active(f,current.optInt("level",1))&&featureGroup(f).equals(group)){has=true;break;}}if(!has)continue;space(box,8);box.addView(text(group.toUpperCase(java.util.Locale.ROOT),10,GOLD,true));space(box,3);for(int i=0;i<features.length();i++){JSONObject item=features.optJSONObject(i);if(item==null||!StartingFeatures.active(item,current.optInt("level",1))||!featureGroup(item).equals(group))continue;final int index=i;LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setBackground(shape(HEADER,6));TextView feature=text(item.optString("title")+(item.optBoolean("needsChoice")?"  ·  Выбрать":"")+"  ⓘ",13,TEXT,true);feature.setPadding(dp(10),dp(5),dp(4),dp(5));feature.setOnClickListener(v->featurePopup(feature,item,features,index));feature.setMinHeight(dp(42));feature.setGravity(Gravity.CENTER_VERTICAL);row.setBaselineAligned(false);row.addView(feature,new LinearLayout.LayoutParams(0,-2,1));row.addView(editIcon("Редактировать особенность "+item.optString("title"),()->editFeature(item,features,index)),new LinearLayout.LayoutParams(dp(42),dp(42)));box.addView(row);space(box,4);}}}
    private void chooseFeatureGroup(JSONObject item){LinearLayout content=column();Dialog dialog=panelDialog("Источник особенности",content);for(String group:new String[]{"Класс","Подкласс","Раса","Предыстория","Черты","Свои особенности","Не определено"}){content.addView(button(group,()->{try{item.put("category",group);save();dialog.dismiss();redrawSheetKeepingScroll();}catch(JSONException ignored){}},false));space(content,4);}showDialog(dialog);}
    private void renderImportedDetails(){JSONObject sheet=current.optJSONObject("sheet");if(sheet==null)return;JSONObject notes=sheet.optJSONObject("notes");JSONArray weapons=sheet.optJSONArray("weapons");LinearLayout weaponBox=expandable("weapons","ОРУЖИЕ");if(weapons==null||weapons.length()==0)weaponBox.addView(text("Оружие не указано в листе.",13,MUTED,false));else{LinearLayout heading=new LinearLayout(this);for(String t:new String[]{"НАЗВАНИЕ","АТАКА","УРОН"}){TextView h=text(t,10,GOLD,true);heading.addView(h,new LinearLayout.LayoutParams(0,-2,t.equals("НАЗВАНИЕ")?1.5f:1f));}weaponBox.addView(heading);for(int i=0;i<weapons.length();i++){JSONObject w=weapons.optJSONObject(i);if(w==null)continue;LinearLayout row=new LinearLayout(this);row.setPadding(0,dp(9),0,dp(9));for(String[] field:new String[][]{{"name","1.5"},{"mod","1"},{"dmg","1"}}){JSONObject val=w.optJSONObject(field[0]);String v=val==null?"—":val.optString("value","—");if(field[0].equals("dmg")){JSONObject type=w.optJSONObject("dmgType");if(type!=null&&!type.optString("value").isEmpty())v+="\n"+type.optString("value");}row.addView(text(v,13,TEXT,field[0].equals("name")),new LinearLayout.LayoutParams(0,-2,Float.parseFloat(field[1])));}weaponBox.addView(row);}}
        LinearLayout equipment=expandable("inventory","СНАРЯЖЕНИЕ");JSONObject coins=sheet.optJSONObject("coins");StringBuilder money=new StringBuilder();if(coins!=null){String[] ck={"gp","sp","cp","ep","pp"},cl={"ЗМ","СМ","ММ","ЭМ","ПМ"};for(int i=0;i<ck.length;i++){JSONObject c=coins.optJSONObject(ck[i]);if(c!=null&&c.optDouble("value",0)!=0){if(money.length()>0)money.append(" · ");money.append(c.optString("value")).append(" ").append(cl[i]);}}}if(money.length()>0)equipment.addView(text(money.toString(),13,GOLD,true));String gear=notes==null?"":notes.optString("equipment");equipment.addView(text(gear.isEmpty()?"Снаряжение не указано.":gear,13,TEXT,false));LinearLayout prof=expandable("proficiencies","ВЛАДЕНИЯ И ЯЗЫКИ");String proficiency=notes==null?"":notes.optString("prof");prof.addView(text(proficiency.isEmpty()?"Владения не указаны.":proficiency,13,TEXT,false));if(notes!=null){StringBuilder details=new StringBuilder();String[] keys={"personality","ideals","flaws","bonds","quests","background","appearance","notes-1","notes-2","notes-3"},labels={"Характер","Идеалы","Слабости","Привязанности","Цели","Предыстория","Внешность","Заметка","Заметка","Заметка"};for(int i=0;i<keys.length;i++){String v=notes.optString(keys[i]);if(v.isEmpty())continue;if(details.length()>0)details.append("\n\n");details.append(labels[i]).append(":\n").append(v);}if(details.length()>0){String value=details.toString();body.addView(button("О персонаже  ›",()->showLongInfo("О персонаже",value),false));space(body,8);}}}
    private void showLongInfo(String title,String message){LinearLayout content=column();ScrollView scroll=new ScrollView(this);TextView value=text(message,14,TEXT,false);if(paper())value.setTypeface(bookFonts().body);value.setLineSpacing(dp(3),1f);scroll.addView(value);content.addView(scroll,new LinearLayout.LayoutParams(-1,dp(300)));space(content,12);Dialog dialog=panelDialog(title,content);content.addView(button("Закрыть",dialog::dismiss,true));showDialog(dialog);}
    private void chooseHeritage(JSONObject source,JSONObject old){
        JSONObject hero=current;
        JSONArray options=source.optJSONArray("features");
        LinearLayout form=column();
        String[] names=new String[options.length()];
        int active=0;
        for(int i=0;i<names.length;i++){
            names[i]=options.optJSONObject(i).optString("title");
            if(names[i].equals(featureTitle(old)))active=i;
        }
        Choice choice=select(form,"Происхождение",names);
        choice.selected=active;
        choice.refresh();
        TextView info=text(old.optString("description"),13,TEXT,false);
        choice.onChange(index->info.setText(options.optJSONObject(index).optString("description")));
        ScrollView scroll=new ScrollView(this);
        scroll.addView(info);
        form.addView(scroll,new LinearLayout.LayoutParams(-1,dp(140)));
        space(form,8);
        Dialog dialog=panelDialog(source.optString("name"),form);
        form.addView(button("Сохранить выбор",()->{
            String name=names[choice.selected];
            if(current!=hero||name.equals(featureTitle(old))){dialog.dismiss();return;}
            try{
                JSONArray rows=hero.getJSONArray("features"),replacement=new JSONArray();
                StartingFeatures.add(replacement,source,"Раса",hero.getInt("level"),name,"",hero.getJSONObject("sheet"),"","");
                for(int i=0;i<rows.length();i++)if(rows.optJSONObject(i)==old){
                    rows.put(i,replacement.getJSONObject(0));
                    hero.put("subspecies",name);
                    save();dialog.dismiss();redrawSheetKeepingScroll();return;
                }
            }catch(JSONException error){showInfo("Ошибка","Не удалось изменить происхождение.");}
        },true));
        space(form,6);
        form.addView(button("Отмена",dialog::dismiss,false));
        showDialog(dialog);
    }

    private boolean canSelectFeature(JSONObject source,JSONObject feature,JSONObject saved){
        if(!StartingFeatures.selectable(feature))return false;
        String title=feature.optString("title");
        if("Железный разум".equals(title))
            return proficiencyMultiplier(characterSection("saves").optJSONObject("wis"))>0||
                projectEffects(current.optInt("level",1),saved).saves.contains("wis");
        return true;
    }

    private void featureChoiceButton(LinearLayout panel,PopupWindow popup,JSONObject item){
        String id=item.optString("guideId");
        String[] parts=id.split("/");
        if(parts.length!=4||"Черты".equals(parts[0]))return;
        if(guideClasses==null||guideRaces==null){
            loadGuideData();
            TextView waiting=text("Загружаем варианты…",12,MUTED,false);
            panel.addView(waiting);
            waiting.postDelayed(()->{
                if(!popup.isShowing())return;
                panel.removeView(waiting);
                featureChoiceButton(panel,popup,item);
            },150);
            return;
        }
        JSONObject entry=StartingFeatures.find("Раса".equals(parts[0])?guideRaces:guideClasses,parts[1]);
        if("Подкласс".equals(parts[0]))for(int i=0;i<guideClasses.length();i++){
            entry=StartingFeatures.find(guideClasses.optJSONObject(i).optJSONArray("subs"),parts[1]);
            if(entry!=null)break;
        }
        if(entry==null)return;
        final JSONObject source=entry;
        JSONObject f=StartingFeatures.lookup(source,id,parts[0]);
        if(f==null)return;
        if(source.optBoolean("selectOne")&&parts[1].equals(current.optString("species"))){
            space(panel,8);
            panel.addView(button("Сменить происхождение",()->{
                popup.dismiss();
                chooseHeritage(source,item);
            },true));
        }
        if(!canSelectFeature(source,f,item))return;
        boolean spellList=item.optBoolean("starterSpellList");
        String label=spellList?"Открыть мои заклинания":item.optString("guideChoice").isEmpty()?
                ("Избранный враг".equals(parts[2])?"Выбрать врага для отыгрыша":"Выбрать вариант"):"Изменить выбор";
        space(panel,8);
        panel.addView(button(label,()->{
            popup.dismiss();
            if(spellList){mySpells=true;goTab(1);return;}
            chooseGuideFeature(source,f,f,id,parts[0],item);
        },true));
    }

    private void featurePopup(View anchor,JSONObject item,JSONArray items,int index){LinearLayout panel=column();panel.setPadding(dp(14),spacing(12),dp(14),spacing(12));panel.setBackground(shape(PANEL,8));panel.addView(text(item.optString("title","Особенность"),15,GOLD,true));space(panel,6);ScrollView scroll=new ScrollView(this){@Override protected void onMeasure(int widthSpec,int heightSpec){int limit=Math.min(dp(265),Math.max(dp(70),getResources().getDisplayMetrics().heightPixels-dp(250)));int mode=View.MeasureSpec.getMode(heightSpec);if(mode!=View.MeasureSpec.UNSPECIFIED)limit=Math.min(limit,View.MeasureSpec.getSize(heightSpec));super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(limit,View.MeasureSpec.AT_MOST));}};TextView description=text("",13,TEXT,false);String d=item.optString("description");String calculation=current==null?"":featureAmount(item,sheetBonuses());description.setText(markdown((calculation.isEmpty()?"":"**"+calculation+"**\n\n")+(d.isEmpty()?"В файле нет описания этой особенности.":d)));linkTerms(description,ReferenceBook.cardKey(item));description.setLineSpacing(dp(2),1f);scroll.addView(description);panel.addView(scroll,new LinearLayout.LayoutParams(-1,-2));PopupWindow popup=new PopupWindow(panel,Math.min(dp(300),getResources().getDisplayMetrics().widthPixels-dp(48)),WindowManager.LayoutParams.WRAP_CONTENT,true);popup.setBackgroundDrawable(shape(PANEL,8));popup.setOutsideTouchable(true);popup.setElevation(dp(8));if(items!=null){featureChoiceButton(panel,popup,item);manualEffect(panel,popup,item);}if(items!=null&&!"lss".equals(item.optString("source"))){space(panel,8);panel.addView(button("Удалить",()->{popup.dismiss();LinearLayout confirm=column();confirm.addView(text("Удалить особенность «"+item.optString("title")+"»?",14,TEXT,false));space(confirm,12);Dialog dialog=panelDialog("Удалить особенность",confirm);confirm.addView(button("Удалить",()->{items.remove(index);clearManualBonus(item);save();dialog.dismiss();sheet();},true));space(confirm,8);confirm.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);},false));}
        if(!anchor.isAttachedToWindow()||isFinishing()||isDestroyed())return;
        if(!allowCard(popup,ReferenceBook.cardKey(item)))return;
        popupMotion(popup);popups.add(popup);
        popup.showAtLocation(anchor,Gravity.CENTER,0,0);
    }
    private boolean grantedClassSpell(String name){if(current==null||current.optInt("level",1)<1)return false;String cls=current.optString("class");if(("Следопыт".equalsIgnoreCase(cls)&&"Метка охотника".equalsIgnoreCase(name))||("Друид".equalsIgnoreCase(cls)&&"Разговор с животными".equalsIgnoreCase(name)))return true;if(!"Колдун".equalsIgnoreCase(cls))return false;JSONObject sheet=current.optJSONObject("sheet");if(sheet==null)return false;if((invocationKnown(sheet,WarlockInvocationRules.CHAIN)&&"Обретение фамильяра".equalsIgnoreCase(name))||(invocationKnown(sheet,WarlockInvocationRules.ARMOR)&&"Доспехи мага".equalsIgnoreCase(name)))return true;if(invocationKnown(sheet,WarlockInvocationRules.TOME))for(String spell:jsonStrings(sheet.optJSONArray("pactTomeSpells")))if(name.equalsIgnoreCase(spell))return true;return false;}
    private boolean grantedSpell(String name){return current!=null&&(effects().spells.containsKey(name)||effects().subclassSpells.contains(name)||grantedClassSpell(name));}
    private int characterSpellIndex(String name){if(current==null)return -1;JSONArray spells=current.optJSONArray("spells");if(spells!=null)for(int i=0;i<spells.length();i++){JSONObject item=spells.optJSONObject(i);if(item!=null&&!item.optBoolean("unresolved")&&(name.equalsIgnoreCase(item.optString("catalogName"))||name.equalsIgnoreCase(item.optString("title"))))return i;}return -1;}
    private boolean isManagedWizard(){if(current==null||!"Волшебник".equalsIgnoreCase(current.optString("class")))return false;JSONObject sheet=current.optJSONObject("sheet");return sheet!=null&&sheet.optBoolean("spellbookManaged",false);}
    private JSONObject managedBookSpell(String name){if(!isManagedWizard())return null;int index=characterSpellIndex(name);JSONArray spells=current.optJSONArray("spells");JSONObject item=index<0||spells==null?null:spells.optJSONObject(index);if(item==null)return null;String list=item.optString("list");return list.equals("book")||list.equals("prepared")?item:null;}
    private int wizardPreparedCount(){if(!isManagedWizard())return 0;int count=0;JSONArray spells=current.optJSONArray("spells");if(spells!=null)for(int i=0;i<spells.length();i++){JSONObject item=spells.optJSONObject(i);if(item!=null&&"prepared".equals(item.optString("list"))&&!grantedSpell(item.optString("catalogName",item.optString("title"))))count++;}return count;}
    private void toggleWizardPreparation(String name){JSONObject item=managedBookSpell(name);if(item==null||grantedSpell(name))return;try{boolean prepared="prepared".equals(item.optString("list"));int limit=WizardSpellbookRules.preparedLimit(Math.max(1,Math.min(20,current.optInt("level",1))));if(!prepared&&wizardPreparedCount()>=limit){showInfo("Подготовленных заклинаний достаточно","Сначала уберите из подготовленных другое заклинание из книги. Предел: "+limit+".");return;}item.put("list",prepared?"book":"prepared");save();}catch(JSONException ignored){}}
    private boolean hasCharacterSpell(String name){return current!=null&&(characterSpellIndex(name)>=0||grantedSpell(name));}
    private void toggleCharacterSpell(JSONObject spell){if(current==null)return;String name=spell.optString("name");try{JSONArray spells=current.optJSONArray("spells");if(spells==null){spells=new JSONArray();current.put("spells",spells);}int index=characterSpellIndex(name);if(index>=0)spells.remove(index);else{JSONObject item=new JSONObject();item.put("title",name);item.put("catalogName",name);if(isManagedWizard())item.put("list",spell.optInt("level",0)>0?"book":"cantrip");spells.put(item);}save();}catch(JSONException ignored){}}
    private void resolveImportedSpell(JSONObject item){loadSpells();LinearLayout content=column();content.addView(text("В исходном файле записана ссылка: "+item.optString("title")+". Найдите соответствующее заклинание.",13,MUTED,false));space(content,8);EditText search=inputField();search.setSingleLine(true);search.setTextColor(TEXT);search.setHintTextColor(MUTED);search.setHint("Название заклинания");search.setPadding(dp(10),dp(6),dp(10),dp(6));search.setBackground(shape(HEADER,6));content.addView(search,new LinearLayout.LayoutParams(-1,dp(44)));space(content,8);ScrollView scroll=new ScrollView(this);LinearLayout options=column();scroll.addView(options);content.addView(scroll,new LinearLayout.LayoutParams(-1,dp(240)));Dialog dialog=panelDialog("Связать заклинание",content);Runnable render=()->{options.removeAllViews();String query=search.getText().toString().trim();if(query.isEmpty()){options.addView(text("Начните вводить название.",13,MUTED,false));return;}int found=0;for(int i=0;i<spellData.length()&&found<30;i++){JSONObject spell=spellData.optJSONObject(i);if(spell==null||!containsQuery(spell.optString("name"),query))continue;found++;TextView choice=button(spell.optString("name"),()->{String name=spell.optString("name");if(characterSpellIndex(name)>=0){showInfo("Уже добавлено","Это заклинание уже есть у персонажа.");return;}try{item.put("title",name);item.put("catalogName",name);item.remove("unresolved");save();dialog.dismiss();if(selectedTab==1)spellCatalog();else sheet();}catch(JSONException ignored){}},false);options.addView(choice);space(options,5);}if(found==0)options.addView(text("Ничего не найдено.",13,MUTED,false));};search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){render.run();}public void afterTextChanged(android.text.Editable e){}});render.run();space(content,8);content.addView(button("Закрыть",dialog::dismiss,false));showDialog(dialog);}

    private TextView editIcon(String description,Runnable action){TextView icon=text("✎",20,GOLD,true);icon.setGravity(Gravity.CENTER);icon.setScaleX(-1f);icon.setContentDescription(description);icon.setOnClickListener(v->action.run());return icon;}
    private void flipInlinePencil(TextView view){String value=view.getText().toString();int start=value.indexOf('✎');if(start<0)return;android.text.SpannableString span=new android.text.SpannableString(value);span.setSpan(new android.text.style.ReplacementSpan(){@Override public int getSize(android.graphics.Paint paint,CharSequence text,int s,int e,android.graphics.Paint.FontMetricsInt fm){return (int)Math.ceil(paint.measureText("✎"));}@Override public void draw(android.graphics.Canvas canvas,CharSequence text,int s,int e,float x,int top,int y,int bottom,android.graphics.Paint paint){float width=paint.measureText("✎");canvas.save();canvas.scale(-1f,1f,x+width/2f,0);canvas.drawText("✎",x,y,paint);canvas.restore();}},start,start+1,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);view.setText(span);}
    private void editableHeading(LinearLayout parent,String title,Runnable action){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.addView(text(title,11,GOLD,true),new LinearLayout.LayoutParams(0,-2,1));row.addView(editIcon("Изменить: "+title,action),new LinearLayout.LayoutParams(dp(42),dp(42)));parent.addView(row);}
    private TextView rollNumber(String label,String value,Runnable action){
        TextView number=text(value,14,TEXT,true);
        number.setGravity(Gravity.CENTER);
        number.setIncludeFontPadding(false);
        fitAction(number,14);
        number.setContentDescription("Бросить "+label+" "+value);
        number.setOnClickListener(v->action.run());
        pressAnimation(number);
        return number;
    }
    private EditText editorInput(String value,boolean multiline){EditText input=inputField();input.setTextColor(TEXT);input.setHintTextColor(MUTED);input.setTextSize(15);input.setPadding(dp(10),spacing(8),dp(10),spacing(8));input.setBackground(shape(HEADER,6));input.setSingleLine(!multiline);if(multiline){input.setGravity(Gravity.TOP);input.setMinLines(4);}input.setText(value);return input;}
    private void editTextEntry(JSONObject section,String key,String label,boolean multiline){LinearLayout content=column();EditText input=editorInput(section.optString(key),multiline);content.addView(input,new LinearLayout.LayoutParams(-1,dp(multiline?180:48)));space(content,10);Dialog dialog=panelDialog(label,content);content.addView(button("Сохранить",()->{String value=input.getText().toString().trim();if(section==current&&key.equals("name")&&value.isEmpty()){showInfo("Укажите имя","Имя персонажа не может быть пустым.");return;}try{section.put(key,value);if(section==current&&key.equals("class"))filterCharacterId="";save();dialog.dismiss();redrawSheetKeepingScroll();}catch(JSONException ignored){}},true));space(content,6);content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);}
    private void editAbility(String name,String key,String[] keys,String[] labels,String[] bases){JSONObject abilities=characterSection("abilities"),skills=characterSection("skills"),saves=characterSection("saves");LinearLayout content=column();ScrollView scroll=new ScrollView(this);LinearLayout fields=column();scroll.addView(fields);int skillCount=0;for(String base:bases)if(key.equals(base))skillCount++;content.addView(scroll,new LinearLayout.LayoutParams(-1,dp(Math.min(310,185+skillCount*52))));fields.addView(text("БАЗОВОЕ ЗНАЧЕНИЕ",11,GOLD,true));space(fields,5);EditText score=editorInput(abilities.optString(key),false);score.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);fields.addView(numberStepper(score,1,30),new LinearLayout.LayoutParams(-1,dp(48)));scorePreview(fields,score,key);checkLine(fields,key);space(fields,8);boolean[] saveProf={proficiencyMultiplier(saves.optJSONObject(key))>0};ProficiencyMark saveMark=new ProficiencyMark(saveProf[0]?1:0);LinearLayout saveRow=proficiencyRow(effects().saves.contains(key)?"Спасбросок · от особенности":"Владение спасброском",saveMark);Runnable updateSave=()->{saveMark.setLevel(effects().saves.contains(key)||saveProf[0]?1:0);saveRow.setContentDescription("Спасбросок: "+(saveProf[0]?"владение":"нет владения"));};updateSave.run();saveRow.setEnabled(!effects().saves.contains(key));saveRow.setOnClickListener(v->{saveProf[0]=!saveProf[0];updateSave.run();});fields.addView(saveRow,new LinearLayout.LayoutParams(-1,dp(48)));saveLine(fields);if(!saveProf[0])trainingLine(fields,effects().saveSources.get(key),"Владение");space(fields,8);fields.addView(text(skillCount==0?"Нет связанных навыков":"НАВЫКИ · нажмите, чтобы сменить владение",11,GOLD,true));int[] draft=new int[keys.length];for(int i=0;i<keys.length;i++){draft[i]=proficiencyMultiplier(skills.optJSONObject(keys[i]));if(!key.equals(bases[i]))continue;final int n=i;space(fields,4);ProficiencyMark mark=new ProficiencyMark(draft[n]);int floor=effects().skills.getOrDefault(keys[n],0);int initial=draft[n];LinearLayout choice=proficiencyRow(labels[n]+(floor>0?" · от особенности":""),mark);choice.setEnabled(floor<2);Runnable update=()->{mark.setLevel(Math.max(floor,draft[n]));choice.setContentDescription(labels[n]+": "+(Math.max(floor,draft[n])==0?"нет владения":Math.max(floor,draft[n])==1?"владение":"мастерство"));};update.run();choice.setOnClickListener(v->{draft[n]=floor==1?(draft[n]==2?Math.min(initial,1):2):(draft[n]+1)%3;update.run();});fields.addView(choice,new LinearLayout.LayoutParams(-1,dp(48)));if(floor>initial)skillGrantLines(fields,keys[n],floor,0);int extra=orderSkillBonus(current.optJSONObject("sheet"),keys[n]);if(extra!=0)bonusLine(fields,bonusFeature("Жрец".equals(current.optString("class"))?"Божественный орден":"Первозданный орден",""),signed(extra));}space(content,8);Dialog dialog=panelDialog(name,content);content.addView(button("Сохранить",()->{try{String raw=score.getText().toString().trim();int value=Integer.parseInt(raw);if(value<1||value>30)throw new NumberFormatException();abilities.put(key,value);JSONObject save=saves.optJSONObject(key);if(save==null){save=new JSONObject();saves.put(key,save);}save.put("isProf",saveProf[0]);for(int i=0;i<keys.length;i++){if(!key.equals(bases[i]))continue;JSONObject skill=skills.optJSONObject(keys[i]);if(skill==null){skill=new JSONObject();skill.put("name",keys[i]);skill.put("baseStat",key);skills.put(keys[i],skill);}skill.put("isProf",draft[i]);}save();dialog.dismiss();redrawSheetKeepingScroll();}catch(NumberFormatException e){showInfo("Проверьте значение","Введите характеристику от 1 до 30.");}catch(JSONException ignored){}},true));space(content,6);content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);}
    private void editFeature(JSONObject item,JSONArray items,int index){LinearLayout content=column();ScrollView scroll=new ScrollView(this);LinearLayout form=column();scroll.addView(form);content.addView(scroll,new LinearLayout.LayoutParams(-1,dp(290)));EditText name=field(form,"Название","Название особенности");name.setText(item==null?"":item.optString("title"));form.addView(text("Описание",13,TEXT,true));space(form,4);EditText description=editorInput(item==null?"":item.optString("description"),true);form.addView(description,new LinearLayout.LayoutParams(-1,dp(110)));space(form,8);String[] groups={"Класс","Подкласс","Раса","Предыстория","Черты","Свои особенности","Не определено"};String[] chosen={item==null?"Свои особенности":featureGroup(item)};TextView group=button("",()->{},false);Runnable update=()->group.setText("Источник: "+chosen[0]+"  ▾");update.run();group.setOnClickListener(v->{LinearLayout choices=column();Dialog chooser=panelDialog("Источник",choices);for(String g:groups){choices.addView(button(g,()->{chosen[0]=g;update.run();chooser.dismiss();},false));space(choices,4);}showDialog(chooser);});form.addView(group);space(content,8);Dialog dialog=panelDialog(item==null?"Новая особенность":"Изменить особенность",content);content.addView(button("Сохранить",()->{String n=name.getText().toString().trim(),d=description.getText().toString().trim();if(n.isEmpty()){showInfo("Укажите название","Введите название особенности.");return;}try{JSONObject target=item==null?new JSONObject():item;target.put("title",n);if(!target.optString("description").equals(d))target.put("customDescription",true);target.put("description",d);target.put("category",chosen[0]);if(item==null)items.put(target);save();dialog.dismiss();redrawSheetKeepingScroll();}catch(JSONException ignored){}},true));if(item!=null){space(content,5);content.addView(button("Удалить",()->{LinearLayout ask=column();ask.addView(text("Удалить особенность «"+item.optString("title")+"»?",14,TEXT,false));space(ask,8);Dialog confirm=panelDialog("Удалить?",ask);ask.addView(button("Удалить",()->{items.remove(index);clearManualBonus(item);save();confirm.dismiss();dialog.dismiss();redrawSheetKeepingScroll();},true));space(ask,5);ask.addView(button("Отмена",confirm::dismiss,false));showDialog(confirm);},false));}space(content,5);content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);}
    private String wrappedValue(JSONObject item,String key){JSONObject value=item==null?null:item.optJSONObject(key);return value==null?"":value.optString("value");}
    private void putWrapped(JSONObject item,String key,String value)throws JSONException{JSONObject part=item.optJSONObject(key);if(part==null){part=new JSONObject();item.put(key,part);}part.put("value",value);}
    private void editCasting(JSONObject casting){LinearLayout content=column();JSONObject base=casting.optJSONObject("base");String currentValue=base==null?"":base.optString("value");String[] chosen={spellAbilityKey(currentValue)};if(chosen[0].isEmpty()&&base!=null)chosen[0]=spellAbilityKey(base.optString("code"));if(!currentValue.isEmpty()&&chosen[0].isEmpty())content.addView(text("В исходном листе: "+currentValue,12,MUTED,false));content.addView(text("Характеристика заклинаний",13,TEXT,true));space(content,5);TextView select=button("",()->{},false);LinearLayout sources=column();
        Runnable update=()->{
            select.setText((chosen[0].isEmpty()?"Выбрать характеристику":spellAbilityName(chosen[0]))+"  ▾");
            sources.removeAllViews();
            modifierLines(sources,chosen[0]);
            if(sorceryActive())bonusLine(sources,bonusFeature("Врождённое чародейство",""),"+1 · СЛ");
        };update.run();select.setOnClickListener(v->{LinearLayout list=column();Dialog chooser=panelDialog("Характеристика магии",list);for(String k:new String[]{"str","dex","con","int","wis","cha"}){list.addView(button(spellAbilityName(k),()->{chosen[0]=k;update.run();chooser.dismiss();},false));space(list,4);}list.addView(button("Не выбрана",()->{chosen[0]="";update.run();chooser.dismiss();},false));showDialog(chooser);});content.addView(select);content.addView(sources);space(content,8);content.addView(text("СЛ и бонус атаки рассчитываются по характеристике и бонусу мастерства. Значения из файла сохранены отдельно.",12,MUTED,false));space(content,8);EditText dc=field(content,"СЛ из листа (необязательно)","Оставить пустым");dc.setText(wrappedValue(casting,"save"));EditText attack=field(content,"Бонус атаки из листа (необязательно)","Оставить пустым");attack.setText(wrappedValue(casting,"mod"));Dialog dialog=panelDialog("Параметры магии",content);content.addView(button("Сохранить",()->{try{String value=spellAbilityName(chosen[0]);putWrapped(casting,"base",value);JSONObject b=casting.optJSONObject("base");if(b!=null)b.put("code",chosen[0]);putWrapped(casting,"save",dc.getText().toString().trim());putWrapped(casting,"mod",attack.getText().toString().trim());save();dialog.dismiss();redrawSheetKeepingScroll();}catch(JSONException ignored){}},true));space(content,5);content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);}
    private void editResource(JSONObject resource){LinearLayout content=column();ScrollView scroll=new ScrollView(this);LinearLayout form=column();scroll.addView(form);content.addView(scroll,new LinearLayout.LayoutParams(-1,dp(300)));EditText name=field(form,"Название","Название ресурса");name.setText(resource.optString("name"));EditText currentValue=field(form,"Текущее значение","0");currentValue.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);currentValue.setText(resource.optString("current","0"));EditText maximum=field(form,"Максимум (необязательно)","Формула останется, если оставить пустым");maximum.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);final boolean autoMax=resource.optBoolean("autoMaxProficiency");final int automaticMax=autoMax?current.optJSONObject("sheet").optInt("proficiency",CharacterRules.proficiency(Math.max(1,Math.min(20,current.optInt("level",1))))):0;maximum.setText(autoMax?String.valueOf(automaticMax):resource.has("max")&&!resource.isNull("max")?resource.optString("max"):"");EditText notes=field(form,"Описание","Описание ресурса");notes.setText(resource.optString("notes"));
        JSONObject counters=characterSection("resources");
        String existingKey=null;
        for(java.util.Iterator<String> it=counters.keys();it.hasNext();){String key=it.next();if(counters.optJSONObject(key)==resource)existingKey=key;}
        final String resourceId=existingKey==null?UUID.randomUUID().toString():existingKey;
        Choice recovery=select(form,"Восстановление",RestRules.LABEL);
        int defaultRule=RestRules.recovery(resourceId,current.optInt("level",1));
        recovery.selected=Math.max(0,Math.min(3,resource.optInt("recovery",defaultRule)));recovery.refresh();
        space(content,7);Dialog dialog=panelDialog("Ресурс",content);
        if(existingKey!=null&&resource.optBoolean("playerCreated")){
            form.addView(button("Удалить ресурс",()->{
                LinearLayout panel=column();Dialog confirm=panelDialog("Удалить ресурс?",panel);
                panel.addView(text(resource.optString("name"),14,TEXT,true));space(panel,9);
                panel.addView(button("Удалить",()->{
                    counters.remove(resourceId);save();confirm.dismiss();dialog.dismiss();resourcePanel();
                },true));space(panel,5);panel.addView(button("Отмена",confirm::dismiss,false));showDialog(confirm);
            },false));
        }
        if(existingKey==null)currentValue.setText("0");
        content.addView(button("Сохранить",()->{try{String n=name.getText().toString().trim(),value=currentValue.getText().toString().trim(),limit=maximum.getText().toString().trim();if(n.isEmpty())throw new IllegalArgumentException();int count=Integer.parseInt(value);int cap=limit.isEmpty()?-1:Integer.parseInt(limit);if(count<0||cap< -1||(cap>=0&&count>cap))throw new IllegalArgumentException();resource.put("name",n);resource.put("current",count);resource.put("notes",notes.getText().toString().trim());if(cap>=0){resource.put("max",cap);resource.remove("maxExpr");resource.remove("resolvedMax");if(autoMax&&cap!=automaticMax)resource.remove("autoMaxProficiency");}else{resource.remove("max");resource.remove("autoMaxProficiency");}if(recovery.selected==defaultRule)resource.remove("recovery");else resource.put("recovery",recovery.selected);if(!counters.has(resourceId))resource.put("playerCreated",true);counters.put(resourceId,resource);save();dialog.dismiss();resourcePanel();}catch(Exception e){showInfo("Проверьте значения","Укажите название и неотрицательные значения; текущий ресурс не должен превышать максимум.");}},true));space(content,5);content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);}

    private static final class DamageInfo{String formula="",type="",explanation="",stat="",monkDie;boolean suppressed;int rage,styleBonus,itemBonus;}
    private JSONObject findWeapon(String name){if(equipmentData==null)equipmentData=includeCustom(readAsset("equipment.json"),1);for(int i=0;i<equipmentData.length();i++){JSONObject w=equipmentData.optJSONObject(i);if(w!=null&&w.has("damage")&&w.optString("name").replace('ё','е').equalsIgnoreCase(name.replace('ё','е')))return w;}return null;}
    private boolean automaticWeapon(JSONObject weapon){String mode=weapon.optString("damageMode");return mode.equals("auto")||(mode.isEmpty()&&wrappedValue(weapon,"dmg").trim().isEmpty());}
    private boolean monkWeapon(JSONObject catalog){if(catalog==null||!current.optString("class").equalsIgnoreCase("Монах"))return false;String category=catalog.optString("category").toLowerCase(java.util.Locale.ROOT),props=catalog.optString("properties").toLowerCase(java.util.Locale.ROOT);return category.contains("рукопаш")&&(category.startsWith("простое")||(category.startsWith("воинское")&&props.contains("лёгк")));}
    private boolean pactWeapon(JSONObject weapon,JSONObject catalog){if(current==null||weapon==null||catalog==null||!weapon.optBoolean("damagePactBlade"))return false;JSONObject sheet=current.optJSONObject("sheet");return "Колдун".equalsIgnoreCase(current.optString("class"))&&sheet!=null&&invocationKnown(sheet,WarlockInvocationRules.BLADE)&&catalog.optString("category").toLowerCase(java.util.Locale.ROOT).contains("рукопаш");}
    private String weaponAbility(JSONObject weapon,JSONObject catalog){String chosen=weapon.optString("damageAbility","auto");boolean pact=pactWeapon(weapon,catalog);if(chosen.equals("str")||chosen.equals("dex")||(pact&&chosen.equals("cha")))return chosen;String props=catalog.optString("properties").toLowerCase(java.util.Locale.ROOT),category=catalog.optString("category").toLowerCase(java.util.Locale.ROOT);JSONObject abilities=effectiveAbilities();boolean finesse=(props.contains("фехтовальн")||((weapon.optBoolean("damageMonkArts")||combat().martialArts())&&monkWeapon(catalog)&&(combat().manual()||combat().bare()&&!combat().shield)))&&abilities.has("str")&&abilities.has("dex");String normal=finesse?(abilities.optInt("dex")>abilities.optInt("str")?"dex":"str"):category.contains("дальнобой")?"dex":"str";if(pact&&abilities.has(normal)&&abilities.has("cha"))return WarlockInvocationRules.bestBondedAbility(normal,abilities.optInt(normal),abilities.optInt("cha"));return normal;}
    private DamageInfo damageInfo(JSONObject weapon){DamageInfo result=new DamageInfo();String name=wrappedValue(weapon,"name"),custom=wrappedValue(weapon,"dmg"),customType=wrappedValue(weapon,"dmgType");JSONObject catalog=findWeapon(weapon.optString("catalogName",name));if(!automaticWeapon(weapon)){result.formula=custom;result.type=customType;result.explanation="Урон из листа персонажа; особые эффекты указываются вручную.";return result;}if(catalog==null){result.explanation="Оружие не найдено: выберите его из справочника или задайте урон вручную.";return result;}String raw=catalog.optString("damage"),properties=catalog.optString("properties");java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?iu)^\\s*(\\d+(?:\\s*[кkдd]\\s*\\d+)?)\\s+(.+)$").matcher(raw);if(!m.find()){result.explanation="Урон оружия не удалось прочитать в справочнике.";return result;}String die=m.group(1).replaceAll("\\s+",""),type=m.group(2).trim(),stat=weaponAbility(weapon,catalog);if(pactWeapon(weapon,catalog)){String pactType=weapon.optString("pactDamageType");if(pactType.equals("Излучение")||pactType.equals("Некротическая энергия")||pactType.equals("Психическая энергия"))type=pactType;}if(weapon.optBoolean("damageTwoHand")){java.util.regex.Matcher versatile=java.util.regex.Pattern.compile("(?iu)универсальное\\s*\\(\\s*(\\d+\\s*[кkдd]\\s*\\d+)\\s*\\)").matcher(properties);if(versatile.find())die=versatile.group(1).replaceAll("\\s+","");}boolean monkDie=weapon.optBoolean("damageMonkArts")&&monkWeapon(catalog)&&(combat().manual()||combat().bare()&&!combat().shield);if(monkDie){int level=current.optInt("level",1);die="1к"+(level>=17?12:level>=11?10:level>=5?8:6);}JSONObject abilities=effectiveAbilities();if(!abilities.has(stat)){result.type=type;result.explanation="Сначала укажите характеристику "+(stat.equals("dex")?"Ловкость":stat.equals("cha")?"Харизма":"Сила")+".";return result;}int mod=abilityModifier(abilities.optInt(stat));boolean suppressed=weapon.optBoolean("damageOffHand")&&!weapon.optBoolean("damageOffHandStyle")&&!combat().twoWeapons&&mod>0;int rage=rageActive()&&stat.equals("str")?combat().rageDamage():0;result.stat=stat;
        result.rage=rage;result.suppressed=suppressed;if(monkDie)result.monkDie=die;if(weapon.optBoolean("damageOffHand")&&!weapon.optBoolean("damageOffHandStyle")&&combat().twoWeapons&&mod>0)result.styleBonus=mod;result.itemBonus=weaponMagic(weapon);int applied=(suppressed?0:mod)+rage+result.itemBonus;result.formula=die.equals("1")?Integer.toString(Math.max(0,1+applied)):die+(applied==0?"":signed(applied));result.type=type;result.explanation=(monkDie?"Боевые искусства монаха (без доспеха и щита): ":"Справочник: ")+die+" · "+(stat.equals("dex")?"Ловкость":stat.equals("cha")?"Харизма":"Сила")+" "+signed(mod)+(suppressed?" · положительный модификатор доп. атаки не добавляется":"")+".";return result;}
    private String attackValue(JSONObject weapon){String manual=wrappedValue(weapon,"mod");if(!automaticWeapon(weapon))return manual.isEmpty()?"—":manual;JSONObject catalog=findWeapon(weapon.optString("catalogName",wrappedValue(weapon,"name")));if(catalog==null)return "—";String stat=weaponAbility(weapon,catalog);JSONObject abilities=effectiveAbilities(),sheet=current.optJSONObject("sheet");if(!abilities.has(stat))return "—";int bonus=abilityModifier(abilities.optInt(stat));if(weapon.optBoolean("isProf")||guideWeaponTraining(catalog)||pactWeapon(weapon,catalog))bonus+=sheet.optInt("proficiency",2+(current.optInt("level",1)-1)/4);if(archeryBonus(catalog))bonus+=2;return signed(bonus+weaponMagic(weapon));}
    private void showWeaponDamage(String weapon,DamageInfo info){WeaponDamage parsed=WeaponDamage.parse(info.formula);if(parsed==null){showInfo("Урон: "+weapon,info.explanation+"\n\nУкажите формулу вида 1к6+2 или число.");return;}LinearLayout content=column();content.addView(text(info.formula+(info.type.isEmpty()?"":" · "+info.type),17,TEXT,true));space(content,5);content.addView(text(info.explanation,12,MUTED,false));LinearLayout sources=column();damageLines(sources,info);content.addView(bonusScroll(sources,238));space(content,12);Dialog dialog=panelDialog("Урон: "+weapon,content);for(boolean critical:new boolean[]{false,true}){content.addView(button(critical?"Критический урон":"Бросить урон",()->{WeaponDamage.Roll rolled=parsed.roll(new java.security.SecureRandom(),critical);String detail=(critical?"Критическое попадание\n":"")+(rolled.dice.isEmpty()?"":"Кости: "+rolled.dice+"\n")+"Модификатор: "+signed(parsed.modifier)+"\nИтого: "+rolled.total+(info.type.isEmpty()?"":" · "+info.type);dialog.dismiss();rollResult("Урон: "+weapon,detail,rolled.total,panel->damageLines(panel,info));},!critical));space(content,6);}content.addView(button("Закрыть",dialog::dismiss,false));showDialog(dialog);}
    private void showWeaponSelector(java.util.function.Consumer<JSONObject> selected){if(equipmentData==null)equipmentData=includeCustom(readAsset("equipment.json"),1);showWeaponSelector(equipmentData,selected);}
    private void showWeaponSelector(JSONArray choices,java.util.function.Consumer<JSONObject> selected){LinearLayout content=column();EditText search=editorInput("",false);search.setHint("Поиск оружия");content.addView(search,new LinearLayout.LayoutParams(-1,dp(46)));space(content,6);ScrollView scroll=new ScrollView(this);LinearLayout options=column();scroll.addView(options);content.addView(scroll,new LinearLayout.LayoutParams(-1,dp(300)));Dialog dialog=panelDialog("Выбрать оружие",content);Runnable render=()->{options.removeAllViews();String q=search.getText().toString().trim();for(int n=0;n<choices.length();n++){JSONObject item=choices.optJSONObject(n);if(item==null||!item.has("damage")||!containsQuery(item.optString("name"),q))continue;TextView option=button(item.optString("name")+"  ·  "+item.optString("damage"),()->{dialog.dismiss();selected.accept(item);},false);option.setTextSize(12);options.addView(option,new LinearLayout.LayoutParams(-1,dp(44)));space(options,4);}};search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){render.run();}public void afterTextChanged(android.text.Editable e){}});render.run();space(content,6);content.addView(button("Закрыть",dialog::dismiss,false));showDialog(dialog);}
    private void installWeaponSuggestions(EditText input,java.util.function.Consumer<JSONObject> selected){PopupWindow[] popup={null};Runnable dismiss=()->{if(popup[0]!=null){popup[0].dismiss();popup[0]=null;}};input.addTextChangedListener(new android.text.TextWatcher(){boolean choosing=false;public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence text,int start,int before,int count){dismiss.run();if(choosing||!input.hasFocus())return;String query=text.toString().trim();if(query.isEmpty())return;if(equipmentData==null)equipmentData=includeCustom(readAsset("equipment.json"),1);LinearLayout choices=column();choices.setPadding(dp(6),dp(6),dp(6),dp(6));choices.setBackground(shape(PANEL,7));int found=0;for(int i=0;i<equipmentData.length()&&found<6;i++){JSONObject candidate=equipmentData.optJSONObject(i);if(candidate==null||!candidate.has("damage")||!containsQuery(candidate.optString("name"),query))continue;found++;TextView choice=button(candidate.optString("name")+"  ·  "+candidate.optString("damage"),()->{choosing=true;dismiss.run();selected.accept(candidate);choosing=false;},false);choice.setTextSize(12);choices.addView(choice,new LinearLayout.LayoutParams(-1,dp(42)));space(choices,3);}if(found==0)return;popup[0]=new PopupWindow(choices,Math.max(dp(240),input.getWidth()),-2,false);popup[0].setBackgroundDrawable(shape(PANEL,7));popup[0].setOutsideTouchable(true);popup[0].setElevation(dp(8));popup[0].setInputMethodMode(PopupWindow.INPUT_METHOD_NEEDED);showPopup(popup[0],input,2);}public void afterTextChanged(android.text.Editable e){}});input.setOnFocusChangeListener((v,focus)->{if(!focus)dismiss.run();});}
    private void editWeapon(JSONObject item,int index){JSONObject sheet=current.optJSONObject("sheet");JSONArray existing=sheet.optJSONArray("weapons");if(existing==null){existing=new JSONArray();try{sheet.put("weapons",existing);}catch(JSONException ignored){}}final JSONArray weapons=existing;LinearLayout content=column();ScrollView scroll=new ScrollView(this);LinearLayout form=column();scroll.addView(form);content.addView(scroll,new LinearLayout.LayoutParams(-1,dp(300)));String[] keys={"name","mod","dmg","dmgType"},labels={"Название · введите для поиска","Бонус атаки вручную","Урон вручную","Вид урона вручную"};EditText[] inputs=new EditText[4];inputs[0]=field(form,labels[0],"Например, кинжал");inputs[0].setText(wrappedValue(item,keys[0]));if(item!=null&&item.has("catalogName"))form.addView(text("Основа · "+item.optString("catalogName")+(item.optInt("itemBonus")>0?"  ·  "+signed(item.optInt("itemBonus"))+" к атаке и урону":""),12,GOLD,true));String[] mode={item==null?"auto":item.optString("damageMode",wrappedValue(item,"dmg").isEmpty()?"auto":"manual")},ability={item==null?"auto":item.optString("damageAbility","auto")};boolean[] twoHand={item!=null&&item.optBoolean("damageTwoHand")},offHand={item!=null&&item.optBoolean("damageOffHand")},style={item!=null&&item.optBoolean("damageOffHandStyle")},proficient={item!=null&&item.optBoolean("isProf")},martial={item!=null&&item.optBoolean("damageMonkArts")},pactBlade={item!=null&&item.optBoolean("damagePactBlade")};String[] pactTypes={"Обычный","Излучение","Некротическая энергия","Психическая энергия"};String[] pactType={item==null?"Обычный":item.optString("pactDamageType","Обычный")};final boolean pactAvailable=invocationKnown(sheet,WarlockInvocationRules.BLADE)&&"Колдун".equalsIgnoreCase(current.optString("class"));if(!pactAvailable){pactBlade[0]=false;if(ability[0].equals("cha"))ability[0]="auto";}TextView modeButton=button("",()->{},false);Runnable modeLabel=()->modeButton.setText(mode[0].equals("auto")?"Урон и атака: по справочнику":"Урон и атака: из листа / вручную");modeLabel.run();modeButton.setOnClickListener(v->{mode[0]=mode[0].equals("auto")?"manual":"auto";modeLabel.run();});form.addView(modeButton);space(form,7);TextView statButton=button("",()->{},false);Runnable statLabel=()->statButton.setText("Характеристика: "+(ability[0].equals("str")?"Сила":ability[0].equals("dex")?"Ловкость":ability[0].equals("cha")?"Харизма":"по правилам оружия"));statLabel.run();statButton.setOnClickListener(v->{ability[0]=ability[0].equals("auto")?"str":ability[0].equals("str")?"dex":ability[0].equals("dex")&&pactBlade[0]?"cha":"auto";statLabel.run();});form.addView(statButton);space(form,7);TextView profButton=button("",()->{},false);Runnable profLabel=()->profButton.setText((proficient[0]?"●":"○")+" Владение оружием");profLabel.run();profButton.setOnClickListener(v->{proficient[0]=!proficient[0];profLabel.run();});form.addView(profButton);space(form,7);TextView pactButton=button("",()->{},false),pactTypeButton=button("",()->{},false);Runnable pactLabel=()->{pactButton.setText(pactBlade[0]?"● Оружие договора":"○ Оружие договора");pactTypeButton.setVisibility(pactBlade[0]?View.VISIBLE:View.GONE);pactTypeButton.setText("Тип урона: "+pactType[0]);};pactButton.setOnClickListener(v->{pactBlade[0]=!pactBlade[0];if(!pactBlade[0]&&ability[0].equals("cha"))ability[0]="auto";statLabel.run();pactLabel.run();});pactTypeButton.setOnClickListener(v->{int choiceIndex=java.util.Arrays.asList(pactTypes).indexOf(pactType[0]);pactType[0]=pactTypes[(choiceIndex+1)%pactTypes.length];pactLabel.run();});if(pactAvailable){pactLabel.run();form.addView(pactButton);space(form,4);form.addView(pactTypeButton);space(form,4);form.addView(text("Для связанного оружия владение учитывается автоматически; в выборе характеристики доступна Харизма. Одновременно связано одно оружие.",11,MUTED,false));space(form,7);}TextView handsButton=button("",()->{},false);Runnable handsLabel=()->handsButton.setText(twoHand[0]?"● Универсальное: двумя руками":"○ Универсальное: одной рукой");handsLabel.run();handsButton.setOnClickListener(v->{twoHand[0]=!twoHand[0];handsLabel.run();});form.addView(handsButton);space(form,7);TextView offButton=button("",()->{},false);Runnable offLabel=()->offButton.setText(offHand[0]?(style[0]?"● Доп. атака · стиль боя":"● Дополнительная атака лёгким оружием"):"○ Обычная атака");offLabel.run();offButton.setOnClickListener(v->{if(!offHand[0]){offHand[0]=true;style[0]=false;}else if(!style[0])style[0]=true;else{offHand[0]=false;style[0]=false;}offLabel.run();});form.addView(offButton);space(form,7);TextView martialButton=button("",()->{},false);Runnable martialLabel=()->martialButton.setText(martial[0]?"● Кость боевых искусств монаха":"○ Кость боевых искусств монаха");martialLabel.run();martialButton.setOnClickListener(v->{martial[0]=!martial[0];martialLabel.run();});if(current.optString("class").equalsIgnoreCase("Монах")){form.addView(martialButton);space(form,4);form.addView(text("Для оружия монаха, без доспеха и щита.",11,MUTED,false));space(form,7);}for(int i=1;i<keys.length;i++){inputs[i]=field(form,labels[i],i==2?"Например, 1к6+2":labels[i]);inputs[i].setText(wrappedValue(item,keys[i]));}form.addView(text("Дополнительные эффекты и особые умения задаются вручную.",11,MUTED,false));java.util.function.Consumer<JSONObject> chooseWeapon=choice->{boolean same=item!=null&&wrappedValue(item,"name").equalsIgnoreCase(choice.optString("name"));inputs[0].setText(choice.optString("name"));inputs[0].setSelection(inputs[0].length());mode[0]="auto";ability[0]="auto";twoHand[0]=false;offHand[0]=false;style[0]=false;martial[0]=same&&item.optBoolean("damageMonkArts");pactBlade[0]=same&&item.optBoolean("damagePactBlade");pactType[0]=same?item.optString("pactDamageType","Обычный"):"Обычный";proficient[0]=same&&item.optBoolean("isProf");modeLabel.run();statLabel.run();handsLabel.run();offLabel.run();profLabel.run();martialLabel.run();pactLabel.run();};installWeaponSuggestions(inputs[0],chooseWeapon);TextView catalogButton=button("🔎  Выбрать из справочника",()->showWeaponSelector(chooseWeapon),false);catalogButton.setTextSize(12);form.addView(catalogButton,4);space(content,7);Dialog dialog=panelDialog(item==null?"Добавить оружие":"Изменить оружие",content);content.addView(button("Сохранить",()->{String name=inputs[0].getText().toString().trim();if(name.isEmpty()){showInfo("Укажите название","Введите название оружия.");return;}boolean same=item!=null&&name.equals(wrappedValue(item,"name"));String catalogName=same?item.optString("catalogName",name):name;if(mode[0].equals("auto")&&findWeapon(catalogName)==null){showInfo("Оружие не найдено","Выберите оружие из подсказок или укажите урон вручную.");return;}if(mode[0].equals("auto")&&twoHand[0]&&!findWeapon(catalogName).optString("properties").toLowerCase(java.util.Locale.ROOT).contains("универсальн")){showInfo("Две руки","Этот вариант доступен для универсального оружия.");return;}if(mode[0].equals("auto")&&offHand[0]&&!findWeapon(catalogName).optString("properties").toLowerCase(java.util.Locale.ROOT).contains("лёгк")){showInfo("Дополнительная атака","Для этой настройки выберите лёгкое оружие. Особые исключения можно задать вручную.");return;}if(pactBlade[0]&&mode[0].equals("auto")&&!findWeapon(catalogName).optString("category").toLowerCase(java.util.Locale.ROOT).contains("рукопаш")){showInfo("Оружие договора","Выберите рукопашное оружие. Для особого магического оружия можно ввести атаку и урон вручную.");return;}if(pactBlade[0])for(int i=0;i<weapons.length();i++){JSONObject other=weapons.optJSONObject(i);if(other!=null&&other!=item&&other.optBoolean("damagePactBlade")){showInfo("Оружие договора","Сначала снимите связь с другим оружием: одновременно можно связать только одно.");return;}}if(mode[0].equals("auto")&&martial[0]&&!monkWeapon(findWeapon(catalogName))){showInfo("Кость боевых искусств","Выберите простое рукопашное или лёгкое воинское рукопашное оружие монаха.");return;}try{JSONObject target=item==null?new JSONObject():item;for(int i=0;i<keys.length;i++)putWrapped(target,keys[i],inputs[i].getText().toString().trim());if(!same){target.remove("catalogName");target.remove("itemBonus");}target.put("damageMode",mode[0]);target.put("damageAbility",ability[0]);target.put("damageTwoHand",twoHand[0]);target.put("damageOffHand",offHand[0]);target.put("damageOffHandStyle",style[0]);target.put("damageMonkArts",martial[0]);target.put("damagePactBlade",pactBlade[0]);target.put("pactDamageType",pactType[0]);target.put("isProf",proficient[0]);if(item==null){target.put("id",UUID.randomUUID().toString());weapons.put(target);}save();dialog.dismiss();redrawSheetKeepingScroll();}catch(JSONException ignored){}},true));if(item!=null){space(content,5);content.addView(button("Удалить",()->{LinearLayout ask=column();ask.addView(text("Удалить оружие «"+wrappedValue(item,"name")+"»?",14,TEXT,false));space(ask,8);Dialog confirm=panelDialog("Удалить?",ask);ask.addView(button("Удалить",()->{weapons.remove(index);save();confirm.dismiss();dialog.dismiss();redrawSheetKeepingScroll();},true));space(ask,5);ask.addView(button("Отмена",confirm::dismiss,false));showDialog(confirm);},false));}space(content,5);content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);}
    private void sheet() { if(current==null){guestSheet();return;} selectedTab=0; start("Лист персонажа  /  D&D 2024",current.optString("name"),current.optString("species")+"  ·  "+current.optString("class")+"  ·  уровень "+current.optInt("level"));((TextView)headingRow.getChildAt(0)).setTextSize(24);View sheetGap=root.getChildAt(root.indexOfChild((View)body.getParent())-1);sheetGap.getLayoutParams().height=dp(lowWide()?3:10);ImageView switchHero=new ImageView(this);switchHero.setImageResource(ru.tavern.dnd.R.drawable.ic_switch_character);switchHero.setScaleType(ImageView.ScaleType.CENTER);if(paper())switchHero.setColorFilter(0xff36553a);switchHero.setBackground(shape(paper()?0xffd0dbbe:0xff42594c,6));switchHero.setContentDescription("Выбрать другого персонажа");pressAnimation(switchHero);switchHero.setOnClickListener(v->home());LinearLayout.LayoutParams switchParams=new LinearLayout.LayoutParams(dp(46),dp(46));switchParams.setMargins(0,0,dp(8),0);topRow.addView(switchHero,topRow.getChildCount()-1,switchParams);

        renderCompactSummary(); concentrationBar(body); renderSheetPages(); if(sheetPage==0)renderCompactSkills();else if(sheetPage==1)renderAttackPage();else if(sheetPage==2)renderFeatures();else if(sheetPage==3)renderEquipmentPage();else renderProfilePage();nav(); }
    private CombatEffects combat;
    private JSONObject combatOwner;

    private String armorMode(){
        JSONObject armor=characterSection("armor");
        return armor.optString("mode",characterSection("vitality").has("ac")||current.has("lssOriginal")?"imported":"unarmored");
    }

    private CombatEffects combat(){
        if(combat!=null&&combatOwner==current)return combat;
        combat=computeCombat(current,armorMode(),characterSection("armor").optBoolean("shield"));
        combatOwner=current;
        return combat;
    }

    private CombatEffects computeCombat(JSONObject current,String mode,boolean shield){
        CombatEffects out=new CombatEffects(current.optInt("level",1),mode,shield);
        JSONObject sheet=current.optJSONObject("sheet"),v=sheet==null?null:sheet.optJSONObject("vitality");
        JSONArray features=current.optJSONArray("features");
        for(int i=0;features!=null&&i<features.length();i++){
            JSONObject row=features.optJSONObject(i);
            if(row==null||row.optBoolean("isDeleted"))continue;
            String[] parts=row.optString("guideId").split("/");
            boolean guide=parts.length==4&&"guide-2024".equals(row.optString("source"));
            if(row.optInt("level")>out.level)continue;
            out.add(guide?parts[1]:current.optString("class"),guide?parts[2]:row.optString("title").trim(),row.optString("guideChoice"),guide||("background-2024".equals(row.optString("source"))&&v!=null&&v.has("hpCon")));
        }
        return out;
    }

    private CombatEffects.Defense defense(){
        CombatEffects c=combat();
        if(c.manual())return null;
        JSONObject a=effectiveAbilities();
        if(!"heavy".equals(c.mode)&&!a.has("dex"))return null;
        JSONObject armor=characterSection("armor");
        CombatEffects.Defense ac=c.armor(armor.optInt("base",10),abilityModifier(a.optInt("dex",10)),
                abilityModifier(a.optInt("con",10)),abilityModifier(a.optInt("wis",10)),abilityModifier(a.optInt("cha",10)));
        int suit=activeArmorBonus(armor,false),shield=c.shield?activeArmorBonus(armor,true):0;
        int other=Loadout.sum(gear().armor);
        if(suit+shield+other==0)return ac;
        String formula=ac.formula+(suit>0?" + "+suit+" ("+armor.optString("name")+")":"")
            +(shield>0?" + "+shield+" ("+armor.optString("shieldName")+")":"");
        for(java.util.Map.Entry<String,Integer> e:gear().armor.entrySet())formula+=" + "+e.getValue()+" ("+e.getKey()+")";
        return new CombatEffects.Defense(ac.value+suit+shield+other,formula,ac.source,ac.stat,ac.bonus);
    }

    private String compactArmorValue(){
        if(combat().manual())return characterSection("vitality").optString("ac","—");
        CombatEffects.Defense ac=defense();
        return ac==null?"—":String.valueOf(ac.value);
    }

    private String speedValue(JSONObject vitality){
        CombatEffects c=combat();
        if(vitality.has("speed")&&vitality.optInt("speed",-1)<0)return vitality.optString("speed");
        if(!vitality.has("speed")&&current.has("lssOriginal"))return "—";
        int base=vitality.optInt("speed",folkSpeed(current.optString("species")));
        if(c.woodElf&&base==30)base=35;
        return String.valueOf(base==0?0:base+c.speedBonus());
    }

    private void speedActions(){
        JSONObject v=characterSection("vitality");
        LinearLayout form=column();
        form.addView(text("Скорость · "+speedValue(v)+" фт",17,TEXT,true));
        space(form,8);
        if(combat().manual())form.addView(text("Для бонусов движения выберите доспех или «Без доспеха» в настройках КД.",13,MUTED,false));
        else if(!"heavy".equals(combat().mode)&&combat().speedBonus()>0&&v.optInt("speed",30)>0){
            bonusLine(form,bonusFeature("Быстрое передвижение",""),"+10 фт");
            bonusLine(form,bonusFeature("Всепролазность",""),"+10 фт");
            if(combat().bare()&&!combat().shield&&combat().level>=2)
                bonusLine(form,bonusFeature("Движение без доспехов",""),signed(10+5*((combat().level-2)/4))+" фт");
        }
        movementLines(form,v);
        if(combat().woodElf&&v.optInt("speed",30)==30)bonusLine(form,bonusFeature("Эльфийская родословная",""),"35 фт");
        if(combat().traits.contains("Всепролазность"))form.addView(text("Лазание и плавание · "+speedValue(v)+" фт",14,TEXT,false));
        LinearLayout wrapper=column();wrapper.addView(bonusScroll(form,340));Dialog dialog=panelDialog("Передвижение",wrapper);
        space(form,12);
        wrapper.addView(button("Изменить базовую скорость",()->{dialog.dismiss();editCharacterNumber("Базовая скорость в футах",v,"speed",0,9999);},true));
        space(wrapper,6);wrapper.addView(button("Закрыть",dialog::dismiss,false));showDialog(dialog);
    }

    // Never bake guide bonuses into hp-max. Custom maxima and previous rolls survive level changes.
    private int updateHeroHp(JSONObject hero,JSONObject cls,int old,int roll)throws JSONException{
        JSONObject sheet=hero.optJSONObject("sheet");
        if(cls==null||sheet==null)return -1;
        JSONObject abilities=sheet.optJSONObject("abilities");
        if(abilities==null||!abilities.has("con"))return -1;
        int level=hero.getInt("level"),die=cls.getInt("hitDie"),raw=abilities.getInt("con");
        JSONObject v=sheet.optJSONObject("vitality");
        if(v==null){v=new JSONObject();sheet.put("vitality",v);}
        boolean existing=old>0&&v.has("hp-max");
        int prior=existing?hpLimit(characterSection("vitality")):0;
        int reference=v.optInt("hpCon",raw);
        JSONObject history=v.optJSONObject("hpRolls");
        if(history==null){history=new JSONObject();v.put("hpRolls",history);}
        if(roll>0&&level==old+1)history.put(String.valueOf(level),roll);
        int[] rolls=new int[21];
        for(int i=2;i<=20;i++)rolls[i]=history.optInt(String.valueOf(i));
        int offset=existing?v.optInt("hp-max")-CharacterRules.hitPoints(die,old,reference,rolls):0;
        if(existing&&!v.has("hpCon")){
            // Earlier versions stored the background feat in the base total.
            JSONArray list=hero.optJSONArray("features");
            for(int i=0;list!=null&&i<list.length();i++){
                JSONObject f=list.optJSONObject(i);
                if(f==null||f.optBoolean("isDeleted")||!"Крепкий".equals(f.optString("title")))continue;
                if("background-2024".equals(f.optString("source")))offset-=2*old;
                else if(!f.has("guideId"))offset+=2*(level-old);
                break;
            }
        }
        int base=CharacterRules.hitPoints(die,level,reference,rolls)+offset;
        v.put("hpCon",reference).put("hp-max",base);
        int effective=projectEffects(hero,level,null).score("con",raw);
        int total=Math.max(1,base+computeCombat(hero,"",false).hpBonus(abilityModifier(effective)-abilityModifier(reference)));
        int now=existing&&v.has("hp-current")?CharacterRules.preserveDamage(prior,v.optInt("hp-current"),total):total;
        v.put("hp-current",now);
        return total;
    }

    private int hpAdjustment(){
        int raw=characterSection("abilities").optInt("con",10);
        int delta=abilityModifier(effects().score("con",raw))-abilityModifier(characterSection("vitality").optInt("hpCon",raw));
        return combat().hpBonus(delta);
    }
    private int hpLimit(JSONObject v){
        return v.has("hp-max")?Math.max(0,v.optInt("hp-max")+hpAdjustment()):9999;
    }
    private String hpDisplay(JSONObject v){
        String max=v.has("hp-max")?String.valueOf(hpLimit(v)):"—";
        String now=v.has("hp-current")?String.valueOf(Math.min(hpLimit(v),v.optInt("hp-current"))):"—";
        return now+" / "+max;
    }

    private boolean rageActive(){
        return combat().traits.contains("Ярость")&&characterSection("vitality").optBoolean("rageActive");
    }
    private boolean sorceryActive(){
        return combat().traits.contains("Врождённое чародейство")&&characterSection("vitality").optBoolean("sorceryActive");
    }

    // Each line points to the exact sheet record, including repeated level bonuses.
    private ClassBonuses sheetBonuses(){
        JSONObject abilities=effectiveAbilities();
        int[] mods=new int[6];
        for(int i=0;i<mods.length;i++)mods[i]=abilityModifier(abilities.optInt(GuideEffects.STATS[i],10));
        CombatEffects c=combat();
        int prof=current.optJSONObject("sheet").optInt("proficiency",CharacterRules.proficiency(c.level));
        return new ClassBonuses(c.level,prof,current.optString("class"),speedValue(characterSection("vitality")),c.traits,mods);
    }

    private String featureTitle(JSONObject item){
        String[] parts=item.optString("guideId").split("/");
        return parts.length==4?parts[2]:item.optString("title").trim();
    }

    private String selectedOption(JSONObject item){
        String value=item.optString("guideChoice");
        if(value.isEmpty()&&featureTitle(item).equals("Аспект дикой природы")){
            String description=item.optString("description");
            for(String option:new String[]{"Сова","Пантера","Лосось"})
                if(description.contains("Текущий выбор: "+option))return option;
        }
        return value;
    }

    private String featureAmount(JSONObject item,ClassBonuses b){
        if(item==null||item.optBoolean("isDeleted")||item.optInt("level")>b.level)return "";
        String title=featureTitle(item),choice=selectedOption(item);
        String[] parts=item.optString("guideId").split("/");
        String source=parts.length==4?parts[1]:b.cls;
        if(parts.length==4&&"Черты".equals(parts[0])){
            switch(title){
                case "Посвящённый в магию":case "Ритуальный заклинатель":
                case "Телекинетик":case "Телепат":case "Затронутый тенью":case "Затронутый феями":
                    JSONArray picks=item.optJSONArray("guideValues");
                    int slot=title.equals("Посвящённый в магию")?1:0;
                    String ability=picks==null?"":picks.optString(slot);
                    int n=java.util.Arrays.asList(GuideEffects.NAMES).indexOf(ability);
                    if(n<0)return "Выберите характеристику в справочнике черт";
                    String key=GuideEffects.STATS[n];
                    JSONObject scores=effectiveAbilities();
                    if(!scores.has(key))return ability+" · значение не задано";
                    int mod=abilityModifier(scores.optInt(key));
                    return ability+" "+signed(mod)+" · атака заклинанием "+signed(b.prof+mod)+" · СЛ "+(8+b.prof+mod);
            }
        }
        if(title.equals("Улучшенная ярость стихий")||title.equals("Улучшенные Благословлённые удары")){
            JSONObject selected=bonusFeature(title.equals("Улучшенная ярость стихий")?"Ярость стихий":"Благословлённые удары","");
            if(selected!=null)choice=selected.optString("guideChoice");
        }
        if(title.startsWith("Первозданный орден: ")||title.startsWith("Божественный орден: ")){
            choice=title.substring(title.indexOf(": ")+2);
            title=title.substring(0,title.indexOf(": "));
        }
        if(title.equals("Неукротимая мощь"))return "Проверка или спасбросок Силы · минимум "+effectiveAbilities().optString("str","—");
        return b.value(title,choice,source);
    }

    private int protection(){
        if(!combat().traits.contains("Аура защиты")||!effectiveAbilities().has("cha"))return 0;
        return sheetBonuses().aura();
    }
    private int charm(String key){
        if(!"cha".equals(key)||!combat().traits.contains("Потустороннее очарование")||!effectiveAbilities().has("wis"))return 0;
        return sheetBonuses().charismaBonus();
    }

    private void saveLine(LinearLayout parent){
        gearSources(parent,gear().saves);
        int value=protection();
        if(value!=0)bonusLine(parent,bonusFeature("Аура защиты",""),signed(value)+" · спасброски");
    }

    private void checkLine(LinearLayout parent,String key){
        gearSources(parent,gear().checks);
        int value=charm(key);
        if(value!=0)bonusLine(parent,bonusFeature("Потустороннее очарование",""),signed(value)+" · проверки");
    }

    private void skillLines(LinearLayout parent,String stat,String skill,int rank,int prof){
        checkLine(parent,stat);
        int order=orderSkillBonus(current.optJSONObject("sheet"),skill);
        if(order!=0){
            String name=skill.equals("religion")||effects().order.equals("Чудотворец")||
                    (effects().order.isEmpty()&&current.optString("class").equals("Жрец"))?"Божественный орден":"Первозданный орден";
            bonusLine(parent,bonusFeature(name,""),signed(order)+" · "+GuideEffects.LABELS[java.util.Arrays.asList(GuideEffects.SKILLS).indexOf(skill)]);
        }
        if(rank==0&&skillProficiency(prof,0)>0)bonusLine(parent,bonusFeature("Мастер на все руки",""),signed(prof/2)+" · без владения");
        if(rank!=0)skillGrantLines(parent,skill,rank,prof);
    }

    private void skillGrantLines(LinearLayout parent,String skill,int rank,int prof){
        GuideEffects e=effects();
        int granted=e.skills.getOrDefault(skill,0);
        if(granted==0)return;
        int manual=proficiencyMultiplier(characterSection("skills").optJSONObject(skill));
        if(manual>=rank)return;
        Integer first=e.initialTraining.get(skill);
        String unit=prof==0?"":signed(prof)+" · ";
        if(first!=null&&first>=0)trainingLine(parent,first,unit+"владение");
        int delta=Math.min(rank,granted)-(first!=null?1:manual);
        if(delta>0)trainingLine(parent,e.skillSources.get(skill),(prof==0?"":signed(prof*delta)+" · ")+(granted==2?"мастерство":"владение"));
    }

    private void sheetCheck(String name,int total,String stat,String skill,int rank,int prof,boolean saveRoll){
        attackRoll(name,total,lines->{
            modifierLines(lines,stat);
            if(saveRoll){
                saveLine(lines);
                trainingLine(lines,effects().saveSources.get(stat),signed(prof)+" · владение");
                if("con".equals(stat))hintLines(lines,"Улучшенные облики круга","Упорный","Удача Темнейшего");
                else hintLines(lines,"dex".equals(stat)?"Кара защиты":"","Упорный","Удача Темнейшего","Концентрация фанатика");
            }else{
                if(skill==null)checkLine(lines,stat);else skillLines(lines,stat,skill,rank,prof);
                hintLines(lines,"Тактическое мышление","Непревзойдённый навык","Удача Темнейшего");
            }
        });
    }

    // Contextual values stay separate from the roll: no target, activation or turn is inferred.
    private void hintLines(LinearLayout parent,String... names){
        if(current==null)return;
        Fold items=new Fold();
        ClassBonuses b=sheetBonuses();
        java.util.Set<String> used=new java.util.HashSet<>();
        for(String name:names){
            if(name.isEmpty())continue;
            JSONObject item=bonusFeature(name,"");
            String amount=featureAmount(item,b);
            if(!amount.isEmpty()&&used.add(name))bonusLine(items,item,amount+" ·");
        }
        if(items.getChildCount()==0)return;
        space(parent,5);
        TextView heading=text("По ситуации · в итог не включено",11,MUTED,true);
        parent.addView(heading);
        if(items.getChildCount()>2){
            items.setVisibility(View.GONE);
            heading.setMinHeight(dp(34));heading.setGravity(Gravity.CENTER_VERTICAL);
            heading.setText("По ситуации · в итог не включено  ▾");
            heading.setOnClickListener(v->{
                boolean open=!foldedOpen(items);
                unfold(items,open,null);
                heading.setText("По ситуации · в итог не включено  "+(open?"▴":"▾"));
            });
        }
        parent.addView(items);
    }

    private void movementLines(LinearLayout form,JSONObject v){
        String speed=speedValue(v);
        CombatEffects c=combat();
        if(c.fast)bonusLine(form,bonusFeature("Быстрый",""),"+10 фт");
        if(c.boonSpeed)bonusLine(form,bonusFeature("Дар скорости",""),"+30 фт");
        if(c.traits.contains("Аура рвения")&&v.optInt("speed",30)>0)
            bonusLine(form,bonusFeature("Аура рвения",""),"+10 фт");
        bonusLine(form,bonusFeature("Атлетичный",""),"Лазание "+speed+" фт");
        bonusLine(form,bonusFeature("Проныра",""),"Слепое зрение 10 фт");
        bonusLine(form,bonusFeature("Дар истинного зрения",""),"Истинное зрение 60 фт");
        bonusLine(form,bonusFeature("Форточник",""),"Лазание "+speed+" фт");
        bonusLine(form,bonusFeature("Родство с морями",""),"Плавание "+speed+" фт");
        JSONObject aspect=bonusFeature("Аспект дикой природы","");
        String pick=aspect==null?"":selectedOption(aspect);
        if(pick.startsWith("Лосось")||pick.startsWith("Пантера"))
            bonusLine(form,aspect,(pick.startsWith("Лосось")?"Плавание ":"Лазание ")+speed+" фт");
        int dark=v.optInt("darkvision",0);
        JSONObject base=bonusFeature("Тёмное зрение","");
        if(base!=null&&dark==0){
            java.util.regex.Matcher m=java.util.regex.Pattern.compile("(\\d+)\\s*фут").matcher(base.optString("description"));
            if(m.find())dark=Integer.parseInt(m.group(1));
        }
        JSONObject ancestry=bonusFeature("Эльфийская родословная","");
        boolean drow=ancestry!=null&&ancestry.optString("guideChoice").startsWith("Дроу");
        if(drow)dark=Math.max(dark,120);
        LinearLayout vision=column();
        if(drow)bonusLine(vision,ancestry,"До 120 фт");
        else if(base!=null)bonusLine(vision,base,dark+" фт");
        for(String name:new String[]{"Теневые искусства","Теневой взор","Аспект дикой природы"}){
            JSONObject f=bonusFeature(name,"");
            if(f==null||name.equals("Аспект дикой природы")&&!pick.startsWith("Сова"))continue;
            // The older builder already stored Shadow and Owl in vitality.
            if(!f.has("guideId")&&v.has("darkvision")&&name.equals("Теневые искусства")){bonusLine(vision,f,"Включено в базовое зрение");continue;}
            dark+=60;
            bonusLine(vision,f,"+60 фт");
        }
        if(dark>0){form.addView(text("Тёмное зрение · "+dark+" фт",13,TEXT,true));form.addView(vision);}
        JSONObject blind=bonusFeature("Дикие чувства","");
        if(blind!=null)bonusLine(form,blind,"Слепое зрение 30 фт");
        else bonusLine(form,bonusFeature("Сражение вслепую",""),"Слепое зрение 10 фт");
        hintLines(form,"Вдохновляющее перемещение","Тактическое перемещение","Инстинктивный бросок","Неумолимый мститель","Выдающийся атлет","Грозный налётчик","Бурерождённый","Крылья дракона","Сила дикой природы","Ангел возмездия","Несравненный атлет","Поступь стихий","Воплощение стихий","Третий глаз");
    }

    private void spellBonusLines(LinearLayout parent){
        hintLines(parent,"Поборник жизни","Благословенный целитель","Разрушитель заклинаний");
    }

    private ScrollView bonusScroll(LinearLayout items,int maxDp){
        ScrollView scroll=new ScrollView(this){
            @Override protected void onMeasure(int width,int height){
                int max=Math.min(dp(maxDp),getResources().getDisplayMetrics().heightPixels/3);
                if(View.MeasureSpec.getMode(height)!=View.MeasureSpec.UNSPECIFIED)max=Math.min(max,View.MeasureSpec.getSize(height));
                super.onMeasure(width,View.MeasureSpec.makeMeasureSpec(max,View.MeasureSpec.AT_MOST));
            }
        };
        scroll.addView(items);
        return scroll;
    }

    private JSONObject bonusFeature(String title,String stat){
        JSONArray list=current.optJSONArray("features");
        for(int i=0;list!=null&&i<list.length();i++){
            JSONObject row=list.optJSONObject(i);
            if(row==null||row.optBoolean("isDeleted"))continue;
            String[] id=row.optString("guideId").split("/");
            boolean guide=id.length==4&&"guide-2024".equals(row.optString("source"));
            if(row.optInt("level")>combat().level)continue;
            String name=guide?id[2]:row.optString("title").trim();
            if("Защита без доспехов".equals(title)){
                String cls=guide?id[1]:current.optString("class");
                if(!cls.equals("con".equals(stat)?"Варвар":"Монах"))continue;
            }
            if(name.equals(title)||name.startsWith(title+": ")||((name.equals("Боевой стиль")||name.equals("Дополнительный Боевой стиль"))
                    &&title.equals(row.optString("guideChoice"))))return row;
        }
        return null;
    }

    private void bonusLine(LinearLayout parent,JSONObject feature,String value){
        if(feature==null)return;
        String name=feature.optString("title");
        if((name.equals("Боевой стиль")||name.equals("Дополнительный Боевой стиль"))&&!feature.optString("guideChoice").isEmpty())
            name=feature.optString("guideChoice");
        if(feature.optInt("level")>0)name+=" · "+feature.optInt("level")+" ур.";
        TextView link=text(value+"   "+name+"  ⓘ",12,GOLD,false);
        link.setPadding(0,dp(5),0,dp(5));
        link.setGravity(Gravity.CENTER_VERTICAL);
        link.setMinHeight(dp(32));
        link.setOnClickListener(v->featurePopup(v,feature,null,-1));
        parent.addView(link,new LinearLayout.LayoutParams(-1,-2));
    }

    private void trainingLine(LinearLayout fields,Integer index,String label){
        JSONArray list=current.optJSONArray("features");
        if(list!=null&&index!=null)bonusLine(fields,list.optJSONObject(index),label);
    }

    private void statLines(LinearLayout parent,String key,int base,boolean modifierOnly,int limit){
        java.util.Map<Integer,Integer> applied=new java.util.LinkedHashMap<>();
        effects().score(key,base,applied);
        JSONArray list=current.optJSONArray("features");
        for(java.util.Map.Entry<Integer,Integer> part:applied.entrySet()){
            int next=base+part.getValue();
            int delta=modifierOnly?Math.min(limit,abilityModifier(next))-Math.min(limit,abilityModifier(base)):next-base;
            if(delta!=0&&list!=null)bonusLine(parent,list.optJSONObject(part.getKey()),
                    modifierOnly?"В модификаторе "+signed(delta)+" · "+spellAbilityName(key):signed(delta));
            base=next;
        }
    }

    private void modifierLines(LinearLayout parent,String stat){
        JSONObject raw=characterSection("abilities");
        if(raw.has(stat))statLines(parent,stat,raw.optInt(stat),true,30);
    }

    private void scorePreview(LinearLayout fields,EditText input,String key){
        LinearLayout preview=column();
        fields.addView(preview);
        Runnable refresh=()->{
            preview.removeAllViews();
            int base;
            try{base=Integer.parseInt(input.getText().toString().trim());}catch(NumberFormatException e){return;}
            if(base<1||base>30)return;
            int total=effects().score(key,base);
            if(base==total)return;
            statLines(preview,key,base,false,30);
            preview.addView(text("Итого  "+total+"   ·   модификатор  "+signed(abilityModifier(total)),13,TEXT,true));
        };
        input.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){refresh.run();}
            public void afterTextChanged(android.text.Editable s){}
        });
        refresh.run();
    }

    private void armorLines(LinearLayout parent,CombatEffects.Defense ac){
        if(ac==null)return;
        gearSources(parent,gear().armor);
        JSONObject raw=characterSection("abilities");
        if(!"heavy".equals(combat().mode)&&raw.has("dex"))
            statLines(parent,"dex",raw.optInt("dex"),true,"medium".equals(combat().mode)?2:30);
        if("medium".equals(combat().mode)&&combat().mediumMaster&&effectiveAbilities().optInt("dex")>=16)
            bonusLine(parent,bonusFeature("Мастер средних доспехов",""),"+1 · предел Ловкости +3");
        if(ac.bonus!=0)bonusLine(parent,bonusFeature(ac.source,ac.stat),signed(ac.bonus));
    }

    private void attackLines(LinearLayout parent,JSONObject weapon){
        if(!automaticWeapon(weapon))return;
        JSONObject catalog=findWeapon(weapon.optString("catalogName",wrappedValue(weapon,"name")));
        if(catalog==null)return;
        String stat=weaponAbility(weapon,catalog);
        JSONObject a=effectiveAbilities();
        if(!a.has(stat))return;
        int prof=current.optJSONObject("sheet").optInt("proficiency",2+(current.optInt("level",1)-1)/4);
        boolean pact=pactWeapon(weapon,catalog);
        boolean trained=guideWeaponTraining(catalog);
        boolean manual=weapon.optBoolean("isProf");
        parent.addView(text(spellAbilityName(stat)+" "+signed(abilityModifier(a.optInt(stat)))+
                (manual||pact||trained?"  ·  Владение "+signed(prof):""),12,MUTED,false));
        modifierLines(parent,stat);
        if(!manual&&pact)bonusLine(parent,bonusFeature("Договор клинка",""),signed(prof)+" · владение");
        else if(!manual&&trained){
            JSONObject grant=bonusFeature("Воинская подготовка","");
            if(grant==null)grant=bonusFeature("Боевая подготовка","");
            if(grant==null)grant=bonusFeature("Защитник".equals(effects().order)?"Божественный орден":"Первозданный орден","");
            bonusLine(parent,grant,signed(prof)+" · владение");
        }
        if(weaponMagic(weapon)!=0)parent.addView(text("Магическое оружие "+signed(weaponMagic(weapon)),12,GOLD,true));
        if(archeryBonus(catalog))bonusLine(parent,bonusFeature("Стрельба",""),"+2");
        hintLines(parent,"Направленный удар","Непревзойдённый навык","Клинки души",catalog.optString("category").contains("рукопаш")?"Священное оружие":"");
    }

    private boolean archeryBonus(JSONObject catalog){
        return combat().archery&&catalog.optString("category").toLowerCase(java.util.Locale.ROOT).contains("дальнобой");
    }

    private void damageLines(LinearLayout parent,DamageInfo info){
        if(!info.suppressed&&!info.stat.isEmpty())modifierLines(parent,info.stat);
        if(info.itemBonus!=0)parent.addView(text("Магическое оружие "+signed(info.itemBonus),12,GOLD,true));
        if(info.rage>0)bonusLine(parent,bonusFeature("Ярость",""),signed(info.rage));
        if(info.styleBonus>0)bonusLine(parent,bonusFeature("Сражение двумя оружиями",""),signed(info.styleBonus));
        if(info.monkDie!=null)bonusLine(parent,bonusFeature("Боевые искусства",""),info.monkDie);

    }

    private long lastTap;
    private float tapX,tapY;
    private void openPanel(Window window){
        if(!android.animation.ValueAnimator.areAnimatorsEnabled())return;
        View panel=window.findViewById(android.R.id.content);
        if(panel==null)return;
        boolean fromTap=android.os.SystemClock.uptimeMillis()-lastTap<300;
        float x=fromTap?tapX:.5f,y=fromTap?tapY:.7f;
        android.view.animation.AnimationSet reveal=new android.view.animation.AnimationSet(true);
        reveal.addAnimation(new android.view.animation.AlphaAnimation(.3f,1f));
        reveal.addAnimation(new android.view.animation.ScaleAnimation(.91f,1f,.91f,1f,1,x,1,y));
        reveal.setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f));
        reveal.setDuration(195);panel.startAnimation(reveal);
    }

    private void diceResult(LinearLayout content,String result,int total){
        LinearLayout line=new LinearLayout(this);
        line.setGravity(Gravity.CENTER_VERTICAL);line.setBaselineAligned(false);
        TextView value=text(result,15,TEXT,true);
        FrameLayout die=new FrameLayout(this);
        ImageView symbol=new ImageView(this);
        symbol.setImageResource(R.drawable.roll_gem);symbol.setColorFilter(GOLD);
        die.addView(symbol,new FrameLayout.LayoutParams(-1,-1));
        TextView number=text(Integer.toString(total),19,GOLD,true);
        number.setGravity(Gravity.CENTER);fitAction(number,19);
        die.addView(number,new FrameLayout.LayoutParams(dp(40),dp(34),Gravity.CENTER));
        line.addView(die,new LinearLayout.LayoutParams(dp(76),dp(76)));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
        lp.leftMargin=dp(12);line.addView(value,lp);
        content.addView(line);
        if(!android.animation.ValueAnimator.areAnimatorsEnabled())return;
        number.setAlpha(0);value.setAlpha(0);
        die.setRotation(-210);die.setScaleX(.6f);die.setScaleY(.6f);
        die.animate().rotation(0).scaleX(1).scaleY(1).setDuration(520)
            .setInterpolator(new android.view.animation.OvershootInterpolator(.9f)).start();
        number.animate().alpha(1).setStartDelay(290).setDuration(150).start();
        value.animate().alpha(1).setStartDelay(330).setDuration(180).start();
    }

    private void rememberRoll(String title,String result,int total){
        if(current==null)return;
        try{
            JSONObject sheet=characterSection("vitality");
            JSONArray rolls=sheet.optJSONArray("rollHistory");
            if(rolls==null){rolls=new JSONArray();sheet.put("rollHistory",rolls);}
            rolls.put(new JSONObject().put("title",title).put("result",result).put("total",total).put("when",System.currentTimeMillis()));
            while(rolls.length()>50)rolls.remove(0);
            save();
        }catch(JSONException ignored){}
    }

    private void rollHistory(){
        JSONArray rolls=characterSection("vitality").optJSONArray("rollHistory");
        if(rolls==null||rolls.length()==0){showInfo("История бросков","Здесь появятся последние 50 бросков этого персонажа.");return;}
        LinearLayout panel=column();Dialog dialog=panelDialog("История бросков",panel);
        LinearLayout list=settingsList(panel);
        java.text.SimpleDateFormat time=new java.text.SimpleDateFormat("dd.MM · HH:mm",java.util.Locale.getDefault());
        for(int i=rolls.length()-1;i>=0;i--){
            JSONObject roll=rolls.optJSONObject(i);if(roll==null)continue;
            list.addView(text(time.format(new java.util.Date(roll.optLong("when"))),11,MUTED,false));
            list.addView(text(roll.optString("title")+"  ·  "+roll.optInt("total"),14,GOLD,true));
            list.addView(text(roll.optString("result"),13,TEXT,false));space(list,12);
        }
        space(panel,8);panel.addView(button("Закрыть",dialog::dismiss,true));showDialog(dialog);
    }

    private void rollResult(String title,String result,int total,java.util.function.Consumer<LinearLayout> details){
        rememberRoll(title,result,total);
        LinearLayout content=column();
        diceResult(content,result,total);
        if(details!=null){
            space(content,8);
            LinearLayout lines=column();details.accept(lines);content.addView(bonusScroll(lines,300));
        }
        space(content,10);
        Dialog dialog=panelDialog(title,content);
        if(current!=null){content.addView(button("История бросков",this::rollHistory,false));space(content,6);}
        content.addView(button("Понятно",dialog::dismiss,true));
        showDialog(dialog);
    }

    private void attackRoll(String name,int bonus,java.util.function.Consumer<LinearLayout> details){
        int die=java.util.concurrent.ThreadLocalRandom.current().nextInt(1,21);
        rollResult(name,"к20  "+die+"  "+signed(bonus)+"  =  "+(die+bonus),die+bonus,details);
    }

    private void clearManualBonus(JSONObject item){
        String[] parts=item.optString("guideId").split("/");
        String title=parts.length==4?parts[2]:item.optString("title");
        if("Ярость".equals(title))characterSection("vitality").remove("rageActive");
        if("Врождённое чародейство".equals(title))characterSection("vitality").remove("sorceryActive");
    }

    private void manualEffect(LinearLayout panel,PopupWindow popup,JSONObject item){
        String[] parts=item.optString("guideId").split("/");
        String title=parts.length==4?parts[2]:item.optString("title");
        boolean rage="Ярость".equals(title);
        if(!rage&&!"Врождённое чародейство".equals(title))return;
        if(!combat().traits.contains(title))return;
        JSONObject vitality=characterSection("vitality");
        String flag=rage?"rageActive":"sorceryActive";
        boolean active=vitality.optBoolean(flag);
        String effect=rage?"урон +"+combat().rageDamage():"СЛ +1";
        space(panel,6);
        panel.addView(button((active?"Отключить":"Включить")+" · "+effect,()->{
            try{
                vitality.put(flag,!active);
                save();popup.dismiss();redrawSheetKeepingScroll();
            }catch(JSONException error){showInfo("Ошибка","Не удалось изменить бонус.");}
        },!active));
    }

    private View compactMetric(String title,String value,String description,Runnable click){LinearLayout c=column();c.setGravity(Gravity.CENTER);c.setPadding(dp(3),dp(5),dp(3),dp(5));c.setBackground(shape(PANEL,7));TextView number=text(value,18,TEXT,true);number.setGravity(Gravity.CENTER);number.setSingleLine(true);number.setHorizontallyScrolling(false);number.setAutoSizeTextTypeUniformWithConfiguration(11,18,1,android.util.TypedValue.COMPLEX_UNIT_SP);c.addView(number,new LinearLayout.LayoutParams(-1,-2));TextView label=text(title,10,GOLD,true);flipInlinePencil(label);label.setGravity(Gravity.CENTER);label.setSingleLine(true);label.setHorizontallyScrolling(false);fitAction(label,10);c.addView(label,new LinearLayout.LayoutParams(-1,-2));c.setContentDescription(description+": "+value);if(click!=null){c.setOnClickListener(v->click.run());pressAnimation(c);}return c;}
    private void renderCompactSummary(){JSONObject vitality=characterSection("vitality"),sheet=current.optJSONObject("sheet");int prof=sheet.optInt("proficiency",2+(current.optInt("level",1)-1)/4);LinearLayout summary=column();summary.setPadding(0,0,0,dp(8));body.addView(summary);String hp=hpDisplay(vitality);String[] names={"КД ✎","СКОРОСТЬ ✎","ВЛАДЕНИЕ ✎","ИНИЦИАТИВА ✎","ХИТЫ ✎","СОСТОЯНИЯ"},values={compactArmorValue(),speedValue(vitality),signed(prof),initiativeDisplay(),hp,String.valueOf(sheet.optJSONArray("conditions")==null?0:sheet.optJSONArray("conditions").length())};Runnable[] actions={this::showArmorActions,this::speedActions,()->editCharacterNumber("Бонус мастерства",sheet,"proficiency",0,20),this::showInitiativeActions,this::showHitPointActions,this::showConditions};int count=0;
        for(int key:metricOrder)if((hiddenMetrics&(1<<key))==0)count++;
        boolean showInspiration=(hiddenMetrics&64)==0;

        int columns=count==4?2:3;
        for(int start=0,at=0;start<count;start+=columns){
            if(start>0)space(summary,6);
            LinearLayout line=new LinearLayout(this);
            for(int col=0;col<columns&&start+col<count;col++){
                while((hiddenMetrics&(1<<metricOrder[at]))!=0)at++;
                int n=metricOrder[at++];
                int height=(getResources().getConfiguration().fontScale>1.3f?68:58)+(densityMode-1)*6;
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(height),1);
                if(col>0)lp.setMargins(dp(6),0,0,0);
                View metric=compactMetric(names[n],values[n],names[n]+" — нажмите для подробностей",actions[n]);
                if(n==4&&vitality.has("hp-max")&&vitality.has("hp-current")){
                    int limit=hpLimit(vitality);
                    float ratio=Math.max(0,Math.min(1,vitality.optInt("hp-current")/(float)Math.max(1,limit)));
                    int color=ratio<=.25f?(paper()?0xffa63626:0xfffa7870):ratio<=.5f?(paper()?0xffa65b0c:0xfff3b64c):(paper()?0xff367555:0xff6ed3a0);
                    android.graphics.drawable.GradientDrawable track=new android.graphics.drawable.GradientDrawable();
                    track.setCornerRadius(dp(2));track.setColor((color&0xffffff)|0x30000000);
                    android.graphics.drawable.GradientDrawable bar=new android.graphics.drawable.GradientDrawable();
                    bar.setCornerRadius(dp(2));bar.setColor(color);
                    android.graphics.drawable.ClipDrawable fill=new android.graphics.drawable.ClipDrawable(bar,Gravity.LEFT,android.graphics.drawable.ClipDrawable.HORIZONTAL);
                    android.graphics.drawable.LayerDrawable meter=new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{track,fill});
                    for(int i=0;i<2;i++){
                        meter.setLayerInset(i,dp(9),0,dp(9),dp(3));
                        meter.setLayerHeight(i,dp(3));meter.setLayerGravity(i,Gravity.FILL_HORIZONTAL|Gravity.BOTTOM);
                    }
                    metric.setForeground(meter);fill.setLevel(Math.round(10000*ratio));
                }
                line.addView(metric,lp);
            }
            summary.addView(line);
        }

        if(count>0)space(summary,7);
        LinearLayout quick=new LinearLayout(this);
        quick.setBaselineAligned(false);
        summary.addView(quick);
        if(showInspiration){
        boolean inspiration=sheet.optBoolean("inspiration");TextView inspire=button(inspiration?"✦ Вдохновение":"Вдохновение",()->{try{sheet.put("inspiration",!sheet.optBoolean("inspiration"));save();redrawSheetKeepingScroll();}catch(JSONException ignored){}},inspiration);inspire.setContentDescription(inspiration?"Вдохновение есть":"Вдохновения нет");
        quickAction(quick,inspire,1.3f);
        }
        quickAction(quick,button("Ресурсы",this::resourcePanel,false),1f);
        quickAction(quick,button("Отдых",()->restPanel(false),false),.86f);
    }

    private void quickAction(LinearLayout row,TextView action,float weight){
        fitAction(action,13);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(44),weight);
        if(row.getChildCount()>0)lp.leftMargin=dp(6);
        row.addView(action,lp);
    }

    private void prepareCounters(){
        prepareSlots();
        if(guideClasses==null)guideClasses=readAsset("guide_classes.json");
        JSONObject cls=StartingFeatures.find(guideClasses,current.optString("class"));
        JSONObject stats=effectiveAbilities();
        try{
            RestRules.prepare(current,cls,abilityModifier(stats.optInt("cha",10)),abilityModifier(stats.optInt("wis",10)));
        }catch(JSONException e){showInfo("Ресурсы","Проверьте данные листа персонажа.");}
    }

    private void resourcePanel(){
        prepareCounters();
        JSONObject sheet=current.optJSONObject("sheet"),rows=sheet.optJSONObject("resources"),slots=sheet.optJSONObject("spellSlots");
        LinearLayout panel=column();
        Dialog dialog=panelDialog("Ресурсы",panel);
        panel.addView(text("− потратить     + вернуть",13,MUTED,false));space(panel,8);
        LinearLayout list=settingsList(panel);
        int level=current.optInt("level",1);
        for(java.util.Iterator<String> it=rows.keys();it.hasNext();){
            String key=it.next();JSONObject row=rows.optJSONObject(key);
            if(row==null||row.optBoolean("isDeleted")||row.optBoolean("inactive")||row.optString("name").isEmpty())continue;
            int mode=row.optInt("recovery",RestRules.recovery(key,level));
            counterRow(list,row,row.optString("name"),RestRules.LABEL[Math.max(0,Math.min(3,mode))],
                RestRules.maximum(row,sheet),false,()->{dialog.dismiss();editResource(row);});
        }
        if(list.getChildCount()==0)list.addView(text("Здесь можно вести счёт использований умений и предметов.",13,MUTED,false));
        space(list,6);
        list.addView(button("+  Свой ресурс",()->{dialog.dismiss();editResource(new JSONObject());},false));
        space(list,14);list.addView(text("ЯЧЕЙКИ ЗАКЛИНАНИЙ",12,GOLD,true));
        for(int i=1;i<=9;i++){
            JSONObject row=slots.optJSONObject("slots-"+i);
            if(row==null||row.optInt("value")<=0)continue;
            counterRow(list,row,i+" ур."+(row.optBoolean("pact")?" · Договор":""),row.optBoolean("pact")?"Любой отдых":"Долгий отдых",row.optInt("value"),true,null);
        }
        space(list,5);list.addView(button("Настроить ячейки",()->{dialog.dismiss();slotPanel(slots,()->{},true);},false));
        space(panel,8);panel.addView(button("История бросков",this::rollHistory,false));space(panel,5);panel.addView(button("Готово",dialog::dismiss,true));showDialog(dialog);
    }

    private void counterRow(LinearLayout list,JSONObject row,String name,String hint,int max,boolean slot,Runnable edit){
        LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER_VERTICAL);line.setBaselineAligned(false);
        LinearLayout label=column();TextView title=text(name+(edit==null?"":"  ✎"),14,TEXT,true);
        label.addView(title);label.addView(text(hint,11,MUTED,false));
        if(edit!=null){label.setOnClickListener(v->edit.run());pressAnimation(label);}
        line.addView(label,new LinearLayout.LayoutParams(0,-2,1));
        TextView value=text("",14,GOLD,true);value.setGravity(Gravity.CENTER);
        TextView minus=smallCounter("−",()->{}),plus=smallCounter("+",()->{});
        minus.setContentDescription("Потратить · "+name);plus.setContentDescription("Вернуть · "+name);
        line.addView(minus,new LinearLayout.LayoutParams(dp(40),dp(44)));
        line.addView(value,new LinearLayout.LayoutParams(dp(62),dp(44)));
        line.addView(plus,new LinearLayout.LayoutParams(dp(40),dp(44)));
        java.util.function.IntConsumer change=delta->{
            int n=slot?max-row.optInt("filled"):row.optInt("current");
            int cap=max<0?999999999:max;
            if(delta!=0){
                n=Math.max(0,Math.min(cap,n+delta));
                try{row.put(slot?"filled":"current",slot?max-n:n);save();revealChange(value);}
                catch(JSONException e){return;}
            }
            value.setText(n+(max<0?"":" / "+max));fitAction(value,14);
            minus.setEnabled(n>0);minus.setAlpha(n>0?1f:.38f);
            plus.setEnabled(n<cap);plus.setAlpha(n<cap?1f:.38f);
        };
        minus.setOnClickListener(v->change.accept(-1));plus.setOnClickListener(v->change.accept(1));
        change.accept(0);space(list,7);list.addView(line);space(list,7);
    }

    private void restPanel(boolean full){
        prepareCounters();
        JSONObject hero=current,sheet=hero.optJSONObject("sheet"),v=characterSection("vitality");
        int level=Math.max(1,Math.min(20,hero.optInt("level",1)));
        int max=v.has("hp-max")?hpLimit(v):0,now=v.optInt("hp-current",max);
        JSONObject cls=StartingFeatures.find(slotClasses,hero.optString("class"));
        int die=cls==null?0:cls.optInt("hitDie"),available=Math.max(0,level-v.optInt("spentDice"));
        int con=abilityModifier(effectiveAbilities().optInt("con",10));
        LinearLayout panel=column(),modes=new LinearLayout(this);
        Dialog dialog=panelDialog("Отдых",panel);
        quickAction(modes,button("Короткий",()->{if(full){dialog.dismiss();restPanel(false);}},!full),1);
        quickAction(modes,button("Долгий",()->{if(!full){dialog.dismiss();restPanel(true);}},full),1);
        panel.addView(modes);space(panel,10);
        panel.addView(text(full?"8 часов · восстановление хитов, костей, ячеек и ресурсов":"1 час · кости хитов можно тратить по одной",13,MUTED,false));
        space(panel,8);
        RestRules.OptionalRecovery optional=new RestRules.OptionalRecovery(hero,level);
        int options=0;
        if(!full)for(int tier=1;tier<=5;tier++)if(optional.limits[tier]>0)options++;
        final boolean hasOptions=options>0;
        int[] rolled={0},used={0};
        StringBuilder history=new StringBuilder();
        TextView roll=button("",()->{},false);
        if(!full&&die>0&&max>0&&v.has("hp-current")){panel.addView(roll);space(panel,8);}
        LinearLayout list=settingsList(panel);
        if(!full&&(hasOptions||now<max&&available>0&&die>0)){
            int height=hasOptions?206+options*62:154;
            list.setMinimumHeight(Math.min(dp(height),(int)(getResources().getDisplayMetrics().heightPixels*.39f)));
        }
        TextView confirm=button("Завершить отдых",()->{},true);
        Runnable[] repaint={null};
        Runnable paint=()->{
            roll.setText((now>=max?"Кости хитов · 1к"+die:"Бросить 1к"+die+" "+signed(con))+"    ·    "+(available-used[0])+" / "+level);
            boolean can=used[0]<available&&now+rolled[0]<max;
            roll.setEnabled(can);roll.setAlpha(can?1f:.5f);
            list.removeAllViews();
            try{
                java.util.List<String> lines=RestRules.restore(sheet,level,full,max,rolled[0],used[0],false);
                if(!full){
                    boolean heading=false;
                    for(int i=1;i<=5;i++){
                        if(optional.limits[i]==0)continue;
                        if(!heading){
                            heading=true;
                            list.addView(text(optional.charge.optString("name")+" · "+optional.spent+" / "+optional.budget,14,GOLD,true));
                            list.addView(text(optional.points?"Можно вернуть очки чародейства.":"Можно вернуть ячейки. Каждый уровень стоит одно очко.",12,MUTED,false));
                        }
                        int tier=i;
                        LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER_VERTICAL);
                        String name=optional.points?"Очки чародейства":"Ячейки "+i+" ур.";
                        line.addView(text(name,13,TEXT,true),new LinearLayout.LayoutParams(0,-2,1));
                        for(int delta:new int[]{-1,1}){
                            TextView control=smallCounter(delta==1?"+":"−",()->{
                                optional.change(tier,delta);repaint[0].run();
                            });
                            control.setContentDescription(name+(delta==1?" увеличить":" уменьшить"));
                            control.setEnabled(optional.can(tier,delta));control.setAlpha(control.isEnabled()?1f:.38f);
                            line.addView(control,new LinearLayout.LayoutParams(dp(42),dp(44)));
                            if(delta<0){
                                TextView value=text(String.valueOf(optional.picked[i]),14,GOLD,true);
                                value.setGravity(Gravity.CENTER);line.addView(value,new LinearLayout.LayoutParams(dp(36),dp(44)));
                            }
                        }
                        space(list,6);list.addView(line);
                        if(optional.picked[i]>0)lines.add(name+"   +"+optional.picked[i]);
                    }
                    if(optional.spent>0)lines.add(optional.charge.optString("name")+"   −1");
                    if(heading)space(list,10);
                }
                String hint=hasOptions?"Нажмите + для восстановления":!full&&can&&die>0?"Бросьте кость для лечения":"Пока нечего восстанавливать";
                list.addView(text(lines.isEmpty()?hint:"ПОСЛЕ ОТДЫХА",12,GOLD,true));
                if(!full&&!can&&used[0]==0&&max>0&&!hasOptions)list.addView(text(now>=max?"Хиты полные":"Кости хитов закончились",13,MUTED,false));
                for(String line:lines){space(list,7);list.addView(text(line,14,TEXT,true));}
                if(history.length()>0){space(list,10);list.addView(text(history.toString(),13,MUTED,false));}
                confirm.setEnabled(!lines.isEmpty());confirm.setAlpha(lines.isEmpty()?.45f:1f);
            }catch(JSONException e){confirm.setEnabled(false);}
        };
        repaint[0]=paint;
        roll.setOnClickListener(t->{
            if(used[0]>=available||now+rolled[0]>=max)return;
            int result=1+java.util.concurrent.ThreadLocalRandom.current().nextInt(die);
            int gain=RestRules.healing(result,con,max-now-rolled[0]);
            history.insert(0,"1к"+die+" ("+result+") "+signed(con)+"   →   +"+gain+" хитов\n");
            rolled[0]+=gain;used[0]++;paint.run();revealChange(list);
        });
        confirm.setOnClickListener(t->{
            if(current!=hero||!dialog.isShowing())return;
            try{
                RestRules.restore(sheet,level,full,max,rolled[0],used[0],true);
                if(!full)optional.apply();
                save();dialog.dismiss();redrawSheetKeepingScroll();playFeedback(full?"Долгий отдых завершён":"Короткий отдых завершён");
            }catch(JSONException e){showInfo("Отдых","Проверьте данные листа.");}
        });
        paint.run();space(panel,10);panel.addView(confirm);space(panel,6);
        panel.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);
    }
    private void showArmorActions(){JSONObject armor=characterSection("armor"),vitality=characterSection("vitality");String mode=armorMode(),name=armor.optString("name",mode.equals("imported")?"КД из листа":"Без доспеха");LinearLayout content=column();content.addView(text("КД "+compactArmorValue()+"  ·  "+name,17,TEXT,true));space(content,6);CombatEffects.Defense ac=defense();content.addView(text(combat().manual()?"КД указан целиком. Для автоматического расчёта выберите доспех или «Без доспеха».":ac==null?"Укажите Ловкость.":ac.formula,13,GOLD,false));LinearLayout links=column();armorLines(links,ac);hintLines(links,"Кара защиты","Блестящая оборона","Облики круга","Боевое вдохновение");content.addView(bonusScroll(links,215));space(content,12);Dialog dialog=panelDialog("Доспех и защита",content);content.addView(button("Выбрать доспех и щит",()->{dialog.dismiss();chooseArmor();},true));space(content,6);content.addView(button("Использовать КД из листа",()->{try{armor.put("mode","imported");clearWorn(armor);armor.put("name","КД из листа");save();dialog.dismiss();redrawSheetKeepingScroll();}catch(JSONException ignored){}},false));space(content,6);content.addView(button("Изменить КД из листа",()->{try{armor.put("mode","imported");clearWorn(armor);armor.put("name","КД из листа");save();dialog.dismiss();editCharacterNumber("Класс доспеха",vitality,"ac",0,9999);}catch(JSONException ignored){}},false));space(content,6);content.addView(button("Закрыть",dialog::dismiss,false));showDialog(dialog);}
    private void applyHitPoints(JSONObject vitality,Runnable update){
        LinearLayout panel=column();
        Dialog dialog=panelDialog("Урон и лечение",panel);
        panel.addView(text("При уроне сначала тратятся временные хиты. Лечение ограничено максимумом хитов.",13,MUTED,false));
        space(panel,8);EditText amount=editorInput("1",false);
        amount.setContentDescription("Количество хитов");amount.setSelectAllOnFocus(true);
        panel.addView(numberStepper(amount,1,9999),new LinearLayout.LayoutParams(-1,dp(48)));
        space(panel,10);
        LinearLayout actions=new LinearLayout(this);
        for(boolean damage:new boolean[]{true,false}){
            TextView action=button(damage?"Урон":"Лечение",()->{
                try{
                    int n=Integer.parseInt(amount.getText().toString().trim());
                    if(n<1||n>9999)throw new NumberFormatException();
                    int temporary=Math.max(0,vitality.optInt("hp-temp")),absorbed=damage?Math.min(n,temporary):0;
                    int limit=hpLimit(vitality),hp=Math.min(limit,vitality.optInt("hp-current"));
                    if(absorbed>0)vitality.put("hp-temp",temporary-absorbed);
                    vitality.put("hp-current",Math.max(0,Math.min(limit,hp+(damage?absorbed-n:n))));
                    save();dialog.dismiss();update.run();
                }catch(NumberFormatException error){showInfo("Количество хитов","Введите число от 1 до 9999.");}
                catch(JSONException error){showInfo("Хиты","Проверьте значения в листе.");}
            },false);
            action.setTextColor(damage?(paper()?0xffa63626:0xfffa7870):(paper()?0xff367555:0xff6ed3a0));
            quickAction(actions,action,1);
        }
        panel.addView(actions);space(panel,6);panel.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);
    }

    private void showHitPointActions(){JSONObject v=characterSection("vitality");LinearLayout content=column();TextView value=text("",20,TEXT,true);content.addView(value);Runnable update=()->value.setText(hpDisplay(v)+"  ·  временные: "+v.optString("hp-temp","0"));update.run();int adjustment=hpAdjustment();if(adjustment!=0&&v.has("hp-max")){
            CombatEffects c=combat();
            content.addView(text("К базовому максимуму "+signed(adjustment),12,MUTED,false));
            if(c.dragonHp)bonusLine(content,bonusFeature("Драконья устойчивость",""),signed(c.level));
            if(c.dwarfHp)bonusLine(content,bonusFeature("Дварфийская крепость",""),signed(c.level));
            if(c.featTough)bonusLine(content,bonusFeature("Крепкий",""),signed(c.level*2)+" · хиты");
            if(c.fortitude)bonusLine(content,bonusFeature("Дар стойкости",""),"+40 · хиты");
            if(c.tough&&!c.traits.contains("Крепкий"))bonusLine(content,bonusFeature("Универсальность",""),signed(c.level*2)+" · Крепкий");
            modifierLines(content,"con");
        }space(content,10);Dialog dialog=panelDialog("Хиты",content);LinearLayout counters=new LinearLayout(this);for(int delta:new int[]{-1,1}){TextView b=button(delta<0?"− 1":"+ 1",()->{if(!v.has("hp-current")){dialog.dismiss();editCharacterNumber("Текущие хиты",v,"hp-current",0,hpLimit(v));return;}int hp=v.optInt("hp-current"),max=hpLimit(v);try{v.put("hp-current",Math.max(0,Math.min(max,Math.min(max,hp)+delta)));save();update.run();}catch(JSONException ignored){}},false);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(46),1);if(delta>0)p.setMargins(dp(6),0,0,0);counters.addView(b,p);}content.addView(counters);space(content,8);
        if(v.has("hp-current")){
            content.addView(button("Урон и лечение",()->applyHitPoints(v,update),true));space(content,6);
        }
        content.addView(button("Изменить текущие хиты",()->{dialog.dismiss();editCharacterNumber("Текущие хиты",v,"hp-current",0,hpLimit(v));},false));space(content,6);content.addView(button("Изменить максимум",()->{dialog.dismiss();editCharacterNumber("Базовый максимум хитов",v,"hp-max",0,9999);},false));space(content,6);content.addView(button("Изменить временные хиты",()->{dialog.dismiss();editCharacterNumber("Временные хиты",v,"hp-temp",0,9999);},false));space(content,6);content.addView(button("Готово",dialog::dismiss,true));dialog.setOnDismissListener(d->redrawSheetKeepingScroll());showDialog(dialog);}
    private void renderSheetPages(){
        String[] names=SHEET_NAMES;
        int[] icons={R.drawable.ic_nav_dice,R.drawable.ic_nav_arms,R.drawable.ic_nav_talents,R.drawable.ic_nav_pack,R.drawable.ic_nav_profile};
        LinearLayout line=new LinearLayout(this);
        for(int i=0;i<names.length;i++){
            int index=i;
            LinearLayout tab=tabTile(names[i],icons[i],i==sheetPage,false,true);
            tab.setOnClickListener(v->{
                if(sheetPage==index){goTab(0);return;}
                rememberPage();
                sheetPage=index;
                sheet();
                restorePage();
            });
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(52),1);
            if(i>0)lp.leftMargin=dp(4);
            line.addView(tab,lp);
        }
        body.addView(line);
        space(body,9);
    }

    // Size each label against its actual column, including split-screen windows.
    private final class SkillLabel extends TextView{
        private final String full;
        private final float normal;
        private int lastWidth;
        SkillLabel(String label,boolean trained){
            super(MainActivity.this);
            full=label;
            setTextColor(TEXT);
            setTextSize(12);
            normal=getTextSize();
            setTypeface(trained?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
            setIncludeFontPadding(false);
            setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);
        }
        @Override protected void onMeasure(int ws,int hs){
            int available=MeasureSpec.getSize(ws)-getPaddingLeft()-getPaddingRight()-dp(1);
            if(available>0&&available!=lastWidth){
                lastWidth=available;
                android.text.TextPaint measure=new android.text.TextPaint(getPaint());
                measure.setTextSize(normal);
                String[] words=full.split(" ");
                int safe=Math.max(1,available-dp(3));
                for(int i=0;i<words.length;i++){
                    if(measure.measureText(words[i])*.86f<=safe)continue;
                    int cut=breakAt(words[i]);
                    if(cut>0)words[i]=words[i].substring(0,cut)+"-\n"+words[i].substring(cut);
                }
                String label=android.text.TextUtils.join(" ",words);
                float longest=1;
                for(String part:label.split("[ \n]"))longest=Math.max(longest,measure.measureText(part));
                setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,Math.min(normal,(float)Math.floor(normal*safe/longest)));
                setText(label);
            }
            super.onMeasure(ws,hs);
        }
        private int breakAt(String word){
            switch(word){
                case "Проницательность":return 7;
                case "Расследование":return 8;
                case "Запугивание":case "Выступление":case "Восприятие":return 6;
                case "Скрытность":case "Атлетика":return 5;
                case "Медицина":case "Ловкость":return 4;
                case "Убеждение":case "Акробатика":case "Выживание":return 4;
                case "животными":return 5;
                case "История":case "Природа":case "Религия":return 3;
                default:return 0;
            }
        }
    }

    private void renderCompactSkills(){
        JSONObject sheet=current.optJSONObject("sheet"),abilities=effectiveAbilities();
        JSONObject skills=sheet.optJSONObject("skills"),saves=sheet.optJSONObject("saves");
        int prof=sheet.optInt("proficiency",2+(current.optInt("level",1)-1)/4);
        LinearLayout columns=new LinearLayout(this),left=column(),right=column();
        columns.setBaselineAligned(false);
        columns.addView(left,new LinearLayout.LayoutParams(0,-2,1));
        columns.addView(new Space(this),new LinearLayout.LayoutParams(dp(10),1));
        columns.addView(right,new LinearLayout.LayoutParams(0,-2,1));
        body.addView(columns);
        String[] akeys={"str","int","cha","dex","con","wis"};
        String[] anames={"Сила","Интеллект","Харизма","Ловкость","Телосложение","Мудрость"};
        String[] keys={"acrobatics","animal handling","arcana","athletics","deception","history","insight","intimidation","investigation","medicine","nature","perception","performance","persuasion","religion","sleight of hand","stealth","survival"},labels={"Акробатика","Уход за животными","Тайная магия","Атлетика","Обман","История","Проницательность","Запугивание","Расследование","Медицина","Природа","Восприятие","Выступление","Убеждение","Религия","Ловкость рук","Скрытность","Выживание"},bases={"dex","wis","int","str","cha","int","wis","cha","int","wis","int","wis","cha","cha","int","dex","dex","wis"};
        int skillHeight=dp(densityMode==0?34:densityMode==2?44:38);
        int headerHeight=dp(densityMode==2?46:42);
        for(int i=0;i<akeys.length;i++){
            String key=akeys[i],name=anames[i];
            LinearLayout column=i<3?left:right;
            boolean present=abilities.has(key);
            int score=abilities.optInt(key),base=present?abilityModifier(score):0;
            int saveMult=effects().saves.contains(key)?1:proficiencyMultiplier(saves==null?null:saves.optJSONObject(key));
            int saveBonus=base+prof*saveMult+protection()+Loadout.sum(gear().saves);
            LinearLayout header=new LinearLayout(this);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setBaselineAligned(false);
            header.setBackground(shape(HEADER,7));
            header.setPadding(dp(narrow()?4:6),0,dp(3),0);
            LinearLayout labelGroup=new LinearLayout(this);
            labelGroup.setGravity(Gravity.CENTER_VERTICAL);
            labelGroup.setBaselineAligned(false);
            header.addView(labelGroup,new LinearLayout.LayoutParams(0,headerHeight,1));
            TextView title=text(name,15,TEXT,true);
            title.setTypeface(displayFace);
            title.setIncludeFontPadding(false);
            title.setGravity(Gravity.CENTER_VERTICAL);
            if(narrow()){
                title.setText(name.replace("Тело","Тело\u00ad").replace("Интел","Интел\u00ad"));
                title.setMaxLines(2);
                title.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_BALANCED);
                title.setHyphenationFrequency(android.text.Layout.HYPHENATION_FREQUENCY_NORMAL);
                title.setAutoSizeTextTypeUniformWithConfiguration(9,12,1,android.util.TypedValue.COMPLEX_UNIT_DIP);
            }else fitAction(title,15);
            labelGroup.addView(title,new LinearLayout.LayoutParams(0,-1,1));
            TextView edit=editIcon("Изменить "+name,()->editAbility(name,key,keys,labels,bases));
            edit.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,16);
            int pencilWidth=dp(narrow()?18:21);
            labelGroup.addView(edit,new LinearLayout.LayoutParams(pencilWidth,-1));
            labelGroup.setOnClickListener(v->edit.performClick());
            labelGroup.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
                int naturalWidth=(int)Math.ceil(title.getPaint().measureText(name))+dp(2);
                edit.setTranslationX(-Math.max(0,r-l-pencilWidth-naturalWidth));
            });
            TextView scoreView=text(present?String.valueOf(score):"—",15,GOLD,true);
            scoreView.setGravity(Gravity.CENTER);
            fitAction(scoreView,16);
            header.addView(scoreView,new LinearLayout.LayoutParams(dp(narrow()?23:25),-1));
            int checkBonus=base+charm(key)+Loadout.sum(gear().checks);
            TextView check=rollNumber("проверку · "+name,present?signed(checkBonus):"—",()->{
                if(present)sheetCheck(name,checkBonus,key,null,0,prof,false);
            });
            check.setBackground(shape(PRIMARY,6));
            header.addView(check,new LinearLayout.LayoutParams(dp(narrow()?31:34),headerHeight-dp(6)));
            column.addView(header);
            space(column,3);
            LinearLayout saveRow=new LinearLayout(this);
            saveRow.setGravity(Gravity.CENTER_VERTICAL);
            saveRow.setBaselineAligned(false);
            saveRow.setBackground(shape(PANEL,6));
            TextView caption=text("Спасбросок",11,MUTED,true);
            caption.setPadding(dp(7),0,0,0);
            caption.setGravity(Gravity.CENTER_VERTICAL);
            fitAction(caption,11);
            saveRow.addView(caption,new LinearLayout.LayoutParams(0,-1,1));
            TextView save=rollNumber("спасбросок · "+name,present?signed(saveBonus):"—",()->{
                if(present)sheetCheck("Спасбросок · "+name,saveBonus,key,null,saveMult,prof,true);
            });
            saveRow.addView(save,new LinearLayout.LayoutParams(dp(40),-1));
            column.addView(saveRow,new LinearLayout.LayoutParams(-1,dp(densityMode==2?36:32)));
            for(int j=0;j<keys.length;j++){
                if(!key.equals(bases[j]))continue;
                JSONObject entry=skills==null?null:skills.optJSONObject(keys[j]);
                int mult=effectiveSkill(keys[j],entry);
                int bonus=base+charm(key)+Loadout.sum(gear().checks)+skillProficiency(prof,mult)+orderSkillBonus(sheet,keys[j]);
                String skillName=labels[j],skillKey=keys[j];
                LinearLayout skill=new LinearLayout(this);
                skill.setGravity(Gravity.CENTER_VERTICAL);
                skill.setBaselineAligned(false);
                skill.addView(new ProficiencyMark(mult),new LinearLayout.LayoutParams(dp(24),skillHeight));
                TextView skillLabel=new SkillLabel(skillName,mult>0);
                skillLabel.setContentDescription(skillName+": "+(mult==0?"нет владения":mult==1?"владение":"мастерство"));

                skillLabel.setPadding(dp(2),dp(4),0,dp(4));
                skill.addView(skillLabel,new LinearLayout.LayoutParams(0,-2,1));
                TextView bonusLabel=text(present?signed(bonus):"—",14,TEXT,true);
                bonusLabel.setGravity(Gravity.CENTER);
                bonusLabel.setSingleLine(true);
                bonusLabel.setHorizontallyScrolling(false);
                bonusLabel.setAutoSizeTextTypeUniformWithConfiguration(10,15,1,android.util.TypedValue.COMPLEX_UNIT_DIP);
                skill.addView(bonusLabel,new LinearLayout.LayoutParams(dp(34),skillHeight));
                bonusLabel.setContentDescription("Бросить "+skillName+", "+(present?signed(bonus):"характеристика не задана"));
                bonusLabel.setOnClickListener(v->{if(present)sheetCheck(skillName,bonus,key,skillKey,mult,prof,false);});
                column.addView(skill);
            }
            space(column,5);
        }
        space(body,8);
        body.addView(text("Закрашенный круг — владение, двойной — мастерство. Нажмите на число для броска.",11,MUTED,false));
    }
    private void renderAttackPage(){JSONObject sheet=current.optJSONObject("sheet");JSONArray weapons=sheet==null?null:sheet.optJSONArray("weapons");LinearLayout box=card(body);LinearLayout heading=new LinearLayout(this);heading.setGravity(Gravity.CENTER_VERTICAL);heading.addView(text("АТАКИ И ОРУЖИЕ",12,GOLD,true),new LinearLayout.LayoutParams(0,-2,1));TextView addWeapon=editIcon("Добавить оружие",()->editWeapon(null,-1));addWeapon.setText("+");heading.addView(addWeapon,new LinearLayout.LayoutParams(dp(42),dp(42)));box.addView(heading);space(box,8);if(weapons==null||weapons.length()==0)box.addView(text("Оружие в листе не указано.",13,MUTED,false));else{LinearLayout header=new LinearLayout(this);for(String t:new String[]{"НАЗВАНИЕ","АТАКА","УРОН"}){TextView h=text(t,10,GOLD,true);h.setGravity(t.equals("НАЗВАНИЕ")?Gravity.LEFT|Gravity.CENTER_VERTICAL:Gravity.CENTER);header.addView(h,new LinearLayout.LayoutParams(0,dp(30),t.equals("НАЗВАНИЕ")?1.4f:1f));}header.addView(new View(this),new LinearLayout.LayoutParams(dp(38),dp(1)));box.addView(header);for(int i=0;i<weapons.length();i++){JSONObject w=weapons.optJSONObject(i);if(w==null)continue;JSONObject gearRow=Loadout.linked(pack(),w);
        if(gearRow!=null&&!Loadout.weaponReady(gearRow))continue;final int weaponIndex=i;LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(0,dp(5),0,dp(5));String weapon=wrappedValue(w,"name");if(weapon.isEmpty())weapon="Оружие";final String weaponName=weapon;DamageInfo info=damageInfo(w);String attack=attackValue(w);row.addView(text(weapon,13,TEXT,true),new LinearLayout.LayoutParams(0,-2,1.4f));TextView attackButton=button(attack,()->{try{attackRoll("Атака: "+weaponName,Integer.parseInt(attack.replace("+","")),panel->attackLines(panel,w));}catch(NumberFormatException e){showInfo("Бонус атаки",attack.equals("—")?"Укажите бонус атаки или выберите расчёт по справочнику.":attack);}},false);attackButton.setTextSize(12);LinearLayout attackCell=column();attackCell.addView(attackButton,new LinearLayout.LayoutParams(-1,dp(44)));if(!info.type.isEmpty())space(attackCell,18);row.addView(attackCell,new LinearLayout.LayoutParams(0,-2,1));LinearLayout damageCell=column();damageCell.setGravity(Gravity.CENTER);TextView damage=text(info.formula.isEmpty()?"—":info.formula,13,TEXT,true);damage.setGravity(Gravity.CENTER);damage.setSingleLine(true);damage.setHorizontallyScrolling(false);damage.setAutoSizeTextTypeUniformWithConfiguration(9,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);damage.setBackground(shape(HEADER,6));damage.setContentDescription("Бросить урон "+weaponName+": "+info.formula);damage.setOnClickListener(v->showWeaponDamage(weaponName,info));damageCell.addView(damage,new LinearLayout.LayoutParams(-1,dp(44)));if(!info.type.isEmpty()){TextView type=text(info.type,10,MUTED,false);type.setGravity(Gravity.CENTER);type.setSingleLine(true);type.setHorizontallyScrolling(false);type.setAutoSizeTextTypeUniformWithConfiguration(8,10,1,android.util.TypedValue.COMPLEX_UNIT_SP);damageCell.addView(type,new LinearLayout.LayoutParams(-1,dp(18)));}LinearLayout.LayoutParams damageP=new LinearLayout.LayoutParams(0,-2,1);row.addView(damageCell,damageP);row.addView(editIcon("Изменить оружие "+weapon,()->editWeapon(w,weaponIndex)),new LinearLayout.LayoutParams(dp(38),dp(44)));box.addView(row);}if(box.getChildCount()==3)box.addView(text("Оружие убрано. Откройте «Вещи» и верните нужное оружие в атаки.",13,MUTED,false));}renderBarbarianMasteries();renderCastingInfo();}
    private void renderBarbarianMasteries(){if(current==null||!"Варвар".equals(current.optString("class")))return;JSONObject sheet=current.optJSONObject("sheet");JSONArray values=sheet.optJSONArray("weaponMasteries");LinearLayout box=card(body);editableHeading(box,"ИСКУСНОЕ ВЛАДЕНИЕ ОРУЖИЕМ",this::editBarbarianMasteries);space(box,6);if(values==null||values.length()==0)box.addView(text("Не выбрано. Нажмите карандаш, чтобы указать типы оружия.",12,MUTED,false));else for(int i=0;i<values.length();i++){JSONObject item=values.optJSONObject(i);if(item!=null){box.addView(text(item.optString("name")+" · "+item.optString("mastery"),13,TEXT,false));space(box,4);}}box.addView(text("После Долгого отдыха выбор можно изменить.",11,MUTED,false));}
    private void syncMasteries(JSONObject hero,JSONArray weapons)throws JSONException{
        JSONArray list=hero.optJSONArray("features");
        for(int i=0;list!=null&&i<list.length();i++){
            JSONObject row=list.getJSONObject(i);
            if(!"Класс/Варвар/Искусное владение оружием/1".equals(row.optString("guideId")))continue;
            String description=row.optString("description"),prefix="Выбрано — "+row.optString("guideChoice")+"\n\n";
            if(description.startsWith(prefix))row.put("description",description.substring(prefix.length()));
            JSONArray names=new JSONArray();
            for(int j=0;j<weapons.length();j++)names.put(weapons.getJSONObject(j).getString("name"));
            StartingFeatures.setChoice(row,names,new JSONArray());
            row.remove("needsChoice");
        }
    }

    private void editBarbarianMasteries(){JSONObject sheet=current.optJSONObject("sheet");int level=Math.max(1,Math.min(20,current.optInt("level",1))),count=BarbarianProgression.weaponMasteries(level);JSONArray options=barbarianMasteryWeapons(),previous=sheet.optJSONArray("weaponMasteries");String[] labels=masteryLabels(options);LinearLayout content=column();ScrollView scroll=new ScrollView(this);LinearLayout form=column();scroll.addView(form);content.addView(scroll,new LinearLayout.LayoutParams(-1,dp(300)));Choice[] choices=new Choice[count];for(int i=0;i<count;i++){choices[i]=select(form,"Тип оружия "+(i+1),labels);JSONObject old=previous==null?null:previous.optJSONObject(i);if(old!=null)for(int j=0;j<options.length();j++)if(old.optString("name").equalsIgnoreCase(options.optJSONObject(j).optString("name"))){choices[i].selected=j+1;choices[i].refresh();break;}}Dialog dialog=panelDialog("Искусное владение",content);content.addView(button("Сохранить",()->{JSONArray chosen=chosenMasteries(choices,options);if(chosen==null){showInfo("Выберите оружие","Выберите разные типы оружия для всех ячеек.");return;}try{sheet.put("weaponMasteries",chosen);syncMasteries(current,chosen);save();dialog.dismiss();redrawSheetKeepingScroll();}catch(JSONException ex){showInfo("Ошибка","Не удалось сохранить выбор.");}},true));space(content,6);content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);}
    private JSONObject armorProficiencies(){JSONObject sheet=current.optJSONObject("sheet");JSONObject prof=sheet.optJSONObject("proficiencies");if(prof!=null)return prof;JSONObject original=current.optJSONObject("lssOriginal");if(original!=null){try{JSONObject data=original.optJSONObject("data");if(data==null&&original.opt("data") instanceof String)data=new JSONObject(original.optString("data"));JSONObject source=data==null?null:data.optJSONObject("prof");if(source!=null){prof=new JSONObject(source.toString());sheet.put("proficiencies",prof);save();return prof;}}catch(JSONException ignored){}}return null;}
    private void renderArmorProficiencies(LinearLayout parent){JSONObject prof=armorProficiencies();editableHeading(parent,"ВЛАДЕНИЕ ДОСПЕХАМИ",()->editArmorProficiencies());String[] keys={"armor-light","armor-medium","armor-heavy","armor-label"},labels={"Лёгкие","Средние","Тяжёлые","Щит"};for(int row=0;row<2;row++){LinearLayout line=new LinearLayout(this);for(int col=0;col<2;col++){int n=row*2+col;JSONObject entry=prof==null?null:prof.optJSONObject(keys[n]);boolean active=effects().training.contains(keys[n])||entry!=null&&entry.optBoolean("value");TextView chip=text((active?"●  ":"○  ")+labels[n],12,active?TEXT:MUTED,active);chip.setGravity(Gravity.CENTER);chip.setBackground(shape(active?PRIMARY:HEADER,6));chip.setContentDescription(labels[n]+(active?", есть владение":", владение не отмечено"));chip.setOnClickListener(v->editArmorProficiencies());LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(40),1);if(col>0)p.setMargins(dp(5),0,0,0);line.addView(chip,p);}parent.addView(line);if(row==0)space(parent,5);}if(prof==null&&effects().training.isEmpty()){space(parent,5);parent.addView(text("Владения не указаны — нажмите на карандаш, чтобы выбрать.",11,MUTED,false));}}
    private void editArmorProficiencies(){JSONObject existing=armorProficiencies();String[] keys={"armor-light","armor-medium","armor-heavy","armor-label"},labels={"Лёгкие доспехи","Средние доспехи","Тяжёлые доспехи","Щит"};boolean[] draft=new boolean[4];for(int i=0;i<4;i++){JSONObject value=existing==null?null:existing.optJSONObject(keys[i]);draft[i]=value!=null&&value.optBoolean("value");}LinearLayout content=column();Dialog dialog=panelDialog("Владение доспехами",content);for(int i=0;i<4;i++){final int n=i;TextView choice=button("",()->{},false);boolean granted=effects().training.contains(keys[n]);choice.setEnabled(!granted);Runnable update=()->{boolean active=draft[n]||granted;choice.setText((active?"●  ":"○  ")+labels[n]+(granted?" · от особенности":""));choice.setBackground(shape(active?PRIMARY:HEADER,6));};update.run();choice.setOnClickListener(v->{draft[n]=!draft[n];update.run();});content.addView(choice,new LinearLayout.LayoutParams(-1,dp(48)));space(content,5);}content.addView(button("Сохранить",()->{try{JSONObject prof=characterSection("proficiencies");for(int i=0;i<keys.length;i++){JSONObject item=prof.optJSONObject(keys[i]);if(item==null){item=new JSONObject();prof.put(keys[i],item);}item.put("value",draft[i]);}save();dialog.dismiss();redrawSheetKeepingScroll();}catch(JSONException ignored){}},true));space(content,5);content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);}
    private void renderWeaponProficiencies(LinearLayout parent){JSONObject prof=armorProficiencies();editableHeading(parent,"ВЛАДЕНИЕ ОРУЖИЕМ",()->editWeaponProficiencies());String[] keys={"weapon-simple","weapon-martial","weapon-other"},labels={"Простое","Воинское","Другое"};LinearLayout row=new LinearLayout(this);for(int i=0;i<keys.length;i++){JSONObject value=prof==null?null:prof.optJSONObject(keys[i]);boolean active=effects().training.contains(keys[i])||value!=null&&value.optBoolean("value");TextView chip=text((active?"●  ":"○  ")+labels[i],11,active?TEXT:MUTED,active);chip.setGravity(Gravity.CENTER);chip.setSingleLine(true);chip.setHorizontallyScrolling(false);chip.setAutoSizeTextTypeUniformWithConfiguration(8,11,1,android.util.TypedValue.COMPLEX_UNIT_SP);chip.setBackground(shape(active?PRIMARY:HEADER,6));chip.setContentDescription(labels[i]+(active?", есть владение":", владение не отмечено"));chip.setOnClickListener(v->editWeaponProficiencies());LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(40),1);if(i>0)p.setMargins(dp(4),0,0,0);row.addView(chip,p);}parent.addView(row);}
    private void editWeaponProficiencies(){JSONObject existing=armorProficiencies();String[] keys={"weapon-simple","weapon-martial","weapon-other"},labels={"Простое оружие","Воинское оружие","Другое оружие"};boolean[] draft=new boolean[3];for(int i=0;i<keys.length;i++){JSONObject value=existing==null?null:existing.optJSONObject(keys[i]);draft[i]=value!=null&&value.optBoolean("value");}LinearLayout content=column();Dialog dialog=panelDialog("Владение оружием",content);for(int i=0;i<keys.length;i++){final int n=i;TextView choice=button("",()->{},false);boolean granted=effects().training.contains(keys[n]);choice.setEnabled(!granted);Runnable update=()->{boolean active=draft[n]||granted;choice.setText((active?"●  ":"○  ")+labels[n]+(granted?" · от особенности":""));choice.setBackground(shape(active?PRIMARY:HEADER,6));};update.run();choice.setOnClickListener(v->{draft[n]=!draft[n];update.run();});content.addView(choice,new LinearLayout.LayoutParams(-1,dp(48)));space(content,5);}content.addView(button("Сохранить",()->{try{JSONObject prof=characterSection("proficiencies");for(int i=0;i<keys.length;i++){JSONObject item=prof.optJSONObject(keys[i]);if(item==null){item=new JSONObject();prof.put(keys[i],item);}item.put("value",draft[i]);}save();dialog.dismiss();redrawSheetKeepingScroll();}catch(JSONException ignored){}},true));space(content,5);content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);}
    // Keep the text field readable by existing sheets and exports.
    private JSONArray inventory(JSONObject notes) throws JSONException {
        JSONArray rows=notes.optJSONArray("inventory");
        if(rows!=null)return rows;
        rows=new JSONArray();
        for(String line:notes.optString("equipment").split("\\r?\\n")){
            line=line.trim();
            if(!line.isEmpty())rows.put(new JSONObject().put("label",InventoryRules.label(line))
                    .put("count",InventoryRules.quantity(line)).put("legacy",true));
        }
        notes.put("inventory",rows);
        return rows;
    }

    private void writeInventory(JSONObject notes,JSONArray rows) throws JSONException {
        StringBuilder text=new StringBuilder();
        for(int i=0;i<rows.length();i++){
            JSONObject row=rows.getJSONObject(i);
            if(i!=0)text.append('\n');
            text.append(InventoryRules.line(row.getString("label"),row.optInt("count",1)));
        }
        JSONObject armor=characterSection("armor");
        JSONArray before=notes.optJSONArray("inventory");
        if(before!=null)for(int i=0;i<before.length();i++){
            JSONObject removed=before.optJSONObject(i);
            if(!equipped(removed))continue;
            String name=removed.optString("label");
            boolean kept=false;
            for(int j=0;j<rows.length();j++)if(name.equalsIgnoreCase(rows.optJSONObject(j).optString("label"))&&equipped(rows.optJSONObject(j)))kept=true;
            if(kept)continue;
            if(armor.optString("shieldName","Щит").equalsIgnoreCase(name))
                armor.put("shield",false).put("shieldName","Щит").put("shieldId","").put("shieldBonus",0);
            else armor.put("name","Без доспеха").put("mode","unarmored").put("base",10).put("armorBonus",0).put("armorId","");
        }
        notes.put("inventory",rows).put("equipment",text.toString());
        save();
    }

    private JSONObject lookupGear(JSONObject row){
        String label=row.optString("label"),source=row.optString("source",label);
        if(equipmentData==null)equipmentData=includeCustom(readAsset("equipment.json"),1);
        loadEquipmentVariants();
        if(!row.optBoolean("magic")){
            for(int i=0;i<equipmentData.length();i++){
                JSONObject m=equipmentData.optJSONObject(i);
                if(source.equalsIgnoreCase(m.optString("name")))return m;
                JSONArray variants=equipmentVariants.optJSONArray(m.optString("name"));
                if(variants!=null)for(int j=0;j<variants.length();j++){
                    JSONObject v=variants.optJSONObject(j);
                    String name=v.optString("name");
                    if(source.equalsIgnoreCase(name)||source.equalsIgnoreCase(name+" × "+v.optString("quantity")))return v;
                }
            }
            if(row.has("source"))return null;
        }
        if(magicItems==null)magicItems=readAsset("magic_items.json");
        String resolved=source;
        if(!row.has("source")){
            if(source.endsWith(")")&&source.contains(" ("))resolved=source.substring(0,source.lastIndexOf(" ("));
            if(source.matches(".+ \\+[123]$")){
                String plain=source.substring(0,source.length()-3);
                resolved=(findWeapon(plain)==null?plain:"Оружие")+" +1, +2, +3";
            }
        }
        for(int i=0;i<magicItems.length();i++){
            JSONObject m=magicItems.optJSONObject(i);
            if(resolved.equalsIgnoreCase(m.optString("name"))||source.equalsIgnoreCase(m.optString("name")))return m;
        }
        return null;
    }

    private void clearWorn(JSONObject armor){
        for(String key:new String[]{"armorId","armorBonus","shieldId","shieldName","shieldBonus","shield","baseName"})armor.remove(key);
    }
    private Loadout wornEffects;
    private JSONObject wornOwner;
    private JSONArray pack(){
        JSONObject sheet=current==null?null:current.optJSONObject("sheet");
        JSONObject notes=sheet==null?null:sheet.optJSONObject("notes");
        return notes==null?null:notes.optJSONArray("inventory");
    }
    private Loadout gear(){
        if(wornOwner!=current||wornEffects==null){
            wornOwner=current;
            wornEffects=new Loadout(pack(),current!=null&&"unarmored".equals(armorMode())&&!characterSection("armor").optBoolean("shield"));
        }
        return wornEffects;
    }
    private int weaponMagic(JSONObject weapon){
        int bonus=weapon.optInt("itemBonus");
        if(bonus==0)return 0;
        JSONObject row=Loadout.linked(pack(),weapon);
        if(row!=null&&(!Loadout.weaponReady(row)||needsBond(row)&&!row.optBoolean("attuned")))return 0;
        return bonus;
    }
    private boolean needsBond(JSONObject row){
        if(row.has("requiresBond"))return row.optBoolean("requiresBond");
        if(!row.optBoolean("magic"))return false;
        JSONObject item=lookupGear(row);
        return item!=null&&MagicGear.attuned(item);
    }
    private int activeArmorBonus(JSONObject armor,boolean shield){
        int bonus=armor.optInt(shield?"shieldBonus":"armorBonus");
        if(bonus==0)return 0;
        String id=armor.optString(shield?"shieldId":"armorId");
        JSONArray rows=pack();
        for(int i=0;!id.isEmpty()&&rows!=null&&i<rows.length();i++){
            JSONObject row=rows.optJSONObject(i);
            if(row!=null&&id.equals(row.optString("wearId"))&&needsBond(row)&&!row.optBoolean("attuned"))return 0;
        }
        return bonus;
    }

    private void gearSources(LinearLayout parent,java.util.Map<String,Integer> sources){
        for(java.util.Map.Entry<String,Integer> source:sources.entrySet()){
            String name=source.getKey();
            TextView line=text(name+"  "+signed(source.getValue())+"  ⓘ",13,GOLD,true);
            line.setPadding(0,dp(9),0,dp(9));pressAnimation(line);
            line.setOnClickListener(v->{
                JSONArray rows=pack();
                for(int i=0;rows!=null&&i<rows.length();i++){
                    JSONObject row=rows.optJSONObject(i);
                    if(row==null||!name.equals(Loadout.name(row))||!row.optBoolean("attuned"))continue;
                    JSONObject item=lookupGear(row);
                    if(item!=null)equipmentHint(line,name,item.optString("description"),ReferenceBook.cardKey(item));
                    break;
                }
            });
            parent.addView(line);
        }
    }

    private void changeGear(JSONObject row,String field,boolean value,Dialog dialog){
        try{
            row.put(field,value);save();dialog.dismiss();redrawSheetKeepingScroll();
        }catch(JSONException error){showInfo("Снаряжение","Не удалось изменить предмет.");}
    }

    private void gearActions(LinearLayout detail,JSONObject item,JSONObject row,Dialog dialog){
        String category=item.optString("category");
        boolean bond=MagicGear.attuned(item),active=row.optBoolean("attuned");
        if(bond){
            int used=Loadout.attuned(pack());
            space(detail,8);
            detail.addView(text("Настройка · "+used+" / 3",13,GOLD,true));
            detail.addView(text(active?"Связь установлена. Для бонусов предмет нужно экипировать.":"Проверьте требования предмета и отметьте настройку после короткого отдыха.",12,MUTED,false));
            space(detail,6);
            detail.addView(button(active?"Снять настройку":"Настроиться",()->{
                if(!active){
                    JSONArray rows=pack();
                    if(Loadout.attuned(rows)>=3){showInfo("Настройка","Заняты все три места. Снимите настройку с одного предмета.");return;}
                    for(int i=0;rows!=null&&i<rows.length();i++){
                        JSONObject other=rows.optJSONObject(i);
                        if(other!=null&&other.optBoolean("attuned")&&Loadout.name(row).equalsIgnoreCase(Loadout.name(other))){
                            showInfo("Настройка","Уже есть связь с таким предметом.");return;
                        }
                    }
                }
                changeGear(row,"attuned",!active,dialog);
            },!active));
        }
        if(item.has("armor")||"Доспех".equals(category)){wearButton(detail,item,row,dialog);return;}
        boolean weapon=!row.optString("attackId").isEmpty();
        if(!weapon&&!bond&&(!item.has("rarity")||"Зелье".equals(category)||"Свиток".equals(category)))return;
        boolean on=weapon?Loadout.weaponReady(row):row.optBoolean("worn");
        space(detail,6);
        if(weapon)detail.addView(text(on?"Оружие отображается в атаках.":"Атака скрыта. Настройки оружия сохранены.",12,MUTED,false));
        String name=Loadout.name(row);
        if(Loadout.defense(name,true)>0||Loadout.save(name)>0)
            detail.addView(text("Наручи защиты".equals(name)?"КД +2 без доспеха и щита.":"Камень удачи".equals(name)?"+1 к проверкам и спасброскам.":"+1 к КД и спасброскам.",12,GOLD,true));
        else if(bond&&!weapon)detail.addView(text("Эффекты из описания применяйте вручную.",12,MUTED,false));
        space(detail,5);
        detail.addView(button(weapon?(on?"Убрать из атак":"Вернуть в атаки"):(on?"Снять предмет":"Надеть предмет"),
            ()->changeGear(row,weapon?"wielded":"worn",!on,dialog),!on));
    }

    private boolean equipped(JSONObject row){
        JSONObject armor=characterSection("armor");
        if("imported".equals(armorMode()))return false;
        String label=row.optString("label");
        boolean shield=armor.optBoolean("shield")&&label.equalsIgnoreCase(armor.optString("shieldName","Щит"));
        if(!shield&&(label.isEmpty()||!label.equalsIgnoreCase(armor.optString("name"))))return false;
        String id=armor.optString(shield?"shieldId":"armorId");
        return id.isEmpty()||id.equals(row.optString("wearId"));
    }
    private void wearButton(LinearLayout detail,JSONObject item,JSONObject owned,Dialog dialog){
        boolean magic="Доспех".equals(item.optString("category"));
        if(!item.has("armor")&&!magic)return;
        boolean shield="Щит".equals(item.optString("category"))||item.optString("meta").contains("(Щит)");
        boolean worn=equipped(owned);
        int bonus=magic?ArmorRules.bonus(item.optString("name"),owned.optString("label")):0;
        space(detail,8);
        if("imported".equals(armorMode()))detail.addView(text("При надевании включится расчёт КД. Ручное значение останется в листе.",12,MUTED,false));
        if(magic&&bonus>0)detail.addView(text("Бонус к КД +"+bonus+(MagicGear.attuned(item)?" после настройки и надевания.":" при надевании."),12,MUTED,false));
        if(worn&&!shield&&magic)detail.addView(text("Основа: "+characterSection("armor").optString("baseName"),13,GOLD,true));
        detail.addView(button((worn?"Снять":"Надеть")+(shield?" щит":" доспех"),()->{
            if(worn||shield||!magic){wear(owned,item,dialog,shield,worn,bonus);return;}
            if(equipmentData==null)equipmentData=includeCustom(readAsset("equipment.json"),1);
            LinearLayout panel=column();
            Dialog choose=panelDialog("Основа доспеха",panel);
            LinearLayout list=settingsList(panel);
            for(int i=0;i<equipmentData.length();i++){
                JSONObject base=equipmentData.optJSONObject(i);
                if(!base.has("armor")||!ArmorRules.accepts(item.optString("meta"),base.optString("name"),base.optString("category")))continue;
                list.addView(button(base.optString("name")+" · "+base.optString("armor"),()->{
                    choose.dismiss();wear(owned,base,dialog,false,false,bonus);
                },false));space(list,5);
            }
            panel.addView(button("Отмена",choose::dismiss,false));showDialog(choose);
        },!worn));
    }
    private void wear(JSONObject owned,JSONObject item,Dialog dialog,boolean shield,boolean worn,int bonus){
        try{
            JSONObject state=characterSection("armor");
            String category=item.optString("category");
            int base=shield||worn?10:Integer.parseInt(item.optString("armor").split(" ")[0]);
            if(!owned.has("wearId"))owned.put("wearId",UUID.randomUUID().toString());
            String id=owned.getString("wearId");
            if(shield){
                state.put("shield",!worn).put("shieldName",worn?"Щит":owned.getString("label"))
                    .put("shieldBonus",worn?0:bonus).put("shieldId",worn?"":id);
                if("imported".equals(armorMode()))setArmor(state,dialog,"unarmored","Без доспеха",10);
                else{save();dialog.dismiss();redrawSheetKeepingScroll();}
            }else{
                String mode=category.startsWith("Лёгкий")?"light":category.startsWith("Средний")?"medium":"heavy";
                state.put("armorId",worn?"":id).put("baseName",item.optString("name")).put("armorBonus",worn?0:bonus);
                applyArmor(state,dialog,worn?"unarmored":mode,worn?"Без доспеха":owned.optString("label"),base);
            }
        }catch(JSONException|NumberFormatException e){showInfo("Доспех","Не удалось определить базовый КД.");}
    }
    private void renderInventory(LinearLayout box,JSONObject notes){
        editableHeading(box,"СНАРЯЖЕНИЕ",()->editInventory(notes));
        try{
            JSONArray rows=inventory(notes);
            box.addView(text("Настройка  "+Loadout.attuned(rows)+" / 3    ·    КД  "+compactArmorValue(),13,GOLD,true));
            if(rows.length()==0)box.addView(text("Добавьте предмет из справочника или впишите его с помощью карандаша.",13,MUTED,false));
            for(int i=0;i<rows.length();i++){
                JSONObject row=rows.getJSONObject(i);
                String label=row.optString("label");
                LinearLayout line=new LinearLayout(this);
                line.setGravity(Gravity.CENTER_VERTICAL);
                line.setMinimumHeight(dp(48));
                line.setPadding(dp(9),dp(6),dp(9),dp(6));
                line.setBackground(shape(HEADER,7));
                boolean on=equipped(row)||Loadout.weaponReady(row)||row.optBoolean("worn");
                boolean bond=row.optBoolean("attuned");
                LinearLayout itemTitle=column();itemTitle.addView(text(label,14,on?GOLD:TEXT,true));
                if(on||bond)itemTitle.addView(text((on?(Loadout.weaponReady(row)?"В атаках":"Надето"):"")+(bond?(on?"  ·  ":"")+"Настроено":""),11,MUTED,false));
                line.addView(itemTitle,new LinearLayout.LayoutParams(0,-2,1));
                TextView count=text("× "+row.optInt("count",1),13,GOLD,true);
                count.setPadding(dp(6),0,dp(9),0);
                line.addView(count);
                line.addView(text("›",22,GOLD,true));
                line.setContentDescription(label+", количество "+row.optInt("count",1)+", открыть карточку");
                line.setOnClickListener(v->{
                    JSONObject item=lookupGear(row);
                    if(item==null)item=new JSONObject();
                    bookDetail(item,item.optString("category","Снаряжение"),item.optInt("rarity",-1),null,row);
                });
                pressAnimation(line);
                space(box,5);
                box.addView(line);
            }
        }catch(JSONException error){showInfo("Снаряжение","Не удалось прочитать список вещей.");}
    }

    private java.util.List<JSONObject> linkedAttacks(JSONObject row,JSONArray rows){
        java.util.List<JSONObject> matches=new java.util.ArrayList<>();
        JSONArray attacks=current.optJSONObject("sheet").optJSONArray("weapons");
        if(attacks==null)return matches;
        String link=row.optString("attackId");
        java.util.Set<String> used=new java.util.HashSet<>();
        if(row.optBoolean("legacy"))for(int i=0;i<rows.length();i++)used.add(rows.optJSONObject(i).optString("attackId"));
        for(int i=0;i<attacks.length();i++){
            JSONObject w=attacks.optJSONObject(i);
            if(w==null)continue;
            String id=w.optString("id");
            if(!link.isEmpty()&&link.equals(id))matches.add(w);
            else if(row.optBoolean("legacy")&&(id.isEmpty()||!used.contains(id))&&InventoryRules.matchesAttack(
                    row.optString("label"),wrappedValue(w,"name"),w.optString("catalogName")))matches.add(w);
        }
        return matches;
    }

    private void editInventory(JSONObject notes){
        LinearLayout panel=column();
        panel.addView(text("Каждый предмет с новой строки. Количество можно указать в конце, например «Факел × 3».",13,MUTED,false));
        space(panel,8);
        EditText input=editorInput(notes.optString("equipment"),true);
        panel.addView(input,new LinearLayout.LayoutParams(-1,dp(210)));
        Dialog dialog=panelDialog("Снаряжение",panel);
        space(panel,10);
        panel.addView(button("Сохранить",()->{
            try{
                JSONArray old=inventory(notes),next=new JSONArray();
                boolean[] taken=new boolean[old.length()];
                for(String part:input.getText().toString().split("\\r?\\n")){
                    String line=part.trim();
                    if(line.isEmpty())continue;
                    String label=InventoryRules.label(line);
                    JSONObject row=new JSONObject().put("label",label).put("legacy",true);
                    for(int i=0;i<old.length();i++)if(!taken[i]&&label.equals(old.getJSONObject(i).optString("label"))){
                        row=new JSONObject(old.getJSONObject(i).toString());taken[i]=true;break;
                    }
                    next.put(row.put("count",InventoryRules.quantity(line)));
                }
                for(int i=0;i<old.length();i++)if(!taken[i]&&!linkedAttacks(old.getJSONObject(i),old).isEmpty()){
                    showInfo("Связанная атака","Удалите «"+old.getJSONObject(i).optString("label")+"» через карточку предмета, чтобы проверить связанную атаку.");
                    return;
                }
                writeInventory(notes,next);
                dialog.dismiss();redrawSheetKeepingScroll();
            }catch(JSONException e){showInfo("Снаряжение","Не удалось сохранить список.");}
        },true));
        space(panel,6);
        panel.addView(button("Отмена",dialog::dismiss,false));
        showDialog(dialog);
    }

    private void inventoryControls(LinearLayout panel,Dialog dialog,JSONObject row){
        JSONObject notes=characterSection("notes");
        JSONArray rows=notes.optJSONArray("inventory");
        EditText quantity=editorInput(String.valueOf(row.optInt("count",1)),false);
        quantity.setSelectAllOnFocus(true);
        quantity.setContentDescription("Количество");
        panel.addView(text("КОЛИЧЕСТВО",11,GOLD,true));
        space(panel,5);
        panel.addView(numberStepper(quantity,1,999999999),new LinearLayout.LayoutParams(-1,dp(48)));
        space(panel,9);
        LinearLayout actions=new LinearLayout(this);actions.setBaselineAligned(false);
        actions.addView(button("Удалить",()->confirmItemRemoval(dialog,row,notes,rows),false),new LinearLayout.LayoutParams(0,dp(46),1));
        LinearLayout.LayoutParams saveButton=new LinearLayout.LayoutParams(0,dp(46),1.25f);
        saveButton.leftMargin=dp(6);
        actions.addView(button("Сохранить",()->{
            try{
                int value=Integer.parseInt(quantity.getText().toString().trim());
                if(value<1||value>999999999)throw new NumberFormatException();
                row.put("count",value);
                writeInventory(notes,rows);
                dialog.dismiss();redrawSheetKeepingScroll();
            }catch(NumberFormatException e){showInfo("Количество","Введите число от 1 до 999 999 999. Чтобы убрать предмет, нажмите «Удалить».");}
            catch(JSONException e){showInfo("Снаряжение","Не удалось сохранить количество.");}
        },true),saveButton);
        panel.addView(actions);
        space(panel,6);
        panel.addView(button("Закрыть",dialog::dismiss,false));
    }

    private void confirmItemRemoval(Dialog card,JSONObject row,JSONObject notes,JSONArray rows){
        java.util.List<JSONObject> matches=linkedAttacks(row,rows);
        LinearLayout panel=column();
        Dialog ask=panelDialog("Удалить предмет?",panel);
        String label=InventoryRules.line(row.optString("label"),row.optInt("count",1));
        boolean legacy=row.optBoolean("legacy")&&!matches.isEmpty();
        panel.addView(text("«"+label+"»"+(legacy?"\nВ старом листе нет точной связи. Выберите атаку для удаления или оставьте атаки.":matches.isEmpty()?"":"\nСвязанная атака «"+wrappedValue(matches.get(0),"name")+"» тоже будет удалена."),14,TEXT,false));
        space(panel,10);
        java.util.function.Consumer<JSONObject> remove=weapon->{
            try{
                if(weapon!=null){
                    JSONArray attacks=current.optJSONObject("sheet").optJSONArray("weapons");
                    for(int i=0;i<attacks.length();i++)if(attacks.optJSONObject(i)==weapon){attacks.remove(i);break;}
                }
                JSONArray kept=new JSONArray();
                for(int i=0;i<rows.length();i++)if(rows.optJSONObject(i)!=row)kept.put(rows.getJSONObject(i));
                writeInventory(notes,kept);
                ask.dismiss();card.dismiss();redrawSheetKeepingScroll();
            }catch(JSONException e){showInfo("Снаряжение","Не удалось удалить предмет.");}
        };
        if(legacy){
            ScrollView scroll=new ScrollView(this);
            LinearLayout options=column();
            scroll.addView(options);
            for(int i=0;i<matches.size();i++){
                JSONObject w=matches.get(i);
                String title=(i+1)+". "+wrappedValue(w,"name")+"  ·  "+attackValue(w)+"  ·  "+damageInfo(w).formula;
                options.addView(button(title,()->remove.accept(w),true));
                space(options,6);
            }
            panel.addView(scroll,new LinearLayout.LayoutParams(-1,dp(Math.min(3,matches.size())*56)));
            panel.addView(button("Удалить только предмет",()->remove.accept(null),false));
        }else panel.addView(button("Удалить",()->remove.accept(matches.isEmpty()?null:matches.get(0)),true));
        space(panel,6);
        panel.addView(button("Отмена",ask::dismiss,false));
        showDialog(ask);
    }

    private void renderEquipmentPage(){JSONObject notes=characterSection("notes"),coins=characterSection("coins");renderCoins(coins);LinearLayout box=card(body);renderInventory(box,notes);LinearLayout prof=card(body);editableHeading(prof,"ВЛАДЕНИЯ И ЯЗЫКИ",()->editTextEntry(notes,"prof","Владения и языки",true));space(prof,5);String value=notes.optString("prof");for(String grant:effects().notes)if(!value.toLowerCase(java.util.Locale.ROOT).contains(grant.toLowerCase(java.util.Locale.ROOT)))value+=(value.isEmpty()?"":"\n")+grant;prof.addView(text(value.isEmpty()?"Владения не указаны.":value,14,TEXT,false));space(prof,10);for(java.util.Map.Entry<Integer,String> grant:effects().featDetails.entrySet())trainingLine(prof,grant.getKey(),grant.getValue());
        bonusLine(prof,bonusFeature("Телепат",""),"Телепатия 60 фт");
        renderArmorProficiencies(prof);
        bonusLine(prof,bonusFeature("Знаток лёгких доспехов",""),"Лёгкие и щиты");
        bonusLine(prof,bonusFeature("Знаток средних доспехов",""),"Средние");
        bonusLine(prof,bonusFeature("Знаток тяжёлых доспехов",""),"Тяжёлые");
        space(prof,8);renderWeaponProficiencies(prof);
        bonusLine(prof,bonusFeature("Воинская подготовка",""),"Воинское");}

    private void renderCoins(JSONObject coins){LinearLayout money=card(body);money.addView(text("МОНЕТЫ",12,GOLD,true));space(money,7);LinearLayout row=new LinearLayout(this);String[] ck={"cp","sp","gp","pp"},cl={"МЕДЬ","СЕРЕБРО","ЗОЛОТО","ПЛАТИНА"};for(int i=0;i<ck.length;i++){String key=ck[i],label=cl[i];JSONObject coin=coins.optJSONObject(key);String amount=coin==null?"0":coin.optString("value","0");LinearLayout cell=column();cell.setGravity(Gravity.CENTER);cell.setBackground(shape(HEADER,6));TextView number=text(amount+"  ✎",14,TEXT,true);flipInlinePencil(number);number.setGravity(Gravity.CENTER);number.setSingleLine(true);number.setHorizontallyScrolling(false);number.setAutoSizeTextTypeUniformWithConfiguration(9,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);cell.addView(number,new LinearLayout.LayoutParams(-1,dp(28)));TextView kind=text(label,9,GOLD,true);kind.setSingleLine(true);kind.setHorizontallyScrolling(false);kind.setGravity(Gravity.CENTER);kind.setAutoSizeTextTypeUniformWithConfiguration(7,9,1,android.util.TypedValue.COMPLEX_UNIT_SP);cell.addView(kind,new LinearLayout.LayoutParams(-1,dp(20)));cell.setContentDescription("Изменить монеты: "+label);cell.setOnClickListener(v->{try{JSONObject item=coins.optJSONObject(key);if(item==null){item=new JSONObject();item.put("value",0);coins.put(key,item);}editCoinAmount(label,item);}catch(JSONException ignored){}});LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(52),1);if(i>0)p.setMargins(dp(4),0,0,0);row.addView(cell,p);}money.addView(row);}
    private void addLevelResource(JSONObject sheet, String key, String name, int maximum, String notes) throws JSONException {
        JSONObject resources=sheet.optJSONObject("resources");
        if(resources==null){resources=new JSONObject();sheet.put("resources",resources);}
        if(resources.has(key))return;
        java.util.Iterator<String> keys=resources.keys();while(keys.hasNext()){JSONObject entry=resources.optJSONObject(keys.next());if(entry!=null&&name.equalsIgnoreCase(entry.optString("name")))return;}
        JSONObject entry=new JSONObject();entry.put("name",name);entry.put("current",maximum);entry.put("max",maximum);entry.put("notes",notes);resources.put(key,entry);
    }
    private String levelSpellSlotChanges(JSONObject sheet, JSONObject classData, int oldLevel, boolean apply) throws JSONException {
        JSONArray levels=classData.optJSONArray("levels");
        if(levels==null||oldLevel<1||levels.length()<=oldLevel)return "";
        JSONObject before=levels.optJSONObject(oldLevel-1),after=levels.optJSONObject(oldLevel);
        JSONArray oldSlots=before==null?null:before.optJSONArray("slots"),newSlots=after==null?null:after.optJSONArray("slots");
        if(oldSlots==null||newSlots==null)return ""; // Pact Magic uses a separate progression.
        JSONObject slots=sheet.optJSONObject("spellSlots");StringBuilder changes=new StringBuilder();
        for(int i=0;i<Math.max(oldSlots.length(),newSlots.length());i++){
            int previous=oldSlots.optInt(i,0),next=newSlots.optInt(i,0);if(previous==next)continue;
            String key="slots-"+(i+1);JSONObject slot=slots==null?null:slots.optJSONObject(key);
            int existing=slot==null?-1:slot.optInt("value",-1);
            boolean update=LevelUpRules.canUpdateSpellSlots(existing,previous,next);
            changes.append("\nЯчейки ").append(i+1).append("-го уровня: ");
            if(!update||(slot!=null&&slot.optBoolean("manual"))){changes.append("оставлены как в листе (проверьте вручную)");continue;}
            changes.append(previous).append(" → ").append(next);
            if(apply){if(slots==null){slots=new JSONObject();sheet.put("spellSlots",slots);}if(slot==null){slot=new JSONObject();slot.put("filled",0);slots.put(key,slot);}slot.put("value",next);}
        }
        return changes.toString();
    }
    private void editHeroLevel(boolean next){
        JSONObject owner=current;
        int old=owner.optInt("level",1);
        JSONArray cachedClasses=guideClasses,cachedRaces=guideRaces;
        new Thread(()->{
            JSONArray classes=cachedClasses!=null?cachedClasses:readAsset("guide_classes.json");
            JSONArray races=cachedRaces!=null?cachedRaces:readAsset("guide_species.json");
            JSONObject data=creationData("character_classes_2024.json",owner.optString("class"));
            JSONArray spellCatalog=spellData==null&&data!=null&&(!data.optString("castingAbility").isEmpty()||
                    "Воин".equals(owner.optString("class"))||"Плут".equals(owner.optString("class")))?readAsset("spells_ru.json"):null;
            runOnUiThread(()->{
                if(isDestroyed()||isFinishing()||owner!=current||selectedTab!=0||old!=owner.optInt("level",1))return;
                if(classes.length()==0||races.length()==0){showInfo("Ошибка","Не удалось загрузить особенности.");return;}
                guideClasses=classes;guideRaces=races;
                if(spellData==null&&spellCatalog!=null&&spellCatalog.length()>0)spellData=includeCustom(spellCatalog,0);
                levelOptions(owner,old,next,data);
            });
        },"level-choices").start();
    }

    private void levelFeature(LinearLayout parent,JSONObject feature,String suffix){
        String title=feature.optString("title"),description=feature.optString("description");
        if(description.trim().isEmpty()){parent.addView(text("• "+title+suffix,13,TEXT,false));return;}
        TextView entry=button("ⓘ "+title+suffix,()->showInfo(title,description),false);
        entry.setTextSize(13);
        entry.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        parent.addView(entry);space(parent,4);
    }

    private String levelBenefits(String cls,int old,int target){
        return LevelProgression.changes(StartingFeatures.find(guideClasses,cls),old,target);
    }

    private void levelOptions(JSONObject hero,int old,boolean next,JSONObject data){
        JSONObject cls=StartingFeatures.find(guideClasses,hero.optString("class"));
        JSONArray subs=cls==null?null:cls.optJSONArray("subs");
        LinearLayout form=column(),subForm=column();
        String[] levels=new String[20];
        for(int i=0;i<20;i++)levels[i]=Integer.toString(i+1);
        Choice level=select(form,"Уровень",levels);
        level.selected=next?old:Math.max(0,Math.min(19,old-1));
        level.refresh();
        if(next){level.view.setEnabled(false);level.view.setText(old+"  →  "+(old+1));}
        form.addView(subForm);
        String[] options=new String[subs==null?1:subs.length()+1];
        options[0]="Выберите подкласс";
        for(int i=1;i<options.length;i++)options[i]=subs.optJSONObject(i-1).optString("name");
        Choice sub=select(subForm,"Подкласс",options);
        int hitDie=data==null?0:data.optInt("hitDie");
        Choice hpChoice=null;
        if(next&&hitDie>0&&old>=hero.optInt("highestSheetLevel",old)){
            String[] rolls=new String[hitDie+1];
            rolls[0]="Фиксировано · "+LevelUpRules.fixedRoll(hitDie);
            for(int i=1;i<=hitDie;i++)rolls[i]="Бросок к"+hitDie+" · "+i;
            hpChoice=select(form,"Кость хитов",rolls);
        }
        final Choice hp=hpChoice;
        TextView info=text("",13,TEXT,false);
        ScrollView scroll=new ScrollView(this);
        LinearLayout changes=column();scroll.addView(changes);
        form.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(180),getResources().getDisplayMetrics().heightPixels/4)));
        space(form,10);
        Dialog dialog=panelDialog(next?"Повысить уровень":"Изменить уровень",form);
        TextView confirm=button("Продолжить",()->{},true);
        form.addView(confirm);space(form,6);form.addView(button("Отмена",dialog::dismiss,false));
        Runnable refresh=()->{
            int target=level.selected+1;
            boolean pick=target>=3&&options.length>1&&hero.optString("subclass").trim().isEmpty();
            subForm.setVisibility(pick?View.VISIBLE:View.GONE);
            confirm.setEnabled(!pick||sub.selected>0);
            confirm.setAlpha(confirm.isEnabled()?1f:.45f);
            String subclass=pick&&sub.selected>0?options[sub.selected]:hero.optString("subclass");
            try{
                JSONObject preview=new JSONObject().put("level",target).put("class",hero.optString("class"))
                        .put("species",hero.optString("species")).put("subclass",subclass)
                        .put("features",new JSONArray()).put("subspecies",hero.optString("subspecies"));
                JSONArray saved=hero.optJSONArray("features");
                for(int i=0;saved!=null&&i<saved.length();i++)preview.getJSONArray("features").put(saved.opt(i));
                JSONObject originalSheet=hero.optJSONObject("sheet");
                if(originalSheet!=null){
                    JSONObject copy=new JSONObject().put("abilities",originalSheet.optJSONObject("abilities"));
                    JSONObject vitals=originalSheet.optJSONObject("vitality");
                    if(vitals!=null)copy.put("vitality",new JSONObject(vitals.toString()));
                    preview.put("sheet",copy);
                }
                StartingFeatures.unlock(preview,old,guideClasses,guideRaces,pick&&sub.selected>0);
                JSONArray available=preview.getJSONArray("features");
                int max=updateHeroHp(preview,data,old,hp==null?0:hp.selected);
                StringBuilder message=new StringBuilder(max<0?"Укажите класс и Телосложение для расчёта хитов.":
                    "Хиты после изменения · "+preview.getJSONObject("sheet").getJSONObject("vitality").optInt("hp-current")+" / "+max);
                message.append(levelBenefits(hero.optString("class"),old,target));
                if(LevelProgression.thirdCaster(subclass))message.append(LevelProgression.thirdChanges(old,target));
                if(next&&data!=null&&originalSheet!=null)message.append(levelSpellSlotChanges(originalSheet,data,old,false));
                changes.removeAllViews();changes.addView(info);space(changes,6);
                if(target<old)message.append("\nУмения выше выбранного уровня станут неактивными. Выбор сохранится.");
                for(int i=0;i<available.length();i++){
                    JSONObject f=available.optJSONObject(i);
                    boolean added=i>=(saved==null?0:saved.length());
                    if(f==null||f.optBoolean("isDeleted")||(!added&&StartingFeatures.active(f,old))||!StartingFeatures.active(f,target))continue;
                    levelFeature(changes,f," · "+f.optInt("level")+" ур.");
                }
                info.setText(message);scroll.scrollTo(0,0);if(scroll.isShown())revealChange(changes);
            }catch(JSONException error){confirm.setEnabled(false);info.setText("Не удалось подготовить список умений.");}
        };
        level.listener=i->refresh.run();sub.listener=i->refresh.run();if(hp!=null)hp.listener=i->refresh.run();refresh.run();
        confirm.setOnClickListener(v->{
            if(hero!=current||old!=hero.optInt("level",1)){dialog.dismiss();return;}
            int target=level.selected+1;
            try{
                JSONObject updated=new JSONObject(hero.toString()).put("level",target)
                        .put("highestSheetLevel",Math.max(Math.max(target,old),hero.optInt("highestSheetLevel",old)));
                if(target>=3&&sub.selected>0)updated.put("subclass",options[sub.selected]);
                StartingFeatures.unlock(updated,old,guideClasses,guideRaces,target>=3&&sub.selected>0&&hero.optString("subclass").trim().isEmpty());

                JSONObject sheet=updated.optJSONObject("sheet");
                if(sheet!=null){
                    LevelProgression.apply(sheet,cls,old,target);
                    if(sheet.optInt("proficiency",CharacterRules.proficiency(old))==CharacterRules.proficiency(old))
                        sheet.put("proficiency",CharacterRules.proficiency(target));
                    if(data!=null)for(int at=old;at<target;at++)levelSpellSlotChanges(sheet,data,at,true);
                }
                reviewAdvance(hero,updated,data,old,hp==null?0:hp.selected,dialog);
            }catch(JSONException error){showInfo("Ошибка","Не удалось изменить уровень.");}
        });
        showDialog(dialog);
    }

    private void saveAdvance(JSONObject original,JSONObject updated,Dialog dialog){
        if(current!=original){dialog.dismiss();return;}
        try{
            for(int i=0;i<characters.length();i++)if(characters.optJSONObject(i)==original){
                characters.put(i,updated);current=updated;save();dialog.dismiss();
                if(updated.optInt("level")>original.optInt("level"))sheetPage=2;
                sheet();return;
            }
        }catch(JSONException error){showInfo("Ошибка","Не удалось сохранить уровень.");}
    }

    private void levelFeatOptions(JSONObject draft,int index,JSONObject advancement,Runnable changed){
        if(featData==null)featData=readAsset("guide_feats.json");
        LinearLayout panel=column(),options=column();ScrollView scroll=new ScrollView(this);scroll.addView(options);
        panel.addView(text("Выбранная черта заменит прибавку к характеристикам этого уровня. Нажмите ⓘ для подробностей.",13,MUTED,false));
        space(panel,8);panel.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(370),getResources().getDisplayMetrics().heightPixels/2)));
        Dialog picker=panelDialog("Выбор черты",panel);
        int level=advancement.optInt("level");
        JSONArray all=draft.optJSONArray("features");
        JSONObject previous=all.optJSONObject(index);
        FeatRequirements requirements=FeatRequirements.from(draft,projectEffects(draft,level,previous),previous);
        for(int i=featData.length()-1;i>=0;i--){
            JSONObject group=featData.optJSONObject(i);
            JSONArray entries=group.optJSONArray("features");
            if("Боевые стили".equals(group.optString("name"))||entries==null)continue;
            boolean heading=false;
            for(int j=0;j<entries.length();j++){
                JSONObject feat=entries.optJSONObject(j);
                String title=feat.optString("title");
                if(feat.optInt("level")>level||"Увеличение характеристик".equals(title))continue;
                if(!heading){options.addView(text(group.optString("name"),13,GOLD,true));space(options,5);heading=true;}
                boolean duplicate=false;
                for(int n=0;n<all.length();n++)if(n!=index&&matchesFeat(all.optJSONObject(n),featKey(title)))duplicate=true;
                String id=StartingFeatures.id(group,feat,"Черты");
                String blocked=duplicate?"Уже добавлено":requirements.missing(feat.optInt("level"),feat.optString("description"));
                TextView select=button(title+(blocked.isEmpty()?"":"\n"+blocked),()->{
                    try{
                        JSONObject copy=new JSONObject(draft.toString());
                        JSONObject replacement=new JSONObject().put("category","Черты").put("source","guide-2024")
                            .put("guideId",id).put("title",title).put("description",feat.optString("description"))
                            .put("level",level).put("advancementId",advancement.optString("guideId"));
                        copy.getJSONArray("features").put(index,replacement);
                        Runnable apply=()->{
                            try{all.put(index,replacement);changed.run();picker.dismiss();}
                            catch(JSONException error){showInfo("Ошибка","Не удалось заменить черту.");}
                        };
                        if(feat.has("choices")||"Одарённый".equals(title))
                            chooseGuideFeature(group,feat,feat,id,"Черты",replacement,copy,apply);
                        else apply.run();
                    }catch(JSONException error){showInfo("Ошибка","Не удалось подготовить черту.");}
                },false);
                select.setEnabled(blocked.isEmpty());select.setAlpha(blocked.isEmpty()?1f:.68f);
                infoRow(options,select,title,()->showLongInfo(title,feat.optString("description")));space(options,5);
            }
        }
        space(panel,7);panel.addView(button("Назад",picker::dismiss,false));showDialog(picker);
    }

    private void reviewAdvance(JSONObject hero,JSONObject draft,JSONObject data,int old,int roll,Dialog previous)throws JSONException{
        int target=draft.getInt("level");
        JSONObject cls=StartingFeatures.find(guideClasses,draft.optString("class"));
        if(cls==null||data==null||target<=old||target<=hero.optInt("highestSheetLevel",old)){
            updateHeroHp(draft,data,old,roll);saveAdvance(hero,draft,previous);return;
        }
        LinearLayout panel=column(),form=column();
        ScrollView scroll=new ScrollView(this);scroll.addView(form);
        panel.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(390),getResources().getDisplayMetrics().heightPixels/2)));
        TextView summary=text("",14,GOLD,true);form.addView(summary);space(form,8);
        JSONArray all=draft.getJSONArray("features");
        int prior=hero.optJSONArray("features")==null?0:hero.optJSONArray("features").length();
        Runnable refresh=()->{
            try{
                JSONObject copy=new JSONObject(draft.toString());
                int max=updateHeroHp(copy,data,old,roll);
                summary.setText(draft.optString("class")+" · "+target+" ур."+(max<0?"":"   /   Хиты · "+max));
                revealChange(summary);
            }catch(JSONException error){summary.setText("Проверьте параметры персонажа");}
        };
        refresh.run();
        boolean choices=false;
        LinearLayout spellForm=column();
        AdvanceSpells magic=new AdvanceSpells(draft,data,old,target,spellForm);
        for(int i=0;i<all.length();i++){
            JSONObject row=all.getJSONObject(i);
            String[] parts=row.optString("guideId").split("/");
            if(parts.length!=4||row.optBoolean("isDeleted"))continue;
            boolean mastery=parts[2].equals("Искусное владение оружием")&&
                    ("Воин".equals(parts[1])&&((old<4&&target>=4)||(old<10&&target>=10)||(old<16&&target>=16))||
                     "Варвар".equals(parts[1])&&BarbarianProgression.weaponMasteries(target)>BarbarianProgression.weaponMasteries(old));
            boolean invocations=parts[2].equals("Таинственные воззвания")&&parts[1].equals("Колдун")&&
                    data.getJSONArray("levels").getJSONObject(target-1).optInt("invocations")>data.getJSONArray("levels").getJSONObject(old-1).optInt("invocations");
            if(!mastery&&!invocations&&(i<prior||!row.optBoolean("needsChoice")))continue;
            JSONObject src="Подкласс".equals(parts[0])?StartingFeatures.find(cls.optJSONArray("subs"),parts[1]):
                    "Раса".equals(parts[0])?StartingFeatures.find(guideRaces,parts[1]):cls;
            if(src==null)continue;
            String id=row.optString("guideId");
            JSONObject feature=StartingFeatures.lookup(src,id,parts[0]);
            if(feature==null||!canSelectFeature(src,feature,row))continue;
            choices=true;
            int position=i;
            TextView select=button("",()->{},false);select.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            Runnable paint=()->{
                JSONObject chosen=all.optJSONObject(position);
                String choice=chosen.optString("guideChoice");
                select.setText(parts[2]+" · "+parts[3]+" ур.\n"+(chosen!=row?"✓ "+chosen.optString("title"):choice.isEmpty()?"Выбрать  ▾":choice+"  ▾"));
            };
            paint.run();
            select.setOnClickListener(v->chooseGuideFeature(src,feature,feature,id,parts[0],row,draft,magic,()->{
                try{all.put(position,row);paint.run();refresh.run();}catch(JSONException error){showInfo("Ошибка","Не удалось заменить выбор.");}
            }));
            form.addView(select);space(form,6);
            if("Увеличение характеристик".equals(parts[2])||"Эпический дар".equals(parts[2])){
                form.addView(button("Выбрать черту из справочника",()->levelFeatOptions(draft,position,row,()->{paint.run();refresh.run();}),false));
                space(form,8);
            }
        }
        if(magic.available())form.addView(spellForm);
        if(!choices&&!magic.available()){updateHeroHp(draft,data,old,roll);saveAdvance(hero,draft,previous);return;}
        form.addView(text("Можно завершить выбор позже в разделах «Умения» и «Магия».",12,MUTED,false));
        Dialog dialog=panelDialog("Выбор при повышении",panel);
        space(panel,10);
        panel.addView(button("Сохранить уровень",()->{
            try{
                JSONObject result=new JSONObject(draft.toString());
                GuideEffects granted=projectEffects(result,target,null);
                for(java.util.Set<String> picked:java.util.Arrays.asList(magic.spells,magic.cantrips)){
                    for(String name:picked)if((granted.spells.containsKey(name)&&!(magic.book&&WizardBook.requiresBook(granted.spells.get(name))))||granted.subclassSpells.contains(name)){
                        showInfo("Повтор заклинания","«"+name+"» уже даёт выбранное умение. Освободите место в списке или выберите другое заклинание.");return;
                    }
                }
                if(magic.book&&WizardBook.managed(result)){
                    String missing=WizardBook.missingChoice(result,magic.spells,prior);
                    if(missing!=null){
                        showInfo("Книга заклинаний","Верните «"+missing+"» в книгу или измените выбор умения.");return;
                    }
                }
                if("Колдун".equals(result.optString("class"))){
                    java.util.Set<String> known=warlockCantrips(result,magic);
                    for(int i=0;i<all.length();i++){
                        JSONObject row=all.optJSONObject(i);
                        if(row==null||row.optBoolean("isDeleted")||!"Таинственные воззвания".equals(row.optString("title")))continue;
                        for(String value:jsonStrings(row.optJSONArray("guideValues"))){
                            String required=InvocationCatalog.boundSpell(value);
                            if(required!=null&&!known.contains(required)){
                                JSONArray before=hero.optJSONArray("features");
                                JSONObject previousRow=before==null?null:before.optJSONObject(i);
                                if(previousRow!=null&&java.util.Arrays.asList(jsonStrings(previousRow.optJSONArray("guideValues"))).contains(value))continue;
                                showInfo("Таинственные воззвания","Верните заговор «"+required+"» или измените выбранное воззвание.");return;
                            }
                        }
                    }
                }
                magic.saveTo(result);
                updateHeroHp(result,data,old,roll);
                dialog.dismiss();saveAdvance(hero,result,previous);
            }catch(JSONException error){showInfo("Ошибка","Не удалось сохранить выбор.");}
        },true));space(panel,6);panel.addView(button("Назад",dialog::dismiss,false));showDialog(dialog);
    }

    private java.util.Set<String> warlockCantrips(JSONObject hero,AdvanceSpells magic){
        java.util.Set<String> names=new java.util.HashSet<>();
        if(magic!=null)names.addAll(magic.cantrips);
        JSONArray owned=hero.optJSONArray("spells");
        for(int i=0;owned!=null&&i<owned.length();i++){
            JSONObject row=owned.optJSONObject(i);
            if(row!=null&&!row.optBoolean("isDeleted"))names.add(row.optString("catalogName",row.optString("title")));
        }
        JSONArray rows=hero.optJSONArray("features");
        for(int i=0;rows!=null&&i<rows.length();i++){
            JSONObject row=rows.optJSONObject(i);
            if(row!=null&&!row.optBoolean("isDeleted")&&"Магия договора".equals(row.optString("title")))
                java.util.Collections.addAll(names,jsonStrings(row.optJSONArray("guideValues")));
        }
        return names;
    }

    private final class AdvanceSpells {
        final java.util.LinkedHashSet<String> cantrips=new java.util.LinkedHashSet<>(),
                spells=new java.util.LinkedHashSet<>(),prepared=new java.util.LinkedHashSet<>();
        final boolean book;
        boolean shown;
        boolean available(){return shown;}

        AdvanceSpells(JSONObject hero,JSONObject data,int old,int target,LinearLayout form)throws JSONException{
            String cls=data.optString("id"),sub=hero.optString("subclass");
            book="wizard".equals(cls);
            boolean third=LevelProgression.thirdCaster(sub);
            JSONArray levels=data.optJSONArray("levels");
            if(levels==null||levels.length()<target)return;
            JSONObject before=levels.getJSONObject(old-1),after=levels.getJSONObject(target-1);
            int more=after.optInt("prepared")-before.optInt("prepared");
            int tricks=after.optInt("cantrips")-before.optInt("cantrips");
            int highest=after.optInt("pactLevel");
            JSONArray slots=after.optJSONArray("slots");
            for(int j=0;slots!=null&&j<slots.length();j++)if(slots.optInt(j)>0)highest=j+1;
            if(third&&target>=3){
                more=LevelProgression.thirdPrepared(target)-LevelProgression.thirdPrepared(Math.max(3,old));
                tricks=old<10&&target>=10?1:0;
                highest=1+(target-1)/6;
            }
            int added=book?2*(target-old):more;
            if(highest==0||(added<=0&&tricks<=0))return;
            String pool=third?"wizard":"bard".equals(cls)&&target>=10?"bard,wizard,cleric,druid":cls;
            GuideEffects granted=projectEffects(hero,target,null);
            java.util.List<JSONObject> options=guideSpellPool(spellGroup("",pool,0,highest,1),"","");
            java.util.List<JSONObject> zero=new java.util.ArrayList<>(),leveled=new java.util.ArrayList<>(),books=new java.util.ArrayList<>();
            java.util.Set<String> known=new java.util.HashSet<>(),available=new java.util.HashSet<>();
            JSONArray owned=hero.optJSONArray("spells");
            for(int i=0;owned!=null&&i<owned.length();i++){
                JSONObject row=owned.optJSONObject(i);
                if(row==null||row.optBoolean("isDeleted"))continue;
                String name=row.optString("catalogName",row.optString("title"));
                known.add(name);
                if("book".equals(row.optString("list")))available.add(name);
            }
            for(JSONObject sp:options){
                String name=sp.optString("name");
                if(granted.spells.containsKey(name)||granted.subclassSpells.contains(name)||grantedClassSpell(name))continue;
                if(book&&sp.optInt("level")>0&&(!known.contains(name)||available.contains(name)))books.add(sp);
                if(!known.contains(name))(sp.optInt("level")==0?zero:leveled).add(sp);
            }
            shown=true;
            form.addView(text("МАГИЯ · ДО "+highest+" УР.",12,GOLD,true));space(form,6);
            final int extraCantrips=tricks,extraPrepared=more;
            if(tricks>0)creationSpellPicker(form,"Новые заговоры",zero,()->extraCantrips,cantrips);
            if(added<=0)return;
            if(!book){creationSpellPicker(form,"Новые заклинания",leveled,()->added,spells);return;}
            java.util.Set<String> allowed=new java.util.HashSet<>(available);
            Runnable[] repaint={()->{}};
            creationSpellPicker(form,"В книгу",leveled,()->added,spells,null,()->{
                allowed.clear();allowed.addAll(available);allowed.addAll(spells);
                prepared.retainAll(allowed);repaint[0].run();
            });
            if(more>0)repaint[0]=creationSpellPicker(form,"Подготовить",books,()->extraPrepared,prepared,allowed,null);
        }

        void saveTo(JSONObject hero)throws JSONException{
            if(book&&!spells.isEmpty())hero.getJSONObject("sheet").put("spellbookManaged",true);
            JSONArray list=hero.optJSONArray("spells");
            if(list==null){list=new JSONArray();hero.put("spells",list);}
            java.util.LinkedHashSet<String> names=new java.util.LinkedHashSet<>(cantrips);names.addAll(spells);
            for(String name:names){
                JSONObject row=new JSONObject().put("title",name).put("catalogName",name)
                        .put("source","level-up-2024").put("levelLearned",hero.optInt("level"));
                if(cantrips.contains(name))row.put("list","cantrip");else if(book)row.put("list","book");
                list.put(row);
            }
            if(book)for(int i=0;i<list.length();i++){
                JSONObject row=list.getJSONObject(i);
                if("book".equals(row.optString("list"))&&prepared.contains(row.optString("catalogName",row.optString("title"))))
                    row.put("list","prepared");
            }
        }
    }

    private void beginLevelUp(TextView button){
        if(current==null||!button.isEnabled())return;
        final JSONObject requested=current;final int oldLevel=requested.optInt("level",1);final String clsName=requested.optString("class");final JSONObject requestedSheet=requested.optJSONObject("sheet");final boolean wizardReady=oldLevel==1&&"Волшебник".equals(clsName)&&requestedSheet!=null&&requestedSheet.optBoolean("spellbookManaged",false);final String extraSpellClass=oldLevel==1?("Бард".equals(clsName)?"bard":"Жрец".equals(clsName)?"cleric":"Друид".equals(clsName)?"druid":"Паладин".equals(clsName)?"paladin":""):"";
        if(oldLevel<Math.min(20,requested.optInt("highestSheetLevel",oldLevel))){editHeroLevel(true);return;}
        if(oldLevel>=20){showInfo("Максимальный уровень","Персонаж уже достиг 20-го уровня.");return;}
        button.setEnabled(false);button.setText("Подготавливаем правила…");
        new Thread(()->{
            JSONArray bookClasses=readAsset("guide_classes.json"),bookRaces=readAsset("guide_species.json");
            JSONObject found=null;
            if(oldLevel==1){JSONArray rules=readAsset("character_level_2_features.json");for(int i=0;i<rules.length();i++){JSONObject entry=rules.optJSONObject(i);if(entry!=null&&clsName.equals(entry.optString("class"))){found=entry;break;}}}
            if(oldLevel==2&&clsName.equals("Монах"))found=readAsset("character_monk_level_3.json").optJSONObject(0);
            if(oldLevel==2&&clsName.equals("Варвар"))found=readAsset("character_barbarian_level_3.json").optJSONObject(0);
            if(oldLevel>=3&&clsName.equals("Варвар")){JSONArray rules=readAsset("character_barbarian_levels_4_20.json");for(int i=0;i<rules.length();i++){JSONObject entry=rules.optJSONObject(i);if(entry!=null&&entry.optInt("level")==oldLevel+1){found=entry;break;}}if(found!=null&&(oldLevel+1==6||oldLevel+1==10||oldLevel+1==14)){JSONArray subclasses=readAsset("character_barbarian_subclass_levels.json");JSONObject levels=null;for(int i=0;i<subclasses.length();i++){JSONObject sub=subclasses.optJSONObject(i);if(sub!=null&&sub.optString("name").equalsIgnoreCase(requested.optString("subclass"))){levels=sub.optJSONObject("levels");break;}}if(levels==null)found=null;else try{found.put("subclassFeatures",levels.optJSONArray(String.valueOf(oldLevel+1)));}catch(JSONException ignored){found=null;}}}
            final JSONObject rule=found;final JSONObject classData=rule==null?null:creationData("character_classes_2024.json",clsName);final JSONArray catalog=wizardReady||!extraSpellClass.isEmpty()?readAsset("spells_ru.json"):null;final java.util.ArrayList<JSONObject> wizardOptions=new java.util.ArrayList<>();if(catalog!=null){for(int i=0;i<catalog.length();i++){JSONObject spell=catalog.optJSONObject(i);if(spell==null||spell.optInt("level",-1)!=1)continue;for(String c:jsonStrings(spell.optJSONArray("classes")))if((wizardReady?"wizard":extraSpellClass).equals(c)){wizardOptions.add(spell);break;}}java.text.Collator collator=java.text.Collator.getInstance(new java.util.Locale("ru"));java.util.Collections.sort(wizardOptions,(a,b)->collator.compare(a.optString("name"),b.optString("name")));}
            final JSONArray fightingStyles=oldLevel==1&&"Паладин".equals(clsName)?readAsset("fighting_styles_2024.json"):new JSONArray();final java.util.ArrayList<JSONObject> blessedCantrips=new java.util.ArrayList<>();if(catalog!=null&&"paladin".equals(extraSpellClass))for(int i=0;i<catalog.length();i++){JSONObject spell=catalog.optJSONObject(i);if(spell!=null&&spell.optInt("level",-1)==0&&java.util.Arrays.asList(jsonStrings(spell.optJSONArray("classes"))).contains("cleric"))blessedCantrips.add(spell);}
            runOnUiThread(()->{if(isFinishing()||isDestroyed()||!button.isAttachedToWindow())return;button.setEnabled(true);button.setText("Повысить уровень");if(current!=requested||requested.optInt("level",1)!=oldLevel||!clsName.equals(requested.optString("class"))){showInfo("Лист изменился","Откройте повышение уровня заново.");return;}if(spellData==null&&catalog!=null&&catalog.length()>0)spellData=catalog;guideClasses=bookClasses;guideRaces=bookRaces;beginLevelUpLoaded(requested,oldLevel,clsName,rule,classData,wizardOptions,fightingStyles,blessedCantrips);});
        },"level-rules-loader").start();
    }
    private void beginLevelUpLoaded(JSONObject requested,int oldLevel,String clsName,JSONObject rule,JSONObject classData,java.util.List<JSONObject> wizardOptions,JSONArray fightingStyles,java.util.List<JSONObject> blessedCantrips){
        if(guideClasses.length()==0||guideRaces.length()==0){showInfo("Ошибка","Не удалось загрузить особенности.");return;}
        if(rule==null||oldLevel==1&&"Волшебник".equals(clsName)&&!isManagedWizard()){
            editHeroLevel(true);return;
        }
        JSONObject sheet=requested.optJSONObject("sheet");JSONObject stats=sheet==null?null:effectiveAbilities(),vitality=sheet==null?null:sheet.optJSONObject("vitality");
        if(classData==null||stats==null||!stats.has("con")||vitality==null||!vitality.has("hp-max")){editHeroLevel(true);return;}
        final int maxHp=hpLimit(vitality),con=stats.optInt("con",10);
        final int hitDie=classData.optInt("hitDie");final JSONObject selectedRule=rule;final JSONObject original=requested;final String originalSnapshot=original.toString();
        LinearLayout content=column();ScrollView scroll=new ScrollView(this);LinearLayout form=column();scroll.addView(form);content.addView(scroll,new LinearLayout.LayoutParams(-1,Math.max(dp(160),Math.min(dp(370),getResources().getDisplayMetrics().heightPixels-dp(330)))));
        form.addView(text(clsName+"  ·  "+oldLevel+" → "+(oldLevel+1)+" уровень",16,TEXT,true));space(form,7);form.addView(text("Новые умения",12,GOLD,true));JSONArray features=selectedRule.optJSONArray("features"),subclassFeatures=selectedRule.optJSONArray("subclassFeatures");
        String benefits=levelBenefits(clsName,oldLevel,oldLevel+1);
        for(int i=0;i<features.length();i++)levelFeature(form,features.optJSONObject(i),"");
        if(subclassFeatures!=null)for(int i=0;i<subclassFeatures.length();i++)levelFeature(form,subclassFeatures.optJSONObject(i)," · подкласс");
        if(!benefits.isEmpty())form.addView(text(benefits.trim(),13,GOLD,true));
        space(form,10);
        final Choice subclassChoice;
        final EditText darkvision;
        if(oldLevel==2&&(clsName.equals("Монах")||clsName.equals("Варвар"))){
            JSONArray options=selectedRule.optJSONArray("subclasses");String[] names=new String[options.length()+1];names[0]="Выберите подкласс";for(int i=0;i<options.length();i++)names[i+1]=options.optJSONObject(i).optString("name");
            subclassChoice=select(form,clsName.equals("Монах")?"Подкласс Монаха":"Подкласс Варвара",names);for(int i=1;i<names.length;i++)if(names[i].equals(original.optString("subclass"))){subclassChoice.selected=i;subclassChoice.refresh();}
            LinearLayout vision=column();form.addView(vision);darkvision=field(vision,"Текущее тёмное зрение, футы","Введите 0, если его нет");darkvision.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);String oldVision=vitality.optString("darkvision","");if(oldVision.matches("[0-9]+"))darkvision.setText(oldVision);vision.addView(text("Для Воина тени укажите текущую дистанцию: умение даст 60 футов или увеличит её на 60.",12,MUTED,false));space(vision,8);LinearLayout unlocked=column();form.addView(unlocked);
            subclassChoice.onChange(n->{
                vision.setVisibility(n>0&&"Воин тени".equals(names[n])?View.VISIBLE:View.GONE);
                unlocked.removeAllViews();
                if(n==0)return;
                JSONArray traits=options.optJSONObject(n-1).optJSONArray("features");
                for(int j=0;traits!=null&&j<traits.length();j++)levelFeature(unlocked,traits.optJSONObject(j),"");
                revealChange(unlocked);
            });
        }else{subclassChoice=null;darkvision=null;}
        final java.util.ArrayList<String> extraSkillOptions=new java.util.ArrayList<>();final Choice extraSkillChoice;
        if(oldLevel==2&&clsName.equals("Варвар")){JSONObject existingSkills=sheet.optJSONObject("skills");for(String key:jsonStrings(classData.optJSONArray("skills"))){JSONObject skill=existingSkills==null?null:existingSkills.optJSONObject(key);if(proficiencyMultiplier(skill)==0)extraSkillOptions.add(key);}if(extraSkillOptions.isEmpty()){extraSkillChoice=null;form.addView(text("Первобытное знание: все доступные навыки уже изучены.",12,MUTED,false));space(form,7);}else{String[] names=new String[extraSkillOptions.size()+1];names[0]="Выберите навык";for(int i=0;i<extraSkillOptions.size();i++)names[i+1]=creationSkillName(extraSkillOptions.get(i));extraSkillChoice=select(form,"Первобытное знание: новый навык",names);}}else extraSkillChoice=null;
        final JSONArray masteryOptions;final Choice[] levelMasteries;
        if("Варвар".equals(clsName)&&(oldLevel+1==4||oldLevel+1==10)){
            masteryOptions=barbarianMasteryWeapons();int countMastery=BarbarianProgression.weaponMasteries(oldLevel+1);if(masteryOptions.length()<countMastery){showInfo("Ошибка данных","Не удалось загрузить список оружия для искусности.");return;}
            form.addView(text("ИСКУСНОЕ ВЛАДЕНИЕ ОРУЖИЕМ",12,GOLD,true));form.addView(text("Теперь выберите "+countMastery+" разных типов оружия. Прежние варианты можно заменить после Долгого отдыха.",12,MUTED,false));space(form,6);String[] labels=masteryLabels(masteryOptions);JSONArray previous=sheet.optJSONArray("weaponMasteries");levelMasteries=new Choice[countMastery];for(int i=0;i<countMastery;i++){levelMasteries[i]=select(form,"Тип оружия "+(i+1),labels);JSONObject old=previous==null?null:previous.optJSONObject(i);if(old!=null)for(int j=0;j<masteryOptions.length();j++)if(old.optString("name").equalsIgnoreCase(masteryOptions.optJSONObject(j).optString("name"))){levelMasteries[i].selected=j+1;levelMasteries[i].refresh();break;}}
        }else{masteryOptions=null;levelMasteries=null;}
        final boolean barbarianAsi="Варвар".equals(clsName)&&(oldLevel+1==4||oldLevel+1==8||oldLevel+1==12||oldLevel+1==16);
        final Choice asiKind,asiFirst,asiSecond;final EditText customFeatName,customFeatDescription;
        final String[] asiKeys={"str","dex","con","int","wis","cha"},asiLabels={"Сила","Ловкость","Телосложение","Интеллект","Мудрость","Харизма"};
        if(barbarianAsi){
            asiKind=select(form,"Выбор на этом уровне",new String[]{"Увеличение характеристик","Другая подходящая черта"});LinearLayout abilityChoices=column();form.addView(abilityChoices);abilityChoices.addView(text("Выберите одну характеристику дважды для +2 или две разные для +1. Предел — 20.",12,MUTED,false));space(abilityChoices,6);asiFirst=select(abilityChoices,"Первое повышение +1",asiLabels);asiSecond=select(abilityChoices,"Второе повышение +1",asiLabels);
            LinearLayout custom=column();form.addView(custom);customFeatName=field(custom,"Название черты","Например, Мастер древкового оружия");customFeatDescription=field(custom,"Описание черты и сделанные выборы","Укажите преимущества и изменения");custom.addView(text("Проверьте требования по книге. Бонусы этой черты, включая повышение характеристики, нужно внести в лист вручную.",12,MUTED,false));custom.setVisibility(View.GONE);asiKind.onChange(n->{abilityChoices.setVisibility(n==0?View.VISIBLE:View.GONE);custom.setVisibility(n==1?View.VISIBLE:View.GONE);});
        }else{asiKind=null;asiFirst=null;asiSecond=null;customFeatName=null;customFeatDescription=null;}
        final boolean barbarianEpic="Варвар".equals(clsName)&&oldLevel==18;final EditText epicName,epicDescription;
        if(barbarianEpic){form.addView(text("ЭПИЧЕСКИЙ ДАР",12,GOLD,true));form.addView(text("Выберите подходящую черту по книге и проверьте её требования. Её численные бонусы нужно внести вручную.",12,MUTED,false));epicName=field(form,"Название черты","Например, Дар неотразимого нападения");epicDescription=field(form,"Описание и сделанные выборы","Укажите преимущества черты");}else{epicName=null;epicDescription=null;}
        final Choice wildHeartAspect;if("Варвар".equals(clsName)&&oldLevel==5&&"Путь дикого сердца".equals(original.optString("subclass"))){wildHeartAspect=select(form,"Аспект дикой природы",new String[]{"Выберите аспект","Лосось — плавание","Пантера — лазание","Сова — тёмное зрение"});form.addView(text("Аспект можно сменить после Долгого отдыха. Дистанции и скорости пока изменяются вручную в листе.",12,MUTED,false));space(form,7);}else wildHeartAspect=null;
        final java.util.ArrayList<String> bardExpertiseKeys=new java.util.ArrayList<>();final Choice bardFirst,bardSecond;
        if(oldLevel==1&&"Бард".equals(clsName)){
            JSONObject skills=sheet.optJSONObject("skills");for(String key:CREATION_SKILL_KEYS){JSONObject skill=skills==null?null:skills.optJSONObject(key);if(proficiencyMultiplier(skill)==1)bardExpertiseKeys.add(key);}
            if(bardExpertiseKeys.size()<2){showInfo("Проверьте навыки","Для экспертности нужны два разных навыка с владением без экспертности. Проверьте навыки в листе персонажа.");return;}
            String[] options=new String[bardExpertiseKeys.size()+1];options[0]="Выберите навык";for(int i=0;i<bardExpertiseKeys.size();i++)options[i+1]=creationSkillName(bardExpertiseKeys.get(i));
            bardFirst=select(form,"Экспертность: первый навык",options);bardSecond=select(form,"Экспертность: второй навык",options);
        }else{bardFirst=null;bardSecond=null;}
        final boolean wizardLevel=oldLevel==1&&"Волшебник".equals(clsName);final java.util.LinkedHashSet<String> wizardExistingBook=new java.util.LinkedHashSet<>(),wizardAlreadyPrepared=new java.util.LinkedHashSet<>(),wizardNewBook=new java.util.LinkedHashSet<>(),wizardNewPrepared=new java.util.LinkedHashSet<>(),wizardPreparables=new java.util.LinkedHashSet<>();final Choice wizardExpertise;final java.util.ArrayList<String> wizardExpertiseKeys=new java.util.ArrayList<>();
        if(wizardLevel){
            JSONArray existingSpells=original.optJSONArray("spells");for(JSONObject candidate:wizardOptions){String name=candidate.optString("name");if(existingSpells==null)continue;for(int i=0;i<existingSpells.length();i++){JSONObject old=existingSpells.optJSONObject(i);if(old==null||!name.equalsIgnoreCase(old.optString("catalogName",old.optString("title"))))continue;String list=old.optString("list");if(list.equals("book")||list.equals("prepared")){wizardExistingBook.add(name);if(list.equals("prepared"))wizardAlreadyPrepared.add(name);}break;}}
            JSONObject skills=sheet.optJSONObject("skills");for(String key:new String[]{"history","medicine","nature","investigation","religion","arcana"}){JSONObject skill=skills==null?null:skills.optJSONObject(key);if(proficiencyMultiplier(skill)==1)wizardExpertiseKeys.add(key);}if(wizardExpertiseKeys.isEmpty()){showInfo("Проверьте навыки","Для Академических знаний нужен подходящий навык с владением без экспертности. Проверьте навыки в листе персонажа.");return;}if(wizardOptions.size()-wizardExistingBook.size()<2){showInfo("Книга заклинаний","Не удалось найти два новых заклинания Волшебника 1-го уровня.");return;}if(wizardPreparedCount()>=WizardSpellbookRules.preparedLimit(2)){showInfo("Подготовленные заклинания","Перед повышением оставьте не более четырёх подготовленных заклинаний в книге.");return;}
            String[] expertiseLabels=new String[wizardExpertiseKeys.size()+1];expertiseLabels[0]="Выберите навык";for(int i=0;i<wizardExpertiseKeys.size();i++)expertiseLabels[i+1]=creationSkillName(wizardExpertiseKeys.get(i));wizardExpertise=select(form,"Академические знания: экспертность",expertiseLabels);
            java.util.ArrayList<JSONObject> newOptions=new java.util.ArrayList<>();for(JSONObject option:wizardOptions)if(characterSpellIndex(option.optString("name"))<0)newOptions.add(option);if(newOptions.size()<2){showInfo("Книга заклинаний","Для повышения нужны два ещё не записанных заклинания Волшебника 1-го уровня.");return;}
            wizardPreparables.addAll(wizardExistingBook);wizardPreparables.removeAll(wizardAlreadyPrepared);final Runnable[] refreshPrepared={()->{}};form.addView(text("Запишите два новых заклинания в книгу и подготовьте ещё одно из книги.",12,MUTED,false));space(form,7);creationSpellPicker(form,"Новые заклинания в книгу",newOptions,()->2,wizardNewBook,null,()->{wizardPreparables.clear();wizardPreparables.addAll(wizardExistingBook);wizardPreparables.addAll(wizardNewBook);wizardPreparables.removeAll(wizardAlreadyPrepared);wizardNewPrepared.retainAll(wizardPreparables);refreshPrepared[0].run();});refreshPrepared[0]=creationSpellPicker(form,"Дополнительно подготовить",wizardOptions,()->1,wizardNewPrepared,wizardPreparables,null);
        }else wizardExpertise=null;
        final Choice fightingStyle;final java.util.LinkedHashSet<String> blessedSelected=new java.util.LinkedHashSet<>();
        if(oldLevel==1&&"Паладин".equals(clsName)){
            if(fightingStyles.length()==0){showInfo("Ошибка данных","Не удалось загрузить боевые стили.");return;}
            String[] styleNames=new String[fightingStyles.length()+1];styleNames[0]="Выберите боевой стиль";for(int i=0;i<fightingStyles.length();i++)styleNames[i+1]=fightingStyles.optJSONObject(i).optString("title");
            fightingStyle=select(form,"Боевой стиль",styleNames);TextView styleDescription=text("Выберите стиль, чтобы прочитать описание.",12,MUTED,false);form.addView(styleDescription);space(form,7);LinearLayout blessedArea=column();form.addView(blessedArea);java.util.ArrayList<JSONObject> eligible=new java.util.ArrayList<>();for(JSONObject spell:blessedCantrips)if(characterSpellIndex(spell.optString("name"))<0)eligible.add(spell);Runnable refreshBlessed=creationSpellPicker(blessedArea,"Заговоры Жреца",eligible,()->2,blessedSelected);blessedArea.setVisibility(View.GONE);fightingStyle.onChange(n->{boolean blessed=n>0&&"Благословенный воин".equals(styleNames[n]);blessedArea.setVisibility(blessed?View.VISIBLE:View.GONE);if(!blessed){blessedSelected.clear();refreshBlessed.run();}styleDescription.setText(n==0?"Выберите стиль, чтобы прочитать описание.":fightingStyles.optJSONObject(n-1).optString("description")+"\nУсловные бонусы стиля пока учитываются вручную.");});
        }else fightingStyle=null;
        final EditText[] wildForms;
        if(oldLevel==1&&"Друид".equals(clsName)){
            form.addView(text("ДИКИЙ ОБЛИК",12,GOLD,true));form.addView(text("Выберите четыре разных облика Зверей с ПО не выше 1/4 и без скорости полёта. Предложены варианты из книги; другие подходящие облики согласуйте с Мастером. Проверка ПО и скорости полёта пока выполняется вручную.",12,MUTED,false));space(form,7);
            wildForms=new EditText[4];String[] recommended={"Волк","Ездовая лошадь","Крыса","Паук"};for(int i=0;i<4;i++){wildForms[i]=field(form,"Облик "+(i+1),"Название Зверя");wildForms[i].setText(recommended[i]);}
        }else wildForms=null;
        final boolean extraPreparedLevel=oldLevel==1&&("Бард".equals(clsName)||"Жрец".equals(clsName)||"Друид".equals(clsName)||"Паладин".equals(clsName));final java.util.LinkedHashSet<String> extraPrepared=new java.util.LinkedHashSet<>();int existingSmiteIndex="Паладин".equals(clsName)?characterSpellIndex("Божественная кара"):-1;JSONArray priorSpells=original.optJSONArray("spells");JSONObject priorSmite=existingSmiteIndex>=0&&priorSpells!=null?priorSpells.optJSONObject(existingSmiteIndex):null;final int extraPreparedCount=priorSmite!=null&&"class-creation-2024".equals(priorSmite.optString("source"))?2:1;
        if(extraPreparedLevel){java.util.ArrayList<JSONObject> options=new java.util.ArrayList<>();for(JSONObject candidate:wizardOptions)if(characterSpellIndex(candidate.optString("name"))<0&&!("Паладин".equals(clsName)&&"Божественная кара".equalsIgnoreCase(candidate.optString("name"))))options.add(candidate);if(options.size()<extraPreparedCount){showInfo("Заклинания", "Не удалось найти новое заклинание 1-го уровня для этого класса. Проверьте список заклинаний и повторите попытку.");return;}form.addView(text(extraPreparedCount==2?"Божественная кара теперь подготовлена всегда и больше не занимает один из ваших выборов. Подготовьте два других заклинания класса 1-го уровня.":"На 2-м уровне вы можете подготовить ещё одно заклинание класса 1-го уровня.",12,MUTED,false));space(form,6);creationSpellPicker(form,"Дополнительные подготовленные заклинания",options,()->extraPreparedCount,extraPrepared);}
        form.addView(text("Максимум хитов",12,GOLD,true));form.addView(text("Выберите фиксированное значение кости хитов или введите результат броска к"+hitDie+". Бонусы особенностей учитываются автоматически.",12,MUTED,false));space(form,8);
        Choice method=select(form,"Кость хитов",new String[]{"Фиксированное значение: "+LevelUpRules.fixedRoll(hitDie),"Ввести результат броска"});EditText die=field(form,"Результат кости","От 1 до "+hitDie);die.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);die.setText(String.valueOf(LevelUpRules.fixedRoll(hitDie)));die.setEnabled(false);die.setAlpha(.5f);method.onChange(n->{die.setEnabled(n==1);die.setAlpha(n==1?1f:.5f);if(n==0)die.setText(String.valueOf(LevelUpRules.fixedRoll(hitDie)));});
        space(content,8);Dialog dialog=panelDialog("Повышение уровня",content);
        if(barbarianAsi||barbarianEpic){
            TextView alternative=button("Выбрать черту из справочника",()->{
                dialog.dismiss();levelOptions(original,oldLevel,true,classData);
            },false);
            form.addView(alternative,1);
        }
        content.addView(button("Посмотреть изменения",()->{
            final int hpRoll;
            try{
                hpRoll=method.selected==0?0:Integer.parseInt(die.getText().toString().trim());
                if(method.selected!=0&&(hpRoll<1||hpRoll>hitDie))throw new NumberFormatException();
            }catch(NumberFormatException ex){showInfo("Проверьте хиты","Результат кости должен быть от 1 до "+hitDie+".");return;}
            final JSONArray selectedMasteries;if(levelMasteries!=null){selectedMasteries=chosenMasteries(levelMasteries,masteryOptions);if(selectedMasteries==null){showInfo("Выберите оружие","Выберите разные типы оружия для всех ячеек искусного владения.");return;}}else selectedMasteries=null;
            final int[] abilityChanges=new int[6];final String customFeatTitle,customFeatText;
            if(barbarianAsi&&asiKind.selected==0){try{int a=Integer.parseInt(stats.optString(asiKeys[asiFirst.selected])),b=Integer.parseInt(stats.optString(asiKeys[asiSecond.selected]));if(!BarbarianProgression.validAbilityIncrease(a,b,asiFirst.selected==asiSecond.selected))throw new IllegalArgumentException();abilityChanges[asiFirst.selected]++;abilityChanges[asiSecond.selected]++;}catch(IllegalArgumentException ex){showInfo("Проверьте характеристики","Укажите значения выбранных характеристик и убедитесь, что после повышения они не превысят 20.");return;}customFeatTitle="";customFeatText="";
            }else if(barbarianAsi){customFeatTitle=customFeatName.getText().toString().trim();customFeatText=customFeatDescription.getText().toString().trim();if(customFeatTitle.isEmpty()||customFeatText.isEmpty()){showInfo("Заполните черту","Укажите название и описание выбранной черты.");return;}}else{customFeatTitle="";customFeatText="";}
            if("Варвар".equals(clsName)&&oldLevel==19){try{for(int i:new int[]{0,2}){int score=Integer.parseInt(stats.optString(asiKeys[i]));if(score<1||score>30)throw new IllegalArgumentException();abilityChanges[i]=Math.max(0,Math.min(25,score+4)-score);}}catch(IllegalArgumentException ex){showInfo("Проверьте характеристики","Укажите числовые значения Силы и Телосложения.");return;}}
            final String epicTitle,epicText;if(barbarianEpic){epicTitle=epicName.getText().toString().trim();epicText=epicDescription.getText().toString().trim();if(epicTitle.isEmpty()||epicText.isEmpty()){showInfo("Заполните черту","Укажите название и описание выбранной черты.");return;}}else{epicTitle="";epicText="";}
            final String selectedAspect;if(wildHeartAspect!=null){if(wildHeartAspect.selected==0){showInfo("Выберите аспект","Выберите Лосося, Пантеру или Сову.");return;}selectedAspect=String.valueOf(wildHeartAspect.getSelectedItem());}else selectedAspect="";
            final int retroHp=BarbarianProgression.constitutionHitPointChange(con,con+abilityChanges[2],oldLevel+1);
            final JSONObject chosenSubclass;
            if(subclassChoice!=null){if(subclassChoice.selected==0){showInfo("Выберите подкласс","На 3-м уровне выберите подкласс персонажа.");return;}chosenSubclass=selectedRule.optJSONArray("subclasses").optJSONObject(subclassChoice.selected-1);}else chosenSubclass=null;
            final String extraSkill;if(extraSkillChoice!=null){if(extraSkillChoice.selected==0){showInfo("Выберите навык","Первобытное знание даёт владение ещё одним навыком класса.");return;}extraSkill=extraSkillOptions.get(extraSkillChoice.selected-1);}else extraSkill="";
            final JSONObject chosenStyle;if(fightingStyle!=null){if(fightingStyle.selected==0){showInfo("Выберите боевой стиль","Выберите черту боевого стиля или Благословенного воина.");return;}chosenStyle=fightingStyles.optJSONObject(fightingStyle.selected-1);if("Благословенный воин".equals(chosenStyle.optString("title"))&&blessedSelected.size()!=2){showInfo("Выберите заговоры","Для Благословенного воина выберите два заговора Жреца.");return;}}else chosenStyle=null;
            final String[] chosenForms;if(wildForms!=null){chosenForms=new String[4];for(int i=0;i<4;i++)chosenForms[i]=wildForms[i].getText().toString().trim();if(!LevelUpRules.validWildShapeNames(chosenForms)){showInfo("Проверьте облики", "Укажите четыре разных названия Зверей. Проверьте с Мастером ПО и отсутствие скорости полёта.");return;}}else chosenForms=null;
            if(extraPreparedLevel&&extraPrepared.size()!=extraPreparedCount){showInfo("Выберите заклинания", "Выберите дополнительных подготовленных заклинаний: "+extraPreparedCount+".");return;}
            final String bardFirstKey,bardSecondKey;if(bardFirst!=null){if(bardFirst.selected==0||bardSecond.selected==0||bardFirst.selected==bardSecond.selected){showInfo("Выберите навыки","Выберите два разных навыка с владением для экспертности.");return;}bardFirstKey=bardExpertiseKeys.get(bardFirst.selected-1);bardSecondKey=bardExpertiseKeys.get(bardSecond.selected-1);}else{bardFirstKey="";bardSecondKey="";}
            final String wizardExpertiseKey;if(wizardLevel){if(wizardExpertise.selected==0){showInfo("Выберите навык","Выберите навык для Академических знаний.");return;}wizardExpertiseKey=wizardExpertiseKeys.get(wizardExpertise.selected-1);if(!WizardSpellbookRules.validSecondLevelChoices(wizardExistingBook,wizardAlreadyPrepared,wizardNewBook,wizardNewPrepared)){showInfo("Проверьте книгу","Выберите два новых заклинания для книги и одно ещё не подготовленное заклинание из неё.");return;}}else wizardExpertiseKey="";
            final int newVision;if(chosenSubclass!=null&&chosenSubclass.optString("name").equals("Воин тени")){try{int v=Integer.parseInt(darkvision.getText().toString().trim());if(v<0||v>9900)throw new NumberFormatException();newVision=v==0?60:v+60;}catch(NumberFormatException ex){showInfo("Укажите тёмное зрение","Введите текущую дистанцию в футах или 0, если тёмного зрения нет.");return;}}else newVision=-1;
            final JSONArray allFeatures=new JSONArray();for(int i=0;i<features.length();i++)allFeatures.put(features.optJSONObject(i));if(subclassFeatures!=null)for(int i=0;i<subclassFeatures.length();i++)allFeatures.put(subclassFeatures.optJSONObject(i));if(chosenSubclass!=null){JSONArray additions=chosenSubclass.optJSONArray("features");for(int i=0;i<additions.length();i++)allFeatures.put(additions.optJSONObject(i));}
            StringBuilder newNames=new StringBuilder();for(int i=0;i<allFeatures.length();i++){if(i>0)newNames.append(", ");newNames.append(allFeatures.optJSONObject(i).optString("title"));}
            final StringBuilder abilitySummary=new StringBuilder();if(selectedMasteries!=null){abilitySummary.append("\nИскусность: ");for(int i=0;i<selectedMasteries.length();i++){if(i>0)abilitySummary.append(", ");JSONObject mastery=selectedMasteries.optJSONObject(i);abilitySummary.append(mastery.optString("name")).append(" (").append(mastery.optString("mastery")).append(")");}}if(!selectedAspect.isEmpty())abilitySummary.append("\nАспект: ").append(selectedAspect);for(int i=0;i<abilityChanges.length;i++)if(abilityChanges[i]>0)abilitySummary.append("\n").append(asiLabels[i]).append(": +").append(abilityChanges[i]);if(retroHp!=0)abilitySummary.append("\nХиты от Телосложения: +").append(retroHp);if(!customFeatTitle.isEmpty())abilitySummary.append("\nЧерта: ").append(customFeatTitle).append(" (бонусы внести вручную)");if(!epicTitle.isEmpty())abilitySummary.append("\nЧерта: ").append(epicTitle).append(" (бонусы внести вручную)");if("Варвар".equals(clsName))abilitySummary.append("\nЯрость: ").append(BarbarianProgression.rageUses(oldLevel+1)).append(" использований; урон +").append(BarbarianProgression.rageDamage(oldLevel+1)).append("; искусность: ").append(BarbarianProgression.weaponMasteries(oldLevel+1)).append(" видов оружия.");
            final String slotChanges;try{slotChanges=levelSpellSlotChanges(sheet,classData,oldLevel,false);}catch(JSONException ex){showInfo("Ошибка", "Не удалось прочитать ячейки заклинаний.");return;}
            final int finalMaxHp;
            try{
                JSONObject candidate=new JSONObject(originalSnapshot).put("level",oldLevel+1);
                if(chosenSubclass!=null)candidate.put("subclass",chosenSubclass.optString("name"));
                StartingFeatures.unlock(candidate,oldLevel,guideClasses,guideRaces);
                finalMaxHp=updateHeroHp(candidate,classData,oldLevel,hpRoll)+(barbarianAsi?retroHp:0);
            }catch(JSONException error){showInfo("Хиты","Проверьте параметры персонажа.");return;}
            LinearLayout preview=column();preview.addView(text("Уровень: "+oldLevel+" → "+(oldLevel+1)+"\nМаксимум хитов: "+maxHp+" → "+finalMaxHp+benefits+"\nПолученный урон сохраняется.",14,TEXT,false));space(preview,8);preview.addView(text((chosenSubclass==null?"":"Подкласс: "+chosenSubclass.optString("name")+"\n")+"Новые умения: "+newNames+(newVision<0?"":"\nТёмное зрение: "+newVision+" футов")+(extraSkill.isEmpty()?"":"\nНовый навык: "+creationSkillName(extraSkill))+(bardFirstKey.isEmpty()?"":"\nЭкспертность: "+creationSkillName(bardFirstKey)+", "+creationSkillName(bardSecondKey))+(wizardLevel?"\nЭкспертность: "+creationSkillName(wizardExpertiseKey)+"\nВ книгу: "+android.text.TextUtils.join(", ",wizardNewBook)+"\nПодготовить: "+android.text.TextUtils.join(", ",wizardNewPrepared)+"":"")+(extraPreparedLevel?"\nПодготовить: "+android.text.TextUtils.join(", ",extraPrepared):"")+(chosenStyle==null?"":"\nБоевой стиль: "+chosenStyle.optString("title")+(blessedSelected.isEmpty()?"":"\nЗаговоры: "+android.text.TextUtils.join(", ",blessedSelected))+"\nБожественная кара всегда подготовлена; одно бесплатное применение.")+(chosenForms==null?"":"\nИзвестные облики: "+android.text.TextUtils.join(", ",chosenForms)+"\nРесурс: Дикий облик (2 использования).")+abilitySummary.toString()+slotChanges+(oldLevel==1&&clsName.equals("Жрец")?"\nРесурс: Проведение божественности (2 использования).":"")+(oldLevel==1&&clsName.equals("Воин")?"\nРесурс: Всплеск действий (1 использование).":"")+(oldLevel==1&&clsName.equals("Монах")?"\nРесурсы: 2 очка сосредоточенности и 1 использование Феноменального метаболизма. Бонус к скорости действует только без доспехов и щита и не добавляется автоматически.":"")+"\nСуществующие особенности сохранятся.",12,MUTED,false));space(preview,10);Dialog confirm=panelDialog("Подтвердите изменения",preview);
            preview.addView(button("Повысить уровень",()->{try{
                if(current!=original||!originalSnapshot.equals(original.toString())){confirm.dismiss();dialog.dismiss();showInfo("Лист изменился","Откройте повышение уровня заново, чтобы не потерять другие изменения.");return;}
                int index=-1;for(int i=0;i<characters.length();i++)if(characters.optJSONObject(i)==original){index=i;break;}if(index<0)throw new JSONException("character missing");
                JSONObject updated=new JSONObject(original.toString());updated.put("level",oldLevel+1);if(chosenSubclass!=null)updated.put("subclass",chosenSubclass.optString("name"));JSONObject updatedSheet=updated.getJSONObject("sheet"),updatedVitals=updatedSheet.getJSONObject("vitality");
                if(selectedMasteries!=null){updatedSheet.put("weaponMasteries",selectedMasteries);syncMasteries(updated,selectedMasteries);}
                JSONArray unlocked=StartingFeatures.unlock(updated,oldLevel,guideClasses,guideRaces);
                JSONArray savedFeatures=updated.getJSONArray("features");
                for(int i=0;i<unlocked.length();i++){
                    JSONObject row=unlocked.getJSONObject(i);
                    String title=row.getString("title");
                    JSONArray selections=new JSONArray(),spells=new JSONArray();
                    if("Боевой стиль".equals(title)&&chosenStyle!=null){
                        selections.put(chosenStyle.getString("title"));
                        for(String cantrip:blessedSelected)spells.put(cantrip);
                    }
                    if("Экспертность".equals(title)&&!bardFirstKey.isEmpty())
                        selections.put(creationSkillName(bardFirstKey)).put(creationSkillName(bardSecondKey));
                    if("Академические знания".equals(title)&&wizardLevel)selections.put(creationSkillName(wizardExpertiseKey));
                    if("Первобытное знание".equals(title)&&!extraSkill.isEmpty())selections.put(creationSkillName(extraSkill));
                    if("Аспект дикой природы".equals(title)&&!selectedAspect.isEmpty())selections.put(selectedAspect);
                    if("Увеличение характеристик".equals(title)&&customFeatTitle.isEmpty()){
                        for(int n=0;n<abilityChanges.length;n++)for(int j=0;j<abilityChanges[n];j++)
                            selections.put(GuideEffects.NAMES[n]);
                    }
                    if(selections.length()>0){
                        StartingFeatures.setChoice(row,selections,spells);
                        row.remove("needsChoice");
                    }
                    if(("Увеличение характеристик".equals(title)&&!customFeatTitle.isEmpty())||
                            ("Эпический дар".equals(title)&&!epicTitle.isEmpty())){
                        row.put("source","level-up-2024");row.remove("needsChoice");row.remove("guideId");
                    }
                }
                if("Жрец".equals(clsName))for(int i=0;i<allFeatures.length();i++){
                    JSONObject f=allFeatures.optJSONObject(i);
                    if(!StartingFeatures.exists(savedFeatures,f))savedFeatures.put(new JSONObject(f.toString())
                        .put("category","Класс").put("source","level-up-2024").put("level",oldLevel+1));
                }
                if(!customFeatTitle.isEmpty()||!epicTitle.isEmpty()){JSONObject feat=new JSONObject();feat.put("title",customFeatTitle.isEmpty()?epicTitle:customFeatTitle);feat.put("description",customFeatTitle.isEmpty()?epicText:customFeatText);feat.put("category","Черты");feat.put("source","level-up-2024");savedFeatures.put(feat);}
                if(oldLevel==1&&clsName.equals("Воин"))addLevelResource(updatedSheet,"grimoire-fighter-action-surge","Всплеск действий",1,"Восстанавливается после Короткого или Долгого отдыха.");
                if(oldLevel==1&&clsName.equals("Жрец"))addLevelResource(updatedSheet,"grimoire-cleric-divinity","Проведение божественности",2,"Одно использование восстанавливается после Короткого отдыха; все — после Долгого отдыха.");
                if(chosenStyle!=null)addLevelResource(updatedSheet,"grimoire-paladin-smite","Божественная кара без ячейки",1,"Восстанавливается после Долгого отдыха.");
                if(chosenForms!=null){addLevelResource(updatedSheet,"grimoire-druid-wild-shape","Дикий облик",2,"Одно использование восстанавливается после Короткого отдыха; все — после Долгого отдыха.");boolean formsStored=false;for(int i=0;i<savedFeatures.length();i++){JSONObject feature=savedFeatures.optJSONObject(i);if(feature!=null&&"Дикий облик".equals(feature.optString("title"))&&feature.optInt("level")==oldLevel+1){feature.put("description",feature.optString("description")+"\n\nИзвестные облики: "+android.text.TextUtils.join(", ",chosenForms)+". После Долгого отдыха можно заменить один облик — измените этот список в описании особенности.");formsStored=true;break;}}if(!formsStored){JSONObject forms=new JSONObject();forms.put("title","Известные облики");forms.put("description",android.text.TextUtils.join(", ",chosenForms)+". После Долгого отдыха можно заменить один облик — измените этот список в описании особенности.");forms.put("category","Класс");forms.put("source","level-up-2024");savedFeatures.put(forms);}}
                if(clsName.equals("Монах")){JSONObject resources=updatedSheet.optJSONObject("resources");if(resources==null){resources=new JSONObject();updatedSheet.put("resources",resources);}boolean exists=false;java.util.Iterator<String> keys=resources.keys();while(keys.hasNext()){JSONObject entry=resources.optJSONObject(keys.next());if(entry!=null&&!entry.optBoolean("isDeleted")&&entry.optString("name").toLowerCase(java.util.Locale.ROOT).contains("сосредоточ")){exists=true;break;}}if(!exists){JSONObject focus=new JSONObject();focus.put("name","Очки сосредоточенности");focus.put("current",oldLevel+1);focus.put("max",oldLevel+1);focus.put("notes","Восстанавливаются после Короткого или Долгого отдыха.");resources.put("grimoire-monk-focus",focus);}if(oldLevel==1)addLevelResource(updatedSheet,"grimoire-monk-metabolism","Феноменальный метаболизм",1,"Восстанавливается после Долгого отдыха.");}
                if(clsName.equals("Варвар")){
                    int oldProficiency=CharacterRules.proficiency(oldLevel),newProficiency=CharacterRules.proficiency(oldLevel+1);if(updatedSheet.has("proficiency")&&updatedSheet.optInt("proficiency",-1)==oldProficiency)updatedSheet.put("proficiency",newProficiency);
                    JSONObject resources=updatedSheet.optJSONObject("resources");if(resources!=null){java.util.Iterator<String> keys=resources.keys();while(keys.hasNext()){JSONObject entry=resources.optJSONObject(keys.next());if(entry==null||entry.optBoolean("isDeleted"))continue;String name=entry.optString("name");if(name.equalsIgnoreCase("Кости воина богов")&&entry.optInt("max",-1)==BarbarianProgression.zealotDice(oldLevel)){int limit=BarbarianProgression.zealotDice(oldLevel+1);entry.put("current",LevelProgression.remaining(entry.optInt("current",entry.optInt("max")),entry.optInt("max"),limit)).put("max",limit);}}}
                    if(chosenSubclass!=null&&"Путь фанатика".equals(chosenSubclass.optString("name")))addLevelResource(updatedSheet,"grimoire-zealot-dice","Кости воина богов",4,"Запас к12 для лечения; восстанавливается после Долгого отдыха.");
                    String subclass=updated.optString("subclass");if(oldLevel==13&&"Путь берсерка".equals(subclass))addLevelResource(updatedSheet,"grimoire-berserker-presence","Пугающее присутствие",1,"Восстанавливается после Долгого отдыха или за использование Ярости.");if(oldLevel==9&&"Путь фанатика".equals(subclass))addLevelResource(updatedSheet,"grimoire-zealot-presence","Фанатичное присутствие",1,"Восстанавливается после Долгого отдыха или за использование Ярости.");if(oldLevel==13&&"Путь фанатика".equals(subclass))addLevelResource(updatedSheet,"grimoire-zealot-gods","Ярость богов",1,"Восстанавливается после Долгого отдыха.");if(oldLevel==14)addLevelResource(updatedSheet,"grimoire-barbarian-persistent-rage","Восстановление Ярости при инициативе",1,"Восстанавливается после Долгого отдыха.");
                }
                if(wizardLevel){JSONObject savedSkills=updatedSheet.optJSONObject("skills"),expert=savedSkills==null?null:savedSkills.optJSONObject(wizardExpertiseKey);if(expert==null||proficiencyMultiplier(expert)!=1)throw new JSONException("expertise changed");JSONArray savedSpells=updated.optJSONArray("spells");if(savedSpells==null)throw new JSONException("spellbook missing");for(String name:wizardNewBook){JSONObject item=new JSONObject();item.put("title",name);item.put("catalogName",name);item.put("source","class-level-2024");item.put("list",wizardNewPrepared.contains(name)?"prepared":"book");savedSpells.put(item);}for(String name:wizardNewPrepared)if(!wizardNewBook.contains(name)){boolean found=false;for(int i=0;i<savedSpells.length();i++){JSONObject item=savedSpells.optJSONObject(i);if(item!=null&&name.equalsIgnoreCase(item.optString("catalogName",item.optString("title")))&&"book".equals(item.optString("list"))){item.put("list","prepared");found=true;break;}}if(!found)throw new JSONException("prepared spell missing");}}
                if(extraPreparedLevel){JSONArray savedSpells=updated.optJSONArray("spells");if(savedSpells==null){savedSpells=new JSONArray();updated.put("spells",savedSpells);}for(String name:extraPrepared){JSONObject item=new JSONObject();item.put("title",name);item.put("catalogName",name);item.put("source","class-level-2024");savedSpells.put(item);}}
                LevelProgression.apply(updatedSheet,StartingFeatures.find(guideClasses,clsName),oldLevel,oldLevel+1);
                levelSpellSlotChanges(updatedSheet,classData,oldLevel,true);
                if(newVision>=0)updatedVitals.put("darkvision",newVision-60);
                updateHeroHp(updated,classData,oldLevel,hpRoll);
                updated.put("highestSheetLevel",oldLevel+1);characters.put(index,updated);current=updated;save();confirm.dismiss();dialog.dismiss();sheetPage=2;sheet();
            }catch(JSONException ex){showInfo("Ошибка","Изменения не сохранены. Попробуйте ещё раз.");}},true));space(preview,6);preview.addView(button("Назад",confirm::dismiss,false));showDialog(confirm);
        },true));space(content,6);content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);
    }

    private void renderProfilePage(){JSONObject notes=characterSection("notes");LinearLayout box=card(body);String path=current.optString("image");if(!path.isEmpty()){ImageView image=new ImageView(this);image.setImageURI(Uri.fromFile(new File(path)));image.setScaleType(ImageView.ScaleType.CENTER_CROP);box.addView(image,new LinearLayout.LayoutParams(-1,dp(160)));space(box,10);}for(String[] f:new String[][]{{"name","Имя"},{"species","Раса"},{"subspecies","Подвид"},{"class","Класс"},{"subclass","Подкласс"},{"background","Предыстория"}}){String key=f[0],label=f[1],v=current.optString(key);editableHeading(box,label.toUpperCase(java.util.Locale.ROOT),()->{
            if(!key.equals("species")&&!key.equals("class")){editTextEntry(current,key,label,false);return;}
            boolean isClass=key.equals("class");
            JSONArray rows=isClass?classTiles():folkCatalog();
            chooseTile(rows,isClass,v,index->{
                try{
                    current.put(key,rows.getJSONObject(index).getString("name"));
                    save();redrawSheetKeepingScroll();
                }catch(JSONException ignored){}
            },()->editTextEntry(current,key,label,false));
        });
            int bg="background".equals(key)?java.util.Arrays.asList(backgrounds).indexOf(v):-1;
            if(bg>=0){
                TextView detail=button(v,()->backgroundDetails(bg,null,null),false);
                sealOption(detail,v,false);infoRow(box,detail,v,()->backgroundDetails(bg,null,null));
            }else box.addView(text(v.isEmpty()?"Не указано":v,14,TEXT,false));
            space(box,4);
        }editableHeading(box,"УРОВЕНЬ",()->editHeroLevel(false));box.addView(text(String.valueOf(current.optInt("level",1)),14,TEXT,false));space(box,6);final TextView[] levelButton={null};levelButton[0]=button("Повысить уровень",()->beginLevelUp(levelButton[0]),false);box.addView(levelButton[0]);if(current.optString("subclass").equals("Круг земли")){space(box,8);box.addView(button(current.optString("land").isEmpty()?"Выбрать тип земли":"Тип земли: "+current.optString("land")+" ▾",this::chooseLand,false));}String[] keys={"personality","ideals","flaws","bonds","quests","background","appearance","notes-1","notes-2","notes-3"},labels={"Характер","Идеалы","Слабости","Привязанности","Цели","Предыстория: история","Внешность","Заметка 1","Заметка 2","Заметка 3"};for(int i=0;i<keys.length;i++){String key=keys[i],label=labels[i],value=notes.optString(key);space(box,6);editableHeading(box,label.toUpperCase(java.util.Locale.ROOT),()->editTextEntry(notes,key,label,true));box.addView(text(value.isEmpty()?"Не указано":value,14,TEXT,false));}}
    private void itemColumn(LinearLayout col,String title,String key){ LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);TextView label=text(title,11,GOLD,true);header.addView(label,new LinearLayout.LayoutParams(0,-2,1));TextView add=text("+",19,GOLD,true);add.setGravity(Gravity.CENTER);add.setBackground(shape(PANEL,5));add.setContentDescription(key.equals("spells")?"Открыть каталог заклинаний":"Добавить особенность");pressAnimation(add);add.setOnClickListener(v->{if(key.equals("spells"))goTab(1);else addItem(key);});header.addView(add,new LinearLayout.LayoutParams(dp(32),dp(32)));col.addView(header);space(col,9); JSONArray arr=current.optJSONArray(key); if(arr==null){arr=new JSONArray();try{current.put(key,arr);}catch(Exception ignored){}} final JSONArray items=arr; JSONArray granted=key.equals("spells")?subclassSpells(current.optString("subclass")+(current.optString("subclass").equals("Круг земли")&&!current.optString("land").isEmpty()?": "+current.optString("land"):""),current.optInt("level")):new JSONArray();if(items.length()==0&&granted.length()==0){TextView empty=text("Пока пусто",13,MUTED,false);empty.setPadding(0,dp(8),0,dp(12));col.addView(empty);} if(granted.length()>0){loadSpells();col.addView(text("ОТ ПОДКЛАССА",10,GOLD,true));space(col,6);for(int i=0;i<granted.length();i++){JSONObject grant=granted.optJSONObject(i);String spellName=grant.optString("name");JSONObject spell=findSpell(spellName);TextView b=button(spellName,()->{if(spell!=null)spellDetail(spell);else showInfo(spellName,"Описание этого заклинания пока не найдено в справочнике.");},false);b.setContentDescription(spellName+" — заклинание подкласса"+(current.optString("subclass").equalsIgnoreCase("Путь дикого сердца")?", только ритуал":""));col.addView(b);space(col,7);}if(current.optString("subclass").equalsIgnoreCase("Путь дикого сердца")){col.addView(text("Только ритуалы · Мудрость",11,MUTED,false));space(col,7);}else if(current.optString("subclass").equals("Круг звёзд")){col.addView(text("Пока у вас есть звёздная карта",11,MUTED,false));space(col,7);}else if(current.optString("subclass").equals("Круг земли")){col.addView(text("Тип земли: "+current.optString("land")+" · выбирается после отдыха",11,MUTED,false));space(col,7);}} for(int i=0;i<items.length();i++){JSONObject item=items.optJSONObject(i);if(item==null)continue;final int index=i;if(key.equals("features")){TextView b=button(item.optString("title")+"  ⓘ",()->{},false);b.setOnClickListener(v->featurePopup(b,item,items,index));col.addView(b);space(col,7);}else{String name=item.optString("catalogName",item.optString("title"));if(grantedSpell(name))continue;TextView b=button(item.optString("title")+(item.optBoolean("unresolved")?"  ?":""),()->{if(item.optBoolean("unresolved")){resolveImportedSpell(item);return;}loadSpells();JSONObject spell=findSpell(name);if(spell!=null)spellDetail(spell);else showItem(item,items,index);},false);col.addView(b);space(col,7);}} }
    private void showItem(JSONObject item,JSONArray items,int index){LinearLayout content=column(); ScrollView scroll=new ScrollView(this); TextView description=text("",15,TEXT,false); description.setText(markdown(item.optString("description")));linkTerms(description,ReferenceBook.cardKey(item)); scroll.addView(description); content.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(280),Math.max(dp(60),dp(item.optString("description").length()/30*24+40))))); space(content,12); Dialog dialog=panelDialog(item.optString("title"),content); content.addView(button("Закрыть",dialog::dismiss,true)); space(content,8); content.addView(button("Удалить",()->{dialog.dismiss();items.remove(index);save();sheet();},false)); showCard(dialog,item); }
    private void addItem(String key){ LinearLayout form=column(); EditText title=field(form,"Название","Например, Огненный шар"); EditText description=inputField(); description.setTextColor(TEXT); description.setHintTextColor(MUTED); description.setHint("Описание"); description.setTextSize(15); description.setMinLines(3); description.setGravity(Gravity.TOP); description.setPadding(dp(12),spacing(10),dp(12),spacing(10)); description.setBackground(shape(HEADER,6)); form.addView(description,new LinearLayout.LayoutParams(-1,dp(100))); space(form,12); Dialog dialog=panelDialog(key.equals("spells")?"Новое заклинание":"Новая особенность",form); form.addView(button("Добавить",()->{if(title.getText().toString().trim().isEmpty()||description.getText().toString().trim().isEmpty()){showInfo("Заполните поля","Введите название и описание.");return;} try{JSONObject item=new JSONObject();item.put("title",title.getText().toString().trim());item.put("description",description.getText().toString().trim());current.getJSONArray(key).put(item);save();dialog.dismiss();sheet();}catch(Exception e){showInfo("Ошибка","Не удалось сохранить запись.");}},true)); space(form,8); form.addView(button("Отмена",dialog::dismiss,false)); showDialog(dialog); }
    private TextView searchClear(EditText search,int color){TextView clear=text("×",24,color,false);clear.setGravity(Gravity.CENTER);clear.setContentDescription("Очистить поиск");clear.setVisibility(search.length()==0?View.GONE:View.VISIBLE);clear.setOnClickListener(v->search.setText(""));search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){clear.setVisibility(s.length()==0?View.GONE:View.VISIBLE);}public void afterTextChanged(android.text.Editable e){}});return clear;}
    private GuideEffects guideProjection;
    private JSONObject guideOwner;

    private GuideEffects effects(){
        int level=current==null?1:Math.max(1,current.optInt("level",1));
        if(guideProjection!=null&&guideOwner==current&&guideProjection.level==level)return guideProjection;
        guideProjection=projectEffects(level,null);
        guideOwner=current;
        return guideProjection;
    }

    private GuideEffects projectEffects(int level,JSONObject excluded){
        return projectEffects(current,level,excluded);
    }
    private GuideEffects projectEffects(JSONObject current,int level,JSONObject excluded){
        GuideEffects result=new GuideEffects(level);
        JSONArray list=current==null?null:current.optJSONArray("features");
        for(int i=0;list!=null&&i<list.length();i++){
            JSONObject row=list.optJSONObject(i);
            if(row==null||row==excluded||row.optBoolean("isDeleted")||!"guide-2024".equals(row.optString("source")))continue;
            String[] id=row.optString("guideId").split("/");
            if(id.length!=4||row.optInt("level")>level)continue;
            String source=id[1],title=id[2];
            java.util.List<String> values=new java.util.ArrayList<>();
            JSONArray stored=row.optJSONArray("guideValues");
            if(stored!=null){
                for(int j=0;j<stored.length();j++)values.add(stored.optString(j));
            }else if(!row.optString("guideChoice").isEmpty()){
                // Older versions saved only the display label.
                java.util.Collections.addAll(values,row.optString("guideChoice").split(", "));
            }
            if("Черты".equals(id[0]))result.applyFeat(title,values,i);
            else result.apply(title,values,i);
            if("Мистический ловкач".equals(source)&&"Сотворение заклинаний".equals(title))
                result.spell(title,"Волшебная рука");
            if(GuideEffects.tableGrant(title)){
                if("Круг земли".equals(source)){
                    boolean own=source.equals(current.optString("subclass"));
                    result.landOverride=own;
                    String terrain=own?current.optString("land"):"";
                    if(terrain.isEmpty()&&!values.isEmpty())terrain=values.get(0);
                    source+=": "+terrain;
                }
                JSONArray table=subclassSpells(source,Math.min(20,level));
                for(int j=0;j<table.length();j++)result.spell(title,table.optJSONObject(j).optString("name"));
            }
            JSONArray extra=row.optJSONArray("guideSpells");
            if(extra!=null)for(int j=0;j<extra.length();j++)result.spell(title,extra.optString(j));
        }
        if(current!=null){
            String subclass=current.optString("subclass");
            if("Круг земли".equals(subclass)&&!current.optString("land").isEmpty())subclass+=": "+current.optString("land");
            if(!subclass.isEmpty()&&!result.landOverride){
                JSONArray grants=subclassSpells(subclass,Math.min(20,level));
                for(int j=0;j<grants.length();j++)result.subclassSpells.add(grants.optJSONObject(j).optString("name"));
            }
        }
        JSONObject baseSheet=current==null?null:current.optJSONObject("sheet");
        JSONObject baseSkills=baseSheet==null?null:baseSheet.optJSONObject("skills");
        java.util.Map<String,Integer> baseRanks=new java.util.HashMap<>();
        if(baseSkills!=null)for(String key:GuideEffects.SKILLS)
            baseRanks.put(key,proficiencyMultiplier(baseSkills.optJSONObject(key)));
        result.resolveUpgrades(baseRanks);
        return result;
    }

    private JSONObject effectiveAbilities(){
        JSONObject raw=characterSection("abilities");
        GuideEffects mods=effects();
        if(mods.increases.isEmpty())return raw;
        JSONObject adjusted=new JSONObject();
        try{
            for(String key:GuideEffects.STATS)if(raw.has(key))
                adjusted.put(key,mods.score(key,raw.optInt(key)));
        }catch(JSONException impossible){throw new IllegalStateException(impossible);}
        return adjusted;
    }

    private int effectiveSkill(String key,JSONObject skill){
        return Math.max(proficiencyMultiplier(skill),effects().skills.getOrDefault(key,0));
    }

    private boolean guideWeaponTraining(JSONObject catalog){
        String category=catalog.optString("category").toLowerCase(java.util.Locale.ROOT);
        return category.contains("воинск")&&effects().training.contains("weapon-martial");
    }

    private JSONArray guideChoices(JSONObject source,JSONObject feature,int at){
        JSONArray normal=feature.optJSONArray("choices");
        String title=feature.optString("title");
        try{
            if("Искусное владение оружием".equals(title)){
                JSONArray weapons=barbarianMasteryWeapons(),options=new JSONArray();
                String cls=source.optString("name");
                int count="Воин".equals(cls)?3+(at>=4?1:0)+(at>=10?1:0)+(at>=16?1:0):
                        "Варвар".equals(cls)?BarbarianProgression.weaponMasteries(at):2;
                for(int i=0;i<weapons.length();i++){
                    JSONObject weapon=weapons.optJSONObject(i);
                    if("Плут".equals(cls)&&weapon.optString("category").startsWith("Воинское")
                            &&!weapon.toString().contains("Фехтовальное")&&!weapon.toString().contains("Лёгкое"))continue;
                    options.put(weapon.optString("name"));
                }
                return new JSONArray().put(new JSONObject().put("label","Виды оружия").put("count",count).put("options",options));
            }
            if("Таинственные воззвания".equals(title)&&at>1){
                java.util.Map<String,String> options=InvocationCatalog.available(source.optString("details"),at);
                int count=creationData("character_classes_2024.json","Колдун").getJSONArray("levels").getJSONObject(at-1).getInt("invocations");
                return new JSONArray().put(new JSONObject().put("label","Воззвания").put("count",count)
                    .put("options",new JSONArray(options.keySet())).put("notes",new JSONObject(options)));
            }
            if("Таинственные воззвания".equals(title)&&at==1){
                JSONArray options=new JSONArray(),invocations=readAsset("warlock_invocations_2024.json");
                for(int i=0;i<invocations.length();i++)options.put(invocations.getJSONObject(i).getString("name"));
                return new JSONArray().put(new JSONObject().put("label","Воззвание").put("options",options));
            }
            if("Гитъянки".equals(title)){
                JSONArray options=new JSONArray(java.util.Arrays.asList(GuideEffects.LABELS));
                for(String tool:new String[]{"Воровские инструменты","Набор травника","Инструменты кузнеца","Инструменты картографа","Инструменты плотника","Инструменты алхимика","Набор для грима","Инструменты повара","Набор отравителя"})options.put(tool);
                JSONArray copy=new JSONArray(normal.toString());
                copy.getJSONObject(0).put("options",options);
                return copy;
            }
            if("Ученик войны".equals(title)){
                JSONArray copy=new JSONArray(normal.toString());
                copy.optJSONObject(1).put("options",new JSONArray(java.util.Arrays.asList("Акробатика","Уход за животными","Атлетика","История","Проницательность","Запугивание","Восприятие","Убеждение","Выживание")));
                return copy;
            }
            if("Увеличение характеристик".equals(title)||"Эпический дар".equals(title)){
                JSONArray groups=new JSONArray();
                int count="Эпический дар".equals(title)?1:2;
                for(int i=1;i<=count;i++)groups.put(new JSONObject()
                    .put("label",count==1?"Бонус дара +1":"Бонус +1 · "+i+" из 2")
                    .put("options",new JSONArray(java.util.Arrays.asList(GuideEffects.NAMES))));
                if(count==1)groups.put(new JSONObject().put("label","Название дара"));
                return groups;
            }
            if("Железный разум".equals(title)&&
                (effects().saves.contains("wis")||proficiencyMultiplier(characterSection("saves").optJSONObject("wis"))>0))
                return new JSONArray().put(new JSONObject().put("label","Дополнительный спасбросок")
                    .put("options",new JSONArray().put("Интеллект").put("Харизма")));
            if("Заклинания Круга земли".equals(title))
                return new JSONArray().put(new JSONObject().put("label","Местность").put("options",
                        new JSONArray().put("Засушливая").put("Полярная").put("Умеренная").put("Тропическая")));
            if("Сотворение заклинаний".equals(title)||"Магия договора".equals(title)){
                JSONArray groups=new JSONArray();
                String name=source.optString("name");
                boolean trickster="Мистический ловкач".equals(name);
                if(trickster||"Мистический рыцарь".equals(name)){
                    groups.put(spellGroup("Заговоры","wizard",0,0,trickster?2:3));
                    groups.put(spellGroup("Заклинания 1-го уровня","wizard",1,1,3));
                }else{
                    JSONArray classes=readAsset("character_classes_2024.json");
                    for(int i=0;i<classes.length();i++){
                        JSONObject c=classes.optJSONObject(i);
                        if(!name.equals(c.optString("name")))continue;
                        JSONObject first=c.optJSONArray("levels").optJSONObject(0);
                        if(first.optInt("cantrips")>0)groups.put(spellGroup("Заговоры",c.optString("id"),0,0,first.optInt("cantrips")));
                        groups.put(spellGroup("Стартовые заклинания",c.optString("id"),1,1,first.optInt("prepared",2)));
                    }
                }
                return groups;
            }
            if("Магические открытия".equals(title))return new JSONArray().put(spellGroup("Заклинания","wizard,cleric,druid",0,Math.min(9,(at+1)/2),2));
            if("Фирменные заклинания".equals(title))return new JSONArray()
                .put(spellGroup("Заклинания 3-го уровня","wizard",3,3,2));
            if("Мастерство заклинателя".equals(title))return new JSONArray()
                .put(spellGroup("1-й уровень","wizard",1,1,1)).put(spellGroup("2-й уровень","wizard",2,2,1));
            if(title.startsWith("Специалист школы ")){
                String school=title.endsWith("Воплощения")?"evocation":title.endsWith("Иллюзии")?"illusion":title.endsWith("Ограждения")?"abjuration":"divination";
                return new JSONArray().put(spellGroup("Заклинания школы","wizard",1,2,2).put("school",school));
            }
        }catch(JSONException impossible){throw new IllegalStateException(impossible);}
        return normal;
    }

    private JSONObject spellGroup(String label,String classes,int min,int max,int count)throws JSONException{
        return new JSONObject().put("label",label).put("spellClasses",classes).put("min",min).put("max",max).put("count",count);
    }

    private java.util.List<JSONObject> guideSpellPool(JSONObject group,String source,String title){
        loadSpells();
        java.util.List<JSONObject> pool=new java.util.ArrayList<>();
        java.util.List<String> classes=java.util.Arrays.asList(group.optString("spellClasses").split(","));
        for(int i=0;i<spellData.length();i++){
            JSONObject spell=spellData.optJSONObject(i);
            int level=spell.optInt("level");
            if(level<group.optInt("min")||level>group.optInt("max"))continue;
            if(classes.contains("*")){
                String school=spell.optString("school");
                if("Затронутый тенью".equals(title)&&!("illusion".equals(school)||"necromancy".equals(school)))continue;
                if("Затронутый феями".equals(title)&&!("divination".equals(school)||"enchantment".equals(school)))continue;
                if("Ритуальный заклинатель".equals(title)&&!guideKey(spell.optString("casting")).contains("ритуал"))continue;
                pool.add(spell);
                continue;
            }
            if(group.has("school")&&!group.optString("school").equals(spell.optString("school")))continue;
            if("Мистический ловкач".equals(source)&&"Волшебная рука".equals(spell.optString("name")))continue;
            if("Мастерство заклинателя".equals(title)&&!spell.optString("casting").startsWith("Действие"))continue;
            JSONArray available=spell.optJSONArray("classes");
            for(int j=0;available!=null&&j<available.length();j++)
                if(classes.contains(available.optString(j))){pool.add(spell);break;}
        }
        return pool;
    }

    // Guide entries are templates. Only the detached sheet entry is editable.
    private final java.util.List<Runnable> guideButtons=new java.util.ArrayList<>();

    private JSONObject existingGuideFeature(String id,String title,String category,JSONArray siblings){
        JSONArray list=current.optJSONArray("features");
        if(list==null)return null;
        String key=guideKey(title);
        for(int i=0;i<list.length();i++){
            JSONObject old=list.optJSONObject(i);
            if(old==null||old.optBoolean("isDeleted"))continue;
            if("Черты".equals(category)&&matchesFeat(old,key))return old;
            if(old.has("guideId")){
                if(id.equals(old.optString("guideId"))||id.equals(old.optString("advancementId")))return old;
                continue;
            }
            String name=guideKey(old.optString("title"));
            if("level-up-2024".equals(old.optString("source"))&&title.equals("Увеличение характеристик")&&old.optInt("level",4)!=Integer.parseInt(id.substring(id.lastIndexOf('/')+1)))continue;
            if(name.equals(key)||name.startsWith(key+":"))return old;
            if("Раса".equals(category))for(int j=0;j<siblings.length();j++){
                JSONObject part=siblings.optJSONObject(j);
                if(title.equals(part.optString("parentTitle"))&&name.equals(guideKey(part.optString("title"))))return old;
            }
        }
        return null;
    }

    private void guideFeature(LinearLayout box,JSONObject source,JSONObject original,String category){
        guideParagraph(box,original.optString("description"),ReferenceBook.cardKey(original));
        if(current==null||original.optBoolean("subclassLink"))return;
        if(source.optBoolean("selectOne")&&source.optString("name").equals(current.optString("species"))
                &&!current.optString("subspecies").isEmpty()&&!current.optString("subspecies").equals(original.optString("title")))return;
        JSONArray siblings=source.optJSONArray("features");
        JSONObject base=original;
        for(int i=0;i<siblings.length();i++){
            JSONObject f=siblings.optJSONObject(i);
            if(f.optString("title").equals(original.optString("parentTitle")))base=f;
        }
        final JSONObject feature=base;
        String title=feature.optString("title");
        int level=feature.optInt("level");
        String id=StartingFeatures.id(source,feature,category);
        TextView add=button("",()->{},true);
        TextView change=button("Изменить выбор",()->{
            JSONObject saved=existingGuideFeature(id,title,category,siblings);
            if(saved!=null&&id.equals(saved.optString("guideId")))
                {if(saved.optBoolean("starterSpellList")){mySpells=true;goTab(1);}else chooseGuideFeature(source,feature,original,id,category,saved);}
        },false);
        Runnable refresh=()->{
            JSONObject found=existingGuideFeature(id,title,category,siblings);
            boolean saved=found!=null;
            String restriction="";
            if("Черты".equals(category)&&!saved){
                armorProficiencies();
                restriction=FeatRequirements.from(current,effects(),null).missing(level,feature.optString("description"));
            }
            boolean locked=!restriction.isEmpty()||!saved&&level>current.optInt("level",1);
            String value=saved?found.optString("guideChoice"):"";
            String caption=saved?"✓  В листе"+(value.isEmpty()?"":" · "+value):
                    (feature.has("choices")?"Выбрать и добавить":"＋  Добавить в особенности");
            add.setText(!restriction.isEmpty()?restriction:locked?"Доступно с "+level+"-го уровня":saved&&"Черты".equals(category)?"✓  Уже добавлено":caption);
            add.setBackground(shape(saved?HEADER:PRIMARY,7));
            add.setTextColor(saved?GOLD:TEXT);
            add.setEnabled(!saved&&!locked);
            add.setAlpha(locked?.55f:1f);
            boolean editable=!locked&&saved&&canSelectFeature(source,feature,found)&&id.equals(found.optString("guideId"));
            change.setVisibility(editable?View.VISIBLE:View.GONE);
            if(editable)change.setText(found.optBoolean("starterSpellList")?"Открыть мои заклинания":value.isEmpty()?"Дополнить выбор":"Изменить выбор · "+value);
        };
        guideButtons.add(refresh);
        refresh.run();
        add.setOnClickListener(v->{
            if(existingGuideFeature(id,title,category,siblings)!=null)return;
            if("Черты".equals(category)&&!FeatRequirements.from(current,effects(),null).missing(level,feature.optString("description")).isEmpty())return;
            chooseGuideFeature(source,feature,original,id,category,null);
        });
        box.addView(add);
        box.addView(change);
    }

    private final class GuideExtras {
        final LinearLayout box=column();
        final java.util.LinkedHashSet<String> cantrips=new java.util.LinkedHashSet<>();
        final java.util.LinkedHashSet<String> firstLevel=new java.util.LinkedHashSet<>();
        final java.util.LinkedHashSet<String> skills=new java.util.LinkedHashSet<>();
        JSONArray restoredSkills;
        int count,firstCount,skillCount;
        boolean complete(){
            return cantrips.size()==count&&firstLevel.size()==firstCount&&skills.size()==skillCount;
        }
        void show(String option,Runnable changed){show(option,changed,null);}
        void show(String option,Runnable changed,JSONArray known){
            box.removeAllViews();
            cantrips.clear();firstLevel.clear();skills.clear();
            count=firstCount=skillCount=0;
            String cls;
            switch(option){
                case "Волхв":cls="druid";count=1;break;
                case "Чудотворец":cls="cleric";count=1;break;
                case "Друидический воин":cls="druid";count=2;break;
                case "Благословенный воин":cls="cleric";count=2;break;
                case "Посвящённый в магию (Жрец)":cls="cleric";count=2;firstCount=1;break;
                case "Посвящённый в магию (Друид)":cls="druid";count=2;firstCount=1;break;
                case "Посвящённый в магию (Волшебник)":cls="wizard";count=2;firstCount=1;break;
                case "Одарённый":
                    skillCount=3;
                    java.util.List<String> previousTools=new java.util.ArrayList<>();
                    for(String pick:jsonStrings(restoredSkills)){
                        if(java.util.Arrays.asList(GuideEffects.LABELS).contains(pick))skills.add(pick);
                        if(pick.startsWith("Инструмент · "))previousTools.add(pick.substring("Инструмент · ".length()));
                    }
                    restoredSkills=null;
                    box.addView(text("Три навыка или инструмента",13,GOLD,true));
                    for(String name:GuideEffects.LABELS){
                        TextView tile=button(name,()->{},skills.contains(name));
                        tile.setOnClickListener(v->{
                            if(!skills.remove(name)&&skills.size()<skillCount)skills.add(name);
                            tile.setBackground(shape(skills.contains(name)?PRIMARY:HEADER,7));
                            changed.run();
                        });
                        box.addView(tile);space(box,4);
                    }
                    EditText tools=field(box,"Инструменты через запятую","Например, набор травника");
                    tools.addTextChangedListener(new android.text.TextWatcher(){
                        public void beforeTextChanged(CharSequence s,int a,int b,int c){}
                        public void afterTextChanged(android.text.Editable e){}
                        public void onTextChanged(CharSequence s,int a,int b,int c){
                            skills.removeIf(x->x.startsWith("Инструмент · "));
                            for(String tool:s.toString().split(","))if(!tool.trim().isEmpty())skills.add("Инструмент · "+tool.trim());
                            changed.run();
                        }
                    });
                    if(!previousTools.isEmpty())tools.setText(android.text.TextUtils.join(", ",previousTools));
                    return;
                default:return;
            }
            try{
                if(known!=null){
                    loadSpells();
                    for(int i=0;i<spellData.length();i++){
                        JSONObject sp=spellData.optJSONObject(i);
                        for(int j=0;j<known.length();j++)if(sp.optString("name").equals(known.optString(j)))
                            (sp.optInt("level")==0?cantrips:firstLevel).add(sp.optString("name"));
                    }
                }
                creationSpellPicker(box,"Заговоры",guideSpellPool(spellGroup("",cls,0,0,count),"",""),()->count,cantrips,null,changed);
                if(firstCount>0)creationSpellPicker(box,"Заклинание 1-го уровня",guideSpellPool(spellGroup("",cls,1,1,1),"",""),()->1,firstLevel,null,changed);
            }catch(JSONException impossible){throw new IllegalStateException(impossible);}
        }
    }

    private JSONArray featChoices(JSONObject feature){
        JSONArray template=feature.optJSONArray("choices");
        if(template==null)return null;
        try{
            JSONArray copy=new JSONArray(template.toString());
            for(int i=0;i<copy.length();i++){
                JSONObject group=copy.optJSONObject(i);
                if(group.optBoolean("skills"))group.put("options",new JSONArray(java.util.Arrays.asList(GuideEffects.LABELS)));
                if(group.has("spellClasses")&&"Ритуальный заклинатель".equals(feature.optString("title"))){
                    int level=Math.max(4,current.optInt("level",1));
                    int prof=current.optJSONObject("sheet")==null?0:current.optJSONObject("sheet").optInt("proficiency");
                    group.put("count",Math.max(2,Math.min(6,prof>0?prof:CharacterRules.proficiency(level))));
                }
            }
            return copy;
        }catch(JSONException e){throw new IllegalStateException(e);}
    }

    private void chooseGuideFeature(JSONObject source,JSONObject feature,JSONObject original,String id,String category,JSONObject editing){
        chooseGuideFeature(source,feature,original,id,category,editing,current,null);
    }

    private void chooseGuideFeature(JSONObject source,JSONObject feature,JSONObject original,String id,String category,JSONObject editing,JSONObject hero,Runnable staged){
        chooseGuideFeature(source,feature,original,id,category,editing,hero,null,staged);
    }

    private void chooseGuideFeature(JSONObject source,JSONObject feature,JSONObject original,String id,String category,JSONObject editing,JSONObject hero,AdvanceSpells magic,Runnable staged){
        JSONObject owner=current;
        int target=hero.optInt("level",1);
        String title=feature.optString("title");
        int level=feature.optInt("level");
        LinearLayout content=column(),form=column();
        ScrollView scroll=new ScrollView(this){
            @Override protected void onMeasure(int widthSpec,int heightSpec){
                int max=Math.min(dp(315),getResources().getDisplayMetrics().heightPixels/3);
                if(View.MeasureSpec.getMode(heightSpec)!=View.MeasureSpec.UNSPECIFIED)
                    max=Math.min(max,View.MeasureSpec.getSize(heightSpec));
                super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(max,View.MeasureSpec.AT_MOST));
            }
        };
        scroll.addView(form);
        boolean feat="Черты".equals(category);
        JSONArray groups=feat?featChoices(feature):guideChoices(source,feature,target);
        if("Таинственные воззвания".equals(title)&&target>1){
            java.util.Map<String,String> variants=InvocationCatalog.variants(
                    InvocationCatalog.available(source.optString("details"),target),warlockCantrips(hero,magic));
            JSONObject group=groups.optJSONObject(0);
            try{
                group.put("options",new JSONArray(variants.keySet())).put("notes",new JSONObject(variants));
            }catch(JSONException impossible){throw new IllegalStateException(impossible);}
            form.addView(text("Для повторяемых воззваний показаны только подходящие известные заговоры. Для повтора выберите другой заговор.",12,MUTED,false));
        }
        JSONArray previous=editing==null?null:editing.optJSONArray("guideValues");
        JSONObject excluded=editing;
        if(staged!=null&&editing!=null){
            JSONArray list=hero.optJSONArray("features");
            for(int i=0;list!=null&&i<list.length();i++){
                JSONObject row=list.optJSONObject(i);
                if(row!=null&&id.equals(row.optString("advancementId")))excluded=row;
            }
        }
        GuideEffects other=staged!=null?projectEffects(hero,target,excluded):editing==null?effects():projectEffects(target,editing);

        Dialog dialog=panelDialog(title,content);
        content.addView(text(hero.optString("name")+"   ·   "+source.optString("name")+
                (level>0?"   ·   "+level+" ур.":""),14,GOLD,true));
        space(content,8);
        content.addView(text("Избранный враг".equals(title)?"Тип врага сохраняется как заметка. Метка охотника всегда подготовлена.":feat?"Проверьте требования черты. Условные эффекты применяются вручную.":"Бонусы и заклинания действуют, пока особенность есть в листе. Ручные значения сохранятся.",13,MUTED,false));
        if(level>hero.optInt("level")&&hero.optInt("level")>0)
            content.addView(text("Бонусы начнут действовать с уровня "+level+".",13,GOLD,true));
        java.util.List<java.util.LinkedHashSet<String>> picks=new java.util.ArrayList<>();
        java.util.List<EditText> inputs=new java.util.ArrayList<>();
        GuideExtras extras=new GuideExtras();TextView confirm=button(editing==null?"Добавить в лист":"Сохранить выбор",()->{},true);
        Runnable validate=()->{
            boolean ok=extras.complete();
            for(int i=0;i<picks.size();i++){
                EditText input=inputs.get(i);
                if(input!=null?input.getText().toString().trim().isEmpty():
                        picks.get(i).size()!=groups.optJSONObject(i).optInt("count",1))ok=false;
            }
            confirm.setEnabled(ok);
            confirm.setAlpha(ok?1f:.45f);
        };
        if(groups!=null){
            space(content,8);
            content.addView(scroll,new LinearLayout.LayoutParams(-1,-2));
            int offset=0;
            for(int i=0;i<groups.length();i++){
                JSONObject g=groups.optJSONObject(i);
                int count=g.optInt("count",1);
                int startIndex=offset;offset+=count;
                String label=g.optString("label");
                java.util.LinkedHashSet<String> selected=new java.util.LinkedHashSet<>();
                picks.add(selected);
                JSONArray options=g.optJSONArray("options");
                if(previous!=null&&options!=null){
                    for(int j=0;j<count;j++){
                        String old=previous.optString(startIndex+j);
                        for(int k=0;k<options.length();k++)if(options.optString(k).equals(old))selected.add(old);
                    }
                }
                if(g.has("spellClasses")){
                    inputs.add(null);
                    java.util.List<JSONObject> pool=guideSpellPool(g,source.optString("name"),title);
                    if(WizardBook.requiresBook(title)&&WizardBook.managed(hero)){
                        java.util.Set<String> book=WizardBook.entries(hero,magic==null?java.util.Collections.emptySet():magic.spells);
                        pool.removeIf(sp->!book.contains(sp.optString("name")));
                        if(pool.size()<count)form.addView(text("В книге недостаточно подходящих заклинаний. Добавьте их в книгу и вернитесь к выбору.",12,MUTED,false));
                    }
                    if(editing!=null){
                        JSONArray known=editing.optJSONArray(feat?"guideSpells":"guideValues");
                        for(int n=0;known!=null&&n<known.length()&&selected.size()<count;n++)
                            for(JSONObject sp:pool)if(sp.optString("name").equals(known.optString(n)))selected.add(known.optString(n));
                    }
                    creationSpellPicker(form,label,pool,()->count,selected,null,validate);
                    continue;
                }
                if(options==null){
                    EditText input=field(form,label,"Введите свой выбор");
                    inputs.add(input);
                    if(previous!=null)input.setText(previous.optString(startIndex));
                    input.addTextChangedListener(new android.text.TextWatcher(){
                        public void beforeTextChanged(CharSequence s,int a,int b,int c){}
                        public void onTextChanged(CharSequence s,int a,int b,int c){validate.run();}
                        public void afterTextChanged(android.text.Editable s){}
                    });
                    continue;
                }
                inputs.add(null);
                TextView heading=text("",13,GOLD,true);
                form.addView(heading);
                space(form,6);
                java.util.List<TextView> tiles=new java.util.ArrayList<>();
                Runnable paint=()->{
                    heading.setText(label+(count>1?"  ·  "+selected.size()+" / "+count:""));
                    for(TextView t:tiles){
                        boolean on=selected.contains(t.getText().toString());
                        t.setSelected(on);
                        t.setBackground(shape(on?PRIMARY:HEADER,7));
                        t.setAlpha(!on&&selected.size()==count&&count>1?.55f:1f);
                    }
                };
                for(int j=0;j<options.length();j++){
                    String option=options.optString(j);
                    if(original!=feature&&option.equals(original.optString("title")))selected.add(option);
                    TextView tile=button(option,()->{
                        if(!selected.remove(option)){
                            if(count==1)selected.clear();
                            if(selected.size()<count)selected.add(option);
                        }
                        paint.run();
                        if(count==1&&(groups.length()==1||feat&&title.equals("Посвящённый в магию")&&selected==picks.get(0)))extras.show(selected.isEmpty()?"":selected.iterator().next(),validate);
                        validate.run();
                    },false);
                    tiles.add(tile);
                    JSONObject hints=g.optJSONObject("notes");
                    if(hints!=null&&hints.has(option))infoRow(form,tile,option,()->showLongInfo(option,hints.optString(option)));
                    else form.addView(tile);
                    space(form,5);
                }
                paint.run();
            }
        }
        extras.restoredSkills=previous;
        if(editing!=null&&picks.size()==1&&!picks.get(0).isEmpty()){
            extras.show(picks.get(0).iterator().next(),validate,editing.optJSONArray("guideSpells"));
        }
        if(feat&&title.equals("Одарённый")){content.addView(scroll,new LinearLayout.LayoutParams(-1,-2));extras.show(title,validate);}
        form.addView(extras.box);
        validate.run();
        space(content,10);
        content.addView(confirm);
        space(content,5);
        content.addView(button("Отмена",dialog::dismiss,false));
        confirm.setOnClickListener(v->{
            JSONArray siblings=source.optJSONArray("features");
            if(current!=owner||!feat&&level>target||staged==null&&existingGuideFeature(id,title,category,siblings)!=editing){dialog.dismiss();return;}
            java.util.List<String> values=new java.util.ArrayList<>();
            for(int i=0;i<picks.size();i++){
                if(inputs.get(i)!=null)values.add(inputs.get(i).getText().toString().trim());
                else values.addAll(picks.get(i));
            }
            if("Особая сборка".equals(title)&&values.get(0).equalsIgnoreCase(values.get(1))){
                showInfo("Инструменты","Выберите два разных инструмента.");return;
            }
            values.addAll(extras.skills);
            java.util.List<String> extraSpells=new java.util.ArrayList<>(extras.cantrips);
            if(feat&&groups!=null)for(int j=0;j<groups.length();j++){
                if(groups.optJSONObject(j).has("spellClasses")){
                    extraSpells.addAll(picks.get(j));
                    values.removeAll(picks.get(j));
                }
            }
            if(feat&&title.equals("Устойчивый")){
                int n=java.util.Arrays.asList(GuideEffects.NAMES).indexOf(values.get(0));
                if(n>=0&&(other.saves.contains(GuideEffects.STATS[n])||proficiencyMultiplier(characterSection("saves").optJSONObject(GuideEffects.STATS[n]))>0)){
                    showInfo("Спасбросок","Выберите характеристику, спасброском которой ещё не владеете.");
                    return;
                }
            }
            if(feat&&(title.equals("Эксперт в навыке")||title.equals("Внимательный")||title.equals("Острый ум")||title.equals("Дар умелости"))){
                for(int j=1;j<values.size();j++){
                    int pos=java.util.Arrays.asList(GuideEffects.LABELS).indexOf(values.get(j));
                    if(pos<0)continue;
                    String key=GuideEffects.SKILLS[pos];
                    int rank=Math.max(other.skills.getOrDefault(key,0),proficiencyMultiplier(characterSection("skills").optJSONObject(key)));
                    if(title.equals("Эксперт в навыке")){
                        if(j==1&&rank!=0){showInfo("Новое владение","Выберите навык без владения.");return;}
                        if(j==2&&rank==0&&!values.get(1).equals(values.get(2))){
                            showInfo("Мастерство","Нужно владение навыком. Можно выбрать только что полученный навык.");return;
                        }
                    }
                    if(rank==2){showInfo("Мастерство","Уже есть мастерство · "+values.get(j));return;}
                }
            }
            extraSpells.addAll(extras.firstLevel);
            String choice=android.text.TextUtils.join(", ",values);
            if(!extraSpells.isEmpty())choice+=(choice.isEmpty()?"":" · ")+android.text.TextUtils.join(", ",extraSpells);
            if(title.equals("Экспертность")||title.equals("Академические знания")||title.equals("Искусный исследователь")){
                int size=title.equals("Экспертность")?2:1;
                for(int j=0;j<size;j++){
                    int index=java.util.Arrays.asList(GuideEffects.LABELS).indexOf(values.get(j));
                    if(index<0)continue;
                    String key=GuideEffects.SKILLS[index];
                    if(Math.max(other.skills.getOrDefault(key,0),proficiencyMultiplier(characterSection("skills").optJSONObject(key)))!=1){
                        showInfo("Проверьте навык",values.get(j)+" · для экспертности нужно владение без мастерства.");
                        return;
                    }
                }
            }
            if((feat&&level>=4)||title.equals("Увеличение характеристик")||title.equals("Эпический дар")){
                int cap=title.equals("Эпический дар")||feat&&level==19?30:20;
                JSONObject stats=characterSection("abilities");
                for(int j=0;j<GuideEffects.STATS.length;j++){
                    int bonus=java.util.Collections.frequency(values,GuideEffects.NAMES[j]);
                    if(bonus>0&&(!stats.has(GuideEffects.STATS[j])||other.score(GuideEffects.STATS[j],stats.optInt(GuideEffects.STATS[j]))+bonus>cap)){
                        showInfo("Проверьте выбор",GuideEffects.NAMES[j]+" должна быть указана в листе. Максимум после повышения — "+cap+".");
                        return;
                    }
                }
            }
            if("Таинственные воззвания".equals(title)){
                String missing=InvocationCatalog.missing(InvocationCatalog.available(source.optString("details"),target),values);
                if(!missing.isEmpty()){showInfo("Проверьте требования",missing);return;}
            }
            if("Метамагия".equals(title)){
                JSONArray known=hero.optJSONArray("features");
                for(int n=0;known!=null&&n<known.length();n++){
                    JSONObject prior=known.optJSONObject(n);
                    if(prior==null||prior==editing||prior.optBoolean("isDeleted")||!title.equals(prior.optString("title")))continue;
                    for(String option:jsonStrings(prior.optJSONArray("guideValues")))if(values.contains(option)){
                        showInfo("Метамагия","Уже выбрано · "+option);return;
                    }
                }
            }
            String description=feature.optString("description");
            JSONObject details=feature.optJSONObject("choiceDetails");
            if(details!=null)for(String value:values)if(details.has(value)){
                if(feature.has("sharedDescription")){
                    String common=feature.optString("sharedDescription");
                    description=details.optString(value)+(common.isEmpty()?"":"\n\n"+common);
                }else description=details.optString(value)+"\n\n"+description;
            }
            for(int i=0;i<siblings.length();i++){
                JSONObject f=siblings.optJSONObject(i);
                if(title.equals(f.optString("parentTitle"))&&(groups==null||values.contains(f.optString("title"))))
                    description+="\n\n"+f.optString("title")+". "+f.optString("description");
            }
            if(!choice.isEmpty())description="Выбрано — "+choice+"\n\n"+description;
            try{
                JSONObject record=new JSONObject();
                record.put("title",title);
                record.put("category",category);
                record.put("description",description);
                record.put("source","guide-2024");
                record.put("guideId",id);
                record.put("guideChoice",choice);
                record.put("guideValues",new JSONArray(values));
                record.put("guideSpells",new JSONArray(extraSpells));
                record.put("level",level);
                JSONArray list=hero.optJSONArray("features");
                if(list==null){list=new JSONArray();hero.put("features",list);}
                if(editing==null)list.put(record);
                else{
                    String oldText=editing.optString("description");
                    String oldPrefix="Выбрано — "+editing.optString("guideChoice")+"\n\n";
                    if(oldText.startsWith(oldPrefix))oldText=oldText.substring(oldPrefix.length());
                    editing.put("description",editing.optBoolean("customDescription")?"Выбрано — "+choice+"\n\n"+oldText:description);
                    editing.remove("needsChoice");
                    for(String key:new String[]{"guideChoice","guideValues","guideSpells"})editing.put(key,record.get(key));
                }
                if("Заклинания Круга земли".equals(title)&&"Круг земли".equals(hero.optString("subclass")))
                    hero.put("land",values.get(0));
                if("Таинственные воззвания".equals(title)&&"Колдун".equals(hero.optString("class")))
                    hero.getJSONObject("sheet").put("pactInvocation",values.get(0)).put("pactInvocations",new JSONArray(values));
                if("Искусное владение оружием".equals(title)){
                    JSONArray options=barbarianMasteryWeapons(),chosen=new JSONArray();
                    for(String name:values){
                        JSONObject w=StartingFeatures.find(options,name);
                        if(w!=null)chosen.put(new JSONObject().put("name",name).put("mastery",w.optString("mastery")));
                    }
                    hero.getJSONObject("sheet").put("weaponMasteries",chosen);
                }
                if(staged!=null){dialog.dismiss();staged.run();return;}
                save();
                dialog.dismiss();
                if(selectedTab==0)redrawSheetKeepingScroll();
                else for(Runnable refresh:guideButtons)refresh.run();
                if("Таинственные воззвания".equals(title)&&hasPactTome())editPactTome();
            }catch(JSONException error){showInfo("Ошибка","Не удалось записать особенность.");}
        });
        showDialog(dialog);
    }

    private JSONArray featData;
    private String featQuery="";

    private String featKey(String name){
        return guideKey(name).replaceFirst("^(черта|боевой стиль)\\s*[:·—]\\s*","")
                .split("[:(·\\[]",2)[0].trim();
    }

    private boolean matchesFeat(JSONObject row,String key){
        if(row.optBoolean("isDeleted"))return false;
        String name=featKey(row.optString("title"));
        if(name.equals(key))return true;
        String[] parts=row.optString("guideId").split("/");
        if(parts.length==4&&"Черты".equals(parts[0])&&featKey(parts[2]).equals(key))return true;
        if(name.equals("универсальность")||name.contains("боевой стиль")||name.equals("эпический дар")||
                name.equals("увеличение характеристик")){
            JSONArray picks=row.optJSONArray("guideValues");
            for(int j=0;picks!=null&&j<picks.length();j++)
                if(featKey(picks.optString(j)).equals(key))return true;
            return featKey(row.optString("guideChoice")).equals(key);
        }
        return false;
    }

    private void renderFeats(){
        guideButtons.clear();
        body.removeAllViews();
        if(featData==null)featData=readAsset("guide_feats.json");
        String query=guideKey(featQuery);
        int count=0;
        for(int i=0;i<featData.length();i++){
            JSONObject group=featData.optJSONObject(i);
            JSONArray list=group.optJSONArray("features");
            boolean first=true;
            for(int j=0;j<list.length();j++){
                JSONObject f=list.optJSONObject(j);
                String title=f.optString("title");
                if(!guideKey(title+" "+group.optString("name")).contains(query))continue;
                if(first){
                    first=false;
                    space(body,8);
                    body.addView(text(group.optString("name").toUpperCase(java.util.Locale.ROOT),13,GOLD,true));
                    space(body,7);
                }
                count++;
                int level=f.optInt("level");
                String hint=level>1?"Уровень "+level+"+":i==2?"Требуется боевой стиль":"";
                TextView status=guideFold(body,title,hint,false,b->guideFeature(b,group,f,"Черты"));
                if(current!=null){
                    String id="Черты/"+group.optString("name")+"/"+title+"/"+level;
                    Runnable refresh=()->{
                        boolean added=existingGuideFeature(id,title,"Черты",list)!=null;
                        status.setText(added?"✓  Уже добавлено":hint);
                        status.setTextColor(added?GOLD:MUTED);
                        status.setVisibility(added||!hint.isEmpty()?View.VISIBLE:View.GONE);
                    };
                    guideButtons.add(refresh);
                    refresh.run();
                }
            }
        }
        if(count==0)body.addView(text("Черты не найдены",14,MUTED,false));
        ((ScrollView)body.getParent()).scrollTo(0,0);
    }

    private int guideTab;
    private String guideClass, guideRace;
    private JSONArray guideClasses, guideRaces;
    private boolean guideLoading;

    private String guideDefault(int tab) {
        return current==null ? "" : current.optString(tab==0?"class":"species").trim();
    }

    private void enterGuide() {
        guideVisited=true;
        guideClass=guideDefault(0);
        guideRace=guideDefault(1);
        guideTab=current==null?2:0;
        reference(2);
    }

    private void guideTabs() {
        LinearLayout row=new LinearLayout(this);
        String[] names={"Классы","Расы","Правила","Черты","Состояния"};
        int[] icons={R.drawable.guide_classes,R.drawable.guide_folk,R.drawable.item_scroll,R.drawable.guide_feats,R.drawable.guide_states};
        for(int i=0;i<names.length;i++){
            int tab=i;
            LinearLayout tile=tabTile(names[i],icons[i],i==guideTab,false,true);
            tile.setOnClickListener(v->{
                if(guideTab==tab){goTab(2);return;}
                rememberPage();
                guideTab=tab;
                reference(2);
                restorePage();
            });
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(54),i==4?1.18f:i==1?.86f:1f);
            lp.setMargins(i==0?0:dp(4),0,0,dp(9));
            row.addView(tile,lp);
        }
        root.addView(row,root.indexOfChild((View)body.getParent()));
    }

    private String guideKey(String value){
        return value.trim().toLowerCase(java.util.Locale.ROOT).replace('ё','е');
    }

    private JSONObject guideFind(JSONArray list,String value){
        String key=guideKey(value);
        for(int i=0;i<list.length();i++){
            JSONObject item=list.optJSONObject(i);
            String name=guideKey(item.optString("name"));
            if(key.equals(name)||key.startsWith(name+" (")||key.endsWith(" "+name))return item;
        }
        return null;
    }

    private void guideHeading(LinearLayout parent,String title){
        TextView t=text(title.toUpperCase(new java.util.Locale("ru")),12,GOLD,true);
        t.setTypeface(bookTheme()?bookFonts().folio:displayFace);
        t.setPadding(0,dp(7),0,dp(8));
        parent.addView(t);
    }

    private void guideParagraph(LinearLayout parent,String value){guideParagraph(parent,value,null);}
    private void guideParagraph(LinearLayout parent,String value,String owner){
        TextView t=text(value,15,TEXT,false);
        linkTerms(t,owner);
        t.setLineSpacing(dp(2),1.04f);
        t.setPadding(0,dp(6),0,dp(8));
        parent.addView(t);
    }

    private TextView guideFold(LinearLayout parent,String title,String hint,boolean opened,
                           java.util.function.Consumer<LinearLayout> fill){
        return guideFold(parent,title,hint,opened,fill,0,0);
    }

    private TextView guideFold(LinearLayout parent,String title,String hint,boolean opened,
                           java.util.function.Consumer<LinearLayout> fill,int icon,int ink){
        LinearLayout block=column();
        block.setBackground(shape(PANEL,10));
        parent.addView(block);
        space(parent,7);
        LinearLayout row=new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(48));
        row.setPadding(dp(13),spacing(11),dp(13),spacing(11));
        LinearLayout labels=column();
        TextView header=text(title.replace("  ·  ","\u00a0·\u00a0"),icon==0?15:16,ink==0?(opened?GOLD:TEXT):ink,true);
        if(icon!=0)itemSymbol(header,icon,ink==0?GOLD:ink,narrow()?21:26);
        labels.addView(header);
        TextView status=text(hint,13,MUTED,false);
        status.setPadding(0,dp(3),0,0);
        status.setVisibility(hint.isEmpty()?View.GONE:View.VISIBLE);
        labels.addView(status);
        row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        TextView arrow=text("▾",19,GOLD,true);
        arrow.setPadding(dp(10),0,0,0);
        row.addView(arrow);
        block.addView(row);
        Fold detail=new Fold();
        String foldKey=(parent.getTag() instanceof String?(String)parent.getTag():pageKey())+"/"+title;
        detail.setTag(foldKey);
        detail.setPadding(dp(13),0,dp(13),dp(10));
        detail.setVisibility(View.GONE);
        block.addView(detail);
        row.setOnClickListener(v->{
            boolean expand=!foldedOpen(detail);
            guideFolds.put(foldKey,expand);
            if(expand&&detail.getChildCount()==0)fill.accept(detail);
            unfold(detail,expand,null);
            arrow.setText(expand?"▴":"▾");
            row.setContentDescription(title+(expand?", свернуть":", раскрыть"));
        });
        if(guideFolds.getOrDefault(foldKey,opened))row.callOnClick();
        return status;
    }

    private void pickGuide(String name){
        rememberCard(name,guideTab==0?"Класс":"Раса");
        rememberPage();
        if(guideTab==0)guideClass=name;else guideRace=name;
        reference(2);
        restorePage();
    }


    private int folkSpeed(String name){
        if("Голиаф".equals(name))return 35;
        JSONObject row=guideFind(folkCatalog(),name);
        return row==null?30:row.optInt("speed",30);
    }
    private JSONArray folkCatalog(){
        if(guideRaces==null)guideRaces=readAsset("guide_species.json");
        return guideRaces;
    }
    private JSONArray classTiles(){
        JSONArray rows=new JSONArray();
        for(String name:classes){
            try{rows.put(new JSONObject().put("name",name));}
            catch(JSONException e){throw new IllegalStateException(e);}
        }
        return rows;
    }
    private Choice classChoice(LinearLayout parent){
        Choice choice=select(parent,"Класс",classes);
        choice.view.setOnClickListener(v->chooseTile(classTiles(),true,classes[choice.selected],index->{
            if(choice.selected==index)return;
            choice.selected=index;
            choice.refresh();
            if(choice.listener!=null)choice.listener.accept(index);
        },null));
        return choice;
    }

    private Choice folkChoice(LinearLayout parent){
        JSONArray list=folkCatalog();
        String[] names=new String[list.length()];
        int initial=0;
        for(int i=0;i<names.length;i++){
            names[i]=list.optJSONObject(i).optString("name");
            if(names[i].equals("Аасимар"))initial=i;
        }
        Choice choice=select(parent,"Народ",names);
        choice.selected=initial;
        choice.refresh();
        choice.view.setOnClickListener(v->chooseTile(list,false,names[choice.selected],index->{
            choice.selected=index;
            choice.refresh();
        },null));
        return choice;
    }

    private void chooseTile(JSONArray list,boolean isClass,String selected,java.util.function.IntConsumer onPick,Runnable custom){
        LinearLayout wrap=column();
        Dialog dialog=panelDialog(isClass?"Выберите класс":"Выберите расу",wrap);
        tileGrid(wrap,list,isClass,selected,index->{dialog.dismiss();onPick.accept(index);},true);
        if(custom!=null){
            space(wrap,5);
            wrap.addView(button("Ввести вручную",()->{dialog.dismiss();custom.run();},false));
        }
        space(wrap,6);
        wrap.addView(button("Отмена",dialog::dismiss,false));
        showDialog(dialog);
    }

    private void tileGrid(LinearLayout parent,JSONArray list,boolean isClass,String selected,
                          java.util.function.IntConsumer pick,boolean inDialog){
        LinearLayout bar=new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);bar.setBaselineAligned(false);
        EditText search=editorInput("",false);
        search.setHint(isClass?"Поиск по классу":"Поиск по расе или книге");
        search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        bar.addView(search,new LinearLayout.LayoutParams(0,dp(46),1));
        bar.addView(searchClear(search,GOLD),new LinearLayout.LayoutParams(dp(42),dp(46)));
        parent.addView(bar);space(parent,9);
        LinearLayout grid=inDialog?settingsList(parent):column();
        if(!inDialog)parent.addView(grid);
        final int perRow=3;
        int height=dp(densityMode==0?64:densityMode==2?80:72);
        JSONObject mine=guideFind(list,selected);
        GuideTile[] tiles=new GuideTile[list.length()];
        String[] keys=new String[list.length()];
        for(int i=0;i<tiles.length;i++){
            JSONObject row=list.optJSONObject(i);
            String english=isClass?classEnglish(row.optString("name")):row.optString("en");
            keys[i]=guideKey(row.optString("name")+" "+english+" "+row.optString("book")+" "+row.optString("sourceBook"));
            tiles[i]=new GuideTile(row,english,row==mine);
            int index=i;
            tiles[i].setOnClickListener(v->pick.accept(index));
        }
        Runnable filter=()->{
            String query=guideKey(search.getText().toString());
            for(int i=0;i<grid.getChildCount();i++){
                View row=grid.getChildAt(i);
                if(row instanceof LinearLayout)((LinearLayout)row).removeAllViews();
            }
            grid.removeAllViews();
            LinearLayout row=null;
            int count=0;
            for(int i=0;i<tiles.length;i++){
                if(!keys[i].contains(query))continue;
                if(count%perRow==0){
                    row=new LinearLayout(this);
                    row.setWeightSum(perRow);
                    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,height);
                    lp.bottomMargin=dp(7);grid.addView(row,lp);
                }
                LinearLayout.LayoutParams cell=new LinearLayout.LayoutParams(0,-1,1);
                cell.leftMargin=count%perRow==0?0:dp(4);
                cell.rightMargin=count%perRow==perRow-1?0:dp(4);
                row.addView(tiles[i],cell);count++;
            }
            if(count==0)grid.addView(text("Совпадений нет",14,MUTED,false));
            if(inDialog)((ScrollView)grid.getParent()).scrollTo(0,0);
        };
        search.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence t,int a,int b,int c){}
            public void onTextChanged(CharSequence t,int a,int b,int c){}
            public void afterTextChanged(android.text.Editable t){filter.run();}
        });
        filter.run();
        if(inDialog&&mine!=null){
            int position=0;
            while(position<tiles.length&&!tiles[position].isSelected())position++;
            int selectedRow=position/perRow;
            grid.post(()->{
                if(search.length()==0&&selectedRow>1&&grid.getParent() instanceof ScrollView)
                    ((ScrollView)grid.getParent()).scrollTo(0,(selectedRow-1)*(height+dp(7)));
            });
        }
    }

    private String classEnglish(String name){
        for(int i=1;i<classKeys.length;i++){
            if(classFilters[i].equals(name)){
                String key=classKeys[i];
                return Character.toUpperCase(key.charAt(0))+key.substring(1);
            }
        }
        return "";
    }

    private final class GuideTile extends View {
        final android.graphics.Paint ink=new android.graphics.Paint(3);
        final android.graphics.RectF bounds=new android.graphics.RectF();
        final android.graphics.drawable.Drawable icon;
        final String name,english,code;
        final int fill;
        final Typeface face,italic=Typeface.create("sans-serif",Typeface.ITALIC);

        String first,second;
        float headingSize;
        GuideTile(JSONObject row,String english,boolean active){
            super(MainActivity.this);
            name=row.optString("name");this.english=english;code=row.optString("book","PH24");
            int seal=Seals.icon(name);
            icon=getDrawable(seal==0?R.drawable.guide_folk:seal).mutate();
            icon.setTint(GOLD);
            icon.setAlpha(active?255:205);
            fill=active?PRIMARY:PANEL;
            face=bookTheme()?bookFonts().labelBold:displayFace;
            setContentDescription(name+", "+english+", "+code+(active?", выбрано":""));
            setSelected(active);setFocusable(true);
            pressAnimation(this);
        }
        private float sp(float size){
            return android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,size,getResources().getDisplayMetrics());
        }
        private void fit(String str,float start,float width){
            ink.setTextSize(start);
            float measured=ink.measureText(str);
            if(measured>width)ink.setTextSize(start*width/measured);
        }
        @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
            int inset=dp(1);
            bounds.set(inset,inset,w-inset,h-inset);
            int size=Math.min(Math.round(h*.36f),w/3);
            int top=Math.round(h*.055f);
            icon.setBounds((w-size)/2,top,(w+size)/2,top+size);
            first=name;second="";
            ink.setTypeface(face);
            float max=Math.max(1,w-dp(6));
            float start=Math.min(sp(14),h*.20f);
            ink.setTextSize(start);
            if(ink.measureText(name)>max){
                int split=name.indexOf(' ');
                if(split>0){first=name.substring(0,split);second=name.substring(split+1);}
                else if(name.equals("Драконорождённый")){first="Драконо-";second="рождённый";}
            }
            fit(first,start,max);fit(second,ink.getTextSize(),max);headingSize=ink.getTextSize();
        }
        @Override protected void onDraw(android.graphics.Canvas canvas){
            int h=getHeight(),w=getWidth();
            ink.setColor(fill);
            canvas.drawRoundRect(bounds,dp(9),dp(9),ink);
            icon.draw(canvas);
            ink.setTextAlign(android.graphics.Paint.Align.CENTER);
            ink.setColor(TEXT);ink.setTypeface(face);ink.setTextSize(headingSize);
            float center=w*.5f;
            if(second.isEmpty()){
                canvas.drawText(first,center,h*.65f,ink);
            }else{
                canvas.drawText(first,center,h*.56f,ink);
                canvas.drawText(second,center,h*.76f,ink);
            }
            ink.setTypeface(italic);ink.setColor(MUTED);
            fit(english,Math.min(sp(11),h*.155f),w-dp(8));
            canvas.drawText(english,center,h*.93f,ink);
            ink.setTypeface(Typeface.DEFAULT_BOLD);ink.setColor(GOLD);
            ink.setTextAlign(android.graphics.Paint.Align.RIGHT);
            fit(code,Math.min(sp(9),h*.13f),Math.max(1,icon.getBounds().left-dp(5)));
            canvas.drawText(code,w-dp(4),h*.21f,ink);
            if(isSelected()){
                ink.setTextAlign(android.graphics.Paint.Align.LEFT);
                ink.setTextSize(h*.19f);
                canvas.drawText("✓",dp(5),h*.24f,ink);
            }
            ink.setColor(isSelected()||isFocused()?GOLD:LINE);
            ink.setStyle(android.graphics.Paint.Style.STROKE);
            ink.setStrokeWidth(isSelected()||isFocused()?dp(2):Math.max(1,dp(1)));
            canvas.drawRoundRect(bounds,dp(9),dp(9),ink);
            ink.setStyle(android.graphics.Paint.Style.FILL);
        }
    }

    private void loadGuideData(){
        if(guideClasses!=null&&guideRaces!=null)return;
        if(guideLoading)return;
        guideLoading=true;
        new Thread(()->{
            JSONArray classes=readAsset("guide_classes.json"),races=readAsset("guide_species.json");
            runOnUiThread(()->{
                guideClasses=classes;
                guideRaces=races;
                guideLoading=false;
                if(!isDestroyed()&&tabsVisible&&selectedTab==2&&guideTab<2){
                    body.removeAllViews();
                    renderGuide();
                }
            });
        },"guide-reader").start();
    }

    private void renderGuide(){
        if(guideClasses==null){
            body.addView(text("Открываем справочник…",14,MUTED,false));
            loadGuideData();
            return;
        }
        boolean isClass=guideTab==0;
        JSONArray list=isClass?guideClasses:guideRaces;
        JSONObject entry=guideFind(list,isClass?guideClass:guideRace);
        String prompt=isClass?"Выберите класс":"Выберите расу";
        if(list.length()==0){guideParagraph(body,"Не удалось загрузить раздел.");return;}
        if(entry==null){
            guideHeading(body,prompt);
            tileGrid(body,list,isClass,"",i->pickGuide(list.optJSONObject(i).optString("name")),false);
            return;
        }
        boolean mine=entry==guideFind(list,guideDefault(guideTab));
        int level=mine?current.optInt("level"):0;
        LinearLayout hero=card(body);
        TextView picker=text(entry.optString("name")+"   ▾",22,TEXT,true);
        picker.setTypeface(displayFace);
        seal(hero,entry.optString("name"),PANEL,52,14,true);
        picker.setPadding(0,0,dp(54),0);
        fitLabel(picker,Math.max(dp(135),getResources().getDisplayMetrics().widthPixels-dp(128)));
        picker.setTextColor(paper()?GOLD:TEXT);
        hero.addView(picker);
        space(hero,4);
        TextView heroHint=text(mine?current.optString("name")+(isClass?"   ·   "+level+" ур.":""):
                (isClass?"Выбрать другой класс":"Выбрать другую расу"),13,GOLD,true);
        heroHint.setPadding(0,0,dp(54),0);hero.addView(heroHint);
        hero.setContentDescription(entry.optString("name")+". "+prompt);
        hero.setOnClickListener(v->{
            chooseTile(list,isClass,entry.optString("name"),i->pickGuide(list.optJSONObject(i).optString("name")),null);
        });
        String basics=entry.optString("basics");
        if(!isClass){
            guideParagraph(hero,basics);
            if(entry.has("link")){
                guideParagraph(hero,entry.optString("sourceBook")+" · 5e");
                TextView source=button("Полные правила на DnD.su ↗",()->{
                    try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(entry.optString("link"))));}
                    catch(ActivityNotFoundException e){showInfo("Источник",entry.optString("link"));}
                },false);
                body.addView(source);space(body,8);
            }
            guideFold(body,"Происхождение","",false,p->guideParagraph(p,entry.optString("intro")));
            guideHeading(body,entry.optBoolean("selectOne")?"Происхождение · выберите одно":"Особенности расы");
            JSONArray traits=entry.optJSONArray("features");
            for(int i=0;i<traits.length();i++){
                JSONObject trait=traits.optJSONObject(i);
                guideFold(body,trait.optString("title"),"",false,p->guideFeature(p,entry,trait,"Раса"));
            }
            return;
        }
        String[] fields=basics.split("\n\n");
        if(fields.length>=2){
            space(hero,10);
            hero.addView(text(fields[0].replace("\n"," · ")+"\n"+fields[1].replace("\n"," · "),14,TEXT,false));
        }
        guideFold(body,"О классе и владениях","",false,p->{
            for(String field:fields){
                String[] pair=field.split("\n",2);
                if(pair.length==2)guideHeading(p,pair[0]);
                guideParagraph(p,pair[pair.length-1]);
            }
            guideParagraph(p,entry.optString("intro"));
        });
        if(entry.has("extra"))guideFold(body,entry.optString("extra"),"",false,p->guideParagraph(p,entry.optString("details")));
        JSONArray spells=entry.optJSONArray("spells");
        if(!spells.optString(1).isEmpty())guideFold(body,"Заклинания класса","",false,p->{
            for(int i=0;i<spells.length();i++)if(!spells.optString(i).isEmpty()){
                guideHeading(p,i==0?"Заговоры":i+"-й уровень");
                guideParagraph(p,spells.optString(i));
            }
        });
        guideHeading(body,"Подклассы");
        JSONArray subs=entry.optJSONArray("subs");
        JSONObject active=mine?guideFind(subs,current.optString("subclass")):null;
        for(int i=0;i<subs.length();i++){
            JSONObject sub=subs.optJSONObject(i);
            boolean selected=sub==active;
            guideFold(body,sub.optString("name"),selected?"Ваш подкласс":"",selected,p->{
                guideParagraph(p,sub.optString("intro"));
                JSONArray features=sub.optJSONArray("features");
                for(int j=0;j<features.length();j++){
                    JSONObject f=features.optJSONObject(j);
                    int at=f.optInt("level");
                    guideFold(p,f.optString("title"),at+"-й уровень",selected&&at==level,
                            box->guideFeature(box,sub,f,"Подкласс"));
                }
            });
        }
        guideHeading(body,"Развитие класса");
        JSONArray levels=entry.optJSONArray("levels"),features=entry.optJSONArray("features");
        for(int i=0;i<levels.length();i++){
            int at=i+1;
            JSONObject l=levels.optJSONObject(i);
            String hint=l.optString("summary");
            guideFold(body,at+"-й уровень"+(level==at?"   ·   Ваш уровень":""),"—".equals(hint)?"":hint,level==at,p->{
                guideParagraph(p,l.optString("stats"));
                for(int j=0;j<features.length();j++){
                    JSONObject f=features.optJSONObject(j);
                    if(f.optInt("level")!=at)continue;
                    guideHeading(p,f.optString("title"));
                    guideFeature(p,entry,f,"Класс");
                }
            });
        }
    }

    private void reference(int section){if(section==4){monsterCatalog();return;}if(section==1){spellCatalog();return;}boolean rules=section==2;selectedTab=rules?2:3;start("Справочник  /  D&D 2024",rules?"Справочник":"Снаряжение",rules?"Разделы правил D&D 2024":"Оружие, доспехи и предметы");if(rules){guideTabs();if(guideTab<2){renderGuide();nav();return;}}if(!rules){equipmentTabs();if(magicGear)itemTabs();}boolean statesTab=rules&&guideTab==4,itemsTab=!rules&&magicGear;
        boolean feats=rules&&guideTab==3;if(rules&&!feats&&actionData==null)actionData=readAsset("actions_ru.json");if(!rules&&equipmentData==null)equipmentData=includeCustom(readAsset("equipment.json"),1);EditText search=inputField();search.setSingleLine(true);search.setTextSize(14);search.setTextColor(TEXT);search.setHintTextColor(MUTED);search.setHint(statesTab?"Поиск состояний":itemsTab?(stackDetails()||lowWide()?"Поиск предметов":"Поиск магических предметов"):feats?"Поиск черт":rules?"Поиск правил":"Поиск снаряжения");search.setContentDescription(statesTab?"Поиск состояний":itemsTab?"Поиск магических предметов":feats?"Поиск черт":rules?"Поиск правил":"Поиск снаряжения");search.setPadding(dp(10),0,dp(8),0);search.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);search.setBackground(shape(PANEL,6));search.setText(statesTab?stateQuery:itemsTab?itemQuery:feats?featQuery:rules?rulesQuery:equipmentQuery);root.setFocusableInTouchMode(true);root.requestFocus();int scrollIndex=root.indexOfChild((View)body.getParent());LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,dp(46));sp.setMargins(0,0,0,dp(12));LinearLayout searchRow=new LinearLayout(this);searchRow.setBaselineAligned(false);searchRow.setGravity(Gravity.CENTER_VERTICAL);searchRow.setBackground(shape(PANEL,6));search.setBackgroundColor(Color.TRANSPARENT);searchRow.addView(search,new LinearLayout.LayoutParams(0,-1,1));TextView clear=searchClear(search,GOLD);searchRow.addView(clear,new LinearLayout.LayoutParams(dp(46),-1));if(lowWide()){
            LinearLayout.LayoutParams searchParams=new LinearLayout.LayoutParams(0,dp(43),1.15f);
            searchParams.rightMargin=dp(4);
            search.setPadding(dp(9),0,dp(4),0);
            topRow.addView(searchRow,1,searchParams);
        }else root.addView(searchRow,scrollIndex,sp);
        search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){if(statesTab)stateQuery=s.toString().trim();else if(itemsTab)itemQuery=s.toString().trim();else if(feats)featQuery=s.toString().trim();else if(rules){rulesQuery=s.toString().trim();collapsedSearchRules.clear();}else{equipmentQuery=s.toString().trim();collapsedEquipmentSearch.clear();}if(pendingReferenceSearch!=null)referenceHandler.removeCallbacks(pendingReferenceSearch);LinearLayout target=body;pendingReferenceSearch=()->{pendingReferenceSearch=null;if(target==body&&target.isAttachedToWindow()&&selectedTab==(rules?2:3)){if(statesTab)renderStates();else if(itemsTab)renderMagicItems();else if(feats)renderFeats();else if(rules)renderActions();else renderEquipment();}};referenceHandler.postDelayed(pendingReferenceSearch,180);}public void afterTextChanged(android.text.Editable e){}});if(statesTab)renderStates();else if(itemsTab)renderMagicItems();else if(feats)renderFeats();else if(rules)renderActions();else renderEquipment();nav();}
    private JSONArray readAsset(String name){try(InputStream in=getAssets().open(name);ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] bytes=new byte[8192];int count;while((count=in.read(bytes))!=-1)out.write(bytes,0,count);return new JSONArray(out.toString("UTF-8"));}catch(Exception e){return new JSONArray();}}
    private boolean containsQuery(String source,String query){return source.toLowerCase(java.util.Locale.ROOT).replace('ё','е').contains(query.toLowerCase(java.util.Locale.ROOT).replace('ё','е'));}
    private void renderActions(){
        body.removeAllViews();
        if(ruleSections==null)ruleSections=readAsset("rules_sections.json");
        int found=0;
        for(int sectionIndex=-1;sectionIndex<ruleSections.length();sectionIndex++){
            JSONObject section=sectionIndex<0?null:ruleSections.optJSONObject(sectionIndex);
            if(sectionIndex>=0&&section==null)continue;
            String title=sectionIndex<0?"Действия":section.optString("name");
            JSONArray entries=sectionIndex<0?actionData:section.optJSONArray("rules");
            if("Состояния".equals(title))entries=states();
            if(entries==null)continue;
            java.util.ArrayList<JSONObject> matches=new java.util.ArrayList<>();
            for(int i=0;i<entries.length();i++){JSONObject item=entries.optJSONObject(i);if(item!=null&&containsQuery(title+" "+item.optString("name")+" "+item.optString("description"),rulesQuery))matches.add(item);}
            if(matches.isEmpty())continue;
            found+=matches.size();
            boolean open=rulesQuery.isEmpty()?expandedRuleSections.contains(title):!collapsedSearchRules.contains(title);
            LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(dp(14),spacing(10),dp(12),spacing(10));header.setBackground(shape(HEADER,8));
            TextView label=text(title,16,TEXT,true);header.addView(label,new LinearLayout.LayoutParams(0,-2,1));
            TextView count=text(String.valueOf(matches.size()),12,MUTED,false);header.addView(count);TextView arrow=text(open?"  ▴":"  ▾",20,GOLD,true);header.addView(arrow);
            header.setMinimumHeight(dp(52));
            header.setBaselineAligned(false);
            label.setPadding(0,0,dp(6),0);
            body.addView(header,new LinearLayout.LayoutParams(-1,-2));
            Fold content=new Fold();body.addView(content);content.setVisibility(open?View.VISIBLE:View.GONE);
            Runnable populate=()->{if(content.getChildCount()>0)return;for(JSONObject item:matches){space(content,8);LinearLayout box=card(content);box.addView(text(item.optString("name"),17,TEXT,true));space(box,7);TextView description=text(item.optString("description"),14,TEXT,false);linkTerms(description,ReferenceBook.cardKey(item));description.setLineSpacing(dp(3),1f);box.addView(description);}};
            if(open)populate.run();
            header.setContentDescription(title+", "+(open?"свернуть":"развернуть"));pressAnimation(header);
            header.setOnClickListener(v->{boolean showing=foldedOpen(content);if(showing){unfold(content,false,content::removeAllViews);if(rulesQuery.isEmpty())expandedRuleSections.remove(title);else collapsedSearchRules.add(title);}else{populate.run();unfold(content,true,null);if(rulesQuery.isEmpty())expandedRuleSections.add(title);else collapsedSearchRules.remove(title);}arrow.setText(showing?"  ▾":"  ▴");header.setContentDescription(title+", "+(showing?"развернуть":"свернуть"));});
            space(body,9);
        }
        if(found==0)body.addView(text("Правил по вашему запросу не найдено.",14,MUTED,false));
    }
    private void loadEquipmentHints(){if(equipmentHints!=null)return;try(InputStream in=getAssets().open("equipment_properties.json");ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);equipmentHints=new JSONObject(out.toString("UTF-8"));}catch(Exception e){equipmentHints=new JSONObject();}}
    private void loadEquipmentVariants(){if(equipmentVariants!=null)return;try(InputStream in=getAssets().open("equipment_variants.json");ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);equipmentVariants=new JSONObject(out.toString("UTF-8"));}catch(Exception e){equipmentVariants=new JSONObject();}}
    private boolean equipmentMatches(JSONObject item){String query=item.optString("name")+" "+item.optString("category")+" "+item.optString("properties")+" "+item.optString("damage");JSONArray variants=equipmentVariants.optJSONArray(item.optString("name"));if(variants!=null)for(int i=0;i<variants.length();i++){JSONObject variant=variants.optJSONObject(i);if(variant!=null)query+=" "+variant.optString("name")+" "+variant.optString("container")+" "+variant.optString("note");}return containsQuery(query,equipmentQuery);}
    private void equipmentHint(View anchor,String title,String description){
        equipmentHint(anchor,title,description,ReferenceBook.hintKey(title));
    }
    private void equipmentHint(View anchor,String title,String description,String cardKey){LinearLayout panel=column();panel.setPadding(dp(14),spacing(12),dp(14),spacing(12));panel.setBackground(shape(PANEL,8));panel.addView(text(title,14,GOLD,true));space(panel,6);ScrollView scroll=new ScrollView(this){@Override protected void onMeasure(int widthSpec,int heightSpec){int mode=View.MeasureSpec.getMode(heightSpec);int limit=dp(240);if(mode!=View.MeasureSpec.UNSPECIFIED)limit=Math.min(limit,View.MeasureSpec.getSize(heightSpec));super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(limit,View.MeasureSpec.AT_MOST));}};TextView content=text(description,13,TEXT,false);linkTerms(content,cardKey);content.setLineSpacing(dp(2),1f);scroll.addView(content);panel.addView(scroll,new LinearLayout.LayoutParams(-1,-2));PopupWindow popup=new PopupWindow(panel,Math.min(dp(280),getResources().getDisplayMetrics().widthPixels-dp(48)),WindowManager.LayoutParams.WRAP_CONTENT,true);popup.setBackgroundDrawable(shape(PANEL,8));popup.setOutsideTouchable(true);popup.setElevation(dp(8));if(allowCard(popup,cardKey))showPopup(popup,anchor,4);}
    private class PropertyFlow extends ViewGroup {private final int gap=dp(5);PropertyFlow(){super(MainActivity.this);} @Override protected void onMeasure(int widthSpec,int heightSpec){int width=MeasureSpec.getSize(widthSpec),x=0,y=0,lineHeight=0;for(int i=0;i<getChildCount();i++){View child=getChildAt(i);measureChild(child,MeasureSpec.makeMeasureSpec(width,MeasureSpec.AT_MOST),MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));int w=child.getMeasuredWidth(),h=child.getMeasuredHeight();if(x>0&&x+w>width){y+=lineHeight+gap;x=0;lineHeight=0;}x+=w+gap;lineHeight=Math.max(lineHeight,h);}setMeasuredDimension(resolveSize(width,widthSpec),resolveSize(y+lineHeight,heightSpec));} @Override protected void onLayout(boolean changed,int left,int top,int right,int bottom){int width=right-left,x=0,y=0,lineHeight=0;for(int i=0;i<getChildCount();i++){View child=getChildAt(i);int w=child.getMeasuredWidth(),h=child.getMeasuredHeight();if(x>0&&x+w>width){y+=lineHeight+gap;x=0;lineHeight=0;}child.layout(x,y,x+w,y+h);x+=w+gap;lineHeight=Math.max(lineHeight,h);}} }
    private void addEquipmentProperty(PropertyFlow row,String label,String key){String description=equipmentHints.optString(key);TextView chip=text(label+(description.isEmpty()?"":"  ⓘ"),13,description.isEmpty()?MUTED:GOLD,false);chip.setGravity(Gravity.CENTER_VERTICAL);chip.setPadding(dp(8),dp(6),dp(8),dp(6));chip.setMinHeight(dp(40));chip.setBackground(shape(HEADER,5));row.addView(chip,new ViewGroup.LayoutParams(-2,-2));if(!description.isEmpty()){chip.setContentDescription(label+" — описание свойства");pressAnimation(chip);chip.setOnClickListener(v->equipmentHint(chip,key,description));}}
    private void showEquipment(JSONObject item,View anchor){rememberCard(item.optString("name"),"Снаряжение");equipmentHint(anchor,item.optString("name"),item.optString("description"),ReferenceBook.cardKey(item));}
    private void equipmentHeader(LinearLayout table,boolean weapon){LinearLayout row=new LinearLayout(this);row.setPadding(dp(10),spacing(7),dp(10),spacing(7));row.setBackground(shape(HEADER,0));row.addView(text("НАЗВАНИЕ",10,GOLD,true),new LinearLayout.LayoutParams(0,-2,weapon?1.55f:2f));if(weapon){TextView damage=text("УРОН",10,GOLD,true);damage.setGravity(Gravity.CENTER);row.addView(damage,new LinearLayout.LayoutParams(0,-2,1.25f));}TextView price=text("ЦЕНА",10,GOLD,true);price.setGravity(Gravity.CENTER);row.addView(price,new LinearLayout.LayoutParams(0,-2,.65f));TextView weight=text("ВЕС",10,GOLD,true);weight.setGravity(Gravity.RIGHT);row.addView(weight,new LinearLayout.LayoutParams(0,-2,.95f));table.addView(row);}
    private LinearLayout equipmentVariantTable(JSONArray variants){LinearLayout table=column();table.setPadding(dp(6),dp(4),dp(6),dp(4));table.setBackground(shape(HEADER,6));LinearLayout heading=new LinearLayout(this);heading.setPadding(dp(6),dp(4),dp(6),dp(4));heading.addView(text("ВАРИАНТ",10,GOLD,true),new LinearLayout.LayoutParams(0,-2,2f));TextView priceLabel=text("ЦЕНА",10,GOLD,true);priceLabel.setGravity(Gravity.CENTER);heading.addView(priceLabel,new LinearLayout.LayoutParams(0,-2,.65f));TextView weightLabel=text("ВЕС",10,GOLD,true);weightLabel.setGravity(Gravity.RIGHT);heading.addView(weightLabel,new LinearLayout.LayoutParams(0,-2,.95f));table.addView(heading);for(int i=0;i<variants.length();i++){JSONObject item=variants.optJSONObject(i);if(item==null)continue;LinearLayout cell=column();cell.setPadding(dp(6),spacing(7),dp(6),spacing(7));LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER_VERTICAL);line.addView(text(item.optString("name"),13,TEXT,true),new LinearLayout.LayoutParams(0,-2,2f));TextView price=text(item.optString("price"),12,TEXT,true);price.setGravity(Gravity.CENTER);price.setSingleLine(true);price.setHorizontallyScrolling(false);fitAction(price,12);line.addView(price,new LinearLayout.LayoutParams(0,-2,.65f));TextView weight=text(item.optString("weight"),12,MUTED,false);weight.setGravity(Gravity.RIGHT);weight.setSingleLine(true);weight.setHorizontallyScrolling(false);fitAction(weight,12);line.addView(weight,new LinearLayout.LayoutParams(0,-2,.95f));cell.addView(line);String info=item.optString("note");if(item.has("quantity"))info=item.optString("quantity")+"  ·  Контейнер: "+item.optString("container");if(!info.isEmpty()){space(cell,4);cell.addView(text(info,12,MUTED,false));}if(current!=null){
            ((TextView)line.getChildAt(0)).setText(item.optString("name")+"  ⓘ");
            ((TextView)line.getChildAt(0)).setTextColor(GOLD);
            cell.setMinimumHeight(dp(44));
            cell.setGravity(Gravity.CENTER_VERTICAL);
            cell.setOnClickListener(v->bookDetail(item,"Снаряжение"));
        }
        table.addView(cell);View divider=new View(this);divider.setBackgroundColor(LINE);table.addView(divider,new LinearLayout.LayoutParams(-1,dp(1)));}return table;}
    private void equipmentRow(LinearLayout table,JSONObject item){boolean weapon=item.has("damage"),armor=item.has("armor"),hasDescription=!item.optString("description").isEmpty()||(current!=null&&!equipmentVariants.has(item.optString("name")));String itemName=item.optString("name");JSONArray variants=equipmentVariants.optJSONArray(itemName);boolean hasVariants=variants!=null&&variants.length()>0;LinearLayout box=column();box.setPadding(dp(10),spacing(9),dp(10),spacing(9));box.setBackground(shape(PANEL,0));LinearLayout first=new LinearLayout(this);first.setGravity(Gravity.CENTER_VERTICAL);box.addView(first);LinearLayout nameCell=new LinearLayout(this);nameCell.setGravity(Gravity.CENTER_VERTICAL);first.addView(nameCell,new LinearLayout.LayoutParams(0,-2,weapon?1.55f:2f));TextView name=text(itemName+(hasDescription?"  ⓘ":""),14,hasDescription?GOLD:TEXT,true);if(hasVariants){int max=Math.max(dp(60),(int)((getResources().getDisplayMetrics().widthPixels-dp(56))*2f/3.6f)-dp(36));name.setMaxWidth(max);nameCell.addView(name,new LinearLayout.LayoutParams(-2,-2));}else{nameCell.addView(name,new LinearLayout.LayoutParams(0,-2,1));}if(hasDescription){name.setContentDescription(itemName+" — описание");name.setMinHeight(dp(40));name.setGravity(Gravity.CENTER_VERTICAL);name.setOnClickListener(v->{if(current!=null&&!hasVariants)bookDetail(item,item.optString("category"));else showEquipment(item,name);});}TextView arrow=null;if(hasVariants){arrow=text(expandedEquipment.contains(itemName)?"▴":"▾",20,GOLD,true);arrow.setGravity(Gravity.CENTER);arrow.setMinHeight(dp(40));arrow.setContentDescription((expandedEquipment.contains(itemName)?"Скрыть варианты: ":"Показать варианты: ")+itemName);pressAnimation(arrow);nameCell.addView(arrow,new LinearLayout.LayoutParams(dp(36),dp(40)));}if(weapon){String rawDamage=item.optString("damage");
        String compact=rawDamage.replace("Дробящий","дроб.").replace("Колющий","кол.").replace("Рубящий","руб.");
        TextView damage=text(getResources().getConfiguration().screenWidthDp<365?compact:rawDamage,12,TEXT,false);
        damage.setContentDescription(rawDamage);damage.setGravity(Gravity.CENTER);damage.setSingleLine(true);damage.setHorizontallyScrolling(false);fitAction(damage,12);first.addView(damage,new LinearLayout.LayoutParams(0,-2,1.25f));}TextView price=text(hasVariants?"—":item.optString("price"),12,TEXT,true);price.setGravity(Gravity.CENTER);price.setSingleLine(true);price.setHorizontallyScrolling(false);fitAction(price,12);first.addView(price,new LinearLayout.LayoutParams(0,-2,.65f));TextView weight=text(hasVariants?"—":item.optString("weight")+" ⓘ",12,hasVariants?MUTED:GOLD,false);weight.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);weight.setSingleLine(true);weight.setHorizontallyScrolling(false);weight.setMinHeight(dp(40));fitAction(weight,12);if(!hasVariants){weight.setContentDescription("Вес: "+item.optString("weight")+" — описание свойства");weight.setOnClickListener(v->equipmentHint(weight,"Вес",equipmentHints.optString("Вес")));}first.addView(weight,new LinearLayout.LayoutParams(0,-2,.95f));PropertyFlow details=new PropertyFlow();if(weapon){String properties=item.optString("properties");if(!properties.equals("—"))for(String part:properties.split(",\\s*(?![^()]*\\))")){String label=part.trim();String key=label.replaceFirst("\\s*\\(.*","").trim();addEquipmentProperty(details,label,key);}String mastery=item.optString("mastery");if(!mastery.isEmpty())addEquipmentProperty(details,"Искусность: "+mastery,mastery);}if(armor){addEquipmentProperty(details,"КЗ: "+item.optString("armor"),"КЗ");if(!item.optString("strength").equals("—"))addEquipmentProperty(details,item.optString("strength"),"Сила");if(!item.optString("stealth").equals("—"))addEquipmentProperty(details,"Скрытность: "+item.optString("stealth"),"Скрытность");}if(details.getChildCount()>0){space(box,6);box.addView(details,new LinearLayout.LayoutParams(-1,-2));}if(hasVariants){LinearLayout subtable=equipmentVariantTable(variants);Fold container=new Fold();space(container,8);container.addView(subtable);container.setVisibility(expandedEquipment.contains(itemName)?View.VISIBLE:View.GONE);box.addView(container);TextView toggle=arrow;toggle.setOnClickListener(v->{boolean expand=!expandedEquipment.contains(itemName);if(expand)expandedEquipment.add(itemName);else expandedEquipment.remove(itemName);toggle.setText(expand?"▴":"▾");toggle.setContentDescription((expand?"Скрыть варианты: ":"Показать варианты: ")+itemName);unfold(container,expand,null);});}table.addView(box);View divider=new View(this);divider.setBackgroundColor(LINE);table.addView(divider,new LinearLayout.LayoutParams(-1,dp(1)));}
    private void renderEquipment(){
        body.removeAllViews();
        filterScrolls.clear();
        loadEquipmentHints();
        loadEquipmentVariants();
        clearEquipmentPage();
        java.util.Map<String,java.util.List<JSONObject>> groups=new java.util.LinkedHashMap<>();
        for(int i=0;i<equipmentData.length();i++){
            JSONObject item=equipmentData.optJSONObject(i);
            if(item!=null&&equipmentMatches(item))
                groups.computeIfAbsent(item.optString("category"),key->new java.util.ArrayList<>()).add(item);
        }
        ScrollView scroll=(ScrollView)body.getParent();
        scroll.scrollTo(0,0);
        if(groups.isEmpty()){
            body.addView(text("Предметов по вашему запросу не найдено.",14,MUTED,false));
            return;
        }
        // Keep the large general equipment section last for incremental loading.
        if(groups.containsKey("Свои предметы")&&groups.containsKey("Снаряжение")){
            java.util.List<JSONObject> general=groups.remove("Снаряжение");
            groups.put("Снаряжение",general);
        }
        int remaining=groups.size();
        for(java.util.Map.Entry<String,java.util.List<JSONObject>> group:groups.entrySet())
            equipmentSection(group.getKey(),group.getValue(),--remaining==0);
        scroll.setOnScrollChangeListener((v,x,y,oldX,oldY)->{
            if(y+scroll.getHeight()>=body.getHeight()-dp(400))appendEquipment();
        });
    }

    private void clearEquipmentPage(){
        visibleEquipment.clear();
        equipmentDrawn=0;
        equipmentTable=null;
    }

    private final class Fold extends LinearLayout {
        android.animation.ValueAnimator animation;
        boolean opening;
        Fold(){super(MainActivity.this);setOrientation(VERTICAL);}
        @Override protected void onMeasure(int width,int height){
            if(animation==null){super.onMeasure(width,height);return;}
            // Keep each row at its natural height while the container reveals it.
            super.onMeasure(width,MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));
            setMeasuredDimension(getMeasuredWidth(),MeasureSpec.getSize(height));
        }
    }

    private boolean foldedOpen(Fold view){
        return view.animation!=null?view.opening:view.getVisibility()==View.VISIBLE;
    }

    private void unfold(Fold view,boolean open,Runnable onHidden){
        android.animation.ValueAnimator old=view.animation;
        if(old!=null){
            old.removeAllListeners();
            old.cancel();
            view.animation=null;
        }
        View parent=(View)view.getParent();
        int width=parent.getWidth()-parent.getPaddingLeft()-parent.getPaddingRight();
        int from=view.getVisibility()==View.GONE?0:view.getHeight();
        float alpha=from==0?0:view.getAlpha();
        Runnable finish=()->{
            view.animation=null;
            view.getLayoutParams().height=-2;
            view.setAlpha(1f);
            view.setVisibility(open?View.VISIBLE:View.GONE);
            view.requestLayout();
            if(!open&&onHidden!=null)onHidden.run();
        };
        if(width<=0||!parent.isLaidOut()||!android.animation.ValueAnimator.areAnimatorsEnabled()){
            finish.run();
            return;
        }
        view.opening=open;
        view.setVisibility(View.VISIBLE);
        view.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
                     View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
        int to=open?view.getMeasuredHeight():0;
        view.getLayoutParams().height=from;
        view.setAlpha(alpha);
        android.animation.ValueAnimator motion=android.animation.ValueAnimator.ofFloat(0f,1f);
        motion.setDuration(open?235:195);
        motion.setInterpolator(new android.view.animation.PathInterpolator(.25f,.05f,.25f,1f));
        motion.addUpdateListener(a->{
            float f=(float)a.getAnimatedValue();
            view.getLayoutParams().height=Math.round(from+(to-from)*f);
            view.setAlpha(alpha+((open?1f:0f)-alpha)*f);
            view.requestLayout();
        });
        motion.addListener(new android.animation.AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(android.animation.Animator a){finish.run();}
        });
        view.animation=motion;
        motion.start();
    }

    private int equipmentIcon(String title){
        switch(title){
            case "Простое рукопашное оружие":return R.drawable.gear_blade;
            case "Простое дальнобойное оружие":return R.drawable.gear_bow;
            case "Воинское рукопашное оружие":return R.drawable.ic_nav_arms;
            case "Воинское дальнобойное оружие":return R.drawable.gear_crossbow;
            case "Лёгкий доспех":return R.drawable.gear_light;
            case "Средний доспех":return R.drawable.item_armor;
            case "Тяжёлый доспех":return R.drawable.gear_heavy;
            case "Щит":return R.drawable.gear_shield;
            default:return R.drawable.ic_nav_pack;
        }
    }

    private void equipmentSection(String title,java.util.List<JSONObject> items,boolean last){
        boolean searching=!equipmentQuery.isEmpty();
        LinearLayout row=new LinearLayout(this);
        Fold table=new Fold();
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(13),spacing(10),dp(10),spacing(10));
        row.setMinimumHeight(dp(50));
        TextView label=text(title,narrow()?14:15,TEXT,true);
        itemSymbol(label,equipmentIcon(title),GOLD,narrow()?20:23);
        label.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
        TextView count=text(String.valueOf(items.size()),12,MUTED,false);
        count.setPadding(dp(6),0,dp(6),0);
        row.addView(count);
        TextView arrow=text("▾",20,GOLD,true);
        arrow.setGravity(Gravity.CENTER);
        row.addView(arrow,new LinearLayout.LayoutParams(dp(23),-2));
        body.addView(row);
        body.addView(table);
        space(body,8);
        java.util.function.Consumer<Boolean> display=open->{
            row.setBackground(shape(open?HEADER:PANEL,8));
            label.setTextColor(open?GOLD:TEXT);
            arrow.setText(open?"▴":"▾");
            row.setContentDescription(title+", "+items.size()+(open?", свернуть":", раскрыть"));
            if(!open){
                unfold(table,false,()->{
                    if(table==equipmentTable)clearEquipmentPage();
                    table.removeAllViews();
                });
                return;
            }
            if(table.getChildCount()>0){unfold(table,true,null);return;}
            space(table,5);
            equipmentHeader(table,items.get(0).has("damage"));
            // Only the final section can grow without moving later headers.
            if(last&&items.size()>20){
                equipmentTable=table;
                visibleEquipment.addAll(items);
                appendEquipment();
            }else for(JSONObject item:items)equipmentRow(table,item);
            unfold(table,true,null);
        };
        display.accept(searching?!collapsedEquipmentSearch.contains(title):openEquipmentSections.contains(title));
        row.setOnClickListener(v->{
            boolean expand=!foldedOpen(table);
            if(searching){
                if(expand)collapsedEquipmentSearch.remove(title);else collapsedEquipmentSearch.add(title);
            }else{
                if(expand)openEquipmentSections.add(title);else openEquipmentSections.remove(title);
            }
            display.accept(expand);
        });
    }
    private void restoreEquipmentScroll(ScrollView scroll,int y){if(selectedTab==3)((ThemedScrollView)scroll).restorePosition(y);}
    private void appendEquipment(){
        int end=Math.min(equipmentDrawn+20,visibleEquipment.size());
        while(equipmentDrawn<end){
            JSONObject row=visibleEquipment.get(equipmentDrawn++);
            if(magicGear)magicRow(equipmentTable,row);else equipmentRow(equipmentTable,row);
        }
    }
    private JSONObject findSpell(String name){for(int i=0;i<spellData.length();i++){JSONObject spell=spellData.optJSONObject(i);if(spell!=null&&spell.optString("name").equalsIgnoreCase(name))return spell;}return null;}
    private void loadSpells(){ if(spellData!=null)return; try(InputStream in=getAssets().open("spells_ru.json"); ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buffer=new byte[8192];int n;while((n=in.read(buffer))!=-1)out.write(buffer,0,n);spellData=includeCustom(new JSONArray(out.toString("UTF-8")),0);}catch(Exception e){spellData=new JSONArray();} }
    private String schoolName(String key){for(int i=1;i<schoolKeys.length;i++)if(schoolKeys[i].equals(key))return schoolFilters[i];return key;}
    private void defaultClassFilter(){String id=current==null?"guest":current.optString("id","guest");if(id.equals(filterCharacterId))return;filterCharacterId=id;selectedClasses.clear();selectedLevels.clear();selectedSchools.clear();selectedSubclasses.clear();if(current!=null)for(int i=1;i<classFilters.length;i++)if(classFilters[i].equals(current.optString("class"))){selectedClasses.add(i);break;}}
    private void multiFilter(LinearLayout parent,String label,String[] values,int[] ids,java.util.Set<Integer> selected,Runnable afterApply){parent.addView(text(label,12,GOLD,true));space(parent,6);String caption=selected.isEmpty()?values[0]:selected.size()==1?multiName(values,ids,selected.iterator().next()):"Выбрано: "+selected.size();TextView header=button(caption+"  ▾",()->openMultiFilter(label,values,ids,selected,afterApply),false);header.setGravity(Gravity.CENTER_VERTICAL);if(selected.size()==1&&(values==classFilters||values==schoolFilters))sealOption(header,values==schoolFilters?schoolKeys[selected.iterator().next()]:caption,false);parent.addView(header);space(parent,12);}
    private String multiName(String[] values,int[] ids,int id){for(int i=1;i<values.length;i++)if(ids[i]==id)return values[i];return "Выбрано";}
    private int[] sequentialIds(int count){int[] ids=new int[count];for(int i=0;i<count;i++)ids[i]=i;return ids;}
    private void openMultiFilter(String title,String[] values,int[] ids,java.util.Set<Integer> selected,Runnable afterApply){java.util.LinkedHashSet<Integer> draft=new java.util.LinkedHashSet<>(selected);LinearLayout content=column();ScrollView scroll=new ScrollView(this);LinearLayout options=column();scroll.addView(options);content.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(values.length*46),dp(350))));Dialog dialog=panelDialog(title,content);Runnable[] render=new Runnable[1];render[0]=()->{int y=scroll.getScrollY();options.removeAllViews();for(int i=0;i<values.length;i++){final int index=i;boolean checked=i==0?draft.isEmpty():draft.contains(ids[i]);TextView option=text(values[i],14,checked?TEXT:MUTED,checked);option.setPadding(dp(12),spacing(11),dp(12),spacing(11));option.setBackground(shape(checked?PRIMARY:PANEL,6));option.setSelected(checked);sealOption(option,values==schoolFilters?schoolKeys[i]:values[i],checked);options.addView(option);space(options,4);option.setOnClickListener(v->{if(index==0)draft.clear();else if(!draft.add(ids[index]))draft.remove(ids[index]);render[0].run();});}scroll.post(()->scroll.scrollTo(0,y));};render[0].run();space(content,12);content.addView(button("Применить",()->{selected.clear();selected.addAll(draft);dialog.dismiss();afterApply.run();refreshCatalog();},true));space(content,8);content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);}
    private int compareSpell(JSONObject a,JSONObject b,int field){if(field==1)return Integer.compare(a.optInt("level"),b.optInt("level"));if(field==2)return schoolName(a.optString("school")).compareToIgnoreCase(schoolName(b.optString("school")));return a.optString("name").compareToIgnoreCase(b.optString("name"));}
    private void sortOptions(LinearLayout parent,String label,String[] values,int selected,java.util.function.IntConsumer change){parent.addView(text(label,12,GOLD,true));space(parent,5);for(int i=0;i<values.length;i++){final int n=i;TextView row=text((i==selected?"●  ":"○  ")+values[i],14,i==selected?TEXT:MUTED,i==selected);row.setPadding(dp(8),spacing(7),dp(8),spacing(7));parent.addView(row);row.setOnClickListener(v->change.accept(n));}space(parent,8);}
    private void sortPopup(){LinearLayout content=column();Dialog dialog=panelDialog("Сортировка",content);boolean monsters=selectedTab==4,items=selectedTab==3&&magicGear;int[] choices=items?new int[]{gear.sort,gear.group}:monsters?new int[]{beasts.sort,beasts.group}:new int[]{sortBy,groupBy};Runnable[] render=new Runnable[1];render[0]=()->{content.removeAllViews();sortOptions(content,"СОРТИРОВАТЬ",items?MagicGear.SORT:monsters?Bestiary.SORT:sortFilters,choices[0],n->{choices[0]=n;render[0].run();});sortOptions(content,"ГРУППИРОВАТЬ",items?MagicGear.GROUP:monsters?Bestiary.GROUP:groupFilters,choices[1],n->{choices[1]=n;render[0].run();});content.addView(button("Применить",()->{if(items){gear.sort=choices[0];gear.group=choices[1];dialog.dismiss();renderMagicItems();return;}if(monsters){beasts.sort=choices[0];beasts.group=choices[1];}else{sortBy=choices[0];groupBy=choices[1];}dialog.dismiss();refreshCatalog();},true));space(content,8);content.addView(button("Отмена",dialog::dismiss,false));};render[0].run();showDialog(dialog);View panel=dialog.getWindow().getDecorView();panel.setAlpha(0f);panel.setTranslationY(dp(20));panel.animate().alpha(1f).translationY(0).setDuration(220).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();}
    private void confirmFilterReset(){LinearLayout content=column();content.addView(text(selectedTab==4?"Сбросить все фильтры бестиария?":"Сбросить выбранные класс, подкласс, уровень и школу?",14,TEXT,false));space(content,16);Dialog dialog=panelDialog("Сбросить фильтры?",content);content.addView(button("Сбросить",()->{if(selectedTab==4){for(java.util.Set<Integer> filter:beasts.filters)filter.clear();}else{selectedClasses.clear();selectedLevels.clear();selectedSchools.clear();selectedSubclasses.clear();}dialog.dismiss();refreshCatalog();},true));space(content,8);content.addView(button("Отмена",dialog::dismiss,false));showDialog(dialog);}
    private void quickFilters(){LinearLayout content=column();ScrollView scroll=new ScrollView(this);LinearLayout filters=column();scroll.addView(filters);content.addView(scroll,new LinearLayout.LayoutParams(-1,dp(340)));Dialog dialog=panelDialog(selectedTab==4?"Фильтры бестиария":"Фильтры заклинаний",content);Runnable[] render=new Runnable[1];render[0]=()->{filters.removeAllViews();if(selectedTab==4){monsterFilters(filters,()->render[0].run());return;}multiFilter(filters,"КЛАСС",classFilters,sequentialIds(classFilters.length),selectedClasses,()->{selectedSubclasses.removeIf(n->n==5?!selectedClasses.contains(3):!selectedClasses.contains(4));render[0].run();});if(selectedClasses.contains(3)||selectedClasses.contains(4)){java.util.ArrayList<String> names=new java.util.ArrayList<>();java.util.ArrayList<Integer> keys=new java.util.ArrayList<>();names.add("Все подклассы");keys.add(0);if(selectedClasses.contains(4))for(int i=1;i<paladinSubclasses.length;i++){names.add(paladinSubclasses[i]);keys.add(i);}if(selectedClasses.contains(3)){names.add("Круг луны");keys.add(5);}int[] ids=new int[keys.size()];for(int i=0;i<ids.length;i++)ids[i]=keys.get(i);multiFilter(filters,"ПОДКЛАСС",names.toArray(new String[0]),ids,selectedSubclasses,()->render[0].run());filters.addView(text("Другие подклассы пока не добавлены",12,MUTED,false));space(filters,10);}else if(!selectedClasses.isEmpty()){filters.addView(text("Заклинания подклассов этих классов пока не добавлены",12,MUTED,false));space(filters,10);}multiFilter(filters,"УРОВЕНЬ",levelFilters,sequentialIds(levelFilters.length),selectedLevels,()->render[0].run());multiFilter(filters,"ШКОЛА",schoolFilters,sequentialIds(schoolFilters.length),selectedSchools,()->render[0].run());};render[0].run();space(content,10);content.addView(button("Готово",dialog::dismiss,true));showDialog(dialog);}
    private void filterActions(){LinearLayout row=new LinearLayout(this);TextView reset=button("Сбросить фильтры",this::confirmFilterReset,false);row.addView(reset,new LinearLayout.LayoutParams(0,-1,1));ImageView sort=new ImageView(this);sort.setImageResource(ru.tavern.dnd.R.drawable.ic_sort);sort.setScaleType(ImageView.ScaleType.CENTER);sort.setColorFilter(GOLD);sort.setBackground(shape(PANEL,6));sort.setContentDescription("Сортировка и группировка");pressAnimation(sort);sort.setOnClickListener(v->sortPopup());LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(54),-1);p.setMargins(dp(8),0,0,0);row.addView(sort,p);body.addView(row,new LinearLayout.LayoutParams(-1,dp(50)));}
    private boolean matchesSpell(JSONObject s){if(!selectedLevels.isEmpty()&&!selectedLevels.contains(s.optInt("level",-1)+1))return false;if(!selectedSchools.isEmpty()){boolean found=false;for(int school:selectedSchools)if(schoolKeys[school].equals(s.optString("school")))found=true;if(!found)return false;}if(!selectedSubclasses.isEmpty()){for(int sub:selectedSubclasses){String[] available=sub==5?moonSpells:paladinSubclassSpells[sub];for(String name:available)if(name.equalsIgnoreCase(s.optString("name")))return true;}return false;}if(!selectedClasses.isEmpty()){JSONArray a=s.optJSONArray("classes");boolean found=false;if(a!=null)for(int i=0;i<a.length();i++)for(int cls:selectedClasses)if(classKeys[cls].equals(a.optString(i)))found=true;if(!found){boolean personal=false;if(current!=null)for(int cls:selectedClasses)if(classFilters[cls].equals(current.optString("class"))&&hasCharacterSpell(s.optString("name"))){personal=true;break;}if(!personal)return false;}}return true;}
    private void refreshCatalog(){if(selectedTab==4){monsterCatalog();return;}ScrollView old=(ScrollView)body.getParent();int y=old.getScrollY();spellCatalog();ScrollView updated=(ScrollView)body.getParent();updated.post(()->restoreSpellScroll(updated,y));}
    private void restoreSpellScroll(ScrollView scroll,int y){if(selectedTab==1)((ThemedScrollView)scroll).restorePosition(y);}
    private boolean magicGear;
    private String itemQuery="",otherItemQuery="";
    private MagicGear otherGear=new MagicGear();
    private boolean savedItemsOnly,itemsVisited;
    private static final String FAVORITE_ITEMS="favoriteMagicItemNames";
    private java.util.Set<String> favoriteItems;

    private java.util.Set<String> savedItems(){
        if(favoriteItems==null)favoriteItems=new java.util.HashSet<>(
                getSharedPreferences("MainActivity",MODE_PRIVATE)
                    .getStringSet(FAVORITE_ITEMS,java.util.Collections.emptySet()));
        return favoriteItems;
    }

    private void toggleItem(String name,TextView star){
        java.util.Set<String> names=savedItems();
        if(!names.add(name))names.remove(name);
        getSharedPreferences("MainActivity",MODE_PRIVATE).edit()
                .putStringSet(FAVORITE_ITEMS,new java.util.HashSet<>(names)).apply();
        if(selectedTab!=3||!magicGear)return;
        if(!savedItemsOnly&&star!=null){
            markFavorite(star,name,names.contains(name));
            return;
        }
        ThemedScrollView scroll=(ThemedScrollView)body.getParent();
        int offset=scroll.getScrollY();
        renderMagicItems();
        scroll.restorePosition(offset);
    }

    private void selectItems(boolean saved){
        if(saved==savedItemsOnly)return;
        savedItemsOnly=saved;
        MagicGear previous=gear;gear=otherGear;otherGear=previous;
        String query=itemQuery;itemQuery=otherItemQuery;otherItemQuery=query;
    }

    private void itemTabs(){
        if(!itemsVisited){
            itemsVisited=true;
            otherGear.group=0;
            selectItems(!savedItems().isEmpty());
        }
        TabPair tabs=new TabPair(9);
        for(int i=0;i<2;i++){
            boolean saved=i==0;
            TextView tab=button(saved?"Избранные":"Все предметы",()->{
                if(saved==savedItemsOnly){goTab(3);return;}
                rememberPage();
                selectItems(saved);
                reference(3);
                restorePage();
            },saved==savedItemsOnly);
            gearTabIcon(tab,saved?R.drawable.gear_star:R.drawable.gear_list,saved==savedItemsOnly);
            tabs.addTab(tab);
        }
        int index=root.indexOfChild((View)body.getParent());
        if(lowWide()&&widthDp()>=640){
            View categories=root.getChildAt(index-1);
            root.removeView(categories);
            LinearLayout combined=new LinearLayout(this);
            combined.setBaselineAligned(false);
            combined.addView(categories,new LinearLayout.LayoutParams(0,-1,1.15f));
            LinearLayout.LayoutParams right=new LinearLayout.LayoutParams(0,-1,1);
            right.leftMargin=dp(10);
            combined.addView(tabs,right);
            root.addView(combined,index-1);
        }else root.addView(tabs,index);
    }
    private MagicGear gear=new MagicGear();
    private JSONArray magicItems,magicRules,conditions;

    private JSONArray states(){
        if(conditions==null)conditions=readAsset("conditions.json");
        return conditions;
    }

    // Measure both labels together. Android's independent TextView autosizing can
    // pick different baselines for adjacent buttons, even at the same density.
    private final class TabPair extends LinearLayout {
        private final android.text.TextPaint measure=new android.text.TextPaint();
        TabPair(int bottom){
            super(MainActivity.this);
            setOrientation(HORIZONTAL);
            setBaselineAligned(false);
            setGravity(Gravity.CENTER_VERTICAL);
            setPadding(0,0,0,dp(bottom));
        }

        void addTab(TextView tab){
            tab.setGravity(Gravity.CENTER);
            tab.setMinHeight(dp(lowWide()?42:46));
            tab.setMaxLines(2);
            tab.setHorizontallyScrolling(false);
            tab.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1);
            if(getChildCount()>0)lp.leftMargin=dp(6);
            addView(tab,lp);
        }

        private int required(TextView tab,int px,boolean wrap){
            measure.set(tab.getPaint());
            measure.setTextSize(px);
            String label=tab.getText().toString();
            float width=measure.measureText(label);
            if(wrap){
                int split=label.indexOf(' ');
                if(split>0)width=Math.max(measure.measureText(label,0,split),measure.measureText(label,split+1,label.length()));
            }
            return (int)Math.ceil(width)+tab.getCompoundPaddingLeft()+tab.getCompoundPaddingRight()+dp(2);
        }

        @Override protected void onMeasure(int widthSpec,int heightSpec){
            TextView left=(TextView)getChildAt(0),right=(TextView)getChildAt(1);
            LinearLayout.LayoutParams a=(LinearLayout.LayoutParams)left.getLayoutParams();
            LinearLayout.LayoutParams b=(LinearLayout.LayoutParams)right.getLayoutParams();
            int available=Math.max(2,MeasureSpec.getSize(widthSpec)-b.leftMargin);
            int pad=Math.max(dp(4),Math.min(dp(10),available/45));
            int target=Math.round(android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,14,getResources().getDisplayMetrics()));
            for(int i=0;i<2;i++){
                TextView tab=(TextView)getChildAt(i);
                tab.setPadding(pad,dp(5),pad,dp(5));
            }
            int size=target;
            int minimum=Math.min(target,Math.max(dp(11),Math.round(target*.82f)));
            while(size>minimum&&required(left,size,false)+required(right,size,false)>available)size--;
            boolean wrap=required(left,size,false)+required(right,size,false)>available;
            if(wrap){
                size=target;
                while(size>dp(9)&&required(left,size,true)+required(right,size,true)>available)size--;
            }
            int first=required(left,size,wrap),second=required(right,size,wrap);
            a.width=TabWidths.first(available,first,second);
            b.width=available-a.width;
            left.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,size);
            right.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,size);
            super.onMeasure(widthSpec,heightSpec);
        }
    }

    private void gearTabIcon(TextView tab,int icon,boolean selected){
        itemSymbol(tab,icon,selected&&!paper()?TEXT:GOLD,narrow()?17:21);
        tab.setCompoundDrawablePadding(dp(narrow()?3:5));
    }

    private void equipmentTabs(){
        TabPair row=new TabPair(9);
        for(int i=0;i<2;i++){
            boolean magic=i==1;
            TextView tab=button(magic?"Магические предметы":"Снаряжение",()->{
                if(magic==magicGear){goTab(3);return;}
                rememberPage();
                magicGear=magic;
                reference(3);
                restorePage();
            },magic==magicGear);
            gearTabIcon(tab,magic?R.drawable.item_relic:R.drawable.ic_nav_pack,magic==magicGear);
            row.addTab(tab);
        }
        root.addView(row,root.indexOfChild((View)body.getParent()));
    }

    private GradientDrawable raritySurface(int ink,boolean selected){
        int percent=selected?19:8;
        int fill=Color.rgb((Color.red(PANEL)*(100-percent)+Color.red(ink)*percent)/100,
                (Color.green(PANEL)*(100-percent)+Color.green(ink)*percent)/100,
                (Color.blue(PANEL)*(100-percent)+Color.blue(ink)*percent)/100);
        GradientDrawable bg=shape(fill,8);
        bg.setStroke(dp(selected?2:1),(ink&0xffffff)|(selected?0xcc000000:0x55000000));
        return bg;
    }

    private void itemSymbol(TextView row,int icon,int color,int size){
        android.graphics.drawable.Drawable art=getDrawable(icon).mutate();
        art.setTint(color);
        art.setBounds(0,0,dp(size),dp(size));
        row.setCompoundDrawablePadding(dp(9));
        row.setCompoundDrawables(art,null,null,null);
    }

    private TextView rarityOption(int index,boolean dropdown,Dialog dialog){
        boolean selected=!dropdown&&gear.filter==index;
        String label=index==0?"Любая редкость":ReferenceBook.RARITIES[index-1];
        int ink=index==0?GOLD:ReferenceBook.rarityColor(index-1,paper());
        TextView row=text(label+(dropdown?"    ▾":selected?"    ✓":""),14,ink,true);
        row.setPadding(dp(12),spacing(8),dp(10),spacing(8));
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(46));
        row.setBackground(index==0&&!selected?shape(PANEL,7):raritySurface(ink,selected));
        itemSymbol(row,R.drawable.item_gem,ink,23);
        row.setSelected(selected);
        pressAnimation(row);
        row.setOnClickListener(v->{
            if(dropdown){chooseRarity();return;}
            dialog.dismiss();
            if(gear.filter!=index){gear.filter=index;renderMagicItems();}
        });
        return row;
    }

    private void chooseRarity(){
        LinearLayout panel=column(),options=column();
        Dialog dialog=panelDialog("Редкость предмета",panel);
        ScrollView scroll=new ScrollView(this);
        scroll.addView(options);
        panel.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(411),(int)(getResources().getDisplayMetrics().heightPixels*.58f))));
        for(int i=0;i<=ReferenceBook.RARITIES.length;i++){
            options.addView(rarityOption(i,false,dialog));
            space(options,5);
        }
        space(panel,10);
        panel.addView(button("Отмена",dialog::dismiss,false));
        showDialog(dialog);
    }

    private void itemControls(){
        guideHeading(body,"Редкость");
        LinearLayout bar=new LinearLayout(this);
        bar.addView(rarityOption(gear.filter,true,null),new LinearLayout.LayoutParams(0,-1,1));
        ImageView sort=new ImageView(this);
        sort.setImageResource(R.drawable.ic_sort);
        sort.setColorFilter(GOLD);
        sort.setScaleType(ImageView.ScaleType.CENTER);
        sort.setBackground(shape(PANEL,7));
        sort.setContentDescription("Сортировка и группировка предметов");
        pressAnimation(sort);
        sort.setOnClickListener(v->sortPopup());
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(50),-1);
        lp.leftMargin=dp(8);
        bar.addView(sort,lp);
        body.addView(bar,new LinearLayout.LayoutParams(-1,dp(48)));
        TextView summary=text(MagicGear.GROUP[gear.group]+"  ·  "+MagicGear.SORT[gear.sort].toLowerCase(java.util.Locale.ROOT),12,MUTED,false);
        summary.setPadding(dp(3),dp(5),0,dp(10));
        summary.setOnClickListener(v->sortPopup());
        body.addView(summary);
    }

    private void renderMagicItems(){
        ScrollView scroll=(ScrollView)body.getParent();
        scroll.setOnScrollChangeListener(null);
        ((ThemedScrollView)scroll).cancelRestore();
        body.removeAllViews();
        clearEquipmentPage();
        scroll.scrollTo(0,0);
        if(magicItems==null)magicItems=readAsset("magic_items.json");
        if(magicRules==null)magicRules=readAsset("magic_rules.json");
        if(savedItemsOnly&&savedItems().isEmpty()){
            guideParagraph(body,"В избранном пока нет предметов. Откройте «Все предметы» и нажмите ☆ рядом с названием.");
            return;
        }
        itemControls();
        java.util.List<JSONObject> matches=new java.util.ArrayList<>();
        for(int i=0;i<magicItems.length();i++){
            JSONObject m=magicItems.optJSONObject(i);
            if(!gear.matches(m)||!containsQuery(m.optString("name")+" "+m.optString("meta"),itemQuery))continue;
            if(savedItemsOnly)gear.collectFavorites(m,savedItems(),matches);else matches.add(m);
        }
        matches.sort(gear::compare);
        java.util.ArrayList<JSONObject> topics=new java.util.ArrayList<>();
        if(!savedItemsOnly&&gear.filter==0)for(int i=0;i<magicRules.length();i++){
            JSONObject m=magicRules.optJSONObject(i);
            if(containsQuery(m.optString("name"),itemQuery))topics.add(m);
        }
        boolean search=!itemQuery.isEmpty();
        body.setTag((savedItemsOnly?"favorites/":"")+(search?"items/search/":"items/")+gear.filter+"/"+gear.group);
        if(!topics.isEmpty())guideFold(body,"Правила магических предметов","Книга мастера  ·  216–227",search,box->{
            for(JSONObject m:topics)referenceRow(box,m,GOLD,"");
        });
        int count=matches.size();
        guideHeading(body,"Предметов найдено: "+count);
        if(count==0&&topics.isEmpty())guideParagraph(body,"Попробуйте изменить запрос или редкость.");
        if(gear.group==0){
            equipmentTable=body;
            visibleEquipment.addAll(matches);
            appendEquipment();
            scroll.setOnScrollChangeListener((v,x,y,oldX,oldY)->{
                if(y+scroll.getHeight()>=body.getHeight()-dp(400))appendEquipment();
            });
            return;
        }
        java.util.Map<String,java.util.List<JSONObject>> groups=new java.util.LinkedHashMap<>();
        for(JSONObject item:matches)groups.computeIfAbsent(gear.heading(item),k->new java.util.ArrayList<>()).add(item);
        for(java.util.Map.Entry<String,java.util.List<JSONObject>> group:groups.entrySet()){
            java.util.List<JSONObject> list=group.getValue();
            String heading=group.getKey();
            guideFold(body,heading+"  ·  "+list.size(),"",(search&&count<=60)||count<=15,box->{
                for(JSONObject m:list)magicRow(box,m);
            },gear.group==2?MagicGear.icon(heading):gear.group==1?R.drawable.item_gem:0,
              gear.group==1?ReferenceBook.rarityColor(gear.rank(list.get(0)),paper()):0);
        }
    }

    private void magicRow(LinearLayout parent,JSONObject item){
        int rank=gear.rank(item);
        int ink=ReferenceBook.rarityColor(rank,paper());
        String hint=ReferenceBook.RARITIES[rank]+(item.optInt("rarity")==6&&rank!=6?" вариант":"");
        if(gear.group!=2)hint=item.optString("category")+"  ·  "+hint;
        if(MagicGear.attuned(item))hint+="  ·  Настройка";
        LinearLayout row=new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10),spacing(10),dp(9),spacing(10));
        row.setBackground(raritySurface(ink,false));
        ImageView art=new ImageView(this);
        art.setImageResource(MagicGear.icon(item.optString("category")));
        art.setColorFilter(ink);
        art.setContentDescription(item.optString("category"));
        row.addView(art,new LinearLayout.LayoutParams(dp(32),dp(32)));
        LinearLayout info=column();
        info.setPadding(dp(10),0,0,0);
        info.addView(text(item.optString("name"),16,ink,true));
        space(info,3);
        info.addView(text(hint,12,MUTED,false));
        row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
        String name=MagicGear.favoriteKey(item,rank);
        TextView star=text("",25,GOLD,false);
        star.setGravity(Gravity.CENTER);
        markFavorite(star,name,savedItems().contains(name));
        star.setOnClickListener(v->toggleItem(name,star));
        row.addView(star,new LinearLayout.LayoutParams(dp(48),dp(48)));
        row.setOnClickListener(v->bookDetail(item,"",rank,star));
        pressAnimation(row);
        parent.addView(row);
        space(parent,6);
    }

    private void referenceRow(LinearLayout parent,JSONObject item,int ink,String hint){
        LinearLayout row=column();
        row.setMinimumHeight(dp(46));
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(6),spacing(10),dp(6),spacing(10));
        row.addView(text(item.optString("name"),16,ink,true));
        if(!hint.isEmpty()){space(row,3);row.addView(text(hint,12,MUTED,false));}
        row.setOnClickListener(v->bookDetail(item,""));
        pressAnimation(row);
        parent.addView(row);
        View divider=new View(this);
        divider.setBackgroundColor(LINE);
        parent.addView(divider,new LinearLayout.LayoutParams(-1,dp(1)));
    }

    private void inventoryButton(LinearLayout content, JSONObject item){
        if(current==null)return;
        String name=item.optString("name");
        boolean magic=item.has("rarity");
        String bases=magic?InventoryRules.bases(item.optString("meta")):"";
        boolean attack=item.has("damage")||(!bases.isEmpty()&&!bases.equals("любой Боеприпас"));
        if(!magic)loadEquipmentVariants();
        JSONArray variants=magic?null:equipmentVariants.optJSONArray(name);
        boolean mixed=bases.endsWith("или Боеприпас");
        TextView add=button(variants!=null||mixed?"Выбрать вариант":attack?"+  В снаряжение и атаки":"+  В снаряжение",()->{},false);
        add.setContentDescription(add.getText()+" · "+current.optString("name"));
        add.setOnClickListener(v->{
            if(variants!=null){
                LinearLayout list=column();
                ScrollView scroll=new ScrollView(this);
                scroll.addView(list);
                LinearLayout panel=column();
                panel.addView(scroll,new LinearLayout.LayoutParams(-1,dp(280)));
                Dialog picker=panelDialog(name,panel);
                for(int i=0;i<variants.length();i++){
                    JSONObject option=variants.optJSONObject(i);
                    list.addView(button(option.optString("name"),()->{
                        picker.dismiss();
                        bookDetail(option,name);
                    },false));
                    space(list,5);
                }
                showDialog(picker);
                return;
            }
            if(mixed){
                LinearLayout options=column();
                Dialog choice=panelDialog("Выбрать вариант",options);
                options.addView(button("Рукопашное оружие",()->{
                    choice.dismiss();
                    chooseBase(item,bases,true,0,add);
                },true));
                space(options,6);
                options.addView(button("Боеприпас",()->{
                    choice.dismiss();
                    storeItem(item,null,0,add);
                },false));
                showDialog(choice);
                return;
            }
            if(magic&&name.endsWith(" +1, +2, +3")){
                LinearLayout choices=column();
                Dialog picker=panelDialog("Бонус предмета",choices);
                for(int i=1;i<=3;i++){
                    int bonus=i;
                    choices.addView(button(signed(i)+"  ·  "+ReferenceBook.RARITIES[name.startsWith("Доспех ")?i+1:i],()->{
                        picker.dismiss();
                        chooseBase(item,bases,attack,bonus,add);
                    },false));
                    space(choices,5);
                }
                showDialog(picker);
            }else chooseBase(item,bases,attack,magic?InventoryRules.bonus(item.optString("description")):0,add);
        });
        content.addView(add);
        space(content,6);
    }

    private void chooseBase(JSONObject item,String bases,boolean attack,int bonus,TextView add){
        if(!attack||item.has("damage")){
            storeItem(item,attack?item:null,bonus,add);
            return;
        }
        if(equipmentData==null)equipmentData=includeCustom(readAsset("equipment.json"),1);
        JSONArray options=new JSONArray();
        for(int i=0;i<equipmentData.length();i++){
            JSONObject base=equipmentData.optJSONObject(i);
            if(base.has("damage")&&InventoryRules.accepts(bases,base.optString("name"),base.optString("category")))options.put(base);
        }
        if(options.length()==1)storeItem(item,options.optJSONObject(0),bonus,add);
        else showWeaponSelector(options.length()==0?equipmentData:options,base->storeItem(item,base,bonus,add));
    }

    private void storeItem(JSONObject item,JSONObject base,int bonus,TextView add){
        String original=item.optString("name");
        String name=original;
        String baseName=base==null?"":base.optString("name");
        if(base!=null&&original.equals("Оружие +1, +2, +3"))name=baseName+" "+signed(bonus);
        else if(item.has("rarity")&&original.endsWith(" +1, +2, +3"))name=original.substring(0,original.lastIndexOf(" +1,"))+" "+signed(bonus);
        else if(item.has("quantity"))name+=" × "+item.optString("quantity");
        if(base==null&&InventoryRules.bases(item.optString("meta")).endsWith("или Боеприпас"))name+=" (боеприпас)";
        String entry=name;
        if(base!=null&&item.has("rarity")&&!original.equals("Оружие +1, +2, +3"))entry+=" ("+baseName+")";
        JSONObject notes=characterSection("notes");
        JSONObject sheet=current.optJSONObject("sheet");
        JSONArray rows;
        try{rows=inventory(notes);}catch(JSONException e){showInfo("Снаряжение","Не удалось прочитать список вещей.");return;}
        JSONArray weapons=sheet.optJSONArray("weapons");
        boolean duplicate=false;
        for(int i=0;i<rows.length();i++)if(entry.equals(rows.optJSONObject(i).optString("label")))duplicate=true;
        if(base!=null&&weapons!=null)for(int i=0;i<weapons.length();i++){
            JSONObject w=weapons.optJSONObject(i);
            if(name.equals(wrappedValue(w,"name"))&&baseName.equals(w.optString("catalogName",name)))duplicate=true;
        }
        final String display=name,line=entry;
        Runnable commit=()->{
            try{
                JSONObject row=new JSONObject().put("label",line).put("count",1).put("source",original).put("magic",item.has("rarity")).put("requiresBond",MagicGear.attuned(item));
                if(base!=null){
                    JSONObject w=new JSONObject();
                    putWrapped(w,"name",display);
                    w.put("id",UUID.randomUUID().toString()).put("damageMode","auto");
                    if(item.has("rarity"))w.put("catalogName",baseName).put("itemBonus",bonus);
                    String key=base.optString("category").contains("Простое")?"weapon-simple":"weapon-martial";
                    JSONObject prof=armorProficiencies();
                    JSONObject training=prof==null?null:prof.optJSONObject(key);
                    boolean proficient=training!=null&&training.optBoolean("value");
                    if(training==null){
                        JSONObject cls=creationData("character_classes_2024.json",current.optString("class"));
                        JSONObject types=cls==null?null:cls.optJSONObject("weapons");
                        proficient=types!=null&&types.optBoolean(key.equals("weapon-simple")?"simple":"martial");
                    }
                    w.put("isProf",proficient);
                    JSONArray attacks=sheet.optJSONArray("weapons");
                    if(attacks==null){attacks=new JSONArray();sheet.put("weapons",attacks);}
                    attacks.put(w);
                    row.put("attackId",w.getString("id"));
                }
                rows.put(row);
                writeInventory(notes,rows);
                add.setText("✓  Добавлено · "+current.optString("name"));
                add.setContentDescription(add.getText());
                add.setEnabled(false);
                if(selectedTab==0)redrawSheetKeepingScroll();
            }catch(JSONException error){showInfo("Снаряжение","Не удалось добавить предмет.");}
        };
        if(!duplicate){commit.run();return;}
        LinearLayout panel=column();
        Dialog confirm=panelDialog("Добавить ещё один?",panel);
        panel.addView(text("У персонажа уже есть «"+line+"». "+(base==null?"Добавить ещё один экземпляр?":"Добавить ещё один экземпляр и отдельную атаку?"),14,TEXT,false));
        space(panel,12);
        panel.addView(button("Добавить ещё",()->{confirm.dismiss();commit.run();},true));
        space(panel,6);
        panel.addView(button("Отмена",confirm::dismiss,false));
        showDialog(confirm);
    }

    private void bookDetail(JSONObject item,String label){
        bookDetail(item,label,item.optInt("rarity",-1),null);
    }

    private void attunementHint(TextView subtitle,String meta){
        String term="настройка";
        int start=guideKey(meta).indexOf(term);
        if(start<0)return;
        android.text.SpannableString marked=new android.text.SpannableString(meta);
        marked.setSpan(new android.text.style.UnderlineSpan(),start,start+term.length(),
                android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        subtitle.setText(marked);
        subtitle.setContentDescription(meta+". Показать правила настройки");
        subtitle.setOnClickListener(v->equipmentHint(v,"Настройка",
                "Это магическая связь с предметом. Без неё обычно доступны только его немагические свойства.\n\n"+
                "Выполните требования в скобках и посвятите предмету Короткий отдых, всё время касаясь его.\n\n"+
                "Обычно можно быть настроенным на три предмета одновременно."));
    }

    private void bookDetail(JSONObject item,String label,int rank,TextView star){
        bookDetail(item,label,rank,star,null);
    }

    private void bookDetail(JSONObject item,String label,int rank,TextView star,JSONObject owned){
        String name=owned==null?item.optString("title",item.optString("name")):owned.optString("label");
        rememberCard(item.optString("title",item.optString("name")),item.has("rarity")?"Магический предмет":item.has("price")?"Снаряжение":label);
        boolean longName=owned!=null&&name.length()>65;
        LinearLayout content=column(),detail=column();
        Dialog dialog=panelDialog(longName?"Снаряжение":name,content);
        if(longName){detail.addView(text(name,15,TEXT,true));space(detail,8);}
        int color=rank<0?GOLD:ReferenceBook.rarityColor(rank,paper());
        String meta=item.optString("meta",label);
        if(item.optInt("rarity",-1)==6&&rank>=0&&rank<6)meta=meta.replace("редкость варьируется","вариант · "+ReferenceBook.RARITIES[rank]);
        if(!meta.isEmpty()){
            TextView subtitle=text(meta,14,color,true);
            if(item.has("rarity")){
                subtitle.setPadding(dp(9),spacing(10),dp(9),spacing(10));
                subtitle.setBackground(raritySurface(color,false));
                itemSymbol(subtitle,MagicGear.icon(item.optString("category")),color,32);
                attunementHint(subtitle,meta);
            }
            if("Состояние".equals(label)){
                int index=java.util.Arrays.asList(ReferenceBook.CONDITIONS).indexOf(name);
                if(index>=0)stateIcon(subtitle,index);
            }
            detail.addView(subtitle);
        }
        for(String key:new String[]{"price","weight","armor","damage","properties","mastery","quantity","container","note"}){
            String value=item.optString(key);
            if(value.isEmpty()||value.equals("—"))continue;
            String field;
            switch(key){
                case "price":field="Цена";break;
                case "weight":field="Вес";break;
                case "armor":field="КЗ";break;
                case "damage":field="Урон";break;
                case "properties":field="Свойства";break;
                case "mastery":field="Искусность";break;
                case "quantity":field="Количество";break;
                case "container":field="Контейнер";break;
                default:field="";
            }
            space(detail,5);
            TextView property=text(field.isEmpty()?value:field+"  ·  "+value,14,TEXT,true);
            if("damage".equals(key)||"note".equals(key))linkTerms(property,ReferenceBook.cardKey(item));
            detail.addView(property);
        }
        if(owned!=null)gearActions(detail,item,owned,dialog);
        for(String key:new String[]{"basics","intro","description"}){
            String value=item.optString(key);
            if(value.isEmpty())continue;
            space(detail,9);
            TextView desc=text("",15,TEXT,false);
            desc.setLineSpacing(dp(2),1.04f);
            desc.setText(markdown(value));
            linkTerms(desc,ReferenceBook.cardKey(item));
            detail.addView(desc);
        }
        JSONArray features=item.optJSONArray("features");
        if(features!=null)for(int i=0;i<features.length();i++){
            JSONObject f=features.optJSONObject(i);
            if(f!=null)guideFold(detail,f.optString("title"),"",false,p->guideParagraph(p,f.optString("description"),ReferenceBook.cardKey(f)));
        }
        ScrollView scroll=new ScrollView(this){
            @Override protected void onMeasure(int width,int height){
                int max=Math.min(dp(470),(int)(getResources().getDisplayMetrics().heightPixels*(owned==null?.51f:.40f)));
                if(MeasureSpec.getMode(height)!=MeasureSpec.UNSPECIFIED)max=Math.min(max,MeasureSpec.getSize(height));
                super.onMeasure(width,MeasureSpec.makeMeasureSpec(max,MeasureSpec.AT_MOST));
            }
        };
        scroll.addView(detail);
        content.addView(scroll,new LinearLayout.LayoutParams(-1,-2));
        space(content,12);
        if(owned!=null){
            inventoryControls(content,dialog,owned);
            showCard(dialog,item);
            return;
        }
        if(item.has("rarity")||item.has("price")&&item.has("weight"))inventoryButton(content,item);
        if(item.has("rarity")){
            String key=MagicGear.favoriteKey(item,rank);
            favoriteActions(content,dialog,savedItems().contains(key),()->toggleItem(key,star));
        }else content.addView(button("Закрыть",dialog::dismiss,true));
        showCard(dialog,item);
    }

    private void renderStates(){
        body.removeAllViews();
        int hits=0;
        for(int i=0;i<states().length();i++){
            JSONObject state=states().optJSONObject(i);
            if(!containsQuery(state.optString("name")+" "+state.optString("description"),stateQuery))continue;
            TextView row=button(state.optString("name"),()->bookDetail(state,"Состояние"),false);
            row.setGravity(Gravity.CENTER_VERTICAL);
            stateIcon(row,i);
            body.addView(row,new LinearLayout.LayoutParams(-1,dp(56)));
            space(body,7);
            hits++;
        }
        if(hits==0)guideParagraph(body,"Состояний не найдено.");
    }
    private String stateQuery="";
    private void stateIcon(TextView row,int index){
        android.graphics.drawable.Drawable art=getDrawable(ReferenceBook.ICONS[index]).mutate();
        art.setTint(GOLD);
        art.setBounds(0,0,dp(29),dp(29));
        row.setCompoundDrawablePadding(dp(12));
        row.setCompoundDrawables(art,null,null,null);
    }

    private void rememberCard(String name,String group){
        if(name.isEmpty())return;
        JSONArray next=new JSONArray().put(new JSONArray().put(name).put(group));
        try{
            JSONArray previous=new JSONArray(store().getString("recentCards","[]"));
            for(int i=0;i<previous.length()&&next.length()<30;i++){
                JSONArray row=previous.getJSONArray(i);
                if(!row.optString(0).equals(name)||!row.optString(1).equals(group))next.put(row);
            }
        }catch(JSONException ignored){}
        store().edit().putString("recentCards",next.toString()).apply();
    }
    private void recentCards(){
        LinearLayout wrap=column();
        Dialog dialog=panelDialog("Недавние карточки",wrap);
        LinearLayout list=settingsList(wrap);
        list.addView(text("Загружаем…",14,MUTED,false));
        space(wrap,8);
        wrap.addView(button("Закрыть",dialog::dismiss,false));
        showDialog(dialog);
        withBook(book->{
            if(!dialog.isShowing())return;
            list.removeAllViews();
            java.util.List<ReferenceBook.Entry> hits=new java.util.ArrayList<>();
            try{
                JSONArray history=new JSONArray(store().getString("recentCards","[]"));
                for(int i=0;i<history.length();i++){
                    JSONArray key=history.getJSONArray(i);
                    java.util.List<ReferenceBook.Entry> options=book.byName.get(ReferenceBook.key(key.getString(0)));
                    if(options==null)continue;
                    for(ReferenceBook.Entry e:options){
                        if(e.label.equals(key.getString(1))||e.label.startsWith(key.getString(1)+" · ")){
                            if(!hits.contains(e))hits.add(e);
                            break;
                        }
                    }
                }
            }catch(JSONException ignored){}
            if(hits.isEmpty())guideParagraph(list,"Откройте карточку в справочнике. Здесь сохраняются последние 30 просмотров.");
            else appendHits(list,hits,0,dialog);
        });
    }

    private ReferenceBook library;
    private final java.util.ArrayList<java.util.function.Consumer<ReferenceBook>> pendingBook=new java.util.ArrayList<>();
    private void withBook(java.util.function.Consumer<ReferenceBook> callback){
        if(library!=null){callback.accept(library);return;}
        pendingBook.add(callback);
        if(pendingBook.size()!=1)return;
        new Thread(()->{
            ReferenceBook loaded=buildIndex();
            runOnUiThread(()->{
                if(isDestroyed())return;
                loaded.add("Свои материалы",customLibrary());
                library=loaded;
                java.util.List<java.util.function.Consumer<ReferenceBook>> callbacks=new java.util.ArrayList<>(pendingBook);
                pendingBook.clear();
                for(java.util.function.Consumer<ReferenceBook> action:callbacks)action.accept(loaded);
            });
        },"reference-index").start();
    }
    @Override public void onTrimMemory(int level){
        super.onTrimMemory(level);
        if(level>=TRIM_MEMORY_UI_HIDDEN)library=null;
    }
    // A dismissed window immediately stops blocking its target, including during exit animations.
    private final java.util.Map<Object,String> cardWindows=new java.util.WeakHashMap<>();
    private java.util.Set<String> visibleCards(){
        java.util.Set<String> keys=new java.util.HashSet<>();
        for(java.util.Map.Entry<Object,String> entry:cardWindows.entrySet()){
            Object window=entry.getKey();
            if(window instanceof Dialog&&((Dialog)window).isShowing()||
               window instanceof PopupWindow&&((PopupWindow)window).isShowing())keys.add(entry.getValue());
        }
        return keys;
    }

    private boolean allowCard(Object window,String key){
        java.util.Set<String> active=visibleCards();
        if(active.contains(key))return false;
        if(active.size()>=12){
            playFeedback("Закройте одну из предыдущих карточек");
            return false;
        }
        cardWindows.put(window,key);
        return true;
    }

    private void showCard(Dialog dialog,JSONObject item){
        if(allowCard(dialog,ReferenceBook.cardKey(item)))showDialog(dialog);
    }

    private void openEntry(ReferenceBook.Entry e,Dialog parent){
        if(visibleCards().contains(e.cardKey))return;
        JSONObject item=e.data;
        if(item.has("cr")){readFavorites();monsterDetail(item,null);}
        else if(item.has("descriptionRu")){loadSpells();spellDetail(item);}
        else if(item.has("customKind")&&parent!=null)customDetail(item,parent);
        else bookDetail(item,e.label);
    }
    private void openMatches(String title,java.util.List<ReferenceBook.Entry> hits){
        java.util.Set<String> active=visibleCards();
        if(active.contains(ReferenceBook.cardKey("matches",title)))return;
        hits=new java.util.ArrayList<>(hits);
        hits.removeIf(e->active.contains(e.cardKey));
        if(hits.isEmpty())return;
        if(hits.size()==1&&!hits.get(0).data.has("customKind")){openEntry(hits.get(0),null);return;}
        LinearLayout wrap=column();
        Dialog dialog=panelDialog(title,wrap);
        LinearLayout list=settingsList(wrap);
        appendHits(list,hits,0,dialog);
        wrap.addView(button("Закрыть",dialog::dismiss,false));
        if(allowCard(dialog,ReferenceBook.cardKey("matches",title)))showDialog(dialog);
    }
    private static final java.util.regex.Pattern INLINE_NAME=java.util.regex.Pattern.compile(
        "«([^«»\\n]{2,90})»|\"([^\"\\n]{2,90})\"|(?<![\\p{L}\\d])[А-ЯЁ][а-яёА-ЯЁ-]+");
    private void referenceLinks(TextView view,ReferenceBook book,java.util.Set<String> path){
        android.text.SpannableString value=new android.text.SpannableString(view.getText());
        java.util.regex.Matcher m=INLINE_NAME.matcher(value);
        int until=0;
        boolean found=false;
        while(m.find()){
            if(m.start()<until)continue;
            String name=m.group(1)!=null?m.group(1):m.group(2);
            int end=m.end();
            if(name==null){
                int limit=end;
                while(limit<value.length()&&limit-m.start()<86){
                    char c=value.charAt(limit);
                    if(!Character.isLetter(c)&&c!=' '&&c!='-')break;
                    limit++;
                }
                boolean contextual=book.explicitContext(value,m.start());
                for(int pos=limit;pos>=end;pos--){
                    if(!Character.isLetter(value.charAt(pos-1))||(pos<value.length()&&Character.isLetter(value.charAt(pos))))continue;
                    String candidate=value.subSequence(m.start(),pos).toString().trim();
                    if(!candidate.contains(" ")&&!contextual)continue;
                    if(book.byName.containsKey(ReferenceBook.key(candidate))){
                        name=candidate;end=m.start()+name.length();break;
                    }
                }
            }
            if(name==null)continue;
            java.util.List<ReferenceBook.Entry> hits=book.byName.get(ReferenceBook.key(name));
            if(hits==null)continue;
            until=end;
            java.util.List<ReferenceBook.Entry> available=new java.util.ArrayList<>();
            for(ReferenceBook.Entry hit:hits)if(!path.contains(hit.cardKey))available.add(hit);
            // A quoted title can also match a condition (e.g. «Невидимость»).
            // Do not leave a second kind of link underneath a suppressed title.
            for(android.text.style.ClickableSpan old:value.getSpans(m.start(),end,android.text.style.ClickableSpan.class)){
                value.removeSpan(old);
                found=true;
            }
            if(available.isEmpty()||path.contains(ReferenceBook.cardKey("matches",name)))continue;
            final String term=name;
            value.setSpan(new android.text.style.ClickableSpan(){
                public void onClick(View v){if(v.isAttachedToWindow())openMatches(term,available);}
                public void updateDrawState(android.text.TextPaint ink){ink.setColor(GOLD);ink.setUnderlineText(true);}
            },m.start(),end,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            found=true;until=end;
        }
        if(found){view.setText(value);view.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());}
    }

    private void linkTerms(TextView view,String owner){
        // Capture the path before asynchronous index loading. Later windows must not
        // change which references in the original card are available.
        java.util.Set<String> path=visibleCards();
        if(owner!=null)path.add(owner);
        if(paper())view.setTypeface(bookFonts().body);
        android.text.SpannableString value=new android.text.SpannableString(view.getText());
        java.util.regex.Matcher m=ReferenceBook.TERMS.matcher(value);
        boolean found=false;
        while(m.find()){
            int group=1;
            while(group<=m.groupCount()&&m.start(group)<0)group++;
            final int index=group-1;
            if(index>=ReferenceBook.CONDITIONS.length||path.contains(ReferenceBook.cardKey("condition",ReferenceBook.CONDITIONS[index])))continue;
            found=true;
            value.setSpan(new android.text.style.ClickableSpan(){
                @Override public void onClick(View v){
                    JSONObject state=states().optJSONObject(index);
                    rememberCard(state.optString("name"),"Состояние");
                    equipmentHint(v,state.optString("name"),state.optString("description"));
                }
                @Override public void updateDrawState(android.text.TextPaint ink){
                    ink.setColor(GOLD);
                    ink.setUnderlineText(true);
                }
            },m.start(),m.end(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        java.util.regex.Matcher dice=WeaponDamage.INLINE.matcher(value);
        while(dice.find()){
            String formula=dice.group();
            WeaponDamage pool=WeaponDamage.parse(formula);
            if(pool==null)continue;
            value.setSpan(new android.text.style.ClickableSpan(){
                public void onClick(View v){
                    WeaponDamage.Roll roll=pool.roll(new java.util.Random(),false);
                    rollResult(formula,roll.dice+(pool.modifier==0?"":"  "+signed(pool.modifier)),roll.diceSum+pool.modifier,null);
                }
                public void updateDrawState(android.text.TextPaint ink){ink.setUnderlineText(true);ink.setFakeBoldText(true);}
            },dice.start(),dice.end(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            found=true;
        }
        if(found){
            view.setText(value);
            view.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());
        }
        if(INLINE_NAME.matcher(value).find()){
            java.lang.ref.WeakReference<TextView> ref=new java.lang.ref.WeakReference<>(view);
            withBook(book->{TextView target=ref.get();if(target!=null)referenceLinks(target,book,path);});
        }
    }

    private ReferenceBook buildIndex(){
        ReferenceBook book=new ReferenceBook();
        book.add("Заклинание",readAsset("spells_ru.json"));
        book.add("Магический предмет",readAsset("magic_items.json"));
        book.add("Правила предметов",readAsset("magic_rules.json"));
        book.add("Снаряжение",readAsset("equipment.json"));
        book.add("Бестиарий",readAsset("bestiary/index.json"));
        book.add("Состояние",readAsset("conditions.json"));
        book.add("Действие",readAsset("actions_ru.json"));
        JSONArray groups=readAsset("rules_sections.json");
        for(int i=0;i<groups.length();i++){
            JSONObject section=groups.optJSONObject(i);
            if(!"Состояния".equals(section.optString("name")))
                book.add("Правила · "+section.optString("name"),section.optJSONArray("rules"));
        }
        book.add("Класс",readAsset("guide_classes.json"));
        book.add("Раса",readAsset("guide_species.json"));
        book.add("Черты",readAsset("guide_feats.json"));
        return book;
    }

    private void globalSearch(){
        LinearLayout panel=column(),searchRow=new LinearLayout(this),list=column();
        Dialog dialog=panelDialog("Поиск по справочнику",panel);
        EditText search=editorInput("",false);
        search.setHint("Название или раздел");
        search.setHintTextColor(MUTED);
        searchRow.addView(search,new LinearLayout.LayoutParams(0,dp(46),1));
        searchRow.addView(searchClear(search,GOLD),new LinearLayout.LayoutParams(dp(44),dp(46)));
        panel.addView(searchRow);
        space(panel,10);
        ScrollView scroll=new ScrollView(this);
        scroll.addView(list);
        panel.addView(scroll,new LinearLayout.LayoutParams(-1,(int)(getResources().getDisplayMetrics().heightPixels*.43f)));
        space(panel,10);
        panel.addView(button("Закрыть",dialog::dismiss,false));
        list.addView(text("Открываем справочник…",14,MUTED,false));
        ReferenceBook[] index={null};
        Runnable refresh=()->{
            if(!dialog.isShowing()||index[0]==null)return;
            list.removeAllViews();
            scroll.scrollTo(0,0);
            String q=search.getText().toString().trim();
            if(q.isEmpty()){
                guideParagraph(list,"Ищите заклинания, предметы, существ, классы, расы, особенности, черты, действия и состояния.");
                return;
            }
            java.util.List<ReferenceBook.Entry> hits=index[0].find(q);
            guideHeading(list,"Найдено: "+hits.size());
            appendHits(list,hits,0,dialog);
        };
        search.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){}
            public void afterTextChanged(android.text.Editable e){search.removeCallbacks(refresh);search.postDelayed(refresh,140);}
        });
        showDialog(dialog);
        withBook(book->{if(dialog.isShowing()){index[0]=book;refresh.run();}});
    }

    private void appendHits(LinearLayout list,java.util.List<ReferenceBook.Entry> hits,int start,Dialog dialog){
        int end=Math.min(start+24,hits.size());
        for(int i=start;i<end;i++){
            ReferenceBook.Entry e=hits.get(i);
            JSONObject item=e.data;
            LinearLayout row=column();
            row.setPadding(dp(10),spacing(9),dp(10),spacing(9));
            row.setBackground(shape(HEADER,7));
            if(item.has("cr")){
                seal(row,item.optString("type"),PANEL,34,7,false);
                row.setPadding(dp(10),spacing(9),dp(55),spacing(9));
            }
            int color=item.has("rarity")?ReferenceBook.rarityColor(item.optInt("rarity"),paper()):TEXT;
            if(item.has("rarity")){
                row.setBackground(raritySurface(color,false));
            }
            TextView resultTitle=text(e.name,15,color,true);
            if(item.has("rarity"))itemSymbol(resultTitle,MagicGear.icon(item.optString("category")),color,26);
            row.addView(resultTitle);
            space(row,3);
            row.addView(text(e.label,12,MUTED,false));
            row.setOnClickListener(v->{
                ((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(v.getWindowToken(),0);
                openEntry(e,dialog);
            });
            list.addView(row);
            space(list,6);
        }
        if(end<hits.size()){
            TextView next=button("Показать ещё",()->{},false);
            next.setOnClickListener(v->{list.removeView(v);appendHits(list,hits,end,dialog);});
            list.addView(next);
        }
    }

    private void readFavorites(){
        favoriteNames.clear();
        favoriteNames.addAll(getSharedPreferences("MainActivity",MODE_PRIVATE)
                .getStringSet(FAVORITE_CREATURES,java.util.Collections.emptySet()));
    }

    private JSONArray homebrew;
    private static final String[] CUSTOM_TYPES={"Заклинание","Предмет","Особенность"};
    private JSONArray customLibrary(){
        if(homebrew==null){
            try{homebrew=new JSONArray(getSharedPreferences("MainActivity",MODE_PRIVATE).getString("customLibrary","[]"));}
            catch(JSONException e){homebrew=new JSONArray();}
        }
        return homebrew;
    }

    private JSONArray includeCustom(JSONArray target,int kind){
        for(int i=0;i<customLibrary().length();i++){
            JSONObject m=homebrew.optJSONObject(i);
            if(m.optInt("customKind")==kind)target.put(m);
        }
        return target;
    }

    private void libraryDialog(){
        LinearLayout panel=column(),list=column();
        Dialog dialog=panelDialog("Свои материалы",panel);
        panel.addView(button("＋  Создать",()->{
            LinearLayout options=column();
            Dialog type=panelDialog("Что создать?",options);
            for(int i=0;i<CUSTOM_TYPES.length;i++){
                int kind=i;
                options.addView(button(CUSTOM_TYPES[i],()->{type.dismiss();editCustom(kind,null,dialog);},false));
                space(options,7);
            }
            showDialog(type);
        },true));
        space(panel,12);
        ScrollView scroll=new ScrollView(this);
        scroll.addView(list);
        panel.addView(scroll,new LinearLayout.LayoutParams(-1,(int)(getResources().getDisplayMetrics().heightPixels*.43f)));
        for(int k=0;k<3;k++){
            boolean first=true;
            for(int i=0;i<customLibrary().length();i++){
                JSONObject m=homebrew.optJSONObject(i);
                if(m.optInt("customKind")!=k)continue;
                if(first){guideHeading(list,new String[]{"Заклинания","Предметы","Особенности"}[k]);first=false;}
                LinearLayout row=new LinearLayout(this);
                TextView name=button(m.optString("name"),()->customDetail(m,dialog),false);
                name.setGravity(Gravity.CENTER_VERTICAL);
                row.addView(name,new LinearLayout.LayoutParams(0,-2,1));
                row.addView(editIcon("Редактировать",()->editCustom(m.optInt("customKind"),m,dialog)),new LinearLayout.LayoutParams(dp(46),dp(48)));
                list.addView(row);
                space(list,6);
            }
        }
        if(homebrew.length()==0)guideParagraph(list,"Создайте своё заклинание, предмет или особенность. Материалы будут доступны всем вашим персонажам на этом устройстве.");
        space(panel,10);
        panel.addView(button("Закрыть",dialog::dismiss,false));
        showDialog(dialog);
    }

    private void customDetail(JSONObject m,Dialog parent){
        rememberCard(m.optString("name"),"Свои материалы");
        int kind=m.optInt("customKind");
        if(kind==0){loadSpells();spellDetail(m);return;}
        if(kind==1){bookDetail(m,"Свой предмет");return;}
        LinearLayout panel=column();
        Dialog d=panelDialog(m.optString("name"),panel);
        ScrollView scroll=new ScrollView(this);
        TextView desc=text("",15,TEXT,false);
        desc.setText(markdown(m.optString("description")));
        linkTerms(desc,ReferenceBook.cardKey(m));
        scroll.addView(desc);
        panel.addView(scroll,new LinearLayout.LayoutParams(-1,dp(230)));
        if(current!=null){
            boolean exists=hasNamedFeature(m.optString("name"));
            TextView add=button(exists?"✓ Уже добавлено":"Добавить персонажу",()->{
                try{
                    JSONArray features=current.optJSONArray("features");
                    if(features==null){features=new JSONArray();current.put("features",features);}
                    features.put(new JSONObject().put("title",m.optString("name")).put("description",m.optString("description")).put("category","Свои особенности"));
                    save();
                    d.dismiss();
                    parent.dismiss();
                    if(selectedTab==0)redrawSheetKeepingScroll();
                }catch(JSONException e){showInfo("Ошибка","Не удалось сохранить особенность.");}
            },!exists);
            add.setEnabled(!exists);
            panel.addView(add);
            space(panel,8);
        }
        panel.addView(button("Закрыть",d::dismiss,false));
        showCard(d,m);
    }

    private EditText customField(LinearLayout form,JSONObject data,String key,String title,String hint){
        EditText e=field(form,title,hint);
        if(!"—".equals(data.optString(key)))e.setText(data.optString(key));
        return e;
    }

    private void editCustom(int kind,JSONObject old,Dialog parent){
        JSONObject data=old==null?new JSONObject():old;
        LinearLayout panel=column(),form=column();
        Dialog dialog=panelDialog(CUSTOM_TYPES[kind],panel);
        ScrollView scroll=new ScrollView(this);
        scroll.addView(form);
        panel.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(445),(int)(getResources().getDisplayMetrics().heightPixels*.46f))));
        EditText name=customField(form,data,"name","Название","Введите название");
        String[] levels={"Заговор","1 уровень","2 уровень","3 уровень","4 уровень","5 уровень","6 уровень","7 уровень","8 уровень","9 уровень"};
        Choice level=kind==0?select(form,"Уровень",levels):null;
        Choice school=kind==0?select(form,"Школа",java.util.Arrays.copyOfRange(schoolFilters,1,schoolFilters.length)):null;
        java.util.Set<String> classes=new java.util.LinkedHashSet<>();
        if(kind==0){
            level.selected=data.optInt("level");level.refresh();
            for(int i=1;i<schoolKeys.length;i++)if(schoolKeys[i].equals(data.optString("school")))school.selected=i-1;
            school.refresh();
            JSONArray saved=data.optJSONArray("classes");
            if(saved!=null&&saved.length()<classKeys.length-1)for(int i=0;i<saved.length();i++)classes.add(saved.optString(i));
            guideFold(form,"Классы","Без выбора доступно всем",false,box->{
                for(int i=1;i<classKeys.length;i++){
                    String code=classKeys[i];
                    TextView option=button(classFilters[i],()->{},classes.contains(code));
                    option.setOnClickListener(v->{
                        if(!classes.add(code))classes.remove(code);
                        option.setBackground(shape(classes.contains(code)?PRIMARY:PANEL,6));
                    });
                    box.addView(option);space(box,4);
                }
            });
        }
        EditText casting=kind==0?customField(form,data,"casting","Время накладывания","1 действие"):null;
        EditText range=kind==0?customField(form,data,"rangeRu","Дистанция","60 футов"):null;
        EditText components=kind==0?customField(form,data,"componentsRu","Компоненты","В, С, М (описание)"):null;
        EditText duration=kind==0?customField(form,data,"durationRu","Длительность","Мгновенная"):null;
        EditText price=kind==1?customField(form,data,"price","Цена","Например, 5 ЗМ"):null;
        EditText weight=kind==1?customField(form,data,"weight","Вес","Например, 1 фунт"):null;
        guideHeading(form,"Описание");
        EditText desc=editorInput(data.optString(kind==0?"descriptionRu":"description"),true);
        form.addView(desc,new LinearLayout.LayoutParams(-1,dp(145)));
        space(panel,10);
        panel.addView(button("Сохранить",()->{
            String title=name.getText().toString().trim(),description=desc.getText().toString().trim();
            if(title.isEmpty()||description.isEmpty()){showInfo("Не хватает данных","Заполните название и описание.");return;}
            for(int i=0;i<customLibrary().length();i++){
                JSONObject other=homebrew.optJSONObject(i);
                if(other!=old&&other.optInt("customKind")==kind&&guideKey(other.optString("name")).equals(guideKey(title))){
                    showInfo("Название занято","Такой материал уже есть в вашей коллекции.");return;
                }
            }
            if(kind==0){
                loadSpells();
                for(int i=0;i<spellData.length();i++){
                    JSONObject spell=spellData.optJSONObject(i);
                    if(spell!=old&&guideKey(spell.optString("name")).equals(guideKey(title))){
                        showInfo("Название занято","Выберите другое название заклинания.");return;
                    }
                }
            }
            try{
                JSONObject item=new JSONObject().put("customKind",kind).put("name",title);
                if(kind==0){
                    item.put("level",level.selected).put("school",schoolKeys[school.selected+1]);
                    item.put("metaRu",levels[level.selected]+" · "+schoolFilters[school.selected+1]+" · Своё");
                    if(classes.isEmpty())for(int i=1;i<classKeys.length;i++)classes.add(classKeys[i]);
                    item.put("classes",new JSONArray(classes));
                    item.put("casting",customValue(casting)).put("rangeRu",customValue(range));
                    item.put("componentsRu",customValue(components)).put("durationRu",customValue(duration));
                    item.put("descriptionRu",description);
                }else{
                    item.put("description",description);
                    if(kind==1)item.put("category","Свои предметы").put("price",customValue(price)).put("weight",customValue(weight));
                }
                saveLibrary(old,item,dialog,parent);
            }catch(JSONException e){showInfo("Ошибка","Не удалось сохранить материал.");}
        },true));
        space(panel,6);
        if(old!=null){
            panel.addView(button("Удалить",()->{
                LinearLayout confirm=column();
                Dialog question=panelDialog("Удалить материал?",confirm);
                confirm.addView(text(old.optString("name"),15,TEXT,true));
                space(confirm,12);
                confirm.addView(button("Удалить",()->{question.dismiss();saveLibrary(old,null,dialog,parent);},true));
                space(confirm,6);
                confirm.addView(button("Отмена",question::dismiss,false));
                showDialog(question);
            },false));space(panel,6);
        }
        panel.addView(button("Отмена",dialog::dismiss,false));
        showDialog(dialog);
    }

    private String customValue(EditText input){
        String value=input.getText().toString().trim();
        return value.isEmpty()?"—":value;
    }

    private void saveLibrary(JSONObject old,JSONObject replacement,Dialog editor,Dialog parent){
        if(old!=null&&old.optInt("customKind")==0&&(replacement==null||!old.optString("name").equals(replacement.optString("name")))){
            for(int i=0;i<characters.length();i++){
                JSONObject hero=characters.optJSONObject(i);
                JSONArray spells=hero==null?null:hero.optJSONArray("spells");
                if(spells==null)continue;
                for(int j=0;j<spells.length();j++){
                    JSONObject spell=spells.optJSONObject(j);
                    if(spell!=null&&old.optString("name").equals(spell.optString("catalogName",spell.optString("title")))){
                        showInfo("Заклинание используется","Перед удалением или переименованием уберите его из заклинаний персонажа «"+hero.optString("name")+"».");return;
                    }
                }
            }
        }
        JSONArray updated=new JSONArray();
        for(int i=0;i<customLibrary().length();i++)if(homebrew.optJSONObject(i)!=old)updated.put(homebrew.optJSONObject(i));
        if(replacement!=null)updated.put(replacement);
        homebrew=updated;library=null;
        getSharedPreferences("MainActivity",MODE_PRIVATE).edit().putString("customLibrary",updated.toString()).apply();
        editor.dismiss();parent.dismiss();
        spellData=null;equipmentData=null;
        if(selectedTab==1||selectedTab==3||selectedTab==2){
            rememberPage();
            reference(selectedTab);
            restorePage();
        }
        libraryDialog();
    }

    private Bestiary beasts,allBeasts,savedBeasts;
    private boolean favoritesOnly;
    private final java.util.Set<String> favoriteNames=new java.util.HashSet<>();
    private static final String FAVORITE_CREATURES="favoriteCreatureNames";

    private void switchMonsters(boolean saved){
        if(saved==favoritesOnly){goTab(4);return;}
        rememberPage();
        favoritesOnly=saved;
        monsterCatalog();
        restorePage();
    }

    private void monsterTabs(){
        TabPair tabs=new TabPair(0);
        tabs.addTab(button("Избранные",()->switchMonsters(true),favoritesOnly));
        tabs.addTab(button("Все существа",()->switchMonsters(false),!favoritesOnly));
        root.addView(tabs,root.indexOfChild((View)body.getParent()));
    }

    private void markFavorite(TextView star,String name){
        markFavorite(star,name,favoriteNames.contains(name));
    }

    private void markFavorite(TextView star,String name,boolean saved){
        star.setText(saved?"★":"☆");
        star.setTextColor(saved?GOLD:MUTED);
        star.setContentDescription((saved?"Убрать из избранного: ":"Добавить в избранное: ")+name);
    }

    private void toggleMonster(String name,TextView star){
        if(!favoriteNames.add(name))favoriteNames.remove(name);
        getSharedPreferences("MainActivity",MODE_PRIVATE).edit()
                .putStringSet(FAVORITE_CREATURES,new java.util.HashSet<>(favoriteNames)).apply();
        if(star==null){
            if(selectedTab==4){rememberPage();monsterCatalog();restorePage();}
            return;
        }
        if(favoritesOnly){
            int offset=((ScrollView)body.getParent()).getScrollY();
            renderMonsters();
            ((ThemedScrollView)body.getParent()).restorePosition(offset);
        }else markFavorite(star,name);
    }

    private void monsterFilters(LinearLayout parent,Runnable changed){
        for(int i=0;i<Bestiary.LABELS.length;i++){
            String[] options=beasts.options[i];
            multiFilter(parent,Bestiary.LABELS[i],options,sequentialIds(options.length),beasts.filters.get(i),changed);
        }
    }

    private void monsterCatalog(){
        selectedTab=4;
        start("Справочник  /  D&D 2024","Бестиарий","");
        if(allBeasts==null){
            JSONArray index=beastIndex!=null?beastIndex:readAsset("bestiary/index.json");
            beastIndex=null;
            allBeasts=new Bestiary(index);
            savedBeasts=new Bestiary(index);
            readFavorites();
            favoritesOnly=!favoriteNames.isEmpty();
        }
        beasts=favoritesOnly?savedBeasts:allBeasts;
        monsterTabs();
        space(body,6);
        if(!favoritesOnly){
            monsterFilters(body,()->{});
            filterActions();
        }
        space(body,10);
        spellResults=column();
        body.addView(spellResults);
        renderMonsters();
        addSpellSearch();
        nav();
        overlaySpellChrome();
    }

    private void searchMonsters(){
        renderMonsters();
        if(beasts.query.isEmpty())return;
        ThemedScrollView scroll=(ThemedScrollView)body.getParent();
        // Leave the first match below the floating filter button, even with the keyboard open.
        scroll.restorePosition(spellResults.getTop()+dp(8));
    }

    private void renderMonsters(){
        ThemedScrollView scroll=(ThemedScrollView)body.getParent();
        scroll.cancelRestore();
        scroll.scrollTo(0,0);
        beasts.update(favoritesOnly?favoriteNames:null);
        spellResults.removeAllViews();
        if(favoritesOnly&&favoriteNames.isEmpty()){
            guideParagraph(spellResults,"В избранном пока нет существ. Откройте «Все существа» и нажмите ☆ рядом с нужным названием.");
            return;
        }
        LinearLayout summary=new LinearLayout(this);
        summary.setGravity(Gravity.CENTER_VERTICAL);
        summary.addView(text("НАЙДЕНО: "+beasts.visible.size(),12,GOLD,true),new LinearLayout.LayoutParams(0,-2,1));
        if(favoritesOnly){
            ImageView sort=new ImageView(this);
            sort.setImageResource(R.drawable.ic_sort);
            sort.setColorFilter(GOLD);
            sort.setBackground(shape(PANEL,6));
            sort.setScaleType(ImageView.ScaleType.CENTER);
            sort.setContentDescription("Сортировка и группировка");
            sort.setOnClickListener(v->sortPopup());
            summary.addView(sort,new LinearLayout.LayoutParams(dp(48),dp(42)));
        }
        spellResults.addView(summary);
        space(spellResults,10);
        if(beasts.visible.isEmpty())guideParagraph(spellResults,favoritesOnly?"В избранном нет совпадений. Измените запрос.":"Существ не найдено. Измените запрос или фильтры.");
        appendMonsters();
    }

    private String habitats(JSONObject monster){
        JSONArray arr=monster.optJSONArray("hab");
        java.util.ArrayList<String> names=new java.util.ArrayList<>();
        for(int i=0;i<arr.length();i++){
            String h=arr.optString(i);
            names.add(h.equals("Планы")&&monster.has("plane")?monster.optString("plane"):h);
        }
        return android.text.TextUtils.join(", ",names);
    }

    private void appendMonsters(){
        int end=Math.min(beasts.drawn+20,beasts.visible.size());
        while(beasts.drawn<end){
            JSONObject m=beasts.visible.get(beasts.drawn++);
            String group=beasts.heading(m);
            if(!group.equals(beasts.lastGroup)){
                beasts.lastGroup=group;
                spellResults.addView(text(group.toUpperCase(java.util.Locale.ROOT),13,GOLD,true));
                space(spellResults,7);
            }
            LinearLayout row=new LinearLayout(this);
            String type=m.optString("type");
            int ink=Seals.school(type,paper(),GOLD);
            int tint=Color.rgb((Color.red(PANEL)*94+Color.red(ink)*6)/100,
                    (Color.green(PANEL)*94+Color.green(ink)*6)/100,
                    (Color.blue(PANEL)*94+Color.blue(ink)*6)/100);
            GradientDrawable surface=shape(tint,10);
            surface.setStroke(dp(1),(ink&0xffffff)|0x55000000);
            row.setBackground(surface);
            row.setPadding(dp(7),spacing(8),dp(2),spacing(8));
            ImageView icon=new ImageView(this);
            icon.setImageResource(Seals.icon(type));
            icon.setColorFilter(ink);
            icon.setPadding(0,0,dp(6),0);
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            row.addView(icon,new LinearLayout.LayoutParams(dp(39),dp(33)));
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout info=column();
            info.setPadding(0,0,dp(5),0);
            info.addView(text(m.optString("name"),16,TEXT,true));
            space(info,4);
            info.addView(text(beasts.label(m,2)+"  ·  "+beasts.label(m,3),12,ink,false));
            row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            TextView cr=text("КО "+m.optString("cr"),13,GOLD,true);
            cr.setBackground(shape(HEADER,6));
            cr.setGravity(Gravity.CENTER);
            fitAction(cr,13);
            row.addView(cr,new LinearLayout.LayoutParams(dp(64),dp(34)));
            pressAnimation(row);
            String name=m.optString("name");
            TextView star=text("",25,GOLD,false);
            star.setGravity(Gravity.CENTER);
            markFavorite(star,name);
            star.setOnClickListener(v->toggleMonster(name,star));
            row.addView(star,new LinearLayout.LayoutParams(dp(46),dp(48)));
            row.setOnClickListener(v->monsterDetail(m,star));
            spellResults.addView(row);
            space(spellResults,8);
        }
    }

    private void monsterDetail(JSONObject m,TextView star){
        int id=m.optInt("id");
        JSONObject record=readAsset("bestiary/"+(id/20)+".json").optJSONObject(id%20);
        if(record==null){showInfo("Бестиарий","Не удалось загрузить карточку.");return;}
        rememberCard(m.optString("name"),"Бестиарий");
        JSONArray parts=record.optJSONArray("parts"),stats=record.optJSONArray("stats");
        LinearLayout panel=column(),info=column();
        Dialog dialog=panelDialog(m.optString("name"),panel);
        ScrollView scroll=new ScrollView(this);
        scroll.addView(info);
        panel.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(540),(int)(getResources().getDisplayMetrics().heightPixels*.57f))));
        String type=m.optString("type");
        TextView meta=text(parts.optString(0),14,Seals.school(type,paper(),GOLD),true);
        sealOption(meta,type,false);
        info.addView(meta);
        space(info,6);
        info.addView(text(habitats(m),13,MUTED,false));
        space(info,12);
        LinearLayout badges=new LinearLayout(this);
        info.addView(badges);
        for(String value:new String[]{parts.optString(1),"ПЗ "+parts.optString(3).split(" ")[1],"КО "+m.optString("cr")}){
            TextView badge=text(value,15,GOLD,true);
            badge.setGravity(Gravity.CENTER);
            badge.setBackground(shape(HEADER,6));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(38),1);
            lp.setMargins(dp(2),0,dp(2),0);
            badges.addView(badge,lp);
        }
        space(info,10);
        for(int i=2;i<=4;i++){
            TextView detail=text(parts.optString(i),14,TEXT,false);
            linkTerms(detail,ReferenceBook.cardKey(m));
            info.addView(detail);
        }
        space(info,10);
        String[] names={"Хар-ка","СИЛ","ЛОВ","ТЕЛ","ИНТ","МДР","ХАР"};
        String[] labels={"","Знач.","Мод.","Спас."};
        for(int r=0;r<4;r++){
            LinearLayout line=new LinearLayout(this);
            if(r%2==0)line.setBackground(shape(HEADER,4));
            for(int c=0;c<7;c++){
                String value=r==0?names[c]:c==0?labels[r]:stats.optJSONArray(c-1).optString(r-1);
                TextView cell=text(value,r==0||c==0?11:13,r==0||c==0?GOLD:TEXT,r<=1);
                cell.setGravity(Gravity.CENTER);
                line.addView(cell,new LinearLayout.LayoutParams(0,dp(28),c==0?1.38f:1f));
            }
            info.addView(line);
        }
        for(int i=5;i<parts.length();i++){
            String line=parts.optString(i);
            boolean title=line.startsWith("#");
            space(info,title?15:8);
            TextView entry=text("",title?17:14,title?GOLD:TEXT,title);
            if(title)entry.setTypeface(bookTheme()?bookFonts().heading:displayFace);
            entry.setLineSpacing(dp(2),1f);
            entry.setText(title?line.substring(1):markdown(line));
            if(!title)linkTerms(entry,ReferenceBook.cardKey(m));
            info.addView(entry);
        }
        space(panel,12);
        String name=m.optString("name");
        favoriteActions(panel,dialog,favoriteNames.contains(name),()->toggleMonster(name,star));
        showCard(dialog,m);
    }

    private void favoriteActions(LinearLayout panel,Dialog dialog,boolean saved,Runnable toggle){
        LinearLayout actions=new LinearLayout(this);actions.setBaselineAligned(false);
        TextView favorite=button(saved?"★  Убрать":"☆  В избранное",()->{
            dialog.dismiss();
            toggle.run();
        },false);
        fitAction(favorite,14);
        actions.addView(favorite,new LinearLayout.LayoutParams(0,dp(48),1.25f));
        LinearLayout.LayoutParams close=new LinearLayout.LayoutParams(0,dp(48),1);
        close.leftMargin=dp(6);
        TextView dismiss=button("Закрыть",dialog::dismiss,true);
        fitAction(dismiss,14);
        actions.addView(dismiss,close);
        panel.addView(actions);
    }

    private void spellCatalog(){selectedTab=1;loadSpells();defaultClassFilter();start("Справочник  /  D&D 2024","Заклинания","Книга игрока 2024 · русский текст");((TextView)headingRow.getChildAt(0)).setTextSize(23);View headerGap=root.getChildAt(root.indexOfChild((View)body.getParent())-1);headerGap.getLayoutParams().height=dp(8); TabPair spellSwitch=new TabPair(0);spellSwitch.addTab(button("Мои заклинания",()->switchSpellList(true),mySpells));spellSwitch.addTab(button("Все заклинания",()->switchSpellList(false),!mySpells));root.addView(spellSwitch,root.indexOfChild((View)body.getParent()));if(!mySpells){multiFilter(body,"КЛАСС",classFilters,sequentialIds(classFilters.length),selectedClasses,()->{selectedSubclasses.removeIf(n->n==5?!selectedClasses.contains(3):!selectedClasses.contains(4));});if(selectedClasses.contains(3)||selectedClasses.contains(4)){java.util.ArrayList<String> names=new java.util.ArrayList<>();java.util.ArrayList<Integer> keys=new java.util.ArrayList<>();names.add("Все подклассы");keys.add(0);if(selectedClasses.contains(4))for(int i=1;i<paladinSubclasses.length;i++){names.add(paladinSubclasses[i]);keys.add(i);}if(selectedClasses.contains(3)){names.add("Круг луны");keys.add(5);}int[] ids=new int[keys.size()];for(int i=0;i<ids.length;i++)ids[i]=keys.get(i);multiFilter(body,"ПОДКЛАСС · СПЕЦИАЛЬНЫЕ ЗАКЛИНАНИЯ",names.toArray(new String[0]),ids,selectedSubclasses,()->{});body.addView(text("Другие подклассы пока не добавлены",12,MUTED,false));space(body,10);}else if(!selectedClasses.isEmpty()){body.addView(text("Заклинания подклассов этих классов пока не добавлены",12,MUTED,false));space(body,12);}multiFilter(body,"УРОВЕНЬ",levelFilters,sequentialIds(levelFilters.length),selectedLevels,()->{});multiFilter(body,"ШКОЛА",schoolFilters,sequentialIds(schoolFilters.length),selectedSchools,()->{});filterActions();}if(mySpells&&current!=null)slotButton();if(mySpells&&hasPactTome()){TextView tome=button("Книга теней · изменить выбор",this::editPactTome,false);tome.setTextSize(12);body.addView(tome,new LinearLayout.LayoutParams(-1,dp(42)));space(body,7);}space(body,14);spellResults=column();body.addView(spellResults);renderSpellResults();addSpellSearch();nav();overlaySpellChrome();}
    private void renderSpellResults(){spellResults.removeAllViews();visibleSpells.clear();spellDrawn=0;personalExtrasDrawn=false;lastSpellGroup=null;String query=spellQuery.toLowerCase(java.util.Locale.ROOT);for(int i=0;i<spellData.length();i++){JSONObject spell=spellData.optJSONObject(i);if(spell!=null&&(mySpells?hasCharacterSpell(spell.optString("name")):matchesSpell(spell))&&(query.isEmpty()||spell.optString("name").toLowerCase(java.util.Locale.ROOT).contains(query)))visibleSpells.add(spell);}visibleSpells.sort((a,b)->{int result=mySpells?compareSpell(a,b,1):(groupBy==0?0:compareSpell(a,b,groupBy));if(result==0)result=compareSpell(a,b,mySpells?0:sortBy);return result==0?compareSpell(a,b,0):result;});spellResults.addView(text("НАЙДЕНО: "+visibleSpells.size(),11,GOLD,true));space(spellResults,10);if(visibleSpells.isEmpty())spellResults.addView(text(mySpells?(current==null?"Выберите персонажа, чтобы увидеть его заклинания.":"Добавленных заклинаний пока нет."):"По этим фильтрам заклинаний не найдено.",14,MUTED,false));appendSpells();}
    private void appendPersonalExtras(){if(personalExtrasDrawn)return;personalExtrasDrawn=true;String query=spellQuery.toLowerCase(java.util.Locale.ROOT);if(mySpells&&current!=null){JSONArray personal=current.optJSONArray("spells");if(personal!=null)for(int i=0;i<personal.length();i++){JSONObject item=personal.optJSONObject(i);if(item==null)continue;String name=item.optString("catalogName",item.optString("title"));if(!item.optBoolean("unresolved")&&findSpell(name)!=null)continue;if(!query.isEmpty()&&!name.toLowerCase(java.util.Locale.ROOT).contains(query))continue;final int index=i;TextView unknown=button(name+"  ·  нет в справочнике",()->{if(item.optBoolean("unresolved"))resolveImportedSpell(item);else showItem(item,personal,index);},false);spellResults.addView(unknown);space(spellResults,7);}}}
    private void appendSpells(){int end=Math.min(spellDrawn+20,visibleSpells.size());while(spellDrawn<end){JSONObject spell=visibleSpells.get(spellDrawn++);if(mySpells||groupBy>0){String group=(mySpells||groupBy==1)?(spell.optInt("level")==0?"Заговоры":spell.optInt("level")+" уровень"):schoolName(spell.optString("school"));if(!group.equals(lastSpellGroup)){spellResults.addView(text(group.toUpperCase(),12,GOLD,true));space(spellResults,8);lastSpellGroup=group;}}String name=spell.optString("name");int level=spell.optInt("level");JSONObject bookSpell=managedBookSpell(name);String bookLabel=bookSpell==null?"":("prepared".equals(bookSpell.optString("list"))?"  ·  Подготовлено":"  ·  В книге");String subtitle=(level==0?"Заговор":level+" уровень")+"  ·  "+schoolName(spell.optString("school"))+(effects().spells.containsKey(name)?"  ·  ✓ "+effects().spells.get(name):bookSpell!=null?bookLabel:hasCharacterSpell(name)?"  ·  ✓ Добавлено":"");android.text.SpannableString label=new android.text.SpannableString(name+"\n"+subtitle);label.setSpan(new BookFonts.FaceSpan(bookTheme()?bookFonts().heading:displayFace),0,name.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);label.setSpan(new android.text.style.ForegroundColorSpan(Seals.school(spell.optString("school"),paper(),MUTED)),name.length()+1,label.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);label.setSpan(new android.text.style.RelativeSizeSpan(.75f),name.length()+1,label.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);TextView c=text("",16,TEXT,false);c.setText(label);c.setPadding(dp(15),spacing(13),dp(70),spacing(13));c.setMinHeight(dp(70));c.setGravity(Gravity.CENTER_VERTICAL);
        c.setLineSpacing(dp(4),1f);seal(c,spell.optString("school"),PANEL,46,12,false);LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);params.setMargins(0,0,0,dp(10));spellResults.addView(c,params);pressAnimation(c);c.setOnClickListener(v->spellDetail(spell));}if(mySpells&&spellDrawn>=visibleSpells.size())appendPersonalExtras();}
    private void addSpellSearch(){root.setFocusableInTouchMode(true);root.requestFocus();ScrollView scroll=(ScrollView)body.getParent();int index=root.indexOfChild(scroll);root.removeView(scroll);FrameLayout layer=new FrameLayout(this);LinearLayout content=column();TextView quick=button("☰  Фильтры",this::quickFilters,false);quick.setTextSize(13);quick.setPadding(dp(8),0,dp(8),0);quick.setContentDescription("Открыть фильтры");quick.setAlpha(0f);quick.setTranslationY(-dp(6));quick.setEnabled(false);content.addView(quick,new LinearLayout.LayoutParams(-1,dp(36)));content.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));layer.addView(content,new FrameLayout.LayoutParams(-1,-1));final boolean[] shown={false};scroll.setOnScrollChangeListener((v,x,y,oldX,oldY)->{if(y+scroll.getHeight()>=body.getHeight()-dp(450)){if(selectedTab==4)appendMonsters();else appendSpells();}boolean shouldShow=(selectedTab==4?!favoritesOnly:!mySpells)&&y>=spellResults.getTop();if(shown[0]==shouldShow)return;shown[0]=shouldShow;quick.animate().cancel();quick.setEnabled(shouldShow);if(shouldShow)quick.setVisibility(View.VISIBLE);quick.animate().alpha(shouldShow?1f:0f).setDuration(180).withEndAction(()->{if(!shown[0])quick.setVisibility(View.INVISIBLE);}).start();});LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);FrameLayout.LayoutParams position=new FrameLayout.LayoutParams(-1,dp(46),Gravity.BOTTOM);position.rightMargin=dp(25);layer.addView(bar,position);root.addView(layer,index,new LinearLayout.LayoutParams(-1,0,1));space(body,52);renderSearchBar(bar,false);}
    private void overlaySpellChrome(){ScrollView scroll=(ScrollView)body.getParent();LinearLayout oldContent=(LinearLayout)scroll.getParent();FrameLayout layer=(FrameLayout)oldContent.getParent();View quick=oldContent.getChildAt(0);LinearLayout header=column();while(root.indexOfChild(layer)>0){View child=root.getChildAt(0);root.removeViewAt(0);header.addView(child);}root.removeView(layer);root.removeView(navigation);oldContent.removeView(quick);oldContent.removeView(scroll);layer.removeView(oldContent);layer.addView(scroll,0,new FrameLayout.LayoutParams(-1,-1));quick.setVisibility(View.INVISIBLE);header.setPadding(0,0,0,dp(10));header.setBackgroundColor((BG&0x00ffffff)|(paper()?0xe3000000:0xe0000000));header.setClickable(true);navigation.setBackgroundColor((BG&0x00ffffff)|(paper()?0xd8000000:0xbf000000));navigation.setClickable(true);FrameLayout screen=new FrameLayout(this);FrameLayout.LayoutParams overlayParams=new FrameLayout.LayoutParams(-1,-1);
        boolean compact=!lowWide()&&getResources().getConfiguration().screenHeightDp<660;
        screen.addView(layer,overlayParams);
        FrameLayout.LayoutParams headParams=new FrameLayout.LayoutParams(-1,-2,Gravity.TOP);
        FrameLayout.LayoutParams navParams=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);
        FrameLayout.LayoutParams quickParams=new FrameLayout.LayoutParams(-1,dp(36),Gravity.TOP);
        headParams.rightMargin=navParams.rightMargin=quickParams.rightMargin=dp(10);
        screen.addView(header,headParams);screen.addView(navigation,navParams);screen.addView(quick,quickParams);
        LinearLayout.LayoutParams screenParams=new LinearLayout.LayoutParams(-1,0,1);
        screenParams.rightMargin=-dp(10);root.addView(screen,screenParams);scroll.setClipToPadding(false);screen.post(()->{if(!screen.isAttachedToWindow()||scroll.getChildAt(0)!=body)return;int top=header.getHeight(),bottom=navigation.getHeight();quick.setY(top);scroll.setPadding(0,top,dp(10),bottom);if(compact){
            FrameLayout.LayoutParams small=(FrameLayout.LayoutParams)scroll.getLayoutParams();
            small.bottomMargin=bottom+dp(50);
            scroll.setLayoutParams(small);
            scroll.setPadding(0,top,dp(10),0);
        }
        View searchBar=layer.getChildAt(1);FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)searchBar.getLayoutParams();p.bottomMargin=bottom;searchBar.setLayoutParams(p);});}
    private void renderSearchBar(LinearLayout bar,boolean focus){if(bar.isShown())revealChange(bar);boolean monsters=selectedTab==4;bar.removeAllViews();if(monsters?beasts.expanded:searchExpanded){EditText search=inputField();search.setSingleLine(true);search.setTextSize(14);search.setTextColor(0xff252a2a);search.setHintTextColor(0xff5d624f);search.setHint(monsters?"Поиск существа":"Поиск заклинания");search.setContentDescription(monsters?"Поиск существ":"Поиск заклинаний");search.setPadding(dp(14),dp(6),dp(14),dp(6));search.setBackground(shape(0xffe1d09a,6));search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);search.setText(monsters?beasts.query:spellQuery);search.setSelection(search.length());bar.addView(search,new LinearLayout.LayoutParams(0,-1,1));TextView clear=searchClear(search,0xff343b31);clear.setBackground(shape(0xffe1d09a,6));LinearLayout.LayoutParams clearParams=new LinearLayout.LayoutParams(dp(42),dp(46));clearParams.setMargins(dp(4),0,0,0);bar.addView(clear,clearParams);TextView close=text("⌄",24,0xff343b31,false);close.setGravity(Gravity.CENTER);close.setContentDescription("Свернуть поиск");close.setBackground(shape(0xffe1d09a,6));LinearLayout.LayoutParams closeParams=new LinearLayout.LayoutParams(dp(46),dp(46));closeParams.setMargins(dp(6),0,0,0);bar.addView(close,closeParams);pressAnimation(close);close.setOnClickListener(v->{((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(search.getWindowToken(),0);if(monsters)beasts.expanded=false;else searchExpanded=false;renderSearchBar(bar,false);});search.setOnEditorActionListener((v,action,event)->{if(action==android.view.inputmethod.EditorInfo.IME_ACTION_DONE){((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(search.getWindowToken(),0);search.clearFocus();return true;}return false;});search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){if(monsters)beasts.query=s.toString().trim();else spellQuery=s.toString().trim();if(pendingSearch!=null)searchHandler.removeCallbacks(pendingSearch);LinearLayout target=spellResults;pendingSearch=()->{pendingSearch=null;if(target==spellResults&&target.isAttachedToWindow()){if(selectedTab==1)renderSpellResults();else if(selectedTab==4)searchMonsters();}};searchHandler.postDelayed(pendingSearch,180);}public void afterTextChanged(android.text.Editable e){}});if(focus){search.requestFocus();search.post(()->((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(search,android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT));}}else{ImageView icon=new ImageView(this);icon.setImageResource(ru.tavern.dnd.R.drawable.ic_search);icon.setScaleType(ImageView.ScaleType.CENTER);if(paper())icon.setColorFilter(GOLD);icon.setBackground(shape(paper()?HEADER:0xeb564d32,6));icon.setContentDescription(monsters?"Открыть поиск существ":"Открыть поиск заклинаний");pressAnimation(icon);icon.setOnClickListener(v->{if(monsters)beasts.expanded=true;else searchExpanded=true;renderSearchBar(bar,true);});bar.addView(icon,new LinearLayout.LayoutParams(dp(46),dp(46)));}}
    private void spellProperty(LinearLayout parent,String label,String value){ LinearLayout box=column(); box.setPadding(dp(9),spacing(10),dp(9),spacing(10)); box.setBackground(shape(HEADER,6)); box.addView(text(label,11,GOLD,true)); space(box,5); box.addView(text(value.isEmpty()?"—":value,13,TEXT,false)); boolean stack=parent.getOrientation()==LinearLayout.VERTICAL;LinearLayout.LayoutParams params=stack?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-1,1);params.setMargins(dp(3),stack&&parent.getChildCount()>0?dp(6):0,dp(3),0);parent.addView(box,params); }
    private void componentHint(View anchor,String symbol,String material){String label,description;switch(symbol){case "В":label="Вербальный компонент";description="Для сотворения нужны слова заклинания, произнесённые вслух.";break;case "С":label="Соматический компонент";description="Для сотворения нужны жесты рукой.";break;default:label="Материальный компонент";description="Для сотворения нужны указанные материалы или подходящий фокус, если правила это допускают.";if(!material.isEmpty())description+="\n\n"+material;break;}LinearLayout panel=column();panel.setPadding(dp(14),spacing(12),dp(14),spacing(12));panel.setBackground(shape(PANEL,8));panel.addView(text(label,14,GOLD,true));space(panel,6);panel.addView(text(description,13,TEXT,false));PopupWindow popup=new PopupWindow(panel,Math.min(dp(280),getResources().getDisplayMetrics().widthPixels-dp(48)),WindowManager.LayoutParams.WRAP_CONTENT,true);popup.setBackgroundDrawable(shape(PANEL,8));popup.setOutsideTouchable(true);popup.setElevation(dp(8));showPopup(popup,anchor,4);}
    private void spellComponents(LinearLayout parent,String value){LinearLayout box=column();box.setPadding(dp(9),spacing(10),dp(9),spacing(10));box.setBackground(shape(HEADER,6));box.addView(text("КОМПОНЕНТЫ",11,GOLD,true));space(box,5);String[] parts=value.split("\\(",2);String flags=parts[0];String material=parts.length>1?parts[1].replaceFirst("\\)\\s*$","").trim():"";LinearLayout chips=new LinearLayout(this);box.addView(chips);for(String symbol:new String[]{"В","С","М"}){if(!java.util.regex.Pattern.compile("(?<![А-ЯЁ])"+symbol+"(?![А-ЯЁ])").matcher(flags).find())continue;TextView chip=text(symbol,13,TEXT,true);chip.setGravity(Gravity.CENTER);chip.setBackground(shape(PRIMARY,5));chip.setContentDescription(symbol+" — описание компонента");LinearLayout.LayoutParams chipParams=new LinearLayout.LayoutParams(dp(32),dp(32));chipParams.setMargins(0,0,dp(5),0);chips.addView(chip,chipParams);chip.setOnClickListener(v->componentHint(chip,symbol,material));}if(chips.getChildCount()==0)box.addView(text(value.isEmpty()?"—":value,13,TEXT,false));else if(!material.isEmpty()){space(box,6);box.addView(text(material,12,MUTED,false));}boolean stack=parent.getOrientation()==LinearLayout.VERTICAL;LinearLayout.LayoutParams params=stack?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-1,1);params.setMargins(dp(3),stack&&parent.getChildCount()>0?dp(6):0,dp(3),0);parent.addView(box,params);}
    private String formatSpellDescription(String original){String[] sentences=original.trim().split("(?<=[.!?])\\s+(?=[А-ЯЁ«])");StringBuilder formatted=new StringBuilder();int inParagraph=0;for(String sentence:sentences){boolean section=sentence.startsWith("Использование ячейки большего уровня.")||sentence.startsWith("Усиление заговора.");if(formatted.length()>0){if(section||inParagraph>=2){formatted.append("\n\n");inParagraph=0;}else formatted.append(' ');}formatted.append(sentence);inParagraph++;}return formatted.toString();}
    private CharSequence markdown(String source){android.text.SpannableStringBuilder out=new android.text.SpannableStringBuilder();String[] lines=source.split("\n",-1);for(int lineIndex=0;lineIndex<lines.length;lineIndex++){String line=lines[lineIndex];boolean heading=line.matches("^#{1,3}\\s+.*");if(heading)line=line.replaceFirst("^#{1,3}\\s+","");if(line.matches("^\\s*[-*]\\s+.*"))line=line.replaceFirst("^\\s*[-*]\\s+","• ");int start=out.length();java.util.regex.Matcher m=java.util.regex.Pattern.compile("\\*\\*(.+?)\\*\\*|__(.+?)__|(?<!\\*)\\*([^*]+)\\*(?!\\*)|_([^_]+)_").matcher(line);int last=0;while(m.find()){out.append(line.substring(last,m.start()));String value=m.group(1)!=null?m.group(1):m.group(2)!=null?m.group(2):m.group(3)!=null?m.group(3):m.group(4);int spanStart=out.length();out.append(value);out.setSpan(new android.text.style.StyleSpan(m.group(1)!=null||m.group(2)!=null?Typeface.BOLD:Typeface.ITALIC),spanStart,out.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);last=m.end();}out.append(line.substring(last));if(heading)out.setSpan(new android.text.style.StyleSpan(Typeface.BOLD),start,out.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);if(lineIndex<lines.length-1)out.append('\n');}java.util.regex.Matcher headings=java.util.regex.Pattern.compile("(?:Использование ячейки большего уровня|Усиление заговора)\\.").matcher(out);while(headings.find())out.setSpan(new android.text.style.StyleSpan(Typeface.BOLD),headings.start(),headings.end(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);return out;}
    private CharSequence colorSpellDescription(String source){android.text.SpannableStringBuilder out=new android.text.SpannableStringBuilder(markdown(source));String[] words={"огн[её]м|огненн[а-яё]*","кислот[а-яё]*","психическ[а-яё]* энергие[йю]|психическ[а-яё]* урон[а-яё]*","холод[а-яё]*","электричеств[а-яё]*","яд[а-яё]*","некротическ[а-яё]* энергие[йю]|некротическ[а-яё]* урон[а-яё]*","излучени[а-яё]*","звуком|звуков[а-яё]*|громом","чистой силой|силов[а-яё]* урон[а-яё]*","дробящ[а-яё]*|колющ[а-яё]*|рубящ[а-яё]*"};int[] colors=paper()?new int[]{0xffa32d10,0xff487200,0xffa2186a,0xff076a82,0xff1555b0,0xff12613a,0xff096560,0xff875c00,0xff405d79,0xff72339d,0xff624834}:new int[]{0xffff935c,0xffb6f55d,0xffff83d8,0xffa6e7ff,0xff70b7ff,0xff5dce8c,0xff78d3ca,0xffffd66b,0xffadc8dc,0xffd8a4ff,0xffd0c6b7};for(int i=0;i<words.length;i++){java.util.regex.Matcher m=java.util.regex.Pattern.compile(words[i],java.util.regex.Pattern.CASE_INSENSITIVE|java.util.regex.Pattern.UNICODE_CASE).matcher(out);while(m.find()){int a=Math.max(0,m.start()-45),b=Math.min(out.length(),m.end()+30);String context=out.subSequence(a,b).toString().toLowerCase(java.util.Locale.ROOT);if(context.contains("урон")){int start=m.start(),end=m.end();String before=out.subSequence(Math.max(0,start-48),start).toString();java.util.regex.Matcher damage=java.util.regex.Pattern.compile("(?iu)(?:\\d+\\s*[кk]\\s*\\d+(?:\\s*[+−-]\\s*\\d+)?|\\d+)\\s+урон[а-яё]*\\s*$").matcher(before);if(damage.find())start=Math.max(0,m.start()-48)+damage.start();else{damage=java.util.regex.Pattern.compile("(?iu)(?:\\d+\\s*[кk]\\s*\\d+(?:\\s*[+−-]\\s*\\d+)?|\\d+)\\s*$").matcher(before);java.util.regex.Matcher after=java.util.regex.Pattern.compile("(?iu)^\\s+урон[а-яё]*").matcher(out.subSequence(end,Math.min(out.length(),end+20)));if(damage.find()&&after.find()){start=Math.max(0,m.start()-48)+damage.start();end+=after.end();}}out.setSpan(new android.text.style.ForegroundColorSpan(colors[i]),start,end,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);}}}return out;}
    private void spellDetail(JSONObject spell){rememberCard(spell.optString("name"),spell.has("customKind")?"Свои материалы":"Заклинание");LinearLayout content=column();LinearLayout details=column();TextView meta=text(spell.optString("metaRu"),14,Seals.school(spell.optString("school"),paper(),GOLD),true);sealOption(meta,spell.optString("school"),false);details.addView(meta);space(details,12);LinearLayout row1=new LinearLayout(this);if(stackDetails())row1.setOrientation(LinearLayout.VERTICAL);details.addView(row1);spellProperty(row1,"ВРЕМЯ",spell.optString("casting"));spellProperty(row1,"ДИСТАНЦИЯ",spell.optString("rangeRu"));space(details,6);LinearLayout row2=new LinearLayout(this);if(stackDetails())row2.setOrientation(LinearLayout.VERTICAL);details.addView(row2);spellComponents(row2,spell.optString("componentsRu"));spellProperty(row2,"ДЛИТЕЛЬНОСТЬ",spell.optString("durationRu"));space(details,14);details.addView(text("ОПИСАНИЕ",11,GOLD,true));space(details,7);TextView description=text("",14,TEXT,false);String raw=spell.optString("descriptionRu");description.setText(colorSpellDescription(raw.contains("\n")?raw:formatSpellDescription(raw)));linkTerms(description,ReferenceBook.cardKey(spell));description.setLineSpacing(dp(3),1f);details.addView(description);ScrollView scroll=new ScrollView(this);scroll.addView(details);content.addView(scroll,new LinearLayout.LayoutParams(-1,dp(360)));space(content,12);Dialog dialog=panelDialog(spell.optString("name"),content);if(current!=null){String name=spell.optString("name");boolean granted=grantedSpell(name),added=characterSpellIndex(name)>=0;JSONObject bookItem=managedBookSpell(name);
        if((granted||added)&&(granted||bookItem==null||!"book".equals(bookItem.optString("list")))&&
                (spell.optInt("level")>0||spell.optString("durationRu").toLowerCase(java.util.Locale.ROOT).contains("концентраци"))){
            content.addView(button("Сотворить",()->castOptions(spell,dialog),true));space(content,6);
        }
        TextView add=button(granted?(effects().spells.containsKey(name)?"От особенности · "+effects().spells.get(name):grantedClassSpell(name)?"Получено от класса":"Получено от подкласса"):bookItem!=null?"Убрать из книги":added?"✓ Добавлено · убрать":isManagedWizard()&&spell.optInt("level",0)>0?"＋ Добавить в книгу":"＋ Добавить персонажу",()->{toggleCharacterSpell(spell);dialog.dismiss();if(selectedTab==1)refreshCatalog();else if(selectedTab==0)sheet();},!added&&!granted);if(granted){
            String source=effects().spells.get(name);
            JSONObject origin=source==null?null:bonusFeature(source,"");
            if(origin==null){add.setEnabled(false);add.setAlpha(.7f);}
            else{add.setText(add.getText()+"  ⓘ");add.setOnClickListener(v->featurePopup(v,origin,null,-1));}
        }content.addView(add);space(content,8);if(bookItem!=null&&!granted){boolean prepared="prepared".equals(bookItem.optString("list"));int max=WizardSpellbookRules.preparedLimit(Math.max(1,Math.min(20,current.optInt("level",1))));content.addView(text("Подготовлено из книги: "+wizardPreparedCount()+" / "+max+". Меняйте подготовку после Долгого отдыха.",12,MUTED,false));space(content,6);content.addView(button(prepared?"Убрать из подготовленных":"Подготовить",()->{int before=wizardPreparedCount();toggleWizardPreparation(name);if(prepared||wizardPreparedCount()!=before){dialog.dismiss();if(selectedTab==1)refreshCatalog();else if(selectedTab==0)sheet();}},!prepared));space(content,8);}}content.addView(button("Закрыть",dialog::dismiss,false));showCard(dialog,spell);}
    @Override public void onBackPressed(){home();}
}
