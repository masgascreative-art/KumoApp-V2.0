# Aplikasi Android Kumopoi (WebView)

## Cara membuat APK
1. Install Android Studio (gratis): https://developer.android.com/studio
2. Buka Android Studio → File → Open → pilih folder `KumopoiApp`.
3. Tunggu proses "Gradle sync" selesai (butuh internet, pertama kali agak lama).
   Kalau diminta, klik "Use Gradle wrapper" / biarkan Android Studio membuatnya.
4. Menu Build → Build App Bundle(s) / APK(s) → Build APK(s).
5. File APK ada di `app/build/outputs/apk/debug/app-debug.apk` → kirim ke HP dan install.

## Untuk upload ke Play Store
Build → Generate Signed App Bundle → buat keystore (SIMPAN baik-baik, jangan hilang) → hasilnya file .aab untuk diunggah ke Google Play Console.

## Mengganti hal-hal penting
- Alamat web: `app/src/main/res/values/strings.xml` → `start_url`
- Nama aplikasi: `app_name` di file yang sama
- Icon: klik kanan folder `res` → New → Image Asset
- ID aplikasi (harus unik di Play Store): `applicationId` di `app/build.gradle.kts`

## Pemblokir iklan
- Daftar domain iklan ada di `AdBlocker.kt` (AD_HOSTS). Kalau masih ada iklan lolos,
  tambahkan domain-nya ke daftar itu lalu build ulang.
- Popup, tab baru otomatis, dan redirect tanpa diklik sudah diblokir.
