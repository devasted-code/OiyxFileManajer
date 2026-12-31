# Oiyx File Manager

**Oiyx File Manager** — Android File Manager + Terminal (inspired by Termux)

Tema: **Kuning & Putih** | Dibina dengan **Kotlin**

![Logo](app/src/main/res/drawable/logo_dark.png)

## Ciri-ciri

### 📁 File Manager
- Browse semua folder (perlu permission storage)
- Buat folder baru
- Rename & Delete fail/folder
- Lihat properties fail
- Pull-to-refresh
- Icon berbeza mengikut jenis fail

### 💻 Terminal
- Shell ringkas (cd, ls, pwd, cat, mkdir, rm, echo, dll)
- Prompt kuning `oiyx:~$`
- Support beberapa system command
- Clear terminal
- Dark theme + green text (macam classic terminal)

## Tema Warna
- Primary: `#FFD700` (Gold/Yellow)
- Background: Dark `#121212`
- Terminal text: Green `#00FF00`
- Accent: Yellow & White

## Build dengan GitHub Actions

1. Push project ini ke GitHub repository
2. GitHub Actions akan automatik build **Debug APK**
3. Download APK dari tab **Actions** → Artifacts

Atau trigger manual:
- Pergi ke **Actions** tab
- Pilih workflow **Build Oiyx File Manager APK**
- Click **Run workflow**

## Build Local

```bash
# Clone
git clone <your-repo>
cd OiyxFileManager

# Build debug APK
./gradlew assembleDebug

# APK location:
# app/build/outputs/apk/debug/app-debug.apk
```

## Permission

App memerlukan **All Files Access** (Android 11+) atau Storage permission untuk berfungsi penuh.

## Struktur Project

```
OiyxFileManager/
├── app/
│   ├── src/main/
│   │   ├── java/com/oiyx/filemanager/
│   │   │   ├── MainActivity.kt
│   │   │   ├── ui/
│   │   │   │   ├── FilesFragment.kt
│   │   │   │   └── TerminalFragment.kt
│   │   │   ├── adapter/FileAdapter.kt
│   │   │   └── model/FileItem.kt
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   ├── values/ (colors, themes, strings)
│   │   │   └── drawable/ (logo)
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── .github/workflows/build.yml
└── README.md
```

## Nota

- Terminal **bukan** full Linux environment macam Termux (tiada package manager, tiada proot).
- Ia adalah lightweight terminal yang boleh run basic shell commands + file operations.
- Untuk full Termux experience, install Termux dari F-Droid.

---

**Oiyx** ✨ Made with ❤️
