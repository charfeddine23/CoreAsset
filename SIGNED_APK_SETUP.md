# Building a Signed Release APK (`app-release.apk`)

**Developer:** Charfeddine Ka  
**Application ID:** `com.aistudio.equipvault.ckmnqr`  
**Min SDK:** 24 | **Target SDK:** 36

## 1. Gradle Signing Configuration (`app/build.gradle.kts`)
`app/build.gradle.kts` is pre-configured with a `release` signing config that reads your keystore path and credentials from environment variables (without hardcoding secrets in source control):

```kotlin
signingConfigs {
  create("release") {
    val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
    storeFile = file(keystorePath)
    storePassword = System.getenv("STORE_PASSWORD")
    keyAlias = "upload"
    keyPassword = System.getenv("KEY_PASSWORD")
  }
}
```

## 2. Generate an Upload Keystore (First Time Only)
Run `keytool` in your project root:

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias upload
```

> Keep `my-upload-key.jks` outside version control (already ignored in `.gitignore`).

## 3. Build the Signed Release APK
Export the keystore environment variables and run the release assemble task:

```bash
export KEYSTORE_PATH="$(pwd)/my-upload-key.jks"
export STORE_PASSWORD="your-store-password"
export KEY_PASSWORD="your-key-password"

gradle :app:assembleRelease
```

The signed APK is generated at:
`app/build/outputs/apk/release/app-release.apk`

## 4. Verify the APK Signature
```bash
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
```
