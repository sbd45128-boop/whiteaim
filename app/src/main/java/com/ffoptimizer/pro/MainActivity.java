package com.ffoptimizer.pro;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.content.Intent;
import android.provider.Settings;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class MainActivity extends Activity {
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    private LinearLayout root;
    private TextView rootStatus, generalValue, redValue, scope;
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        prefs=getSharedPreferences("ff_profile",MODE_PRIVATE);
        getWindow().setStatusBarColor(Color.rgb(10,15,25));
        getWindow().setNavigationBarColor(Color.rgb(10,15,25));
        ScrollView scroll=new ScrollView(this);
        root=new LinearLayout(this); root.setOrientation(1); root.setPadding(dp(20),dp(24),dp(20),dp(28));
        root.setBackgroundColor(Color.rgb(10,15,25)); scroll.addView(root);
        TextView title=txt("FF OPTIMIZER PRO 2.0",25,true,Color.rgb(75,235,165)); root.addView(title);
        root.addView(txt("SENSITIVITY CALIBRATOR  •  FF / FF MAX",11,false,Color.LTGRAY));
        root.addView(space(18));
        rootStatus=txt("ROOT STATUS: NOT CHECKED",14,true,Color.WHITE); panel(root,rootStatus);
        Button rootBtn=button("CHECK ROOT PERMISSION"); root.addView(rootBtn);
        rootBtn.setOnClickListener(v->checkRoot());
        root.addView(space(12));
        scope=txt("PROFILE: 1200 DPI  •  CALIBRATION ONLY",13,true,Color.rgb(75,235,165)); panel(root,scope);
        root.addView(txt("Adjust these values in small steps after testing in Training Ground. The app cannot read or change Free Fire's private aim/sensitivity values.",12,false,Color.LTGRAY));
        addSeek("General sensitivity", "general", 0, 200, 100);
        addSeek("Red Dot sensitivity", "red", 0, 200, 90);
        addSeek("2x Scope sensitivity", "scope2", 0, 200, 85);
        addSeek("4x Scope sensitivity", "scope4", 0, 200, 75);
        addSeek("Sniper sensitivity", "sniper", 0, 200, 50);
        addSeek("Aim overshoot correction", "overshoot", 0, 100, 15);
        Button save=button("SAVE CALIBRATION PROFILE"); root.addView(save);
        save.setOnClickListener(v->Toast.makeText(this,"Calibration profile saved on this device",Toast.LENGTH_SHORT).show());
        Button display=button("OPEN ANDROID DISPLAY SETTINGS"); root.addView(display);
        display.setOnClickListener(v->{try{startActivity(new Intent(Settings.ACTION_DISPLAY_SETTINGS));}catch(Exception e){Toast.makeText(this,"Display settings unavailable",0).show();}});
        addToggle("Aim Smooth Profile","Saves your calibration preference; does not move aim automatically.","smooth");
        addToggle("Lag Reduction Reminder","Helps you review background apps; Android controls actual process limits.","lag");
        addToggle("Touch Response Profile","Calibration reminder only; no injected touch events.","touch");
        addToggle("120 Hz Preference","Open Display Settings to select a refresh rate supported by your phone.","hz");
        addToggle("Recoil Stability Guide","Use small sensitivity adjustments; no automated recoil or headshot input.","recoil");
        Button reset=button("RESET CALIBRATION"); root.addView(reset);
        reset.setOnClickListener(v->{prefs.edit().clear().apply(); recreate();});
        root.addView(space(14));
        root.addView(txt("HONEST LIMITS: 120 FPS depends on device and official game support. This app does not modify Free Fire, inject input, bypass anti-cheat, or guarantee headshots. Root is checked only; no risky system commands are run.",11,false,Color.rgb(175,190,205)));
        setContentView(scroll);
    }
    private TextView txt(String s,int size,boolean bold,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setPadding(0,dp(6),0,dp(6));return t;}
    private View space(int h){View v=new View(this);v.setLayoutParams(new LinearLayout.LayoutParams(1,dp(h)));return v;}
    private void panel(LinearLayout p,View v){LinearLayout box=new LinearLayout(this);box.setPadding(dp(14),dp(10),dp(14),dp(10));box.setBackgroundColor(Color.rgb(25,37,51));box.addView(v);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);p.addView(box,lp);}
    private Button button(String s){Button b=new Button(this);b.setText(s);return b;}
    private void addSeek(String label,String key,int min,int max,int def){
        LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(13),dp(8),dp(13),dp(8));card.setBackgroundColor(Color.rgb(23,32,46));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(9);root.addView(card,lp);
        int val=prefs.getInt(key,def);TextView value=txt(label+" : "+val,14,true,Color.WHITE);card.addView(value);
        SeekBar bar=new SeekBar(this);bar.setMax(max-min);bar.setProgress(val-min);card.addView(bar);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean user){int x=p+min;value.setText(label+" : "+x);if(user)prefs.edit().putInt(key,x).apply();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});
    }
    private void addToggle(String title,String desc,String key){
        LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(13),dp(8),dp(13),dp(8));card.setBackgroundColor(Color.rgb(23,32,46));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(9);root.addView(card,lp);
        Switch sw=new Switch(this);sw.setText(title);sw.setTextColor(Color.WHITE);sw.setChecked(prefs.getBoolean(key,false));card.addView(sw);
        card.addView(txt(desc,11,false,Color.LTGRAY));
        sw.setOnCheckedChangeListener((v,on)->prefs.edit().putBoolean(key,on).apply());
    }
    private void checkRoot(){
        rootStatus.setText("CHECKING ROOT...");
        new Thread(()->{boolean ok=false;String line="";try{Process p=Runtime.getRuntime().exec(new String[]{"su","-c","id"});BufferedReader r=new BufferedReader(new InputStreamReader(p.getInputStream()));line=r.readLine();ok=p.waitFor()==0&&line!=null&&line.contains("uid=0");}catch(Exception e){}
            final boolean granted=ok;runOnUiThread(()->{rootStatus.setText(granted?"ROOT STATUS: GRANTED":"ROOT STATUS: NOT GRANTED / UNAVAILABLE");rootStatus.setTextColor(granted?Color.rgb(75,235,165):Color.rgb(255,190,90));Toast.makeText(this,granted?"Root access confirmed":"Root access not granted",Toast.LENGTH_SHORT).show();});
        }).start();
    }
}