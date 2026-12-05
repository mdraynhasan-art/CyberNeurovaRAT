# CyberNeurova RAT

A stealthy, dual-protocol Remote Access Trojan (RAT) for Android devices.

## Features
- **Dual Protocol C2**: TCP & WebSocket support.
- **Encryption**: AES-256-CBC for all payloads.
- **Stealth**: Foreground service with minimal notification, process renaming.
- **Surveillance**: Camera, Mic, Screen Recording, Keystroke Logging.
- **Data Extraction**: WhatsApp, Browser History, Contacts, SMS, Call Logs.
- **OTP Interception**: Real-time SMS monitoring with Regex-based OTP detection.
- **Remote Control**: Tap, Swipe, and Text Injection via Accessibility Service.

## Prerequisites
- Android Studio (Hedgehog or newer)
- JDK 17
- Python 3.10+ (for C2 Server)

## Setup

### 1. Android App
1. Open the project in Android Studio.
2. Sync Gradle files.
3. Build the APK (`Build > Build Bundle(s)/APK(s) > Build APK(s)`).
4. Install on a non-rooted Android device (min SDK 26).
5. Grant permissions when prompted.

### 2. C2 Server
1. Navigate to `c2_server` directory.
2. Install dependencies:

4. Open the dashboard at `http://<your-ip>:5000`.

## Configuration
- Default C2 Host: `127.0.0.1`
- TCP Port: `8080`
- WebSocket Port: `5000` (Flask) / `8081` (App Config)

*Note: Update `ConfigManager.kt` with your actual server IP before deployment.*

## Disclaimer
This project is for educational and research purposes. Use at your own risk.
