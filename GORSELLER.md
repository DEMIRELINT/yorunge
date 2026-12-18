# Uydu modelleri ve önizlemeler

Katalogdaki 30 uydu için 29 ayrı üç boyutlu model bulunur. GOES-18 ve
GOES-19 aynı GOES-R serisi modelini kullanır. Dosyalar 17 Aralık 2026'da
kontrol edildi. Görseller çevrimdışı çalışır.

Uydunun Dünya'ya göre **konumu** yörünge verisinden hesaplanır. Gövdenin
ekrandaki boyutu, uzaydaki duruşu ve panel açıları görsel anlatım içindir.
Bir uyduyu Dünya ile aynı ölçekte çizersek telefon ekranında göremeyiz.

## NASA kaynaklı modeller

| Uydu | Kaynak | Dosya |
| --- | --- | --- |
| ISS | [NASA VTAD](https://science.nasa.gov/resource/international-space-station-3d-model/) | ISS_stationary.glb |
| Aqua | [NASA, Christopher R. Meaney](https://science.nasa.gov/3d-resources/aqua-c/) | Aqua (C).glb |
| Landsat 8 | [NASA, Christopher R. Meaney](https://science.nasa.gov/3d-resources/landsat-8/) | Landsat 8.glb |
| Landsat 9 | [NASA Landsat](https://science.nasa.gov/mission/landsat/outreach/landsat-9-3d-model/) | Landsat9Kit_Assembled_final.glb |
| SMAP | [NASA VTAD, JPL](https://smap.jpl.nasa.gov/resources/99/smap-3d-model/) | SMAP.glb |
| GOES-18, GOES-19 | [NASA GOES](https://science.nasa.gov/mission/goes-spacecraft-3d-model/) | GOES-R.glb |

[Merkez ve medya kullanım yönergeleri](https://www.nasa.gov/nasa-brand-center/images-and-media/)
uyarınca NASA kaynakları eğitim amaçlı kullanılmıştır. NASA'nın bu uygulamayı
desteklediği ya da onayladığı anlamı çıkarılmamalıdır.

GLB dosyalarındaki parça dönüşümleri önceden uygulandı. Üçgenler malzemeye
göre gruplandı, ölçüler çizim alanına göre düzenlendi. Konum, yüzey normali
ve doku koordinatları 16 bitlik sayılara dönüştürüldü. Renk dokuları WebP
olarak saklandı. Mobil gösterimde malzemeler ve ışık sadeleştirildi.

## Temsili modeller

Diğer 23 uydunun geometrisi bu proje için basit şekillerden oluşturuldu.
Boyut oranları, antenler ve yüzeyler yaklaşık olarak gösterilir. Bunlar
mühendislik çizimi veya güncel donanım kaydı olarak kullanılamaz.
Tasarımda görev açıklamaları ve aşağıdaki görsel başvurular kullanıldı.

| Uydu | Biçim bilgisi |
| --- | --- |
| Tiangong | [Çin İnsanlı Uzay Programı, üç ana modül](https://www.cmse.gov.cn/fxrw/mengtian/mtjj/202211/t20221106_51285.html) |
| GOSAT | [NIES, GOSAT genel görünümü](https://www.gosat.nies.go.jp/en/download/GOSAT_4RA_A_en.pdf#page=2) |
| PACE | [NASA, PACE görev tanıtımı](https://ntrs.nasa.gov/api/citations/20240002536/downloads/LARGE%20Measurements%20-%20PACE-PAX%20-%20Mar2024.pdf#page=11) |
| CryoSat-2 | [ESA, radar antenleri ve güneş panelleri](https://www.esa.int/Enabling_Support/Space_Engineering_Technology/CryoSat-2_technology_anatomy_of_a_satellite) |
| Jason-3, NOAA-20, NOAA-21, Metop-C, Hinode | [NASA, görev çizimleri](https://science.nasa.gov/multimedia/spacecraft-icons/) |
| GPS BIIR-13 | [GPS.gov, Block IIR](https://www.gps.gov/images) |
| BeiDou 13, GLONASS-K1 | [IGS](https://igs.org/mgex/constellations/), [GLONASS-K1, anten yerleşimi](https://ilrs.gsfc.nasa.gov/2015_Technical_Workshop/docs/presentations/1_gnssA_pdf/1.3_Fatkulin_pres.pdf#page=6) |
| TÜRKSAT-3USAT, İTÜpSAT1 | İTÜ USTTL, [3U gövde](https://usttl.itu.edu.tr/cubesats/turksat-3usat/) ve [1U gövde](https://usttl.itu.edu.tr/cubesats/itupsat1/) |
| Connecta IoT-1 | [Plan-S, SatNOGS DB, 6U gövde](https://db.satnogs.org/satellite/60472/) |
| Iridium 116 | [Thales Alenia Space, Iridium NEXT](https://www.thalesaleniaspace.com/en/news/back-future-look-iridium-next-constellation) |
| Es’hail-2 | [Es’hailSat](https://www.eshailsat.qa/satellites/) |
| CHEOPS | [ESA, teleskop ve güneş kalkanı](https://www.esa.int/Science_Exploration/Space_Science/Cheops/Designing_and_building_Cheops) |
| XRISM | [NASA, XRISM gövdesi](https://science.nasa.gov/mission/xrism/spacecraft/) |
| Swarm A | [ESA, gövde ve ölçüm kolu](https://www.esa.int/articles/about-us/directorates/earth-observation-programmes/futureeo/swarm/three-identical-satellites) |
| LARES-2 | [ASI, küresel gövde ve 303 yansıtıcı](https://www.asi.it/en/earth-science/lares-2/) |
| FUNcube-1 | [AMSAT](https://www.amsat.org/two-way-satellites/ao-73-funcube-1/), [AMSAT-UK](https://amsat-uk.org/wp-content/uploads/2015/07/s1p01funcubev09.pdf#page=6) |
| Proba-1 | [ESA, gövde ölçüleri](https://www.esa.int/Applications/Observing_the_Earth/Proba-1/Facts_and_figures) |

## Kürede kullanılan görseller

Jason-3, NOAA-20, NOAA-21, Metop-C ve Hinode için NASA'nın
[Spacecraft Icons](https://science.nasa.gov/multimedia/spacecraft-icons/)
koleksiyonundaki Jason3, JPSS_1, jpss_2, metop_c ve hinode çizimleri
kullanıldı. Diğer 25 önizleme modellerin sabit açıdan çizilmesiyle elde
edildi. Tümü saydam arka planla 256 × 256 piksel WebP biçimine getirildi.

## Dosyalar

- [catalog.json](app/src/main/assets/catalog.json) içindeki `model` alanı
  [model klasörünü](app/src/main/assets/modeller) belirler. NASA'dan alınan
  model ve çizimlerde ilgili bağlantı da kayıtlıdır.
- [Önizlemeler](app/src/main/assets/onizleme) NORAD numarasıyla eşleşir.
- Her `model.bin` dosyası little-endian bayt sırası kullanır. İlk değer parça
  sayısıdır. Her parçada doku numarası (düz renkte −1), üç renk bileşeni,
  köşe ve indis sayıları, köşe verisi ve üçgen indisleri bulunur.
  [UyduCizimi.kt](app/src/main/kotlin/com/demirelint/yorunge/globe/UyduCizimi.kt)
  bu verileri okuyup hem kürede hem ayrıntı ekranında aynı modeli çizer.
