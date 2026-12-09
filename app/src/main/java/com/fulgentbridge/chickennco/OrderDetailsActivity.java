package com.fulgentbridge.chickennco;
import android.app.*;import android.os.*;import android.widget.*;import org.json.*;
public class OrderDetailsActivity extends Activity {
 public void onCreate(Bundle b){super.onCreate(b);TextView t=new TextView(this);t.setText("Loading order details…");t.setTextSize(18);t.setPadding(24,24,24,24);setContentView(t);int id=getIntent().getIntExtra("order_id",0);new Thread(()->{try{JSONObject r=ApiClient.request(this,"order_details.php?order_id="+id,"GET",null,true);runOnUiThread(()->t.setText(r.toString()));}catch(Exception e){runOnUiThread(()->t.setText(e.getMessage()));}}).start();}
}
