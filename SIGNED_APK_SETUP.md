# Building & Auto-Releasing Signed APKs (`CoreAsset-v[versionName].apk`)

**App Name:** CoreAsset  
**Developer:** Charfeddine Ka  
**Application ID:** `com.aistudio.equipvault.ckmnqr`  
**Min SDK:** 24 | **Target SDK:** 36

---

## 1. Permanent Release Keystore (Required for Direct In-Place Updates)
To ensure every APK update installs directly over an existing version without uninstalling first, Android requires:
1. A **strictly increasing `versionCode`** (managed automatically in `version.properties`).
2. The **exact same signing certificate (`.jks`)** with alias `upload` on every build.

Generate your permanent keystore once on your machine:

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias upload
```

> Keep a secure backup of `my-upload-key.jks`. Both `*.jks` and `*.keystore` are excluded from Git in `.gitignore`.

---

## 2. Automated GitHub Releases (`.github/workflows/android-release.yml`)
Every push or merge to `main` automatically:
1. Sets up Temurin JDK 17 and Gradle caching.
2. Decodes `KEYSTORE_BASE64` into `${{ github.workspace }}/my-upload-key.jks`.
3. Increments `VERSION_CODE` and `VERSION_PATCH` in `version.properties`, prevents tag collisions, and commits the version bump with `[skip ci]`.
4. Runs `./gradlew assembleRelease` using `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD`.
5. Renames the signed APK to `CoreAsset-v[versionName].apk`.
6. Removes previous releases/tags and completed workflow runs, then publishes the new release via `softprops/action-gh-release@v2`.

### Required GitHub Repository Secrets
In your GitHub repository go to **Settings -> Secrets and variables -> Actions** and add:

- **`KEYSTORE_BASE64`**: Base64-encoded contents of your `my-upload-key.jks` file (created with `-alias upload`):
  ```bash
  base64 -w 0 my-upload-key.jks   # Linux
  base64 -i my-upload-key.jks     # macOS
  ```
- **`STORE_PASSWORD`**: Keystore password.
- **`KEY_PASSWORD`**: Key password for alias `upload`.

---

## 3. Building a Signed Release APK Locally
```bash
export KEYSTORE_PATH="$(pwd)/my-upload-key.jks"
export STORE_PASSWORD="your-store-password"
export KEY_PASSWORD="your-key-password"

gradle :app:assembleRelease
```

Output path: `app/build/outputs/apk/release/app-release.apk`
