package com.chickennco.app;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;

public class CustomerFeaturesActivity extends Activity {
    private final int BG=Color.rgb(37,2,10), WHITE=Color.WHITE, GOLD=Color.rgb(222,174,91), RED=Color.rgb(105,10,29), MUTED=Color.rgb(110,100,100);
    private LinearLayout list; private TextView points;
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);build();load();}
    private void build(){LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(16),dp(18),dp(16),dp(18));root.setBackgroundColor(BG);setContentView(root);TextView h=text("MY REWARDS & FAVOURITES",21,GOLD,true);root.addView(h);points=text("Loading rewards…",16,WHITE,true);points.setPadding(0,dp(14),0,dp(16));root.addView(points);ScrollView sc=new ScrollView(this);list=new LinearLayout(this);list.setOrientation(1);sc.addView(list);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));}
    private void load(){if(ApiClient.token(this).isEmpty()){points.setText("Sign in to save favourites and view your reward points.");return;}new Thread(()->{try{JSONObject l=ApiClient.request(this,"loyalty.php","GET",null,true);JSONObject a=l.optJSONObject("account");JSONObject f=ApiClient.request(this,"favorites.php","GET",null,true);JSONArray rows=f.optJSONArray("data");runOnUiThread(()->{points.setText("AVAILABLE POINTS: "+(a==null?0:a.optInt("points_balance"))+"\nLIFETIME POINTS: "+(a==null?0:a.optInt("lifetime_points")));list.removeAllViews();TextView title=text("SAVED MEALS",16,GOLD,true);title.setPadding(0,0,0,dp(10));list.addView(title);if(rows==null||rows.length()==0){list.addView(text("No favourites saved yet. Browse the menu and tap ☆ SAVE on a meal.",13,WHITE,false));return;}for(int i=0;i<rows.length();i++){JSONObject p=rows.optJSONObject(i);if(p==null)continue;int id=p.optInt("id");LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(12),dp(10),dp(8),dp(10));row.setBackgroundColor(WHITE);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.bottomMargin=dp(8);list.addView(row,rp);TextView name=text(p.optString("name")+"\n₦"+p.optString("price"),14,RED,true);row.addView(name,new LinearLayout.LayoutParams(0,-2,1));Button remove=new Button(this);remove.setText("REMOVE");row.addView(remove);remove.setOnClickListener(v->remove(id));}});}catch(Exception e){runOnUiThread(()->points.setText(e.getMessage()));}}).start();}
    private void remove(int id){new Thread(()->{try{ApiClient.request(this,"favorites.php?product_id="+id,"DELETE",null,true);runOnUiThread(this::load);}catch(Exception e){runOnUiThread(()->Toast.makeText(this,e.getMessage(),1).show());}}).start();}
}
