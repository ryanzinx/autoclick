# Auto Clicker - Forge 1.21.11

## Cara build jadi .jar
1. Install JDK 21 (misalnya dari https://adoptium.net).
2. Ekstrak zip, buka terminal / CMD di folder AutoClicker-1.21.11.
3. Windows: `gradlew.bat build`   |   Linux/Mac: `sh gradlew build`
   (build pertama butuh internet dan bisa lama)
4. Hasilnya ada di `build/libs/` (file .jar).

## Cara pasang
Install Forge 1.21.11 (61.2.0), lalu salin .jar ke folder `.minecraft/mods`.

## Tombol default (bisa diganti di Options > Controls > Key Binds > Auto Clicker)
| Tombol | Fungsi |
|---|---|
| K | Auto Clicker ON/OFF (jeda semua, awalnya ON) |
| R | Tahan klik kiri ON/OFF |
| V | Tahan klik kanan ON/OFF |
| B | Auto swing pedang ON/OFF |
| [ | Swing lebih lambat |
| ] | Swing lebih cepat |

- Auto swing awalnya mengikuti cooldown senjata (damage penuh). Tekan [ untuk jeda tetap.
- Tahan klik kiri dan auto swing tidak bisa aktif bersamaan.
- Auto click dijeda saat inventory/chat/menu terbuka.
- Agar tetap jalan saat pindah jendela (AFK), tekan F3+P untuk mematikan "pause on lost focus".

Catatan: banyak server multiplayer melarang auto clicker. Cek aturan server dulu.
