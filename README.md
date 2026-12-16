# Yörünge

**Üç Boyutlu Uydu Keşif ve Takip Uygulaması**

Yörünge, farklı uyduların Dünya çevresinde nasıl hareket ettiğini
karşılaştırmak için tasarlanan bir Android uygulamasıdır. Örneğin,
Uluslararası Uzay İstasyonu ile bir meteoroloji uydusunu aynı zaman
aralığında izleyerek yörünge yüksekliklerinin ve hareketlerinin nasıl
farklılaştığını incelemek mümkün olacak.

## Planlanan özellikler

- Dünya'yı döndürme ve yakınlaştırma, seçilen uydunun yörüngesini izleme
- Uyduları ada ve görev türüne göre bulma, favorilere kaydetme
- Görev, tahmini konum, irtifa ve yörünge hızını inceleme
- Zamanı durdurma, hızlandırma ve normal hıza dönme
- Kayıtlı yörünge verileriyle çevrimdışı çalışma ve verinin tarihini görme

## Teknik yaklaşım

Arayüz için Kotlin ve Jetpack Compose, üç boyutlu Dünya için OpenGL ES
kullanılması planlanıyor. Uydunun seçilen andaki konumu ve hızı, kayıtlı
yörünge parametrelerinden SGP4 modeliyle cihazda hesaplanacak. Bu değerler
tahminidir. Veri eskidikçe gerçek konumla aradaki fark büyüyebilir.

## Kurulum ve çalıştırma

Proje planlama aşamasında. Depoda henüz derlenebilir bir Android sürümü
bulunmuyor. İlk çalışan sürümle birlikte gerekli SDK sürümleri, Android
Studio kurulumu ve çalıştırma adımları burada yer alacak.
