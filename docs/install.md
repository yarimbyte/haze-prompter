# When a step does not work

[🇹🇷 Türkçe](install.tr.md) · [Back to the README](../README.md)

The names of the settings differ a little from phone to phone. The search box at the top of Settings finds them.

| What you see | What to do |
|---|---|
| Samsung: "Auto Blocker" stops the installation | Settings > Security and privacy > Auto Blocker: turn it off, install, turn it on again |
| Play Protect warns about an unknown app | It has not seen this app before. Choose to install anyway only if the file came from [our releases page](https://github.com/yarimbyte/haze-prompter/releases) |
| "App not installed" while updating | The installed app is not from our releases page, for example one you built yourself. Copy your texts, remove it, install again |
| The switch for **Appear on top** is grey, or Android says "restricted setting" | See below |
| The text is not over the camera | Settings > Apps > Prompter > **Appear on top** is off, or the camera app refuses windows over it; try another one |
| The text disappears after a while | Settings > Apps > Prompter > Battery: choose **Unrestricted** |

## Restricted setting

From Android 15 on, a phone does not let an app from outside a store have this permission until you say so once.

1. Try to turn the switch on first, so that Android shows its message. Close it.
2. Open Settings > Apps > Prompter. In the app itself, **App info** leads to the same page.
3. Tap the three dots at the top right and choose **Allow restricted settings**. The phone may ask for your fingerprint or PIN.
4. Go back and turn on **Appear on top**.

Do this only for apps you trust: the permission lets an app draw over everything on the screen.
