# ExVisual

Minecraft için küçük bir görsel mod. Sadece görünüşle ilgili şeyler var, hile yok.
Menüyü `~` tuşuyla açıyorsun (olmazsa Sağ Shift).

Çalıştığı sürümler: 1.20.1, 1.21 (1.21.1) ve 1.21.11
Fabric Loader yeterli, Fabric API kurmana gerek yok.

## Neler var

- **Eşyalar:** Yere düşen eşyaları büyütüp küçültebilirsin, şeffaf da yapabilirsin (şeffaflık 1.21.11'de yok).
- **Scoreboard:** Sağdaki skor tablosunu istediğin yere sürükleyip bırakıyorsun, orada kalıyor.
- **Gökyüzü:** Hava, sis ve bulut rengini kendin seçiyorsun.
- **Zıplama:** Zıplayınca ayağının altında daire, yıldız, kalp gibi şekiller çıkıyor. Rengi ve boyu ayarlanıyor.
- **Particle iz:** Yürürken arkanda düz bir çizgi bırakıyor. Kalınlığı, rengi ve ne kadar aşağı uzanacağı ayarlanıyor.
- **PvP şeffaflık:** Rakibin içine girince rakip şeffaflaşıyor.
- **Old Walking:** Yürürken kolların normal, düz veya sağa sola oynayacak şekilde ayarlanıyor.
- **Menü:** Kar yağışı ve arka plan ayarları burada.

Ayarlar oyunun `config` klasöründe `exvisual.json` olarak saklanıyor.

## Derleme

Repoya push yapınca GitHub Actions 3 sürümü kendisi derliyor.
Jar dosyalarını Actions sekmesinde, son çalışmanın altındaki Artifacts kısmından indirebilirsin.

Kendi bilgisayarında derlemek istersen: `cd versions/1.21` yazıp `gradle build` çalıştır (JDK 21 ve Gradle 9.2 lazım).

## Termux'tan GitHub'a atmak

```bash
pkg update -y && pkg install -y git unzip
cd ~/ExVisual
git init
git add .
git commit -m "ilk surum"
git branch -M main
git remote add origin https://github.com/DarkXofiz/ExVisual.git
git push -u origin main
```

Yapan: DarkXofiz
