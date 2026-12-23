JSGA İMTİHAN — v2.0.1 (Android Studio kaynak projesi)

Bu sürümde:
- Deneme seçme kartlarının beyazı kırık sıcak gri/ivory tonlara alındı.
- Soru kartı ve seçeneklerin beyazı yumuşatıldı.
- Şıklar arasındaki dikey boşluk ve dokunma alanı artırıldı; seçilen/cevaplanan seçenekler daha net ayrılıyor.
- Kolluk Bilgisi ve Uygulamaları için profesyonel asker illüstrasyonu, Karakol Sevk ve İdaresi için karakol binası, Silah Bilgisi için silah piktogramı eklendi.
- Uygulama sürümü 2.0.1 / versionCode 201 olarak ayarlandı.
- GitHub Releases güncelleme kontrolü eklendi. Uygulama açılışında şu adres kontrol edilir:
  https://api.github.com/repos/mlbozkurt/JSPS-imtihan-Update/releases/latest
- Daha yeni bir sürüm ve APK eki bulunursa kullanıcıya indirme sorulur. Android indirme tamamlanınca paket yükleyicisi açılır. Kurulum için Android'in "bilinmeyen uygulama yükleme" izni gerekebilir.

GITHUB GÜNCELLEME TESTİ:
1. Android Studio'da bu projeyi açıp imzalı APK üretin.
2. APK dosyasını tam olarak JSGA-Imtihan-2.0.1.apk adıyla GitHub deposunda v2.0.1 Release varlığı olarak yükleyin.
3. İleride güncelleme test etmek için versionName'i (ör. 2.0.2), versionCode'u artırın; yeni APK'yı v2.0.2 Release'e ekleyin.
4. Cihazdaki eski uygulamanın üstüne kurulum yapılabilmesi için APK aynı applicationId ve aynı imza anahtarıyla imzalanmalıdır.

ÖNEMLİ:
- Bu ZIP Android Studio kaynak projesidir, APK değildir.
- Bu ortamda Android SDK/Gradle Wrapper JAR ile derleme doğrulaması yapılamadı.
- GitHub deposunda v2.0.1 Release ve APK eki yayınlanmadan otomatik indirme testi tamamlanmış sayılmaz.
