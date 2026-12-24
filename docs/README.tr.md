# 📜 haze-prompter

[🇬🇧 English](../README.md)

Android için ücretsiz prompter: siz video çekerken metniniz kameranın üstünde kayar, videoya girmez.

Telefonunuzdaki kamera uygulamasının üstünde durur; video o uygulamanın kalitesi, mercekleri ve ayarlarıyla çekilir.

## Ne yapar

- Yazı görüntünün üstünde, arkasında kutu olmadan durur; siyah kenarı onu okunur tutar
- Metin sizin ayarladığınız hızla kayar, hız dakikada kelimedir. Dokununca durur, yeniden dokununca sürer
- Yazıyı parmağınızla taşır ve boyutlandırırsınız, baktığınız merceğin yanına koyarsınız
- Metni yazar, yapıştırır ya da başka bir uygulamadan paylaşırsınız
- Hesap, reklam ve internet izni yok. Metinleriniz telefonda kalır

## Kurulum

Android 8 ve üstü gerekir. iPhone'da olmaz: iOS bir uygulamanın kameranın üstünde yazı göstermesine izin vermez.

1. Telefonunuzda [son sürümü](https://github.com/yarimbyte/haze-prompter/releases/latest) açın ve adı `.apk` ile biten dosyaya dokunun.
2. İnen dosyayı açın. Android, tarayıcınızın uygulama yüklemesine izin verip vermediğinizi sorar; izin verip geri dönün.
3. **Yükle**'ye dokunun, sonra Prompter'ı açın.

Takıldığınız yer olursa [Bir adım olmazsa](install.tr.md) sayfasına bakın.

## İlk video

1. **Yeni metin**'e dokunun, söyleyeceklerinizi yazın ya da yapıştırın, sonra **Kamerayı aç**'a dokunun.
2. Telefon ilk seferde bir izin ister: **Üstte görüntülenebilir** (bazı telefonlarda **Diğer uygulamaların üzerinde göster**)
   sayfasında Prompter'ı açıp geri dönün.
3. Kamera, üstünde yazınızla açılır. Yazıyı **Tut, taşı** ile merceğin yanına koyun;
   boyutlandırmak için istediğiniz köşesinden çekin.
4. Kamerada kaydı başlatın. Yazı 3, 2, 1 sayıp kaymaya başlar, kayıt bitince durur. **Başlat** aynısını kayıt olmadan yapar,
   prova için.
5. Kendiniz durdurmak için yazıya dokunun. Düğmeler geri gelir: hız, yazı boyutu, başa dönme ve kapatmak için ✕.

**Uzun bir çekimden önce ilk videonuzu bir kez izleyin** ve telefonunuzda yazının videoya girmediğini görün.

## Bilmekte yarar var

- **Ekran kaydında yazı görünür.** Videoyu kamera uygulamasıyla çekin.
- **Sizi dinlemez.** Hız sabittir, siz durunca beklemez. Android ona yalnızca sesli bir video çekildiğini söyler.
- **Sessiz video yazıyı başlatmaz**, örneğin bazı telefonlarda ağır çekim. Orada **Başlat**'a dokunun.
- **Kamera uygulaması üstünde pencere istemeyebilir.** O zaman yazı o uygulama açıkken kaybolur; başka bir kamera uygulaması
  deneyin.
- **Uygulamayı silmek metinleri de siler.** Bulut yedeğinde de yokturlar.
- **Güncelleme kendiliğinden gelmez.** Yeni dosyayı eskisinin üstüne yükleyin; metinler kalır.

## Kod

Java ve Android SDK, başka bağımlılık yok. Uygulamayı kendiniz derlemek için 17 ile 24 arası bir JDK ve Android SDK gerekir:

```sh
./gradlew :app:assembleDebug
```

Dosya `app/build/outputs/apk/debug/app-debug.apk` olur; yayındaki uygulamanın yanına ayrı yüklenir.

Pencere ve kayan yazı [haze-prompter](../haze-prompter) klasöründe, metinler ve ekranlar [app](../app) klasöründedir. Pencereyi
kendi uygulamanızda kullanmak için `haze-prompter` klasörünü projenize kopyalayın; nasıl çağrıldığını `Prompter.java` gösterir.

## Katılmak

Bir değişikliğin nasıl girdiğini [CONTRIBUTING.md](../CONTRIBUTING.md), güvenlik sorununun nasıl bildirileceğini
[SECURITY.md](../SECURITY.md), nelerin değiştiğini [CHANGELOG.md](../CHANGELOG.md) anlatır.
[Apache License 2.0](../LICENSE) ile lisanslıdır.

Diğer projeler ve videolar: [yarimbyte](https://github.com/yarimbyte) · [YouTube](https://www.youtube.com/@yarimbyte) · [Instagram](https://www.instagram.com/yarimbyte)
