# BetterBounty Stats Özellikleri

Bu fork, orijinal BetterBounty eklentisine yeni stats komutları ekler.

## Yeni Komutlar

### /bounty stats
Genel sunucu istatistiklerini gösterir:
- Aktif ödül sayısı
- Toplam ödül değeri
- Bugünkü ödüller
- En iyi 5 avcı
- En çok ödül koyan 5 kişi

### /bounty stats <oyuncu>
Belirtilen oyuncunun istatistiklerini gösterir:
- Koyduğu ödül sayısı
- Aldığı ödül sayısı
- Toplam koyduğu miktar
- Toplam aldığı miktar
- Mevcut ödülü

## Permission'lar

- `bounty.stats` - Stats komutlarını kullanma (default: op)
- `bounty.remove` - Ödül kaldırma (default: op)
- `bounty.reload` - Config yenileme (default: op)
- `bounty.admin` - Tüm admin yetkileri (default: op)

## Kurulum

1. Dosyaları projenize kopyalayın
2. `plugin.yml` ve `config.yml` dosyalarını `resources` klasörüne ekleyin
3. Projeyi derleyin
4. Oluşturulan JAR dosyasını sunucunuzun `plugins` klasörüne atın
5. Sunucuyu yeniden başlatın

## Veritabanı

Eklenti SQLite veritabanı kullanır ve şu tabloları oluşturur:
- `bounties` - Ödül kayıtları
- `players` - Oyuncu bilgileri

## Özellikler

- Türkçe mesaj desteği
- MiniMessage format desteği
- Folia uyumlu
- Vault ekonomi desteği
- bStats entegrasyonu

## Kullanım

```
/bounty stats                    # Genel istatistikler
/bounty stats PlayerName         # Oyuncu istatistikleri
```

Tüm mesajlar config.yml dosyasından özelleştirilebilir.
