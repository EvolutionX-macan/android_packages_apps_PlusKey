# PlusKey

Settings and action runner for the Plus Key on OnePlus 15R | Ace 6T
(macan, macanc), built for EvolutionX.

The Plus Key reports `KEYCODE_ASSIST`. With the framework change below,
every short and long press goes to this app, and it runs the action
chosen for that press.

Based on the PlusKey app by Ren Hiyama, with changes by Jonas Salo
([koaaN/PlusKey](https://github.com/koaaN/PlusKey)).

## Features

- A separate action for a press and for a press and hold: sound mode,
  Do Not Disturb, camera, flashlight, screenshot, Circle to Search,
  assistant, media play/pause, screen recorder, translate, open an app,
  or nothing.
- A carousel you can swipe or tap, with the chosen action shown in a
  glowing ring. Works in portrait and landscape.
- Options sheet:
  - Camera shutter: while a camera is open, the key takes a photo.
  - Press with the screen off: wake the screen, run its action, or do
    nothing. Press and hold always runs its action and leaves the screen
    off.
- Camera and Open app let you pick the app. Open app asks you to unlock
  first when the phone is locked.
- Haptics use predefined effects, so they follow the device's tuned
  vibrations.

## Adding it to a build

Clone the app into your source tree:

```sh
git clone https://github.com/EvolutionX-macan/android_packages_apps_PlusKey -b 17 packages/apps/PlusKey
```

Add it to your device makefile:

```make
PRODUCT_PACKAGES += \
    PlusKey
```

The app is a platform-signed privileged app in `/system_ext` that runs as
the system user. It builds against the LineageOS SDK
(`org.lineageos.platform.internal`).

## Required ROM changes

The app alone doesn't receive the key. Your ROM also needs the changes
below. The links point to the patches used by EvolutionX-macan, which you
can use as a reference or apply directly.

| Change | Why | Reference |
|--------|-----|-----------|
| Hand assist key presses to PlusKey (`frameworks/base`) | Required. Sends short and long presses to the app, and lets it wake the screen itself. Without it the key keeps the normal LineageOS assist key behaviour. | [0014-base-Hand-assist-key-presses-to-PlusKey.patch](https://github.com/EvolutionX-macan/vendor_patches/blob/lineage-24.0/patches/frameworks_base/0014-base-Hand-assist-key-presses-to-PlusKey.patch) |
| `ASSIST_CAMERA_SHUTTER` setting (`lineage-sdk`) | Required to build: the app reads and writes this setting. | [0002-sdk-Add-assist-key-camera-shutter-toggle-3.patch](https://github.com/EvolutionX-macan/vendor_patches/blob/lineage-24.0/patches/lineage-sdk/0002-sdk-Add-assist-key-camera-shutter-toggle-3.patch) |
| Camera shutter key handling (`frameworks/base`) | For the camera shutter option. | [0013-base-Add-assist-key-camera-shutter-toggle-1.patch](https://github.com/EvolutionX-macan/vendor_patches/blob/lineage-24.0/patches/frameworks_base/0013-base-Add-assist-key-camera-shutter-toggle-1.patch) |
| Let system callers start Circle to Search (`frameworks/base`) | For the Circle to Search action. | [0012-base-Let-system-callers-start-Circle-to-Search.patch](https://github.com/EvolutionX-macan/vendor_patches/blob/lineage-24.0/patches/frameworks_base/0012-base-Let-system-callers-start-Circle-to-Search.patch) |
| A Settings entry | The app has no launcher icon. Add an entry that opens `com.oplus.pluskey/.ui.PlusKeyActivity` (intent action `com.oplus.pluskey.SETTINGS`). | [0001-Settings-Add-Plus-Key-to-the-homepage.patch](https://github.com/EvolutionX-macan/vendor_patches/blob/lineage-24.0/patches/packages_apps_Settings/0001-Settings-Add-Plus-Key-to-the-homepage.patch) |
| Hide the old assist key options (device overlay) | Optional. Leave the assistant bit (8) out of `config_deviceHardwareKeys` so Settings > Buttons doesn't show options PlusKey replaces. Keep it in `config_deviceHardwareWakeKeys`. | [sm8850-common overlay](https://github.com/EvolutionX-macan/android_device_oneplus_sm8850-common/blob/lineage-24.0/overlay-lineage/lineage-sdk/lineage/res/res/values/config.xml) |

## Settings

The app stores its choices in `Settings.System`:

| Key | Meaning |
|-----|---------|
| `pluskey_short_action` | action for a press |
| `pluskey_action` | action for a press and hold |
| `pluskey_open_app_pkg` | app for Open app |
| `pluskey_short_screen_on_only` | with the screen off, a press does nothing |
| `assist_wake_screen` (LineageSettings) | with the screen off, a press wakes the screen |
| `assist_camera_shutter` (LineageSettings) | camera shutter |

## Testing

```sh
adb shell input keyevent KEYCODE_ASSIST
adb shell input keyevent --longpress KEYCODE_ASSIST
adb logcat -s PlusKey
```
