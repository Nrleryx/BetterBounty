# BetterBounty Stats Özelliği

Merhaba VireonStudios ekibi,

Ben Nrleryx, küçük bir katkıda bulunmak istedim. BetterBounty eklentisine `/bounty stats` komutu ekledim.

## Eklenen Özellikler

### Yeni Komutlar
- `/bounty stats` - Genel sunucu istatistikleri
- `/bounty stats <oyuncu>` - Oyuncu özel istatistikleri

### Gösterilen İstatistikler
- Aktif ödül sayısı
- Toplam ödül değeri
- Bugünkü ödüller
- En iyi 5 avcı
- En çok ödül koyan 5 kişi
- Oyuncu özel istatistikleri (koyduğu/aldığı ödüller)

### Türkçe Desteği
- Tüm mesajlar Türkçe olarak eklendi
- Config'den özelleştirilebilir mesaj formatları

### Permission'lar
- `bounty.stats` - Stats komutlarını kullanma
- Diğer admin permission'ları korundu

## Teknik Detaylar

- SQLite veritabanı sorguları eklendi
- DatabaseManager sınıfı geliştirildi
- BountyStatsCommand sınıfı oluşturuldu
- Config ayarları güncellendi

Bu özellik adminlerin sunucudaki ödül durumunu daha iyi takip etmesine yardımcı olur.

Teşekkürler,
Nrleryx
