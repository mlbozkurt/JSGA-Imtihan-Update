import re,json,os,zipfile,shutil
from docx import Document
base='/mnt/data/jsga_work'
files={'Karakol Sevk ve İdaresi':'/mnt/data/files/Karakol Sevk ve İdaresi.docx','Kolluk Bilgisi ve Uygulamaları':'/mnt/data/files/Kolluk Bilgisi ve Uygulamaları.docx','Kriminoloji':'/mnt/data/files/Kriminoloji.docx','Silah Bilgisi':'/mnt/data/files/Silah Bilgisi.docx'}
def parse(path,subject):
    lines=[]
    for p in Document(path).paragraphs:
        lines.extend(x.strip() for x in p.text.splitlines() if x.strip())
    qs=[]; cur=None; opts={}; correct=None
    def finish():
        nonlocal cur,opts,correct
        if cur is not None:
            if len(opts)==5 and correct is not None:
                qs.append({'subject':subject,'unit':'','number':len(qs)+1,'question':cur,'options':[opts[x] for x in 'ABCDE'],'correct':ord(correct)-65,'source':os.path.basename(path),'id':f'{subject.lower().replace(" ","_")}_{len(qs)+1}'})
        cur=None;opts={};correct=None
    for line in lines:
        if re.fullmatch(r'Soru\s*\d+',line,re.I):
            finish();cur='';continue
        m=re.match(r'^([A-E])\)\s*(.*)$',line)
        if m and cur is not None: opts[m.group(1)]=m.group(2).strip();continue
        m=re.match(r'^Doğru cevap\s*:\s*([A-E])\b',line,re.I)
        if m and cur is not None: correct=m.group(1).upper();continue
        if line.startswith('Kaynak kayıt no:'): continue
        if cur is not None and not opts: cur=(cur+' '+line).strip()
    finish()
    return qs
p=base+'/app/src/main/assets/questions.json'
data=json.load(open(p,encoding='utf8'))
for name,path in files.items():
    qs=parse(path,name)
    print(name,len(qs),'expected',{'Karakol Sevk ve İdaresi':360,'Kolluk Bilgisi ve Uygulamaları':549,'Kriminoloji':455,'Silah Bilgisi':180}[name])
    if len(qs)<100: raise SystemExit('Parser failed '+name)
    subj=next((s for s in data['subjects'] if s['name']==name),None)
    if subj is None:
        subj={'name':name};data['subjects'].append(subj)
    subj['count']=len(qs);subj['tests']=[qs[i:i+40] for i in range(0,len(qs),40)]
data['totalQuestions']=sum(s.get('count',0) for s in data['subjects'])
json.dump(data,open(p,'w',encoding='utf8'),ensure_ascii=False,separators=(',',':'))

java=base+'/app/src/main/java/com/sinavhazirlik/app/MainActivity.java'
s=open(java,encoding='utf8').read()
s=s.replace('int qIndex=0; boolean reviewMode=false;', 'int qIndex=0; boolean reviewMode=false; long remainingMillis=90000; boolean timerRunning=false; Handler timerHandler=new Handler(); Runnable timerRunnable; TextView timerView;')
s=s.replace('if("quiz".equals(screen)){if(answers.size()>qIndex){qIndex++;saveDraft();}showQuestion();}', 'if("quiz".equals(screen)){showQuestion();}')
s=s.replace('ScrollView scroll=new ScrollView(this);content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(16),dp(16),dp(16),dp(24));scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);', 'ScrollView scroll=new ScrollView(this);content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(16),dp(16),dp(16),dp(24));scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));if("quiz".equals(screen)){timerView=text("Kalan süre: 01:30",17,Color.WHITE,true);timerView.setGravity(Gravity.CENTER);timerView.setPadding(dp(12),dp(13),dp(12),dp(13));timerView.setBackgroundColor(Color.rgb(55,75,48));root.addView(timerView,new LinearLayout.LayoutParams(-1,-2));}setContentView(root);')
s=s.replace('base("JSGA İmtihan","Dersini seç ve çalışmaya başla · Çevrimdışı kullanım")','base("JSGA İmtihan","Güz Dönemi Testleri")')
s=s.replace('int[] colors={0xFFFFD6D6,0xFFFFE0B2,0xFFFFF1A8,0xFFD8ECA8,0xFFBFE8C5,0xFFB8E6DF,0xFFBDE7F5,0xFFC8D8FA,0xFFD8CCFA,0xFFF0C9F5,0xFFF7C8D8,0xFFE3D2C0};','int[] colors={0xFF65734B,0xFF78845A,0xFF9A966D,0xFF596B58,0xFF8A795B,0xFF6C7B69,0xFF9B8D6D,0xFF53664F,0xFF7E8765,0xFF8B795F,0xFF65705D,0xFF9A9A7B};')
s=s.replace('TextView name=text(s.optString("name"),16,ink,true);name.setMaxLines(3);','TextView name=text(s.optString("name"),16,Color.WHITE,true);name.setMaxLines(3);')
s=s.replace('TextView count=text(s.optInt("count")+" soru · "+testCount+" deneme · Başarı %"+String.format(Locale.forLanguageTag("tr-TR"),"%.0f",subjectSuccess(s.optString("name"))),12,Color.DKGRAY,false);\n            labels.addView(name);count.setPadding(0,dp(6),0,0);labels.addView(count);','double success=subjectSuccess(s.optString("name"));TextView count=text(s.optInt("count")+" soru · "+testCount+" deneme · Başarı %"+String.format(Locale.forLanguageTag("tr-TR"),"%.0f",success),12,Color.WHITE,false);\n            labels.addView(name);count.setPadding(0,dp(6),0,dp(5));labels.addView(count);ProgressBar sb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);sb.setMax(100);sb.setProgress((int)Math.round(success));sb.setProgressTintList(ColorStateList.valueOf(0xFFE6E0C8));sb.setProgressBackgroundTintList(ColorStateList.valueOf(0x55777777));labels.addView(sb,new LinearLayout.LayoutParams(-1,dp(8)));')
s=s.replace('box.setPadding(dp(13),dp(13),dp(11),dp(13));box.setBackground(shape(colors[i%colors.length]));','box.setPadding(dp(13),dp(13),dp(11),dp(13));box.setBackground(shape(colors[i%colors.length]));')
s=s.replace('lp.height=dp(112);','lp.height=dp(146);')
# replace draft/start/resume/showQuestion/answer methods
start=s.index('    void saveDraft()')
end=s.index('    String testProgressKey',start)
new='''    void stopTimer(){if(timerRunnable!=null)timerHandler.removeCallbacks(timerRunnable);timerRunning=false;}\n    void startTimer(){if(reviewMode||answers.size()>qIndex)return;if(timerRunning)return;timerRunning=true;if(remainingMillis<=0)remainingMillis=90000;updateTimerText();timerRunnable=new Runnable(){public void run(){if(!timerRunning)return;remainingMillis-=1000;if(remainingMillis<=0){remainingMillis=0;timerRunning=false;saveDraft();if(answers.size()==qIndex){answers.add(-1);wrongIndices.add(qIndex);}qIndex++;remainingMillis=90000;saveDraft();showQuestion();return;}updateTimerText();saveDraft();timerHandler.postDelayed(this,1000);}};timerHandler.postDelayed(timerRunnable,1000);}\n    void updateTimerText(){if(timerView!=null){int sec=(int)Math.ceil(remainingMillis/1000.0);timerView.setText(String.format(Locale.ROOT,"Kalan süre: %02d:%02d",sec/60,sec%60));if(sec<=15)timerView.setBackgroundColor(0xFF8D3B32);else timerView.setBackgroundColor(0xFF465B3D);}}\n    void saveDraft(){if(reviewMode||activeTestNo<0||currentSubject==null)return;try{JSONArray a=new JSONArray();for(Integer v:answers)a.put(v);JSONObject d=new JSONObject();d.put("qIndex",qIndex);d.put("answers",a);d.put("remainingMillis",remainingMillis);progressPrefs.edit().putString(draftKey(currentSubject.optString("name"),activeTestNo),d.toString()).apply();}catch(Exception ignored){}}\n    void resumeTest(int testNo){String saved=progressPrefs.getString(draftKey(currentSubject.optString("name"),testNo),"{}");loadTest(testNo);try{JSONObject d=new JSONObject(saved);qIndex=d.optInt("qIndex",0);remainingMillis=d.optLong("remainingMillis",90000);JSONArray a=d.optJSONArray("answers");answers.clear();if(a!=null)for(int i=0;i<a.length();i++)answers.add(a.optInt(i));wrongIndices.clear();for(int i=0;i<answers.size();i++)if(answers.get(i)<0||answers.get(i)!=quiz.get(i).optInt("correct"))wrongIndices.add(i);showQuestion();}catch(Exception e){showQuestion();}}\n    void loadTest(int testNo){reviewMode=false;activeTestNo=testNo;quiz.clear();answers.clear();wrongIndices.clear();JSONArray arr=currentSubject.optJSONArray("tests").optJSONArray(testNo);for(int i=0;i<arr.length();i++)quiz.add(arr.optJSONObject(i));currentTestKey=currentSubject.optString("name")+"_"+testNo;}\n    void startTest(int testNo,boolean review,ArrayList<JSONObject> custom){stopTimer();reviewMode=review;activeTestNo=testNo;if(!review&&testNo>=0)progressPrefs.edit().putBoolean(testProgressKey(testNo)+"_started",true).remove(draftKey(currentSubject.optString("name"),testNo)).apply();quiz.clear();answers.clear();wrongIndices.clear();if(custom!=null)quiz.addAll(custom);else{JSONArray arr=currentSubject.optJSONArray("tests").optJSONArray(testNo);for(int i=0;i<arr.length();i++)quiz.add(arr.optJSONObject(i));}qIndex=0;remainingMillis=90000;currentTestKey=currentSubject.optString("name")+"_"+testNo;showQuestion();}\n    void showQuestion(){stopTimer();screen="quiz";if(qIndex>=quiz.size()){showResult();return;}if(answers.size()<=qIndex&&remainingMillis<=0)remainingMillis=90000;JSONObject q=quiz.get(qIndex);base(reviewMode?"Yanlışları tekrar çöz":"Deneme Sınavı "+(activeTestNo+1),(qIndex+1)+" / "+quiz.size()+" soru");TextView progress=text("Soru "+(qIndex+1)+" / "+quiz.size(),14,blue,true);content.addView(progress);TextView question=text(q.optString("question"),19,ink,true);LinearLayout qbox=new LinearLayout(this);qbox.addView(question);card(content,qbox);JSONArray opts=q.optJSONArray("options");if(answers.size()>qIndex){int selected=answers.get(qIndex),correct=q.optInt("correct",-1);for(int i=0;i<opts.length();i++){final int oi=i;Button b=new Button(this);b.setText((char)('A'+i)+") "+opts.optString(i));b.setAllCaps(false);b.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);b.setTextSize(15);b.setTextColor(ink);b.setBackground(shape(i==correct?Color.rgb(205,241,220):(i==selected?Color.rgb(250,215,215):Color.WHITE)));b.setEnabled(false);content.addView(b);}TextView feedback=text(selected==correct?"✓ Doğru cevap":"✗ Yanlış cevap · Doğru cevap: "+(char)('A'+correct),16,selected==correct?green:red,true);content.addView(feedback);button(content,qIndex==quiz.size()-1?"Sonuçları gör":"Sonraki soru",()->{qIndex++;remainingMillis=90000;saveDraft();showQuestion();});}else{for(int i=0;i<opts.length();i++){final int oi=i;Button b=new Button(this);b.setText((char)('A'+i)+") "+opts.optString(i));b.setAllCaps(false);b.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);b.setTextSize(15);b.setTextColor(ink);b.setBackground(shape(Color.WHITE));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(4),0,dp(4));content.addView(b,lp);b.setOnClickListener(v->answer(oi));}}startTimer();}\n    void answer(int selected){if(answers.size()>qIndex)return;stopTimer();JSONObject q=quiz.get(qIndex);int correct=q.optInt("correct",-1);answers.add(selected);saveDraft();if(selected!=correct)wrongIndices.add(qIndex);showQuestionAnswered(selected,correct);}\n    void showQuestionAnswered(int selected,int correct){JSONArray opts=quiz.get(qIndex).optJSONArray("options");for(int i=0;i<opts.length();i++){Button b=new Button(this);b.setText((char)('A'+i)+") "+opts.optString(i));b.setAllCaps(false);b.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);b.setTextSize(15);b.setTextColor(ink);b.setBackground(shape(i==correct?Color.rgb(205,241,220):(i==selected?Color.rgb(250,215,215):Color.WHITE)));b.setEnabled(false);content.addView(b);}TextView feedback=text(selected==correct?"✓ Doğru cevap":"✗ Yanlış cevap · Doğru cevap: "+(char)('A'+correct),16,selected==correct?green:red,true);content.addView(feedback);button(content,qIndex==quiz.size()-1?"Sonuçları gör":"Sonraki soru",()->{qIndex++;remainingMillis=90000;saveDraft();showQuestion();});}\n'''
s=s[:start]+new+s[end:]
s=s.replace('if("quiz".equals(screen)){new AlertDialog.Builder(this)', 'if("quiz".equals(screen)){new AlertDialog.Builder(this)')
s=s.replace('.setPositiveButton("Denemeler listesi",(d,w)->showTests()).show();', '.setPositiveButton("Denemeler listesi",(d,w)->{stopTimer();saveDraft();showTests();}).show();')
# if selected answer UI rerender handled above
# version bump
s=s.replace('Versiyon 1.1.03 Alpha','Versiyon 1.1.04 Alpha')
open(java,'w',encoding='utf8').write(s)
# version metadata
bp=base+'/app/build.gradle'; b=open(bp).read().replace("versionCode 3","versionCode 4").replace("versionName '1.1.03-alpha'","versionName '1.1.04-alpha'");open(bp,'w').write(b)
