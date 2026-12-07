# Tich hop Supabase Android

## Cau hinh tren may

Giu nguyen sdk.dir trong local.properties va them:

```properties
SUPABASE_URL=https://sntggtcamkdimnnbtxpq.supabase.co
SUPABASE_PUBLISHABLE_KEY=sb_publishable_DIEN_KHOA_CUA_BAN
```

Khong dat dau nhay quanh gia tri. local.properties da duoc .gitignore loai tru.
Chi dung Publishable Key, khong dung secret/service_role. BuildConfig duoc dong goi
trong APK; Publishable Key la cong khai. Bao ve du lieu bang Supabase Auth va RLS.
Khong dua APK/log build/cache chua cau hinh len Git.

## Phien ban

AGP 9.4.1 tich hop Kotlin Gradle Plugin 2.2.10; Gradle Wrapper 9.6.0.
Serialization compiler plugin 2.2.10; runtime 1.9.0.
Supabase BOM 3.2.6; Ktor OkHttp 3.3.1; desugar_jdk_libs 2.1.5.
Giu minSdk 24, compile/targetSdk 37, Java source/target 11.
Kotlin hien trong gradlew --version la Kotlin cua Gradle, khong phai compiler app.

## Su dung

Trong coroutine, truy cap client dung chung:

```kotlin
val supabase = com.ute.foodgo.common.SupabaseClient.client
```

Client cai Auth va Postgrest, chi khoi tao khi duoc goi. Thieu cau hinh se bao loi
ro rang khi truy cap client, khong lam crash man hinh chua su dung Supabase.
Khong co Realtime, Storage, thay doi UI, schema hay RLS trong tich hop nay.

## Xac minh

Trong Android Studio chon Sync Project with Gradle Files sau khi dien key.
Tu PowerShell tai thu muc project:

```powershell
.\gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest
```

Mo emulator Pixel 6, cho ADB nhan thiet bi, sau do chay:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=com.ute.foodgo.common.KiemTraKetNoiSupabase'
```

Bai test khoi tao SDK, dung Ktor OkHttp gui GET /auth/v1/settings voi header apikey,
kiem tra HTTP 200 va giai ma cau hinh providers bang Kotlin Serialization.
Khong dang nhap/dang ky, khong doc bang, khong sua du lieu hoac RLS.
Test duoc SKIPPED neu URL/key trong; SKIPPED khong phai ket noi thanh cong.
HTTP 401/403 can kiem tra key; loi DNS/TLS/timeout can kiem tra mang va trang thai project.
Test nay xac minh Auth endpoint va key, khong chung minh quyen truy cap PostgREST/RLS.
De xac minh runtime minSdk, chay them tren emulator API 24; Pixel 6 API moi khong
thay the duoc kiem tra API 24.

## Tai lieu

- https://supabase.com/docs/reference/kotlin/installing
- https://developer.android.com/build/migrate-to-built-in-kotlin
- https://developer.android.com/studio/write/java8-support
- https://github.com/supabase/supabase-kt/blob/3.2.6/gradle/libs.versions.toml

## Ket qua trong phien tich hop 2026-11-19

- Gradle Wrapper --version va buildEnvironment: thanh cong.
- :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest: BUILD SUCCESSFUL.
- :app:build :app:assembleDebugAndroidTest: BUILD SUCCESSFUL (debug, release va lint).
- Unit test hien co: 1 passed, 0 failures/errors.
- Lint: 0 errors, 7 warnings (5 nhac cap nhat phien ban va 2 mau chua su dung).
- Sync trong giao dien Android Studio: chua thao tac; cau hinh/dependency qua CLI da thanh cong.
- Ket noi Supabase va instrumentation runtime: CHUA CHAY, key con trong va adb devices khong co thiet bi.
- Runtime API 24: CHUA CHAY; build/desugaring voi minSdk 24 da thanh cong.
