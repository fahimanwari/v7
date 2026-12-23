# Fahim Assistant V8 — Modular Android Assistant

Version 8.0 source release. This repository contains a native Kotlin/Jetpack Compose Android app, a modular Android codebase, and a separate FastAPI gateway.

## Project structure

- `android/` — native Android app and modules (`:app`, `:core:domain`, `:core:data`, `:core:platform`).
- `backend/` — FastAPI gateway that calls the xAI API using a server-side `XAI_API_KEY`.
- `docs/` — security, wake-word and test notes.
- `scripts/build-android.sh` — reproducible Android build script.
- `codemagic.yaml` — Codemagic workflow for tests and Debug APK generation.

## Build APK online with Codemagic

1. Push this repository to GitHub.
2. Add the GitHub repository to Codemagic.
3. Keep `codemagic.yaml` at the repository root and select the `fahim-assistant-android-debug` workflow.
4. Start a build. The workflow uses JDK 17 and the official Gradle 8.9 binary distribution, verifies its SHA-256 checksum, runs Android unit tests, and builds the Debug APK.
5. Download the APK from the build Artifacts. Expected output: `android/app/build/outputs/apk/debug/app-debug.apk`.

The personal Codemagic free plan currently includes 250 minutes/month on macOS M2 machines. Linux and Windows builds are billed separately; this workflow deliberately uses `mac_mini_m2` to use the personal free allowance. Check current billing terms before enabling paid billing.

## Build locally

Requirements: JDK 17+, Android SDK (platform/build tools for API 35), `curl`, `unzip`, and network access to the official Gradle distribution host. Set `ANDROID_SDK_ROOT` (or `ANDROID_HOME`) to the SDK directory, then run:

```bash
./scripts/build-android.sh
```

The script downloads Gradle 8.9 into the user's Gradle cache, verifies the published SHA-256 checksum, writes the local `android/local.properties`, runs `:app:testDebugUnitTest` and `:app:assembleDebug`, and prints the APK path. `local.properties` is ignored by Git.

## Connect the Android app to the backend

The app has a Backend URL field. Enter the base URL and press Save. The app appends `/v1/chat`.

- Android Emulator: `http://10.0.2.2:8000` (Debug builds only).
- Physical phone on the same LAN: use the computer/server LAN address, e.g. `http://192.168.x.x:8000` (Debug builds only; ensure firewall/network access).
- Production: use an HTTPS URL. Release builds do not enable cleartext HTTP.

The backend must be reachable from the phone. Do not put `XAI_API_KEY` in the Android app.

## Run backend

```bash
cd backend
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
export XAI_API_KEY="YOUR_SERVER_SIDE_KEY"
export XAI_MODEL="YOUR_AVAILABLE_XAI_MODEL"
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

The backend sample does not yet implement end-user authentication, per-user rate limits, or production abuse controls. Put it behind HTTPS and add authentication/rate limiting before exposing it publicly.

## Implemented behavior and limitations

- Room stores conversation turns locally. This is chat history, not an unlimited semantic memory system.
- The intent engine recognizes a small fixed set of Dari/English commands. It is not a general on-device language model.
- The Android command executor currently supports opening recognized apps and Android settings. Calls, messages, deletion and payment automation are not implemented; payment is blocked.
- The wake-word service currently captures microphone audio in a foreground service, but the sherpa-onnx KWS engine, model assets, and a verified Dari wake-word model are not included. Wake-word detection is therefore **not functional in this source release** until the documented model/runtime integration and device tests are completed.
- The Debug APK is intended for installation/testing. A signed Release APK requires a separately configured signing keystore.

## Tests and verification status

The Codemagic workflow runs Android unit tests before assembling the Debug APK. Backend tests can be run with `cd backend && pytest`. The source archive itself has not been built on a physical Android device in this environment; successful cloud build and device behavior must be confirmed by the actual Codemagic run and phone test.
