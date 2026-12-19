# Mal Kabul Takip (Android APK - GitHub Actions)

Depo giriş/çıkış süreçleri için geliştirilmiş, **GitHub Actions** ile bulutta otomatik APK derleyen Android uygulaması.

## Özellikler
- **Palet Bölümü:** Palet giriş/çıkış kaydı, net stok bakiyesi ve **Excel (.xlsx / .csv)** yükleyip gelen–giden karşılaştırması.
- **Kasa Bölümü:** Kasa giriş/çıkış kaydı, net stok bakiyesi ve **Excel (.xlsx / .csv)** yükleyip gelen–giden karşılaştırması.
- **Mal Kabul Bölümü:**
  - Kamera ile **barkod okutma** (ML Kit Barcode Scanning).
  - Kamera ile **irsaliye fotoğrafı çekip okuma (OCR)** ve beklenen miktarla karşılaştırıp **hata / fark uyarısı** verme.
- **Takvim Bölümü:** Günlük sevkiyat/teslimat planı ve tarih bazlı etkinlik ekleme.
- **Notlarım Bölümü:** Depo içi not ekleme, düzenleme ve silme.
- **Hatırlatıcı Bölümü:** Tarih-saat bazlı hatırlatıcı ve **Türkçe sesli bildirim (Text-to-Speech)** + bildirim sesi.

## GitHub'dan APK Nasıl Alınır?
1. Bu klasördeki tüm dosyaları GitHub'da oluşturduğun yeni bir **Repository** içine yükle (gizli `.github` klasörünün de yüklendiğinden emin ol!).
2. GitHub'da üst menüden **Actions** sekmesine gir.
3. **Android APK Derle** iş akışı otomatik çalışacaktır (çalışmazsa sağdaki **Run workflow** butonuna bas).
4. İşlem yeşil tik (✔) ile bitince içine girip en alttaki **Artifacts → MalKabulTakip-APK** bağlantısından `.apk` dosyasını indir.
5. Telefona indirip kur (Android "Bilinmeyen kaynaklardan uygulama yüklemeye izin ver" uyarısını onayla).

> **İpucu:** GitHub'da `v1.0` şeklinde bir Release / Tag oluşturursan APK dosyası otomatik olarak **Releases** sayfasına da eklenir.

## Excel Karşılaştırma Dosya Formatı
Uygulama hem **`.xlsx`** hem de **`.csv`** (virgül `,` veya noktalı virgül `;` ayraçlı) dosyalarını destekler.
Örnek sütun yapısı:

| Tür / Kod | Adet |
|-----------|------|
| Euro Palet | 45 |
| Plastik Kasa | 120 |

Giren Excel dosyasını ve Çıkan Excel dosyasını ayrı ayrı seçtiğinde uygulama her ürün/tür için **Giren, Çıkan ve Net Kalan** sayısını hesaplar ve fark/eksik durumunu gösterir.
