package com.sinavhazirlik.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.res.Configuration;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.Bitmap;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.os.Handler;
import android.content.res.ColorStateList;
import android.widget.GridLayout;
import android.widget.ProgressBar;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.app.DownloadManager;
import android.net.Uri;
import android.content.*;
import android.content.pm.PackageManager;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class MainActivity extends Activity {
    int bg=Color.rgb(238,241,237), ink=Color.rgb(34,43,48), blue=Color.rgb(35,83,135), green=Color.rgb(31,145,87), red=Color.rgb(196,55,55);
    JSONArray subjects; JSONObject currentSubject; JSONArray currentQuestions; ArrayList<JSONObject> quiz=new ArrayList<>();
    ArrayList<Integer> answers=new ArrayList<>(); ArrayList<Integer> wrongIndices=new ArrayList<>();
    int qIndex=0; boolean reviewMode=false; long remainingMillis=30000; boolean timerRunning=false; Handler timerHandler=new Handler(); Runnable timerRunnable; TextView timerView; TimerRingView timerRing; String currentTestKey=""; String screen="subjects";
    LinearLayout root, content; TextView title, subtitle;
    boolean restoring=false;
    BroadcastReceiver updateReceiver;
    SharedPreferences progressPrefs; int activeTestNo=-1; boolean resumeQuizTimerAfterPause=false;

    @Override public void onCreate(Bundle b){super.onCreate(b); getWindow().setStatusBarColor(Color.rgb(24,48,83)); getWindow().setNavigationBarColor(Color.rgb(24,48,83)); progressPrefs=getSharedPreferences("test_progress",MODE_PRIVATE); loadData(); showSplash(); registerUpdateReceiver(); checkForUpdate();}
    void loadData(){try(InputStream is=getAssets().open("questions.json")){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[8192];int n;while((n=is.read(buf))>0)out.write(buf,0,n);subjects=new JSONObject(new String(out.toByteArray(),StandardCharsets.UTF_8)).getJSONArray("subjects");}catch(Exception e){toast("Soru dosyası okunamadı: "+e.getMessage());}}
    @Override public void onConfigurationChanged(Configuration newConfig){super.onConfigurationChanged(newConfig); if("quiz".equals(screen)){showQuestion();} else if("tests".equals(screen)) showTests(); else if("subjects".equals(screen)) showSubjects();}
    void showSplash(){
        FrameLayout frame=new FrameLayout(this);
        try(InputStream is=getAssets().open("isklar_school_bg.webp")){
            Bitmap bm=android.graphics.BitmapFactory.decodeStream(is);
            ImageView background=new ImageView(this);background.setImageBitmap(bm);background.setScaleType(ImageView.ScaleType.CENTER_CROP);frame.addView(background,new FrameLayout.LayoutParams(-1,-1));
        }catch(Exception ignored){}
        View shade=new View(this);shade.setBackgroundColor(0x9908172B);frame.addView(shade,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout center=new LinearLayout(this);center.setOrientation(LinearLayout.VERTICAL);center.setGravity(Gravity.CENTER);center.setPadding(dp(28),dp(24),dp(28),dp(24));
        ImageView logo=new ImageView(this);
        logo.setImageResource(R.drawable.asem_logo);
        LinearLayout.LayoutParams logoLp=new LinearLayout.LayoutParams(dp(190),dp(190));logoLp.gravity=Gravity.CENTER;center.addView(logo,logoLp);
        TextView school=text("Işıklar Jandarma Astsubay\nMeslek Yüksekokulu",25,Color.WHITE,true);school.setGravity(Gravity.CENTER);school.setShadowLayer(5,1,2,Color.BLACK);LinearLayout.LayoutParams schoolLp=new LinearLayout.LayoutParams(-1,-2);schoolLp.setMargins(0,dp(24),0,0);center.addView(school,schoolLp);
        TextView season=text("GÜZ DÖNEMİ DENEME SINAVLARI",19,Color.WHITE,true);season.setGravity(Gravity.CENTER);season.setShadowLayer(5,1,2,Color.BLACK);LinearLayout.LayoutParams seasonLp=new LinearLayout.LayoutParams(-1,-2);seasonLp.setMargins(0,dp(14),0,0);center.addView(season,seasonLp);
        FrameLayout.LayoutParams centerLp=new FrameLayout.LayoutParams(-1,-1);frame.addView(center,centerLp);
        TextView version=text("Versiyon 2.2.8",13,Color.WHITE,true);version.setGravity(Gravity.CENTER);version.setShadowLayer(4,1,1,Color.BLACK);FrameLayout.LayoutParams versionLp=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);versionLp.setMargins(0,0,0,dp(48));frame.addView(version,versionLp);
        TextView maker=text("Developed by MLBozkurt",13,Color.WHITE,false);maker.setGravity(Gravity.CENTER);maker.setShadowLayer(4,1,1,Color.BLACK);FrameLayout.LayoutParams makerLp=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);makerLp.setMargins(0,0,0,dp(22));frame.addView(maker,makerLp);
        frame.setFitsSystemWindows(true);
        setContentView(frame);
        new Handler().postDelayed(this::showSubjects,3500);
    }
    void base(String heading,String sub){
        root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setFitsSystemWindows(true);try(InputStream image=getAssets().open("isklar_school_bg.webp")){Bitmap bm=android.graphics.BitmapFactory.decodeStream(image);BitmapDrawable wallpaper=new BitmapDrawable(getResources(),bm);wallpaper.setAlpha(158);root.setBackground(wallpaper);}catch(Exception e){root.setBackgroundColor(bg);}
        LinearLayout bar=new LinearLayout(this);bar.setOrientation(LinearLayout.HORIZONTAL);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(14),dp(8),dp(18),dp(8));bar.setClipChildren(false);bar.setClipToPadding(false);bar.setBackgroundColor(Color.rgb(24,48,83));ImageView brand=new ImageView(this);brand.setImageResource(R.drawable.asem_logo);brand.setScaleType(ImageView.ScaleType.FIT_CENTER);LinearLayout.LayoutParams brandLp=new LinearLayout.LayoutParams(dp(78),dp(78));brandLp.setMargins(0,0,dp(12),0);brand.setTranslationY(dp(5));bar.addView(brand,brandLp);LinearLayout headingBox=new LinearLayout(this);headingBox.setOrientation(LinearLayout.VERTICAL);
        title=new TextView(this);title.setText(heading);title.setTextColor(Color.WHITE);title.setTextSize(23);title.setTypeface(null,Typeface.BOLD);
        subtitle=new TextView(this);subtitle.setText(sub);subtitle.setTextColor(Color.rgb(211,222,240));subtitle.setTextSize("quiz".equals(screen)?15:13);subtitle.setPadding(0,dp(4),0,0);headingBox.addView(title);headingBox.addView(subtitle);bar.addView(headingBox,new LinearLayout.LayoutParams(0,-2,1));root.addView(bar);
        root.setClipChildren(false);root.setClipToPadding(false);ScrollView scroll=new ScrollView(this);content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(16),dp(16),dp(16),dp(24));scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));timerView=null;timerRing=null;setContentView(root);
    }
    int dp(int x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
    GradientDrawable shape(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(14));return d;}
    GradientDrawable gradient(int start,int end,int stroke){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{start,end});d.setCornerRadius(dp(18));d.setStroke(dp(1),stroke);return d;}
    TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
    void button(LinearLayout parent,String label,Runnable action){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(15);b.setTextColor(Color.WHITE);b.setBackground(shape(blue));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(6),0,dp(6));parent.addView(b,lp);b.setPadding(dp(12),dp(8),dp(12),dp(8));b.setOnClickListener(v->action.run());}
    void card(LinearLayout parent,View v){v.setPadding(dp(15),dp(14),dp(15),dp(14));v.setBackground(shape(Color.WHITE));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,0,0,dp(10));parent.addView(v,lp);}
    String subjectIcon(String name){
        String n=name.toLowerCase(new Locale("tr","TR"));
        if(n.contains("adli tıp")) return "⚕️";
        if(n.contains("disiplin")) return "⚖️";
        if(n.contains("anayasa")||n.contains("hukuka giriş")) return "📜";
        if(n.contains("idare hukuku")) return "🏛️";
        if(n.contains("insan hakları")) return "🕊️";
        if(n.contains("karakol")) return "🏢";
        if(n.contains("trafik")) return "🚦";
        if(n.contains("kolluk")) return "👮‍♂️";
        if(n.contains("kriminoloji")) return "🔍";
        if(n.contains("silah")) return "🔫";
        if(n.contains("psikoloji")) return "🧠";
        if(n.contains("ceza hukuku")) return "⚖️";
        return "📚";
    }
    int professionalSubjectIcon(String name){
        String n=name.toLowerCase(new Locale("tr","TR"));
        if(n.contains("kolluk bilgisi")) return R.drawable.ic_soldier;
        if(n.contains("karakol sevk")) return R.drawable.ic_station;
        if(n.contains("silah bilgisi")) return R.drawable.ic_firearm;
        return 0;
    }
    void checkForUpdate(){
        new Thread(()->{HttpURLConnection c=null;try{
            URL u=new URL("https://api.github.com/repos/mlbozkurt/JSGA-Imtihan-Update/releases/latest");
            c=(HttpURLConnection)u.openConnection();c.setRequestProperty("Accept","application/vnd.github+json");c.setRequestProperty("User-Agent","JSGA-Imtihan-Android");c.setConnectTimeout(8000);c.setReadTimeout(8000);
            if(c.getResponseCode()!=200)return;ByteArrayOutputStream out=new ByteArrayOutputStream();try(InputStream in=c.getInputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))>0)out.write(b,0,n);}
            JSONObject release=new JSONObject(new String(out.toByteArray(),StandardCharsets.UTF_8));String tag=release.optString("tag_name","").replace("v","");
            if(isNewerVersion(tag,BuildConfig.VERSION_NAME)){
                JSONArray assets=release.optJSONArray("assets");String apkUrl=null;String apkName="";
                if(assets!=null)for(int i=0;i<assets.length();i++){JSONObject a=assets.optJSONObject(i);String nm=a.optString("name","");if(nm.toLowerCase(Locale.ROOT).endsWith(".apk")){apkUrl=a.optString("browser_download_url",null);apkName=nm;break;}}
                if(apkUrl!=null){final String dl=apkUrl,ver=tag,name=apkName;runOnUiThread(()->new AlertDialog.Builder(this).setTitle("Güncelleme mevcut: "+ver).setMessage("Yeni sürüm bulundu. APK indirilsin mi?").setNegativeButton("Daha sonra",null).setPositiveButton("İndir",(d,w)->downloadUpdate(dl,name)).show());}
            }
        }catch(Exception ignored){}finally{if(c!=null)c.disconnect();}}).start();
    }
    boolean isNewerVersion(String remote,String local){try{String[] a=remote.split("[-+]")[0].split("\\."),b=local.replace("-alpha","").split("[-+]")[0].split("\\.");for(int i=0;i<Math.max(a.length,b.length);i++){int x=i<a.length?Integer.parseInt(a[i]):0,y=i<b.length?Integer.parseInt(b[i]):0;if(x!=y)return x>y;}return false;}catch(Exception e){return false;}}
    void registerUpdateReceiver(){
        updateReceiver=new BroadcastReceiver(){@Override public void onReceive(Context context,Intent intent){long id=intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID,-1);long expected=getSharedPreferences("updater",MODE_PRIVATE).getLong("download_id",-2);if(id!=expected)return;DownloadManager dm=(DownloadManager)getSystemService(DOWNLOAD_SERVICE);Uri uri=dm.getUriForDownloadedFile(id);if(uri==null){toast("APK indirilemedi.");return;}Intent install=new Intent(Intent.ACTION_VIEW);install.setDataAndType(uri,"application/vnd.android.package-archive");install.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_GRANT_READ_URI_PERMISSION);try{startActivity(install);}catch(Exception e){toast("Kurulum başlatılamadı: "+e.getMessage());}}};
        IntentFilter f=new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);if(Build.VERSION.SDK_INT>=33)registerReceiver(updateReceiver,f,Context.RECEIVER_EXPORTED);else registerReceiver(updateReceiver,f);
    }
    @Override protected void onPause(){super.onPause();resumeQuizTimerAfterPause=timerRunning;stopTimer();}
    @Override protected void onResume(){super.onResume();if(resumeQuizTimerAfterPause&&"quiz".equals(screen)&&answers.size()<=qIndex&&remainingMillis>0){resumeQuizTimerAfterPause=false;startTimer();}}
    @Override protected void onDestroy(){super.onDestroy();if(updateReceiver!=null)try{unregisterReceiver(updateReceiver);}catch(Exception ignored){}}
    void downloadUpdate(String url,String name){try{DownloadManager dm=(DownloadManager)getSystemService(DOWNLOAD_SERVICE);DownloadManager.Request req=new DownloadManager.Request(Uri.parse(url));req.setTitle("JSGA İmtihan güncellemesi");req.setDescription("Yeni sürüm indiriliyor");req.setMimeType("application/vnd.android.package-archive");req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);req.setDestinationInExternalFilesDir(this, null, "JSGA-Imtihan-update.apk");long id=dm.enqueue(req);getSharedPreferences("updater",MODE_PRIVATE).edit().putLong("download_id",id).apply();}catch(Exception e){toast("Güncelleme indirilemedi: "+e.getMessage());}}
        void showSubjects(){
        screen="subjects";base("JSGA İmtihan","Güz Dönemi Testleri");if(subjects==null)return;
        addOverallStats(content);GridLayout grid=new GridLayout(this);grid.setColumnCount(2);
        int[][] palettes={
            {0xFF315C78,0xFF172F49},{0xFF8B5E3C,0xFF56351F},{0xFF397C70,0xFF17483F},
            {0xFF765B9A,0xFF3F2D65},{0xFFB16A55,0xFF713B35},{0xFF4E719A,0xFF253E66},
            {0xFF9A7A42,0xFF5E4725},{0xFF567C86,0xFF294B55},{0xFF8A627A,0xFF50354D},
            {0xFF557A54,0xFF29452D},{0xFF9A684A,0xFF593B2B},{0xFF65718F,0xFF343F60}
        };
        for(int i=0;i<subjects.length();i++){
            JSONObject s=subjects.optJSONObject(i);
            LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.HORIZONTAL);box.setGravity(Gravity.CENTER_VERTICAL);
            TextView icon=text(subjectIcon(s.optString("name")),25,Color.WHITE,true);icon.setGravity(Gravity.CENTER);icon.setBackground(gradient(0x55FFFFFF,0x22FFFFFF,0x99FFFFFF));LinearLayout.LayoutParams iconLp=new LinearLayout.LayoutParams(dp(50),dp(50));iconLp.setMargins(0,0,dp(10),0);box.addView(icon,iconLp);
            LinearLayout labels=new LinearLayout(this);labels.setOrientation(LinearLayout.VERTICAL);labels.setGravity(Gravity.CENTER_VERTICAL);
            TextView name=text(s.optString("name"),16,Color.WHITE,true);name.setMaxLines(3);
            JSONArray testArray=s.optJSONArray("tests");int testCount=testArray==null?0:testArray.length();
            double success=subjectSuccess(s.optString("name"));TextView count=text(s.optInt("count")+" soru · "+testCount+" deneme",12,0xFFE9EEF5,false);
            TextView pct=text("Başarı %"+String.format(Locale.forLanguageTag("tr-TR"),"%.0f",success),12,Color.WHITE,true);
            labels.addView(name);count.setPadding(0,dp(6),0,dp(2));labels.addView(count);labels.addView(pct);
            ProgressBar sb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);sb.setMax(100);sb.setProgress((int)Math.round(success));sb.setProgressTintList(ColorStateList.valueOf(0xFFFFE3A3));sb.setProgressBackgroundTintList(ColorStateList.valueOf(0x668899AA));labels.addView(sb,new LinearLayout.LayoutParams(-1,dp(7)));
            box.addView(labels,new LinearLayout.LayoutParams(0,-2,1f));
            box.setPadding(dp(13),dp(15),dp(11),dp(15));int[] pair=palettes[i%palettes.length];box.setBackground(gradient(pair[0],pair[1],0x66FFFFFF));
            GridLayout.LayoutParams lp=new GridLayout.LayoutParams();lp.width=0;lp.height=dp(154);lp.columnSpec=GridLayout.spec(i%2,1f);lp.setMargins(dp(4),dp(4),dp(4),dp(8));grid.addView(box,lp);
            box.setOnClickListener(v->{currentSubject=s;showTests();});
        }
        LinearLayout mixed=new LinearLayout(this);mixed.setOrientation(LinearLayout.HORIZONTAL);mixed.setGravity(Gravity.CENTER_VERTICAL);mixed.setPadding(dp(13),dp(15),dp(11),dp(15));mixed.setBackground(gradient(0xFF80602A,0xFF443116,0xFFFFD778));TextView mixedIcon=text("🔀",26,Color.WHITE,true);mixedIcon.setGravity(Gravity.CENTER);mixedIcon.setBackground(gradient(0x55FFFFFF,0x22FFFFFF,0x99FFFFFF));LinearLayout.LayoutParams mi=new LinearLayout.LayoutParams(dp(50),dp(50));mi.setMargins(0,0,dp(10),0);mixed.addView(mixedIcon,mi);LinearLayout mixedLabels=new LinearLayout(this);mixedLabels.setOrientation(LinearLayout.VERTICAL);mixedLabels.addView(text("Karışık Deneme Sınavı",15,Color.WHITE,true));mixedLabels.addView(text("Tüm derslerden · 40 soru",12,0xFFE9EEF5,false));mixed.addView(mixedLabels,new LinearLayout.LayoutParams(0,-2,1));GridLayout.LayoutParams mixLp=new GridLayout.LayoutParams();mixLp.width=0;mixLp.height=dp(154);mixLp.columnSpec=GridLayout.spec(subjects.length()%2,1f);mixLp.setMargins(dp(4),dp(4),dp(4),dp(8));grid.addView(mixed,mixLp);mixed.setOnClickListener(v->startMixedTest());
        content.addView(grid);
    }
    void showTests(){screen="tests";JSONArray tests=currentSubject.optJSONArray("tests");base(currentSubject.optString("name"),currentSubject.optInt("count")+" soru · Deneme seçimi");button(content,"← Derslere dön",()->showSubjects());for(int i=0;i<tests.length();i++){JSONArray t=tests.optJSONArray(i);final int ix=i;boolean done=isTestCompleted(ix),started=isTestStarted(ix);int c1=done?0xFF244B3D:(started?0xFF4D3D22:0xFF172D43),c2=done?0xFF142C26:(started?0xFF2D2416:0xFF0B1624);LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.HORIZONTAL);box.setGravity(Gravity.CENTER_VERTICAL);LinearLayout info=new LinearLayout(this);info.setOrientation(LinearLayout.VERTICAL);info.addView(text("Deneme Sınavı "+(i+1),17,Color.WHITE,true));info.addView(text(t.length()+" soru",13,0xFFD4DFEA,false));box.addView(info,new LinearLayout.LayoutParams(0,-2,1));String label=done?"✓ ÇÖZÜLDÜ":(started?"◷ YARIM KALDI":"○ BAŞLANMADI");TextView status=text(label,12,done?0xFF9BE6B5:(started?0xFFFFD180:0xFFB8C9DB),true);box.addView(status);box.setPadding(dp(16),dp(17),dp(16),dp(17));box.setBackground(gradient(c1,c2,0x8898AFC4));LinearLayout.LayoutParams itemLp=new LinearLayout.LayoutParams(-1,-2);itemLp.setMargins(0,0,0,dp(13));content.addView(box,itemLp);box.setOnClickListener(v->{if(isTestCompleted(ix)){new AlertDialog.Builder(this).setTitle("Test tamamlanmış").setMessage("Bu testi daha önce çözdün. Yeniden başlamak istiyor musun? Önceki test sonucunun üzerine yazılacak.").setNegativeButton("Vazgeç",(d,w)->d.dismiss()).setPositiveButton("Yeniden başla",(d,w)->startTest(ix,false,null)).show();}else if(isTestStarted(ix)){new AlertDialog.Builder(this).setTitle("Yarım kalan deneme").setMessage("Kaldığın yerden devam etmek ister misin?").setNegativeButton("Baştan başla",(d,w)->startTest(ix,false,null)).setPositiveButton("Devam et",(d,w)->resumeTest(ix)).show();}else startTest(ix,false,null);});}}
    void startMixedTest(){ArrayList<JSONObject> pool=new ArrayList<>();for(int i=0;i<subjects.length();i++){JSONArray tests=subjects.optJSONObject(i).optJSONArray("tests");if(tests==null)continue;for(int j=0;j<tests.length();j++){JSONArray questions=tests.optJSONArray(j);if(questions!=null)for(int k=0;k<questions.length();k++){JSONObject q=questions.optJSONObject(k);if(q!=null)pool.add(q);}}}if(pool.size()<40){toast("Karışık sınav için yeterli soru bulunamadı.");return;}Collections.shuffle(pool);ArrayList<JSONObject> picked=new ArrayList<>(pool.subList(0,40));try{currentSubject=new JSONObject();currentSubject.put("name","Karışık Deneme Sınavı");currentSubject.put("count",pool.size());}catch(Exception ignored){}startTest(-2,false,picked);}
    String statKey(String subject,int testNo){return "stat_"+subject+"_"+testNo;}
    String draftKey(String subject,int testNo){return "draft_"+subject+"_"+testNo;}
    void addOverallStats(LinearLayout parent){int c=0,t=0;for(int i=0;i<subjects.length();i++){JSONObject sub=subjects.optJSONObject(i);JSONArray ts=sub.optJSONArray("tests");if(ts==null)continue;for(int j=0;j<ts.length();j++){try{JSONObject st=new JSONObject(progressPrefs.getString(statKey(sub.optString("name"),j),"{}"));c+=st.optInt("correct");t+=st.optInt("total");}catch(Exception ignored){}}}int mixedAttempts=progressPrefs.getInt("mixed_attempts",0);for(int m=0;m<mixedAttempts;m++){try{JSONObject st=new JSONObject(progressPrefs.getString("mixed_stat_"+m,"{}"));c+=st.optInt("correct");t+=st.optInt("total");}catch(Exception ignored){}}double pct=t==0?0:100.0*c/t;LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(14),dp(12),dp(14),dp(12));panel.setBackground(gradient(0xFF294A63,0xFF172D43,0xFF58758B));TextView head=text("GENEL BAŞARI",14,Color.WHITE,true);panel.addView(head);TextView val=text(String.format(Locale.forLanguageTag("tr-TR"),"%.1f%%  ·  %d/%d doğru",pct,c,t),18,0xFFFFDFA0,true);val.setPadding(0,dp(5),0,dp(6));panel.addView(val);ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(100);pb.setProgress((int)Math.round(pct));pb.setProgressTintList(ColorStateList.valueOf(0xFFFFDFA0));pb.setProgressBackgroundTintList(ColorStateList.valueOf(0x668899AA));panel.addView(pb,new LinearLayout.LayoutParams(-1,dp(20)));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,0,0,dp(12));parent.addView(panel,lp);}
    double subjectSuccess(String name){int c=0,t=0;for(int i=0;i<subjects.length();i++){JSONObject sub=subjects.optJSONObject(i);if(!name.equals(sub.optString("name")))continue;JSONArray ts=sub.optJSONArray("tests");if(ts!=null)for(int j=0;j<ts.length();j++){try{JSONObject st=new JSONObject(progressPrefs.getString(statKey(name,j),"{}"));if(st.length()==0 && "Türk Ceza Hukuku".equals(name))st=new JSONObject(progressPrefs.getString(statKey("Hukuka Giriş, Anayasa ve Türk Ceza Hukuku",j),"{}"));c+=st.optInt("correct");t+=st.optInt("total");}catch(Exception ignored){}}}return t==0?0:100.0*c/t;}
    void stopTimer(){if(timerRunnable!=null)timerHandler.removeCallbacks(timerRunnable);timerRunning=false;}
    void startTimer(){if(reviewMode||answers.size()>qIndex)return;if(timerRunning)return;timerRunning=true;if(remainingMillis<=0)remainingMillis=30000;updateTimerText();timerRunnable=new Runnable(){public void run(){if(!timerRunning)return;remainingMillis-=1000;int secondsLeft=(int)Math.ceil(remainingMillis/1000.0);if(secondsLeft==5)beep();if(remainingMillis<=0){remainingMillis=0;timerRunning=false;saveDraft();if(answers.size()==qIndex){answers.add(-1);wrongIndices.add(qIndex);}qIndex++;remainingMillis=30000;saveDraft();showQuestion();return;}updateTimerText();saveDraft();timerHandler.postDelayed(this,1000);}};timerHandler.postDelayed(timerRunnable,1000);}
    void beep(){try{ToneGenerator tone=new ToneGenerator(AudioManager.STREAM_NOTIFICATION,100);tone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD,650);new Handler().postDelayed(tone::release,800);}catch(Exception ignored){}}
    void updateTimerText(){int sec=(int)Math.ceil(remainingMillis/1000.0);if(timerView!=null)timerView.setText(String.format(Locale.ROOT,"%02d sn",sec));if(timerRing!=null){timerRing.setRemaining((int)remainingMillis);}}
    void saveDraft(){if(reviewMode||activeTestNo<0||currentSubject==null)return;try{JSONArray a=new JSONArray();for(Integer v:answers)a.put(v);JSONObject d=new JSONObject();d.put("qIndex",qIndex);d.put("answers",a);d.put("remainingMillis",remainingMillis);progressPrefs.edit().putString(draftKey(currentSubject.optString("name"),activeTestNo),d.toString()).apply();}catch(Exception ignored){}}
    void resumeTest(int testNo){String saved=progressPrefs.getString(draftKey(currentSubject.optString("name"),testNo),"{}");loadTest(testNo);try{JSONObject d=new JSONObject(saved);qIndex=d.optInt("qIndex",0);remainingMillis=Math.min(30000,d.optLong("remainingMillis",30000));JSONArray a=d.optJSONArray("answers");answers.clear();if(a!=null)for(int i=0;i<a.length();i++)answers.add(a.optInt(i));wrongIndices.clear();for(int i=0;i<answers.size();i++)if(answers.get(i)<0||answers.get(i)!=quiz.get(i).optInt("correct"))wrongIndices.add(i);showQuestion();}catch(Exception e){showQuestion();}}
    void loadTest(int testNo){reviewMode=false;activeTestNo=testNo;quiz.clear();answers.clear();wrongIndices.clear();JSONArray arr=currentSubject.optJSONArray("tests").optJSONArray(testNo);for(int i=0;i<arr.length();i++)quiz.add(arr.optJSONObject(i));currentTestKey=currentSubject.optString("name")+"_"+testNo;}
    void startTest(int testNo,boolean review,ArrayList<JSONObject> custom){stopTimer();reviewMode=review;activeTestNo=testNo;if(!review&&testNo>=0)progressPrefs.edit().putBoolean(testProgressKey(testNo)+"_started",true).remove(draftKey(currentSubject.optString("name"),testNo)).apply();quiz.clear();answers.clear();wrongIndices.clear();if(custom!=null)quiz.addAll(custom);else{JSONArray arr=currentSubject.optJSONArray("tests").optJSONArray(testNo);for(int i=0;i<arr.length();i++)quiz.add(arr.optJSONObject(i));}qIndex=0;remainingMillis=30000;currentTestKey=currentSubject.optString("name")+"_"+testNo;showQuestion();}
void showQuestion(){
     stopTimer();screen="quiz";if(qIndex>=quiz.size()){showResult();return;}if(answers.size()<=qIndex&&remainingMillis<=0)remainingMillis=30000;
     JSONObject q=quiz.get(qIndex);String heading=activeTestNo==-2?"Karışık Deneme Sınavı":(reviewMode?"Yanlışları tekrar çöz":"Deneme Sınavı "+(activeTestNo+1));base(heading,(qIndex+1)+" / "+quiz.size()+" soru");
     LinearLayout hero=new LinearLayout(this);hero.setOrientation(LinearLayout.VERTICAL);hero.setGravity(Gravity.CENTER);hero.setPadding(0,dp(2),0,dp(12));
     FrameLayout badge=new FrameLayout(this);int badgeSize=dp(176);LinearLayout.LayoutParams badgeLp=new LinearLayout.LayoutParams(badgeSize,badgeSize);badgeLp.gravity=Gravity.CENTER;
     ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.asem_logo);logo.setScaleType(ImageView.ScaleType.FIT_CENTER);FrameLayout.LayoutParams logoLp=new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER);badge.addView(logo,logoLp);timerRing=new TimerRingView(this);badge.addView(timerRing,new FrameLayout.LayoutParams(-1,-1));hero.addView(badge,badgeLp);
     timerView=text("30",29,Color.WHITE,true);timerView.setGravity(Gravity.CENTER);timerView.setPadding(dp(18),dp(2),dp(18),dp(2));timerView.setShadowLayer(5,0,1,0xFF101820);LinearLayout.LayoutParams timerLp=new LinearLayout.LayoutParams(-2,-2);timerLp.setMargins(0,dp(5),0,0);hero.addView(timerView,timerLp);content.addView(hero);
     TextView question=text(q.optString("question"),18,Color.WHITE,true);LinearLayout qbox=new LinearLayout(this);qbox.addView(question);qbox.setPadding(dp(18),dp(16),dp(18),dp(16));qbox.setBackground(gradient(0xF0222D3A,0xF017202C,0xFF168C78));LinearLayout.LayoutParams qboxLp=new LinearLayout.LayoutParams(-1,-2);qboxLp.setMargins(0,0,0,dp(10));content.addView(qbox,qboxLp);
      JSONArray opts=q.optJSONArray("options");if(answers.size()>qIndex){int selected=answers.get(qIndex),correct=q.optInt("correct",-1);for(int i=0;i<opts.length();i++){Button b=new Button(this);b.setText((char)('A'+i)+"   "+opts.optString(i));b.setAllCaps(false);b.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);b.setTextSize(15);b.setSingleLine(false);b.setTextColor(Color.WHITE);int color=i==correct?0xFF176B3A:(i==selected?0xFFB3261E:0xFF242630);b.setBackground(gradient(color,color,0xFF555762));b.setMinHeight(dp(58));b.setPadding(dp(15),dp(12),dp(15),dp(12));b.setEnabled(false);LinearLayout.LayoutParams answerLp=new LinearLayout.LayoutParams(-1,-2);answerLp.setMargins(0,dp(5),0,dp(5));content.addView(b,answerLp);}button(content,qIndex==quiz.size()-1?"Sonuçları gör":"Sonraki soru",()->{qIndex++;remainingMillis=30000;saveDraft();showQuestion();});}else{for(int i=0;i<opts.length();i++){final int oi=i;Button b=new Button(this);b.setText((char)('A'+i)+"   "+opts.optString(i));b.setAllCaps(false);b.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);b.setTextSize(15);b.setSingleLine(false);b.setTextColor(Color.WHITE);b.setBackground(gradient(0xFF20212A,0xFF171821,0xFF454650));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(5),0,dp(5));content.addView(b,lp);b.setMinHeight(dp(58));b.setPadding(dp(15),dp(12),dp(15),dp(12));b.setOnClickListener(v->answer(oi));}}updateTimerText();startTimer();
 }
    void answer(int selected){if(answers.size()>qIndex)return;stopTimer();JSONObject q=quiz.get(qIndex);int correct=q.optInt("correct",-1);answers.add(selected);saveDraft();if(selected!=correct)wrongIndices.add(qIndex);showQuestion();}
    String testProgressKey(int testNo){return currentSubject.optString("name")+"_"+testNo;}
    String legacyProgressKey(int testNo){String n=currentSubject.optString("name");if("Karakol Sevk ve İdaresi".equals(n))return "Karakol Bilgisi_"+testNo;if("Türk Ceza Hukuku".equals(n))return "Hukuka Giriş, Anayasa ve Türk Ceza Hukuku_"+testNo;return testProgressKey(testNo);}
    boolean isTestCompleted(int testNo){return progressPrefs.getBoolean(testProgressKey(testNo),progressPrefs.getBoolean(legacyProgressKey(testNo),false));}
    boolean isTestStarted(int testNo){return progressPrefs.getBoolean(testProgressKey(testNo)+"_started",progressPrefs.getBoolean(legacyProgressKey(testNo)+"_started",false));}
    void addResultStat(LinearLayout parent,String label,int fill,int textColor){
        TextView item=text(label,19,textColor,true);item.setGravity(Gravity.CENTER);item.setPadding(dp(12),dp(10),dp(12),dp(10));item.setBackground(gradient(fill,fill,0x554E6478));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(4),0,dp(4));parent.addView(item,lp);
    }
    void showResult(){screen="result";if(!reviewMode && activeTestNo>=0){int cc=0;for(int i=0;i<answers.size();i++)if(answers.get(i)==quiz.get(i).optInt("correct"))cc++;try{JSONObject st=new JSONObject();st.put("correct",cc);st.put("total",quiz.size());progressPrefs.edit().putBoolean(testProgressKey(activeTestNo),true).putString(statKey(currentSubject.optString("name"),activeTestNo),st.toString()).remove(draftKey(currentSubject.optString("name"),activeTestNo)).apply();}catch(Exception ignored){}}if(!reviewMode&&activeTestNo==-2){int cc=0;for(int i=0;i<answers.size();i++)if(answers.get(i)==quiz.get(i).optInt("correct"))cc++;int attempt=progressPrefs.getInt("mixed_attempts",0);try{JSONObject st=new JSONObject();st.put("correct",cc);st.put("total",quiz.size());progressPrefs.edit().putString("mixed_stat_"+attempt,st.toString()).putInt("mixed_attempts",attempt+1).apply();}catch(Exception ignored){}}int correct=0;for(int i=0;i<answers.size();i++)if(answers.get(i)==quiz.get(i).optInt("correct"))correct++;int blank=0;for(Integer a:answers)if(a<0)blank++;blank+=quiz.size()-answers.size();int wrong=answers.size()-correct-blank;double pct=quiz.size()==0?0:100.0*correct/quiz.size();base("Sınav sonucu",reviewMode?"Yanlış cevapların tekrar sonucu":"Test tamamlandı");LinearLayout resultBox=new LinearLayout(this);resultBox.setOrientation(LinearLayout.VERTICAL);resultBox.setGravity(Gravity.CENTER);resultBox.setPadding(dp(20),dp(24),dp(20),dp(24));int progressColor=pct>80?green:(pct>50?0xFFE0A020:red);
        FrameLayout logoBadge=new FrameLayout(this);int badgeSize=dp(142);LinearLayout.LayoutParams badgeLp=new LinearLayout.LayoutParams(badgeSize,badgeSize);badgeLp.gravity=Gravity.CENTER;badgeLp.setMargins(0,dp(2),0,dp(10));ImageView resultLogo=new ImageView(this);resultLogo.setImageResource(R.drawable.asem_logo);resultLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);logoBadge.addView(resultLogo,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));TimerRingView resultRing=new TimerRingView(this);resultRing.setRemaining(30000);logoBadge.addView(resultRing,new FrameLayout.LayoutParams(-1,-1));content.addView(logoBadge,badgeLp);
        resultBox.setBackground(gradient(0xF01B2735,0xF0101924,0xFF53677D));
        addResultStat(resultBox,"Doğru: "+correct,0xFF163D2D,0xFF9BE6B5);
        addResultStat(resultBox,"Yanlış: "+wrong,0xFF4B242A,0xFFFFA0A0);
        addResultStat(resultBox,"Boş: "+blank,0xFF263445,0xFFD4DFEA);
        addResultStat(resultBox,"Başarı: %"+String.format(Locale.forLanguageTag("tr-TR"),"%.1f",pct),progressColor==green?0xFF163D2D:(progressColor==red?0xFF4B242A:0xFF493B20),progressColor==green?0xFF9BE6B5:(progressColor==red?0xFFFFA0A0:0xFFFFD88A));
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);bar.setProgress((int)Math.round(pct));bar.setProgressTintList(ColorStateList.valueOf(progressColor));bar.setProgressBackgroundTintList(ColorStateList.valueOf(0xFF3C4A59));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(15));bp.setMargins(0,dp(20),0,dp(4));resultBox.addView(bar,bp);TextView percent=text(String.format(Locale.forLanguageTag("tr-TR"),"%.1f%%",pct),18,progressColor,true);percent.setGravity(Gravity.CENTER);percent.setPadding(0,dp(4),0,0);resultBox.addView(percent);LinearLayout.LayoutParams resultLp=new LinearLayout.LayoutParams(-1,-2);resultLp.setMargins(0,0,0,dp(12));content.addView(resultBox,resultLp);if(!reviewMode&&wrong>0){button(content,"Yanlışları tekrar çöz ("+wrong+")",()->{ArrayList<JSONObject> bad=new ArrayList<>();for(int i=0;i<quiz.size();i++)if(answers.get(i)!=quiz.get(i).optInt("correct"))bad.add(quiz.get(i));startTest(0,true,bad);});}if(activeTestNo==-2||"Karışık Deneme Sınavı".equals(currentSubject.optString("name")))button(content,"Ana ekrana dön",()->showSubjects());else{button(content,"Testlere dön",()->showTests());button(content,"Ders listesine dön",()->showSubjects());}}
    @Override public void onBackPressed(){if("quiz".equals(screen)){new AlertDialog.Builder(this,android.R.style.Theme_Material_Dialog_Alert).setTitle("Denemeden çıkılsın mı?").setMessage("Bu denemeden çıkarsan cevapların tamamlanmış sayılmayacak. Deneme listesine dönmek istiyor musun?").setNegativeButton("Devam et",(d,w)->d.dismiss()).setPositiveButton("Deneme listesine dön",(d,w)->{stopTimer();saveDraft();if(activeTestNo==-2||"Karışık Deneme Sınavı".equals(currentSubject.optString("name")))showSubjects();else showTests();}).show();}else if("result".equals(screen)){if("Karışık Deneme Sınavı".equals(currentSubject.optString("name")))showSubjects();else showTests();}else if("tests".equals(screen)){showSubjects();}else{super.onBackPressed();}}
    class TimerRingView extends View{int remaining=30000;final Paint track=new Paint(3),progress=new Paint(3);final RectF bounds=new RectF();TimerRingView(Context c){super(c);track.setStyle(Paint.Style.STROKE);track.setStrokeCap(Paint.Cap.ROUND);track.setColor(0x885C6675);progress.setStyle(Paint.Style.STROKE);progress.setStrokeCap(Paint.Cap.ROUND);}void setRemaining(int value){remaining=Math.max(0,Math.min(30000,value));invalidate();}@Override protected void onDraw(Canvas canvas){super.onDraw(canvas);float stroke=dp(6),pad=stroke/2+dp(1);bounds.set(pad,pad,getWidth()-pad,getHeight()-pad);track.setStrokeWidth(stroke);progress.setStrokeWidth(stroke);canvas.drawArc(bounds,-90,360,false,track);progress.setColor(0xFF00F5A0);float remainingSweep=360f*remaining/30000f;canvas.drawArc(bounds,-90,remainingSweep,false,progress);}}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}



