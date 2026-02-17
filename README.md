# QEvents - Minecraft Event Announcement System

Sunucunuzdaki etkinlikleri otomatik olarak duyurun! QEvents ile parkour, PvP, yapı yarışması gibi etkinlikleriniz için belirli saatlerde chat, title, bossbar ve Discord üzerinden profesyonel duyurular yapın.

## ✨ Özellikler

- **Otomatik Zamanlama** - Etkinliklerinizi belirli saatlerde otomatik olarak duyurun
- **Çoklu Bildirim Sistemi** - Chat, title, bossbar ve actionbar ile oyunculara ulaşın
- **Discord Entegrasyonu** - Webhook ile Discord sunucunuza otomatik embed mesajları gönderin
- **Hatırlatma Sistemi** - Etkinlik başlamadan önce 5, 10, 30 dakika önceden bildirim yapın
- **Tamamen Özelleştirilebilir** - Her etkinlik için ayrı renk, ikon, süre ve açıklama ayarlayın
- **Kolay Yönetim** - Config dosyasından sınırsız etkinlik ekleyin ve yönetin
- **Çoklu Dil Desteği** - Türkçe ve İngilizce dil desteği

## 📋 Minecraft Sürümleri

1.16.x - 1.21.x (Spigot/Paper)

## 📥 İndirme

[Releases](https://github.com/exalina1337/qevents-plugin/releases) sayfasından en son sürümü indirin.

## 🚀 Kurulum

1. JAR dosyasını `plugins` klasörüne atın
2. `config.yml`'den Discord webhook'unu ayarlayın (opsiyonel)
3. `events.yml`'den etkinliklerinizi yapılandırın
4. Sunucuyu yeniden başlatın
5. `/qevents` ile kontrol edin

## 📋 Komutlar

### Oyuncu Komutları
| Komut | Açıklama |
|-------|----------|
| `/qevents` | Aktif etkinlikleri göster |
| `/qevents list` | Tüm etkinlik türlerini listele |
| `/qevents status` | Etkinlik durumunu göster |
| `/qevents info` | Plugin bilgilerini göster |
| `/event list` | Mevcut etkinlikleri listele |
| `/event info <komut>` | Etkinlik detaylarını göster |

### Admin Komutları
| Komut | Açıklama |
|-------|----------|
| `/qevents reload` | Plugini yeniden yükle |
| `/qevents force` | Sonraki etkinliği zorla başlat |
| `/qevents debug` | Debug bilgilerini göster |
| `/event start <komut>` | Etkinlik başlat |

## ⚙️ Yapılandırma

### Discord Webhook Kurulumu

1. Discord sunucunuzda bir kanala sağ tıklayın
2. "Kanalı Düzenle" > "Entegrasyonlar" > "Webhook Oluştur"
3. Webhook URL'ini kopyalayın
4. `config.yml`'de ayarlayın:

```yaml
discord:
  enabled: true
  use-webhook: true
  webhooks:
    announcements: "WEBHOOK_URL_BURAYA"
```

### Etkinlik Ekleme

`events.yml` dosyasına yeni etkinlik ekleyin:

```yaml
parkour-yarisi:
  enabled: true
  display-name: "Parkour Yarışması"
  description: "En hızlı parkuru tamamlayan kazanır!"
  command: "parkour"
  duration: 10  # Dakika
  auto-start: true
  start-times:
    - "14:00"
    - "18:00"
    - "21:00"
  discord:
    icon: "�"
    color: "#e74c3c"
    image-url: ""
```

## � Yetkiler

```yaml
qevents.use: true        # Temel komutlar (varsayılan: herkes)
qevents.admin: op        # Admin komutları (varsayılan: op)
qevents.manage: op       # Etkinlik yönetimi (varsayılan: op)
```

## � Destek

Discord: **_exalina**

## � Lisans

MIT License

---

© 2026 QEvents By Exalina
