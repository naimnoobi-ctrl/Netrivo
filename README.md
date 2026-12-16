# NetriVo – WiFi Speed Test

A native Android internet/network analyzer with a premium dark interface and custom NetriVo launcher logo.

## Features
- Detects WiFi, mobile data, Ethernet and offline state.
- Retrieves the public IP address (shown as public IP; ISP ownership is not independently verified).
- Measures download and upload throughput using Cloudflare's public speed-test endpoints.
- Measures a basic HTTPS response time to Google's connectivity endpoint.
- Provides separate reachability checks for Google, YouTube, TikTok, Instagram, Facebook, Browser, Free Fire, Google Drive and Telegram.

## Important measurement notes
- The app-specific cards check whether each service host responds and show HTTPS response time. They do **not** claim to measure that service's own download/upload speed.
- Most services do not expose public, comparable upload/download test endpoints. The main speed test is a general connection test, not a per-app test.
- Results vary with server load, routing, device, carrier and WiFi conditions. The displayed response time is not identical to ICMP ping.
- Android restricts access to some WiFi details such as SSID unless additional permissions and runtime conditions are met. This starter app therefore labels SSID as restricted rather than inventing it.

## Build in Android Studio
1. Install Android Studio (current stable version).
2. Choose **Open** and select this project folder.
3. Allow Gradle sync to finish.
4. Connect an Android phone with USB debugging enabled, or create an emulator.
5. Press **Run**.
6. To create an APK: **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## GitHub
Create a new GitHub repository, then upload the project contents (the `app` folder, Gradle files and README). Do not upload `.gradle/`, `build/`, or local SDK files.

## Technical
- Kotlin
- Android Gradle Plugin 8.7.3
- Kotlin Android plugin 2.0.21
- compileSdk 35 / minSdk 23
- No third-party runtime libraries
