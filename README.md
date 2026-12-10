# ZeroPad Remote

**ZeroPad Remote** is the Android app that turns your phone into an Xbox 360 style game controller for a PC. It sends touch input over your private Wi-Fi (or a USB cable through ADB) to the **ZeroPad receiver** running on Windows or Linux, which is in the separate repository [zeropad](https://github.com/Aasimabdul/zeropad).

> **Status: v0.2.0 development build.** Landscape touch controller with two sticks, D-pad, ABXY, shoulders, triggers and Start/Select. The joystick maths and the protocol are covered by unit tests. It has **not** yet been tried on a wide range of phones or with real games; please report what you see. Triggers are on/off, not analog. QR pairing is not done.

## Use it

1. On the PC, install and start the receiver from [zeropad Releases](https://github.com/Aasimabdul/zeropad/releases). It shows a PC address and a six-digit PIN.
2. Install the APK from [Releases](../../releases) on the phone.
3. Type the PC address and PIN, tap *Open controller*. Phone and PC must be on the same private Wi-Fi.

USB mode: enable USB debugging, connect the cable, run `adb reverse tcp:26761 tcp:26761` on the PC, and choose USB in the app.

## Layout

- `android/` Kotlin + Jetpack Compose app (`com.simbuild.zeropadremote`; source namespace `com.simbuild.zeropad`)
- `protocol/` copy of the wire protocol and `test-vectors.json` from the receiver repository
- `assets/` icon sources
- `.github/workflows/` Android CI and release

## Keeping the two repositories in step

The wire protocol is defined in the receiver repository (`zeropad/protocol`). When it changes there, copy `protocol/README.md` and `protocol/test-vectors.json` here. `SharedVectorsTest` signs the same vectors the receiver tests accept, so a drift shows up as a failing test in either repository.

## Build

Needs JDK 17 and Android SDK platform 35:

```bash
gradle -p android assembleDebug
gradle -p android testDebugUnitTest
```

## Security

The app sends HMAC-SHA256 authenticated packets keyed from the PIN. Packets are **not encrypted**: use a trusted private network and never expose UDP port 26760 to the internet.

## License

GPL-3.0. See [LICENSE](LICENSE) and [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).
