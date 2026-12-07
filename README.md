# QRVANTA Android project

This is an Android Studio project wrapping the supplied UPI QR Generator specification in a native Android WebView.

## Included
- UPI ID and INR amount validation
- Local browser QR rendering using QRCode.js CDN
- QR PNG download
- Share UPI payment URI through Android share sheet
- Red/white responsive interface and payment-safety notice

## Build
Open this folder in Android Studio, allow Gradle sync, then:
- APK: Build > Build Bundle(s) / APK(s) > Build APK(s)
- Play Store AAB: Build > Generate Signed Bundle / APK > Android App Bundle

Application ID: `com.qrvanta.app`
Version: `1.0.0` (versionCode 1)

## Important
The QR library is loaded from a CDN, so the first QR generation requires an internet connection. The app does not process payments or verify payment success.

A Play Store upload requires a signed release AAB. Create and securely back up your own upload keystore in Android Studio. Never share the keystore or passwords publicly.
