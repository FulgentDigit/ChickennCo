package com.fulgentbridge.chickennco;

import android.app.*;import android.os.*;import android.content.*;import android.view.*;import android.widget.*;import org.json.*;import java.util.*;

public class CheckoutActivity extends Activity {
 EditText address,note;TextView totalView;
 public void onCreate(Bundle b){super.onCreate(b);LinearLayout l=layout();title(l,"Checkout");List<Dish> items=CartManager.getInstance().getItems();double total=CartManager.getInstance().getTotal();
 StringBuilder summary=new StringBuilder();JSONArray arr=new JSONArray();for(Dish d:items){summary.append(d.getName()).append(" — ₦").append(d.getPrice()).append("\n");try{JSONObject x=new JSONObject();x.put("product_id",d.getId());x.put("quantity",1);arr.put(x);}catch(Exception ignored){}}
 TextView s=new TextView(this);s.setText(summary.toString());s.setTextSize(16);l.addView(s);totalView=new TextView(this);totalView.setText("Subtotal: ₦"+total);totalView.setTextSize(20);l.addView(totalView);
 address=field(l,"Delivery address");note=field(l,"Customer note (optional)");button(l,"PLACE ORDER",()->place(arr));}
 LinearLayout layout(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(28,32,28,28);l.setBackgroundColor(0xfff8f4ef);setContentView(l);return l;}
 void title(LinearLayout l,String s){TextView t=new TextView(this);t.setText(s);t.setTextSize(25);t.setTextColor(0xff650d24);l.addView(t);}
 EditText field(LinearLayout l,String h){EditText e=new EditText(this);e.setHint(h);l.addView(e);return e;}
 void button(LinearLayout l,String s,Runnable r){Button b=new Button(this);b.setText(s);l.addView(b);b.setOnClickListener(v->r.run());}
 void place(JSONArray items){if(ApiClient.token(this).isEmpty()){startActivity(new Intent(this,LoginActivity.class));Toast.makeText(this,"Please sign in first",Toast.LENGTH_LONG).show();return;}if(items.length()==0){Toast.makeText(this,"Basket is empty",Toast.LENGTH_LONG).show();return;}for(int i=0;i<items.length();i++)if(items.optJSONObject(i).optInt("product_id")<=0){Toast.makeText(this,"Menu item is not linked to a database product ID yet. Please update menu API first.",Toast.LENGTH_LONG).show();return;}
 if(address.getText().toString().trim().isEmpty()){address.setError("Delivery address required");return;}try{JSONObject body=new JSONObject();body.put("items",items);body.put("delivery_address",address.getText().toString().trim());body.put("customer_note",note.getText().toString().trim());body.put("delivery_fee",0);body.put("payment_method","cash");new Thread(()->{try{JSONObject r=ApiClient.request(this,"order_create.php","POST",body,true);CartManager.getInstance().clear();runOnUiThread(()->{Toast.makeText(this,"Order placed. Order ID: "+r.optInt("order_id"),Toast.LENGTH_LONG).show();finish();});}catch(Exception e){runOnUiThread(()->Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show());}}).start();}catch(Exception e){Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show();}}
}
