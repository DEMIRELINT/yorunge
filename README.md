# Yörünge

**Üç Boyutlu Uydu Keşif ve Takip Uygulaması**

Yörünge, uyduların Dünya çevresindeki hareketini incelemek için geliştirilen
bir Android uygulamasıdır. İlk sürümde yörünge türlerini çevrimdışı
inceleyebilirsiniz. Konum hesaplama, 3B Dünya ve katalog geliştirme planındadır.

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
./gradlew lintDebug
./gradlew connectedDebugAndroidTest
```

İkinci komut için çalışan bir emülatör veya bağlı test cihazı gerekir.
Windows'ta `./gradlew` yerine `gradlew.bat` kullanın.
