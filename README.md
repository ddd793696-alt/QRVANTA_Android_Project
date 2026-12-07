# QRVANTA

QRVANTA creates UPI payment QR images. It does not process or verify payments.

- Package: `com.qrvanta.app`
- Version: `1.0.0`
- App launcher icon and launch splash branding
- QR image saving to Pictures/QRVANTA on Android 10+ using MediaStore (no broad storage permission)
- Share QR image using Android share sheet
- Android build workflow: `.github/workflows/android-build.yml`

The QR library is loaded from a CDN, so an internet connection is needed when generating QR codes.
