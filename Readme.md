# Gemma 4 Chatbot — Android (Kotlin + Jetpack Compose)

A fully local, private AI chatbot for Android built with **Gemma 4 E2B** and **LiteRT-LM**. No internet required after setup. All inference runs on-device.

## Features

- 100% on-device inference — no cloud, no API keys, fully private
- Automatic backend selection: GPU (OpenCL) → CPU fallback
- Multi-threaded CPU inference using all available cores
- Markdown rendering for model responses
- Loading screen during model initialization
- Error handling with retry support
- Clean Jetpack Compose UI with chat bubbles


## Tech Stack

| Component | Library |
| UI | Jetpack Compose + Material 3 |
| LLM Runtime | LiteRT-LM (`com.google.ai.edge.litertlm`) |
| Concurrency | Kotlin Coroutines |
| Language | Kotlin |
| Min SDK | API 26 (Android 8.0) |



## Project Structure

app/src/main/java/com/example/gemma4chatbot/
├── MainActivity.kt          # Entry point, sets up the screen
├── ChatScreen.kt            # Main composable UI + send logic
├── ChatComponents.kt        # UserMessageBubble + AgentMessageBubble
├── ChatMessage.kt           # Data model for messages
└── Gemma4Manager.kt         # Engine/conversation lifecycle manager




## Requirements

- Android Studio (latest stable)
- Android device or emulator running **API 26+**
- At least **4 GB RAM** on the device/emulator
- ~2.5 GB free storage for the model file
- Model file: `gemma-4-E2B-it.litertlm`



## Setup

### 1. Clone the Repository

bash
git clone https://github.com/yourusername/gemma4chatbot.git
cd gemma4chatbot


### 2. Download the Model

Go to the Hugging Face model page and download the model file:

```
https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm
```

Download: `gemma-4-E2B-it.litertlm` (~2.5 GB)

### 3. Add the Model to the Project

#### Option A — Assets (Local Testing)

1. In Android Studio, right-click `app/src/main` → New → Directory → name it `assets`
2. Copy `gemma-4-E2B-it.litertlm` into `app/src/main/assets/`

> ⚠️ This makes the APK very large. Suitable for local development only.

#### Option B — Push via ADB (Recommended for Development)

With your emulator running or device connected:

```bash
adb shell mkdir -p /data/local/tmp/llm/
adb push gemma-4-E2B-it.litertlm /data/local/tmp/llm/gemma-4-E2B-it.litertlm
```

Verify the push:
```bash
adb shell ls /data/local/tmp/llm/
```

Then update the `modelPath` in `Gemma4Manager.kt`:
```kotlin
private val modelFile = File("/data/local/tmp/llm/gemma-4-E2B-it.litertlm")
```

### 4. Build and Run

Open the project in Android Studio, sync Gradle, then click **Run ▶**.

---

## Dependencies

In `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("com.google.ai.edge.litertlm:litertlm-android:latest.release")
    implementation("io.noties.markwon:core:4.6.2")
}
```

---

## AndroidManifest.xml

The following entries are required for GPU acceleration and heap size:

```xml
<application
    android:largeHeap="true"
    ...>
    <uses-native-library android:name="libvndksupport.so" android:required="false"/>
    <uses-native-library android:name="libOpenCL.so" android:required="false"/>
</application>
```

---

## How It Works

### Backend Selection

`Gemma4Manager` automatically tries backends in order and uses the first one that works:

```
GPU (OpenCL)  →  CPU (multi-threaded)
```

NPU is not included as it requires vendor-specific dispatch libraries and a chip-specific model file.

### Model Lifecycle

```
App opens
    ↓
ChatScreen loads → LaunchedEffect triggers initialize()
    ↓
Model copied from assets to internal storage (first launch only)
    ↓
Engine created with best available backend
    ↓
Conversation created with system prompt
    ↓
UI unlocks → user can chat
```

## Performance

| Backend | Device Type | Approx Speed |
|---|---|---|
| CPU (1 thread) | Any | 10+ min/response |
| CPU (multi-thread) | Any | 1–5 min/response |
| GPU (OpenCL) | Real device | 20–60 sec/response |
| NPU | Snapdragon/MediaTek | 10–30 sec/response |

> First launch is slower due to the model being copied from assets to internal storage and the engine cache being built. Subsequent launches are faster.

---

## Known Issues

| Issue | Cause | Fix |
|---|---|---|
| GPU fails on emulator | No real GPU in emulator | App auto-falls back to CPU |
| `There is not enough space on disk` | Assets folder full during build | Free disk space or use ADB push instead |
| `Failed to create engine` | Not enough RAM | Enable `largeHeap` or increase emulator RAM to 4096 MB |
| Very slow responses | Running on CPU | Use a real device for GPU acceleration |
| `A session already exists` | Conversation created twice | Conversation is created once and reused — do not call `initialize()` multiple times |

---


### Change the Model

Replace `gemma-4-E2B-it.litertlm` with any compatible `.litertlm` model from:
```
https://huggingface.co/litert-community
```

Update the filename in `Gemma4Manager.kt`:
```kotlin
private val modelFile = File(context.filesDir, "your-model.litertlm")
```

---

## References

- [LiteRT-LM Android Guide](https://ai.google.dev/edge/litert-lm/android)
- [LiteRT-LM GitHub](https://github.com/google-ai-edge/LiteRT-LM)
- [Gemma 4 Model Card](https://ai.google.dev/gemma/docs/core/model_card_4)
- [LiteRT-LM Kotlin API (DeepWiki)](https://deepwiki.com/google-ai-edge/LiteRT-LM/4.6-kotlin-and-android-api)
- [Gemma 4 E2B on Hugging Face](https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm)
- [Original Article by Gabi Preda](https://medium.com/@gabi.preda/running-gemma-4-e2b-on-android-a-minimal-kotlin-app-4272609bedc9)

---

## License

This project is for educational and personal use. The Gemma model is subject to the [Gemma Terms of Use](https://ai.google.dev/gemma/terms).
