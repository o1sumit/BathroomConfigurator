# Android Unity embed (azesmway) — plan

## Goal

Embed `@azesmway/react-native-unity` in this RN 0.87 app for Android, and prove RN ↔ Unity messaging on the running emulator.

## Constraint

Unity Editor is not installed here, so a real `unityLibrary` export cannot be produced. Use a local Android stub at `unity/builds/android` that implements `com.unity3d.player.UnityPlayer` so the plugin can mount and exchange messages. Replace that folder with a Unity-as-a-Library export when Unity is available.

## Checklist

- [x] Write this plan
- [x] Install `@azesmway/react-native-unity`
- [x] Wire Android Gradle (`settings.gradle`, `build.gradle`, `gradle.properties`, strings)
- [x] Add stub `unityLibrary` (UnityPlayer + message bridge)
- [x] Add try-out screen in `App.tsx` (view + ping + last message)
- [x] Mock native view for Jest; tests pass
- [x] `run-android` on emulator-5554 and verify two-way messages
- [x] Review notes

## Review

Installed `@azesmway/react-native-unity@1.1.1` and wired it for Android on RN 0.87 (new architecture, Gradle 9).

Gradle 9 rejects `jcenter()` in the plugin's `android/build.gradle`. That is patched via `patches/@azesmway+react-native-unity+1.1.1.patch` and `postinstall: patch-package`.

Unity Editor is not on this machine, so `unity/builds/android` is a Java stub player that implements the plugin's `UnityPlayer` API. It is not a real Unity scene. Replace that folder with a Unity-as-a-Library export when Unity is available; copy `unity/Assets/Scripts` into the Unity project first.

Verified on `emulator-5554` (Pixel_8_API_35):

- App launches with `UnityView` filling the screen
- Auto ping: RN → Unity `hello-from-rn:<timestamp>`
- Echo: Unity → RN `unity-received:hello-from-rn:<timestamp>`
- Jest: `App.test.tsx` passes with a UnityView mock
