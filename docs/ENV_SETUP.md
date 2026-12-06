# Derleme ortamı kurulumu (geçici bulut oturumu için)
1. `curl -fLo clt.zip https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip`; `unzip` → `/opt/android-sdk/cmdline-tools/latest`.
2. `yes | sdkmanager --licenses`; `sdkmanager platform-tools "platforms;android-36" "build-tools;36.0.0"`.
3. `local.properties`: `sdk.dir=/opt/android-sdk` (Git'e girmez). Gradle 8.14.3 wrapper repoda.

## İmza anahtarı (güncelleme olarak kurulabilmesi için ZORUNLU)
- Telefondaki uygulama `facefirst-test-imza.keystore` (alias androiddebugkey, şifre android) ile imzalı; sertifika SHA-256: d005cbbce6fa8f542031e4989915caa277fd190061faa4ae3574d27229d6ca52 (2026-12-06; eski e137f447… anahtarı artık kullanılmıyor).
- Oturum başında kullanıcıdan dosyayı iste, `~/.android/debug.keystore` olarak koy, `apksigner verify --print-certs` ile SHA-256'yı doğrula. Git'e ASLA ekleme.
- Dosya yoksa derleme yeni anahtar üretir → APK üstüne kurulmaz.
- Kullanılabilir sürüm (release): `ANDROID_HOME=/opt/android-sdk ./gradlew assembleRelease` → app/build/outputs/apk/release/app-release.apk (anahtar ~/.android/debug.keystore varsa onunla imzalanır; minify açık, proguard-rules.pro).
