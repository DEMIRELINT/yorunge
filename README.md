# Yörünge

**Üç Boyutlu Uydu Keşif ve Takip Uygulaması**

Yörünge, 30 uydunun Dünya çevresindeki hareketini inceleyebileceğiniz bir
Android uygulamasıdır. Zamanı duraklatıp farklı uyduların irtifasını ve hızını
aynı an için karşılaştırabilirsiniz. Konumlar cihazda hesaplanan tahminlerdir.

**[Ana uygulama kodu (Kotlin)](app/src/main/kotlin/com/demirelint/yorunge)** ·
**[Başlangıç dosyası (MainActivity.kt)](app/src/main/kotlin/com/demirelint/yorunge/MainActivity.kt)** ·
[Kurulum](#kurulum-ve-çalıştırma) · [Testler](#kontroller) ·
[Görsel kaynakları](GORSELLER.md)

## Kodun düzeni

Uygulama **Kotlin ve Jetpack Compose** ile geliştirildi. `MainActivity.kt`
veri depolarını oluşturur ve arayüzü başlatır. [Uygulama kaynaklarında](app/src/main)
`kotlin/com/demirelint/yorunge/` dizini, Kotlin dosyalarının başındaki
`com.demirelint.yorunge` paket adına karşılık gelir.
[java/sgp4](app/src/main/java/sgp4) yalnızca yörünge hesabında kullanılan
üç Java dosyasını içerir.

| Kotlin paketi | Görevi | İlk bakılacak dosya |
| --- | --- | --- |
| [ui](app/src/main/kotlin/com/demirelint/yorunge/ui) | Compose ekranları, uydu seçimi ve ekran durumu | [YorungeViewModel.kt](app/src/main/kotlin/com/demirelint/yorunge/ui/YorungeViewModel.kt) |
| [data](app/src/main/kotlin/com/demirelint/yorunge/data) | JSON kayıtları, Retrofit ile yenileme ve DataStore ile favoriler | [UyduDeposu.kt](app/src/main/kotlin/com/demirelint/yorunge/data/UyduDeposu.kt) |
| [orbit](app/src/main/kotlin/com/demirelint/yorunge/orbit) | Simülasyon saati, SGP4 çağrısı ve koordinat dönüşümü | [YorungeHesabi.kt](app/src/main/kotlin/com/demirelint/yorunge/orbit/YorungeHesabi.kt) |
| [globe](app/src/main/kotlin/com/demirelint/yorunge/globe) | OpenGL ES ile Dünya ve modeller, kamera ve dokunma | [Kure.kt](app/src/main/kotlin/com/demirelint/yorunge/globe/Kure.kt) |

### Bir uydu seçildiğinde ne olur?

1. [KatalogEkrani.kt](app/src/main/kotlin/com/demirelint/yorunge/ui/KatalogEkrani.kt)
   seçilen uydunun NORAD numarasını iletir. Örneğin GOES-18 için bu sayı `51850` olur.
2. `YorungeViewModel` seçimi ve simülasyon saatini birlikte yönetir.
   `YorungeHesabi`, kayıt zamanından itibaren geçen dakikayı Java kütüphanesine
   verir. [TLE.java](app/src/main/java/sgp4/TLE.java) içindeki `getRV`,
   [SGP4.java](app/src/main/java/sgp4/SGP4.java) üzerinden konum ve hız vektörlerini döndürür.
   [ElsetRec.java](app/src/main/java/sgp4/ElsetRec.java) yörünge parametrelerini ve ara değerleri tutar.
3. Kotlin bu vektörlerden enlem, boylam, irtifa ve hızı hesaplar.
   [Bilgi paneli](app/src/main/kotlin/com/demirelint/yorunge/ui/UyduPaneli.kt)
   ve [küredeki işaretler](app/src/main/kotlin/com/demirelint/yorunge/globe/Isaretler.kt)
   aynı ana ait sonucu gösterir.

[assets](app/src/main/assets) klasöründe [uydu kataloğu](app/src/main/assets/catalog.json),
[yörünge kayıtları](app/src/main/assets/orbits.json), modeller, dokular ve GLSL
gölgelendiricileri bulunur. [res](app/src/main/res) klasörü metinleri ve
ikonları içerir. Uygulama bağımlılıkları [app/build.gradle.kts](app/build.gradle.kts)
dosyasında tanımlıdır.

## Dünya ve uydular

Dünya'yı tek parmakla döndürün, iki parmakla yakınlaştırın. Yüzeyde bir yere
çift dokunarak da orayı büyütebilirsiniz. Hedef simgesi seçili uyduyu tekrar
kadraja getirir.

Uzakta görünen noktalar, yakınlaştıkça uydu görsellerine dönüşür. Yeterli
alan varsa seçili uydu büyütüldüğünde üç boyutlu çizilir. Seçili işarete
bir kez dokunmak ayrıntıları açar. Başka bir uyduya dokunduğunuzda parmağınıza
en yakın merkez seçilir. İki merkez ayırt edilemeyecek kadar yakınsa
adları kürenin üzerinde ayrı ayrı görünür.

## Katalog ve favoriler

**Uydu ara** ekranında 30 uyduyu ad, alternatif ad, NORAD numarası veya kuruluş
ile arayın. Görev ve yörünge filtrelerini birlikte kullanabilirsiniz. Örneğin
Meteoroloji ve GEO seçimi GOES-18 ile GOES-19'u gösterir. Yıldızladığınız
uyduların numaraları cihazda saklanır.

Paneli yukarı çekin veya ok düğmesine dokunun. Ayrıntıda görevi, koordinatları,
yaklaşık tur süresini ve hesabın dayandığı referans zamanını inceleyin.

Ayrıntılar açıldığında seçtiğiniz uydunun üç boyutlu modeli doğrudan görünür.
Tek parmakla döndürün. İki parmakla büyütüp ilgilendiğiniz parçaya kaydırın.
Sağ üstteki simge modeli tam ekrana taşır. + ve − düğmeleri yakınlığı,
hedef düğmesi ilk görünümü ayarlar. Geri ile önce ayrıntılara, sonra
Dünya'da bıraktığınız bölgeye dönersiniz. Katalogdaki tüm modeller
çevrimdışı kullanılabilir.

## Zaman kontrolü

- Duraklatıp başka bir uydu seçerek iki konumu aynı an için karşılaştırın.
- 10×, 60× ve 600× simülasyon saatinin hızıdır. 1× seçili andan ilerler.
  **Şimdiye dön** cihazın saatine ve normal hıza döner.
- Saatler UTC olarak gösterilir. Arka plana alınan simülasyon duraklar.
  Yörünge hızı kilometre/saniye cinsindendir.

## Yörünge verilerini yenileme

İlk açılışta internet gerekmez. **Ayarlar ve hakkında → Verileri yenile**
ile SatNOGS verilerini elle güncelleyebilirsiniz. Hesap bilgisi veya konum
izni gerekmez. Katalogdaki uydulara ait daha yeni ve geçerli kayıtlar
cihaza yazılır. İndirme başarısız olduğunda mevcut veriler korunur.

Paneldeki referans zamanı yörünge kaydına aittir. Ayarlarda gösterilen
son başarılı kayıt ise yeni verinin cihaza yazıldığı andır. Hesap anıyla
referans zamanı arasındaki fark yedi güne ulaştığında bir uyarı görünür.
**Veri zamanına git** o ana geçip simülasyonu duraklatır. Uygulama eğitim
amaçlıdır. Veri yaşı ve manevralar konum tahminini etkileyebilir.

## Teknolojiler

- Uygulama kodu Kotlin 2.2.20, arayüz Jetpack Compose ve Material 3
- SGP4 hesaplama kütüphanesi Java, OpenGL ES gölgelendiricileri GLSL
- Android Gradle Plugin 8.11.1, Gradle 8.14
- Android 8.0 (API 26) ve üzeri, OpenGL ES 2.0
- SGP4 ile cihazda hesaplama, JSON ile çevrimdışı başlangıç
- Favoriler için Jetpack DataStore
- Elle yenileme için Retrofit, Gson ve Android AtomicFile

## Kurulum ve çalıştırma

1. Android Studio'da SDK Manager üzerinden Android SDK Platform 36'yı kurun.
   Gradle için JDK 17 veya 21 kullanın.
2. Depoyu klonlayıp `settings.gradle.kts` dosyasının bulunduğu dizini
   Android Studio'da açın.
3. İlk Gradle eşitlemesini internet bağlantısıyla tamamlayın.
4. Bir emülatör veya USB hata ayıklaması etkin bir Android cihaz seçin.
   `app` yapılandırmasını **Run** ile çalıştırın.

```sh
git clone https://github.com/DEMIRELINT/yorunge.git
cd yorunge
./gradlew assembleDebug
```

Terminalde derleme için Android SDK yolunun `ANDROID_HOME` değişkeninde
veya yerel `local.properties` dosyasında tanımlı olması gerekir.
APK, `app/build/outputs/apk/debug/app-debug.apk` konumunda oluşur.

## Kontroller

[Birim testleri](app/src/test/kotlin/com/demirelint/yorunge) hesapları,
simülasyon saatini, aramayı ve veri doğrulamayı bilgisayarda sınar.
[Android testleri](app/src/androidTest/kotlin/com/demirelint/yorunge)
ekranları, model çizimini ve cihazdaki kayıtları denetler.

```sh
./gradlew testDebugUnitTest lintDebug
./gradlew connectedDebugAndroidTest
```

İkinci komut için çalışan bir emülatör veya bağlı test cihazı gerekir.
Windows'ta `./gradlew` yerine `gradlew.bat` kullanın.
Android testleri ağ hizmetine bağlanmadan çalışır.

Manuel deneme için uçak modunda ISS'yi duraklatın. Önce 28474 (GPS BIIR-13),
sonra 51850 (GOES-18) ile arama yapıp birer uydu seçin. İrtifa ve kamera
ölçeği değişirken UTC saati sabit kalmalıdır. **Şimdiye dön** ile devam edin.

## Kaynaklar ve lisanslar

- [Solar System Scope](https://www.solarsystemscope.com/textures/),
  [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). Earth Day Map
  ve Earth Clouds 8K haritaları 4096 × 2048 boyutuna indirilip WebP olarak
  saklandı. Gece ışıkları için Earth Night Map 2K kullanıldı.
  Dokular çizim sırasında renklendirilip birleştirilir. Aydınlatma ve bulutlar
  temsili olup güncel hava durumu göstermez.
- [Uydu modelleri ve görsel kaynakları](GORSELLER.md) NASA'dan alınan yedi
  uydunun modelini, 23 temsili modeli ve 30 önizlemenin kaynağını açıklar.
  Model yönelimi ve ekrandaki boyutu görsel amaçlıdır.
- [SatNOGS DB](https://db.satnogs.org/about/) yörünge verileri
  [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/) ile dağıtılır.
  16 Aralık 2026 tarihli [TLE listesinden](https://db.satnogs.org/api/tle/?format=json)
  seçilen alanlar ve kayıtlar aynı lisansla `orbits.json` dosyasına aktarıldı.
  Testlerde 3 Kasım 2026 arşivinden de iki kayıt kullanıldı.
  İTÜpSAT1 verisinin kaynağı CalPoly'dir. Diğer kayıtlar
  [Space-Track.org](https://www.space-track.org/) üzerinden USSPACECOM
  tarafından sağlandı. Görev kaynakları `catalog.json` içinde bulunur.
- [A. Holinch SGP4](https://github.com/aholinch/sgp4) Java uygulaması
  ve doğrulama örneği [Unlicense](app/src/main/assets/SGP4-LICENSE.txt)
  kapsamındadır. `sgp4` paketinde boşluklar düzenlendi ve TLE tarihleri
  yalnızca kendi takvimi UTC kullanacak şekilde okundu.
