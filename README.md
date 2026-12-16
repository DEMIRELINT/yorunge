# Yörünge

**Üç Boyutlu Uydu Keşif ve Takip Uygulaması**

Yörünge, uyduların Dünya çevresindeki hareketini incelemek için geliştirilen
bir Android uygulamasıdır. ISS ve GOES-18 için seçili andaki irtifa ve
yörünge hızı kayıtlı verilerden cihazda hesaplanır. Konumlar tahminidir.

## Teknolojiler

- Kotlin 2.2.20, Jetpack Compose ve Material 3
- Android Gradle Plugin 8.11.1, Gradle 8.14
- Android 8.0 (API 26) ve üzeri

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

```sh
./gradlew testDebugUnitTest lintDebug
./gradlew connectedDebugAndroidTest
```

İkinci komut için çalışan bir emülatör veya bağlı test cihazı gerekir.
Windows'ta `./gradlew` yerine `gradlew.bat` kullanın.

## Kaynaklar ve lisanslar

- [SatNOGS DB](https://db.satnogs.org/about/) yörünge verileri
  [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/) ile dağıtılır.
  16 Aralık 2026 tarihli [TLE listesinden](https://db.satnogs.org/api/tle/?format=json)
  seçilen alanlar ve kayıtlar aynı lisansla `orbits.json` dosyasına aktarıldı.
  Testlerde 3 Kasım 2026 arşivinden de iki kayıt kullanıldı.
  Asıl yörünge verileri [Space-Track.org](https://www.space-track.org/) üzerinden
  USSPACECOM tarafından sağlandı. Görev kaynakları `catalog.json` içinde bulunur.
- [A. Holinch SGP4](https://github.com/aholinch/sgp4) Java uygulaması
  ve doğrulama örneği [Unlicense](app/src/main/assets/SGP4-LICENSE.txt)
  kapsamındadır. `sgp4` paketinde boşluklar düzenlendi ve TLE tarihleri
  yalnızca kendi takvimi UTC kullanacak şekilde okundu.
