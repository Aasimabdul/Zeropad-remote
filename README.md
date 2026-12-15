# ZeroPad Remote

**Your phone becomes a touch gamepad for your PC.** ZeroPad Remote is the **Android controller app**: use its on-screen sticks, D-pad and buttons to send gamepad input to the ZeroPad receiver running on your Windows PC.

> **Two apps, one setup:** install **ZeroPad on your Windows PC** and **ZeroPad Remote on your Android phone**. The phone app needs the PC receiver; installing only this APK is not enough.

## Download the matching apps

| Device | App | Download |
|---|---|---|
| Android phone | **ZeroPad Remote** — touch gamepad | [Download latest Android APK](https://github.com/Aasimabdul/Zeropad-remote/releases/latest) |
| Windows PC | **ZeroPad** — receives input and connects it to supported games | [Download Windows installer or portable ZIP](https://github.com/Aasimabdul/Zeropad/releases/latest) |

## Set it up
1. On your Windows PC, download, install and open [ZeroPad](https://github.com/Aasimabdul/Zeropad/releases/latest). It displays the PC address and a six-digit pairing PIN.
2. On your Android phone, download and install the [ZeroPad Remote APK](https://github.com/Aasimabdul/Zeropad-remote/releases/latest).
3. Connect the phone and PC to the same trusted private Wi-Fi network.
4. Open ZeroPad Remote. For quick pairing, choose **Pair QR** in the Windows receiver and tap **Scan QR** in the Android app; alternatively, enter the PC address and six-digit PIN manually. Tap **Open controller**.
5. Hold your phone in landscape and use the dual sticks, D-pad, ABXY, shoulder/trigger buttons, Start and Select.

### Use a USB cable instead
Enable USB debugging on Android, connect the phone to the PC, install Android platform-tools on Windows and run this command on the PC:
```bash
adb reverse tcp:26761 tcp:26761
```
Then select **USB** in ZeroPad Remote. This uses ADB forwarding; it is not native USB HID.

## What it includes
- Landscape touch controller layout.
- Two analog sticks, D-pad, ABXY, shoulders, triggers, Start and Select.
- Wi-Fi input transport and USB-over-ADB option.
- Pairing using the receiver's six-digit PIN and HMAC-SHA256 authenticated packets.
- Unit tests for joystick maths and shared protocol test vectors.

## Important notes
- **This app is the Android remote only.** For the Windows receiver, driver notes and PC setup, visit the [ZeroPad Windows repository](https://github.com/Aasimabdul/Zeropad).
- Packets are authenticated but **not encrypted**. Use a trusted private network and never expose UDP port 26760 to the public internet.
- Trigger controls currently work as on/off buttons, not analog pressure.
- QR pairing is supported: scan the pairing QR displayed by the Windows receiver, or enter the address and PIN manually.
- Automated build/unit tests do not prove compatibility with every phone or game. Real-device and real-game testing is still needed.

## Release verification
- Published APK releases include a `SHA256SUMS.txt` file so downloads can be checked for corruption.
- The release workflow runs on version tags or manual dispatch, not ordinary pushes to `main`.
- Verify the APK version and signing certificate before installing an update. If a release note says the APK uses a one-off signing key, it will not update an APK signed with a different key.

## Source and build
- Android application ID: `com.simbuild.zeropadremote`
- Kotlin + Jetpack Compose source; source namespace: `com.simbuild.zeropad`
- `protocol/` mirrors the receiver protocol and test vectors from [ZeroPad](https://github.com/Aasimabdul/Zeropad).

Requires JDK 17 and Android SDK platform 35:
```bash
gradle -p android assembleDebug
gradle -p android testDebugUnitTest
```
When the wire protocol changes in the receiver repository, copy `protocol/README.md` and `protocol/test-vectors.json` here. `SharedVectorsTest` checks that both apps agree on the protocol.

## License
GPL-3.0. See [LICENSE](LICENSE) and [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).
