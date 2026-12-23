# Akıllı Trafik ve Otopark Yönetim Simülatörü

Bir kavşağın trafik ışıklarını ve 20 araçlık bir otoparkı tek pencereden yöneten Java masaüstü uygulaması.

**Hazırlayanlar:** Adil Emre Çelik, Nursaid Vural

![Trafik simülasyonu](docs/ekranlar/02-trafik.png)

## Özellikler

- **Trafik:** Dört yönlü kavşak simülasyonu. Akıllı ışık yeşil süresini kuyruğa göre ayarlar, sabit süreli ışıkla karşılaştırılabilir.
- **Otopark:** Plaka denetimi, araç girişi ve çıkışı, araç türüne göre ücret, abonelere %20 indirim.
- **Rapor:** Geçmiş kayıtlar ve toplam gelir.
- **Kalıcı veri:** Kayıtlar `veri` klasöründe saklanır, program yeniden açıldığında geri gelir.

## Çalıştırma

Java 17 veya üzeri gerekir. Windows'ta `calistir.bat` dosyasına çift tıklayın. Diğer sistemlerde:

```
java -jar TrafikOtopark.jar
```

Kodu değiştirdikten sonra `derle.bat` ile yeniden derleyin (JDK gerekir).

## Testler

```
javac --release 17 -encoding UTF-8 -sourcepath src -d out src/trafikotopark/Main.java test/trafikotopark/Testler.java
java -cp out trafikotopark.Testler
```

## Klasörler

| Klasör | İçerik |
| --- | --- |
| `src/trafikotopark/model` | Araç, otopark ve kavşak kuralları |
| `src/trafikotopark/arayuz` | Swing ekranları |
| `src/trafikotopark/veri` | Dosyaya kaydetme ve yükleme |
| `src/trafikotopark/hata` | Özel istisna sınıfları |
| `test` | Testler |
| `docs` | Ekran görüntüleri ve UML diyagramları |

![UML sınıf diyagramı](docs/uml/uml-1-otopark.png)

![Otopark yönetimi](docs/ekranlar/03-otopark.png)
