# Contributing to ZeroPad Remote

Keep changes focused, lightweight and testable. The wire protocol is owned by the receiver repository (zeropad); propose protocol changes there first, then update `protocol/` here.

Do not commit signing keys, pairing PINs, personal network addresses or sensitive logs. Do not claim support for a phone or Android version unless it was tested on that hardware.

Validation: `gradle -p android testDebugUnitTest` and `gradle -p android assembleDebug`. Hardware claims need real-device evidence; a green CI build is compile and test evidence only.

Pull requests should state purpose, implementation details, tests actually run, limitations and user-visible changes.
