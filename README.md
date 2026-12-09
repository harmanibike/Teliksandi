# Tata CCTV

A lightweight Android CCTV viewer project intended as a V380 alternative for compatible cameras and recorders.

## Initial scope
- App lock screen (local PIN/password foundation)
- Secure per-camera credential storage (planned; never commit real credentials)
- Camera profiles for RTSP and ONVIF (connection implementation planned)
- Live view and multi-camera layout (planned)

## Build
Open this repository in Android Studio, or run the GitHub Actions workflow to build a debug APK.

## Compatibility
Not every V380-branded camera exposes standard RTSP/ONVIF. Some models require the vendor's proprietary cloud/P2P service and may not be compatible.

## Security
Do not put camera passwords, tokens, private IP details, or signing keys in source control. Credentials must be entered on-device and stored using Android Keystore-backed encryption.
