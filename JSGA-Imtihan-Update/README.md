# JSGA İmtihan – 1.1.03 Alpha

Android Studio kaynak projesi. Çevrimdışı soru çözme uygulaması.

## Bu sürümde yapılanlar
- Birleşik dersin görünen adı **Türk Ceza Hukuku** olarak değiştirildi; 391 soruluk havuz korundu.
- Ana ekrana tamamlanan denemelerdeki doğru/cevaplanan soru sayılarına dayalı genel başarı çubuğu eklendi.
- Ders kartlarında ders bazlı başarı yüzdesi gösterilir.
- Yarım kalan testin soru sırası ve verilen cevapları cihazda saklanır; teste tekrar girildiğinde devam etme seçeneği sunulur.
- Ekran yönü değiştiğinde Activity yeniden başlatılmaz; sınav ekranı korunur.
- Sürüm 1.1.03 Alpha olarak güncellendi.

## İstatistik hesabı
Başarı yüzdesi, tamamlanan denemelerdeki doğru cevap / cevaplanan soru oranıdır. Veriler cihazın SharedPreferences alanında tutulur. Bu nedenle kullanıcılar arası merkezi kurulum/aktif kullanıcı sayacı bu sürümde etkin değildir.

## Güncelleme
Uygulama içinden APK güncellemesi için herkese açık bir sürüm manifesti ve APK barındırma adresi gerekir. Henüz GitHub/Firebase adresi verilmediği için otomatik güncelleme indirme bu projede etkinleştirilmemiştir.

## Derleme
Android Studio'da projeyi açın, Gradle Sync tamamlandıktan sonra **Build > Generate App Bundles or APKs > Generate APKs** seçin. Bu ZIP kaynak projedir; derlenmiş APK değildir.
