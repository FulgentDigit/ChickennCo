package com.fulgentbridge.chickennco;
import android.app.*;import android.os.*;import android.content.*;import android.view.*;import android.widget.*;import org.json.*;
public class OrderHistoryActivity extends Activity {
 LinearLayout list;
 public void onCreate(Bundle b){super.onCreate(b);ScrollView sc=new ScrollView(this);list=new LinearLayout(this);list.setOrientation(1);list.setPadding(24,24,24,24);sc.addView(list);setContentView(sc);TextView h=new TextView(this);h.setText("My Orders");h.setTextSize(25);h.setTextColor(0xff650d24);list.addView(h);load();}
 void load(){if(ApiClient.token(this).isEmpty()){startActivity(new Intent(this,LoginActivity.class));return;}new Thread(()->{try{JSONObject r=ApiClient.request(this,"order_history.php","GET",null,true);JSONArray a=r.optJSONArray("data");runOnUiThread(()->{if(a==null||a.length()==0){add("No orders found.");return;}for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);int id=o.optInt("id");add("Order #"+id+"  •  "+o.optString("status")+"\n₦"+o.optString("total_amount")+"  •  "+o.optString("created_at"),id);}});}catch(Exception e){runOnUiThread(()->add(e.getMessage()));}}).start();}
 void add(String s){TextView t=new TextView(this);t.setText(s);t.setTextSize(17);t.setPadding(12,18,12,18);list.addView(t);}void add(String s,int id){TextView t=new TextView(this);t.setText(s+"\nTap to view details");t.setTextSize(17);t.setPadding(12,18,12,18);list.addView(t);t.setOnClickListener(v->{Intent in=new Intent(this,OrderDetailsActivity.class);in.putExtra("order_id",id);startActivity(in);});}
}
