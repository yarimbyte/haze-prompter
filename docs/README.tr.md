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
3. Kamera, üstünde yazınızla açılır. Yazıyı **Tut, taşı** ile merceğin yanına koyun; köşedeki işaretle boyutlandırın.
4. Kamerada kaydı başlatın, sonra yazıya dokunun. 3, 2, 1 sayar ve kaymaya başlar.
5. Durdurmak için yazıya dokunun. Düğmeler geri gelir: hız, yazı boyutu, başa dönme ve kapatmak için ✕.

**Uzun bir çekimden önce ilk videonuzu bir kez izleyin** ve telefonunuzda yazının videoya girmediğini görün.

## Bilmekte yarar var

- **Ekran kaydında yazı görünür.** Videoyu kamera uygulamasıyla çekin.
- **Sizi dinlemez.** Hız sabittir, siz durunca beklemez.
- **Kamera uygulaması üstünde pencere istemeyebilir.** O zaman yazı o uygulama açıkken kaybolur; başka bir kamera uygulaması
  deneyin.
- **Uygulamayı silmek metinleri de siler.** Bulut yedeğinde de yokturlar.
- **Güncelleme kendiliğinden gelmez.** Yeni dosyayı eskisinin üstüne yükleyin; metinler kalır.

## Kendi uygulamanızda

Pencere, başka bir şeye bağlı olmayan bir kütüphanedir. `settings.gradle` dosyasına `ivy` bölümünü ekleyin:

```groovy
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        ivy {
            url 'https://github.com/yarimbyte/haze-prompter/releases/download'
            patternLayout { artifact 'v[revision]/[artifact]-[revision].[ext]' }
            metadataSources { artifact() }
            content { includeModule 'io.github.yarimbyte', 'haze-prompter' }
        }
    }
}
```

Uygulamanızın `build.gradle` dosyasına:

```groovy
dependencies {
    implementation 'io.github.yarimbyte:haze-prompter:0.1.0@aar'
}
```

Sonra ekranda olan bir activity'den:

```java
import io.github.yarimbyte.prompter.Prompter;
import io.github.yarimbyte.prompter.Script;

if (!Prompter.allowed(this)) {
    Prompter.askPermission(this);
} else {
    Prompter.show(this, new Script(text));
    Prompter.openCamera(this);
}
```

[app](../app) bütün bir örnektir. Gereken izinler ve servis kütüphanenin manifestiyle gelir. İçinde tek
kelime olmayan metin `IllegalArgumentException` ile geri çevrilir; `Script.words()` bunu önceden söyler.

## Katılmak

Bir değişikliğin nasıl girdiğini [CONTRIBUTING.md](../CONTRIBUTING.md), güvenlik sorununun nasıl bildirileceğini
[SECURITY.md](../SECURITY.md), nelerin değiştiğini [CHANGELOG.md](../CHANGELOG.md) anlatır.
[Apache License 2.0](../LICENSE) ile lisanslıdır.

Diğer projeler ve videolar: [yarimbyte](https://github.com/yarimbyte) · [YouTube](https://www.youtube.com/@yarimbyte) · [Instagram](https://www.instagram.com/yarimbyte)
