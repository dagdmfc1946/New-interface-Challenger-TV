package com.gathin.tvhome;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Public agenda and one opponent crest; no permanent service or background polling. */
final class MillosPanel {
    static final String URL="https://clubmillonariosgc.datafactory.la/html/v3/htmlCenter/data/deportes/futbol/todos/pages/es/agenda.html";
    private static final long SUCCESS_TTL=6*3600_000L,RETRY_TTL=30*60_000L;
    private final Context context;
    private final SharedPreferences cache;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final TextView title,teams,kickoff,competition;
    private final ImageView homeCrest,awayCrest;
    private boolean active,closed,loading,crestLoaded;
    private final Runnable refresh=()->{if(active)start();};
    private Bitmap rivalBitmap;
    private String rivalBitmapId="";

    MillosPanel(Context context,FrameLayout root){
        this.context=context.getApplicationContext();
        cache=context.getSharedPreferences("millos_cache",Context.MODE_PRIVATE);
        float dp=context.getResources().getDisplayMetrics().density;
        LinearLayout panel=new LinearLayout(context);panel.setOrientation(LinearLayout.HORIZONTAL);
        panel.setGravity(Gravity.CENTER_VERTICAL);panel.setFocusable(false);
        panel.setPadding(Math.round(10.5f*dp),Math.round(6*dp),Math.round(10.5f*dp),Math.round(6*dp));
        homeCrest=crest(context);awayCrest=crest(context);
        panel.addView(homeCrest,new LinearLayout.LayoutParams(Math.round(60*dp),Math.round(67.5f*dp)));
        LinearLayout copy=new LinearLayout(context);copy.setOrientation(LinearLayout.VERTICAL);copy.setGravity(Gravity.CENTER);
        title=line(context,9,1);teams=line(context,12,2);kickoff=line(context,10.5f,1);competition=line(context,9,2);
        competition.setTextColor(0xFFCBD9E6);
        copy.addView(title);addLine(copy,teams,2*dp);addLine(copy,kickoff,2*dp);addLine(copy,competition,2*dp);
        panel.addView(copy,new LinearLayout.LayoutParams(0,-2,1));
        panel.addView(awayCrest,new LinearLayout.LayoutParams(Math.round(60*dp),Math.round(67.5f*dp)));
        GradientDrawable bg=new GradientDrawable();bg.setColor(0xF010273D);bg.setCornerRadius(12*dp);panel.setBackground(bg);
        FrameLayout.LayoutParams position=new FrameLayout.LayoutParams(Math.round(300*dp),Math.round(86*dp),Gravity.TOP|Gravity.END);
        position.topMargin=Math.round(96*dp);position.rightMargin=Math.round(58*dp);root.addView(panel,position);
        render();
    }
    private static TextView line(Context context,float size,int maxLines){
        TextView t=new TextView(context);t.setTextColor(Color.WHITE);t.setTextSize(size);t.setGravity(Gravity.CENTER);
        t.setIncludeFontPadding(false);t.setMaxLines(maxLines);t.setFocusable(false);
        t.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));return t;
    }
    private static void addLine(LinearLayout parent,TextView text,float margin){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=Math.round(margin);parent.addView(text,p);
    }
    private static ImageView crest(Context context){
        ImageView v=new ImageView(context);v.setScaleType(ImageView.ScaleType.FIT_CENTER);v.setFocusable(false);return v;
    }
    private long ttl(long now){return cache.getBoolean("ok",false)&&cache.getLong("kickoff",0)>now?SUCCESS_TTL:RETRY_TTL;}
    void start(){
        if(closed)return;
        active=true;title.removeCallbacks(refresh);render();
        long now=System.currentTimeMillis();
        boolean due=now-cache.getLong("attempt_v2",0)>=ttl(now);
        if(loading)return;
        if(!due&&crestLoaded){schedule();return;}
        loading=true;
        if(due)cache.edit().putLong("attempt_v2",now).apply();
        worker.execute(()->{
            if(due)updateAgenda();
            String id=rivalId();Bitmap bitmap=MillosCrestSource.load(this.context,id);
            title.post(()->{
                loading=false;if(closed)return;
                rivalBitmapId=id;rivalBitmap=bitmap;crestLoaded=true;
                if(active){render();schedule();}
            });
        });
    }
    private void updateAgenda(){
        boolean ok=false;
        try {
            String html=new String(MillosCrestSource.read(URL,1_000_000),StandardCharsets.UTF_8);
            MillosFixtureParser.Fixture f=MillosFixtureParser.next(html,Instant.now());
            if(f!=null){
                cache.edit().putString("home",f.home).putString("away",f.away)
                        .putString("home_id",f.homeId).putString("away_id",f.awayId)
                        .putString("match",f.home+" vs. "+f.away).putString("competition",f.competition)
                        .putLong("kickoff",f.kickoff.toEpochMilli()).putLong("updated",System.currentTimeMillis()).apply();
                ok=true;
            }
        }catch(IOException|RuntimeException ignored){ /* retain a future cached fixture, explicitly marked */ }
        finally{cache.edit().putBoolean("ok",ok).apply();}
    }
    private String rivalId(){
        return cache.getString("home","").equals("Millonarios")?cache.getString("away_id",""):cache.getString("home_id","");
    }
    private void schedule(){
        title.removeCallbacks(refresh);if(!active||closed)return;
        long now=System.currentTimeMillis(),delay=Math.max(1000,ttl(now)-(now-cache.getLong("attempt_v2",0)));
        long time=cache.getLong("kickoff",0);if(time>now)delay=Math.min(delay,time-now);
        title.postDelayed(refresh,Math.max(1000,delay));
    }
    private void render(){
        long time=cache.getLong("kickoff",0);
        if(time<=System.currentTimeMillis()){
            title.setText("MILLONARIOS FC");teams.setText("Próximo partido");kickoff.setText("Programación por confirmar");competition.setText("");
            homeCrest.setVisibility(View.INVISIBLE);awayCrest.setImageResource(R.drawable.millonarios_crest);awayCrest.setVisibility(View.VISIBLE);
            awayCrest.setContentDescription("Millonarios FC");return;
        }
        title.setText(cache.getBoolean("ok",false)?"MILLONARIOS FC":"MILLONARIOS · DATO GUARDADO");
        String home=cache.getString("home",""),away=cache.getString("away","");
        teams.setText(home.isEmpty()?cache.getString("match",""):home+"\nvs. "+away);
        kickoff.setText(DateTimeFormatter.ofPattern("EEE d MMM · HH:mm",new Locale("es","CO"))
                .withZone(ZoneId.of("America/Bogota")).format(Instant.ofEpochMilli(time)).toUpperCase(new Locale("es","CO"))+" COL");
        competition.setText(cache.getString("competition","Competición por confirmar"));
        showCrest(homeCrest,home,cache.getString("home_id",""),"local");
        showCrest(awayCrest,away,cache.getString("away_id",""),"visitante");
    }
    private void showCrest(ImageView image,String name,String id,String role){
        if(name.equals("Millonarios")){image.setImageResource(R.drawable.millonarios_crest);image.setVisibility(View.VISIBLE);}
        else if(!id.isEmpty()&&id.equals(rivalBitmapId)&&rivalBitmap!=null){image.setImageBitmap(rivalBitmap);image.setVisibility(View.VISIBLE);}
        else image.setVisibility(View.INVISIBLE);
        image.setContentDescription("Escudo "+role+": "+name);
    }
    void stop(){active=false;title.removeCallbacks(refresh);}
    void close(){stop();closed=true;worker.shutdownNow();}
}
