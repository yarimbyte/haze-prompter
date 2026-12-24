# 📜 haze-prompter

[🇹🇷 Türkçe](docs/README.tr.md)

A free teleprompter for Android: your text scrolls over the camera while you record, and is not in the video.

It lies over the camera app your phone already has, so the video keeps the quality, lenses and settings of that app.

## What it does

- The words stand over the picture without a box behind them; a black outline keeps them readable
- The text moves at the speed you set, in words a minute. A tap stops it, another goes on
- You move and resize the text with a finger, next to the lens you look into
- You write, paste or share the text from another app
- No account, no ads, no internet permission. Your texts stay on the phone

## Install

You need Android 8 or newer. It does not work on an iPhone: iOS does not let an app draw over the camera.

1. On your phone, open the [latest release](https://github.com/yarimbyte/haze-prompter/releases/latest) and tap the file that ends in `.apk`.
2. Open the downloaded file. Android asks whether your browser may install apps; allow it and go back.
3. Tap **Install**, then open Prompter.

If something stands in the way, see [When a step does not work](docs/install.md).

## First video

1. Tap **New text**, write or paste what you will say, then tap **Open camera**.
2. The first time, the phone asks for a permission: turn on Prompter under **Appear on top** (on some phones **Display over
   other apps**), and go back.
3. The camera opens with your text over it. Put the text beside the lens with **Hold to move**; pull any
   corner to resize it.
4. Start recording in the camera. The text counts 3, 2, 1 and starts moving; when the recording ends, it stops. **Start** does
   the same without a recording, to rehearse.
5. Tap the text to stop it yourself. The buttons come back: speed, text size, back to the start, and ✕ to close.

**Watch your first video once before a long one**, to see that the text is not in it on your phone.

## Good to know

- **A screen recording does show the text.** Record with the camera app.
- **It does not listen to you.** The speed is fixed; it does not wait when you pause. Android only tells it that a video with
  sound is being recorded.
- **A video without sound does not start the text**, for example slow motion on some phones. Tap **Start** there.
- **A camera app may refuse windows over it.** Then the text goes away while that app is open; try another camera app.
- **Deleting the app deletes the texts.** They are not in the cloud backup either.
- **Updates do not come by themselves.** Install the new file over the old app; the texts stay.

## The code

Java and the Android SDK, no other dependency. To build the app yourself you need a JDK from 17 to 24 and the Android SDK:

```sh
./gradlew :app:assembleDebug
```

The file is `app/build/outputs/apk/debug/app-debug.apk`; it installs beside the released app.

[haze-prompter](haze-prompter) holds the window and the moving text, [app](app) the texts and the screens. To have the window in
your own app, copy the `haze-prompter` folder into your project; `Prompter.java` shows how it is called.

## Taking part

[CONTRIBUTING.md](CONTRIBUTING.md) explains how a change gets in, [SECURITY.md](SECURITY.md) how to report a security
problem, and [CHANGELOG.md](CHANGELOG.md) what changed. Licensed under the [Apache License 2.0](LICENSE).

More projects and videos: [yarimbyte](https://github.com/yarimbyte) · [YouTube](https://www.youtube.com/@yarimbyte) · [Instagram](https://www.instagram.com/yarimbyte)
