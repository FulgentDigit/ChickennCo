package com.fulgentbridge.chickennco;
import android.app.*;import android.os.*;import android.view.*;import android.widget.*;import org.json.*;
public class MusicActivity extends Activity {
 LinearLayout list;
 public void onCreate(Bundle b){super.onCreate(b);ScrollView s=new ScrollView(this);list=new LinearLayout(this);list.setOrientation(1);list.setPadding(24,24,24,24);s.addView(list);setContentView(s);TextView h=new TextView(this);h.setText("Restaurant Music");h.setTextSize(24);h.setTextColor(0xff650d24);list.addView(h);load();}
 void load(){new Thread(()->{try{JSONObject r=ApiClient.request(this,"music.php","GET",null,false);JSONArray a=r.optJSONArray("data");runOnUiThread(()->{if(a==null){show("No tracks available");return;}for(int i=0;i<a.length();i++){JSONObject x=a.optJSONObject(i);String name=x.optString("title","Track");int id=x.optInt("id");Button b=new Button(this);b.setText(name+"  •  Play");list.addView(b);b.setOnClickListener(v->play(id,name));}});}catch(Exception e){runOnUiThread(()->show(e.getMessage()));}}).start();}
 void show(String s){TextView t=new TextView(this);t.setText(s);list.addView(t);}
 void play(int id,String name){new Thread(()->{try{JSONObject r=ApiClient.request(this,"music_track.php?id="+id,"GET",null,false);String url=r.optString("url");runOnUiThread(()->{if(url.isEmpty())Toast.makeText(this,"Track URL missing from API response",Toast.LENGTH_LONG).show();else Toast.makeText(this,"Track: "+name+"\nURL: "+url,Toast.LENGTH_LONG).show();});}catch(Exception e){runOnUiThread(()->Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show());}}).start();}
}
