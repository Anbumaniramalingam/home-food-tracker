package com.example.homefoodtracker;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.content.SharedPreferences;
import java.text.DateFormatSymbols;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int NONE = 0, HOME = 1, OUTSIDE = 2;
    private final int green = Color.rgb(39,122,85), red = Color.rgb(190,76,66), ink = Color.rgb(35,45,39), muted = Color.rgb(112,123,116), paper = Color.rgb(246,248,246);
    private SharedPreferences prefs;
    private Calendar month;
    private LinearLayout root, list;
    private TextView monthTitle, stats;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(paper); getWindow().setNavigationBarColor(paper);
        prefs = getSharedPreferences("meals", MODE_PRIVATE);
        month = Calendar.getInstance(); month.set(Calendar.DAY_OF_MONTH, 1);
        buildScreen(); render();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private LinearLayout vertical() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout horizontal() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private void buildScreen() {
        root = vertical(); root.setBackgroundColor(paper); root.setPadding(dp(16), dp(12), dp(16), dp(12));
        setContentView(root);
        LinearLayout header = horizontal(); header.setGravity(Gravity.CENTER_VERTICAL);
        Button prev = navButton("‹"); prev.setOnClickListener(v -> { month.add(Calendar.MONTH,-1); render(); });
        monthTitle = text("",22,ink,true); monthTitle.setGravity(Gravity.CENTER);
        Button next = navButton("›"); next.setOnClickListener(v -> { month.add(Calendar.MONTH,1); render(); });
        header.addView(prev,new LinearLayout.LayoutParams(dp(44),dp(44)));
        header.addView(monthTitle,new LinearLayout.LayoutParams(0,dp(48),1));
        header.addView(next,new LinearLayout.LayoutParams(dp(44),dp(44)));
        root.addView(header);
        stats = text("",13,muted,false); stats.setPadding(dp(4),dp(8),dp(4),dp(14)); root.addView(stats);
        LinearLayout labels = horizontal(); labels.setPadding(dp(4),dp(8),dp(4),dp(8));
        labels.addView(text("DATE",11,muted,true),new LinearLayout.LayoutParams(dp(62),-2));
        String[] names = {"BREAKFAST","LUNCH","DINNER"};
        for(String n:names){ TextView x=text(n,10,muted,true); x.setGravity(Gravity.CENTER); labels.addView(x,new LinearLayout.LayoutParams(0,-2,1)); }
        root.addView(labels);
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(false);
        list = vertical(); scroll.addView(list); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        TextView hint = text("Tap a meal:  ○ Not tracked   🏠 Home   ↗ Outside",11,muted,false); hint.setPadding(dp(4),dp(10),dp(4),dp(4)); root.addView(hint);
    }
    private Button navButton(String label) {
        Button b = new Button(this); b.setText(label); b.setTextSize(25); b.setTextColor(ink); b.setPadding(0,0,0,dp(3));
        b.setBackground(bg(Color.WHITE,14)); return b;
    }
    private String key(int day,int meal) { return String.format(Locale.US,"%04d-%02d-%02d_%d",month.get(Calendar.YEAR),month.get(Calendar.MONTH)+1,day,meal); }
    private int get(int day,int meal) { return prefs.getInt(key(day,meal),NONE); }
    private void set(int day,int meal,int value) { prefs.edit().putInt(key(day,meal),value).apply(); }
    private void render() {
        String m = new DateFormatSymbols().getMonths()[month.get(Calendar.MONTH)];
        monthTitle.setText(m + " " + month.get(Calendar.YEAR)); list.removeAllViews();
        int days = month.getActualMaximum(Calendar.DAY_OF_MONTH), homeDays=0, outsideDays=0, untracked=0, homeMeals=0, outsideMeals=0;
        for(int d=1; d<=days; d++) {
            boolean hasHome=false, hasOutside=false, hasAny=false;
            for(int meal=0;meal<3;meal++){ int s=get(d,meal); if(s==HOME){homeMeals++;hasHome=true;hasAny=true;} else if(s==OUTSIDE){outsideMeals++;hasOutside=true;hasAny=true;} }
            if(hasHome) homeDays++; if(hasOutside) outsideDays++; if(!hasAny) untracked++;
        }
        stats.setText("🏠 " + homeDays + " home-cooked days     ↗ " + outsideDays + " outside-food days\n" + homeMeals + " home meals · " + outsideMeals + " outside meals · " + untracked + " days not tracked");
        for(int day=1;day<=days;day++) {
            final int d=day;
            LinearLayout row=horizontal(); row.setPadding(dp(5),dp(7),dp(5),dp(7)); row.setBackground(bg(Color.WHITE,14));
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(62)); rp.bottomMargin=dp(6); list.addView(row,rp);
            Calendar c=(Calendar)month.clone(); c.set(Calendar.DAY_OF_MONTH,day);
            String weekday=new DateFormatSymbols().getShortWeekdays()[c.get(Calendar.DAY_OF_WEEK)];
            LinearLayout date=vertical(); date.setGravity(Gravity.CENTER_VERTICAL);
            date.addView(text(String.format(Locale.US,"%02d",day),17,ink,true)); date.addView(text(weekday,10,muted,false));
            row.addView(date,new LinearLayout.LayoutParams(dp(62),-1));
            for(int meal=0;meal<3;meal++) {
                final int mm=meal; Button b=new Button(this); styleMeal(b,get(day,meal));
                b.setOnClickListener(v->{ set(d,mm,(get(d,mm)+1)%3); render(); });
                LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,dp(42),1); bp.setMargins(dp(3),0,dp(3),0); row.addView(b,bp);
            }
        }
    }
    private void styleMeal(Button b,int state) {
        String label; int color;
        if(state==HOME){label="🏠 Home";color=Color.rgb(226,242,233);} else if(state==OUTSIDE){label="↗ Outside";color=Color.rgb(251,232,229);} else {label="＋";color=Color.rgb(240,243,240);}
        b.setText(label); b.setTextSize(state==NONE?20:11); b.setAllCaps(false); b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        b.setTextColor(state==HOME?green:state==OUTSIDE?red:muted); b.setMinWidth(0); b.setMinimumWidth(0); b.setPadding(dp(2),0,dp(2),0); b.setBackground(bg(color,10));
    }
}
