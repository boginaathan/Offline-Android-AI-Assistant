# 🤖 Gemma AI — Fully Offline Android App

Runs Google's **Gemma 2B** language model entirely on your Android device.
No internet. No API key. No data ever leaves your phone.

---

## ✅ Features
| Screen | What it does |
|--------|-------------|
| 💬 Chat | Multi-turn conversation with token streaming |
| ✍️ Write | Generate emails, blogs, stories, essays, poems, captions |
| 🎓 Study | Explain, summarize, quiz, mind-map, flashcards, homework help |
| 📔 Journal | Mood tracker + AI wellness insight + summarize |

---

## 🚀 Setup (One Time Only)

### Step 1 — Download the Gemma model
1. Go to: https://www.kaggle.com/models/google/gemma/tfLite/gemma-2b-it-cpu-int4
2. Sign in (free Kaggle account)
3. Accept the Google license agreement
4. Download: **gemma-2b-it-cpu-int4.bin** (~1.3 GB)

### Step 2 — Add model to project
Place the downloaded file here:
```
app/src/main/assets/gemma-2b-it-cpu-int4.bin
```

### Step 3 — Build & Run
```bash
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## 📱 Device Requirements
- Android 8.0+ (API 26+)
- ~2 GB free RAM
- ~1.5 GB free storage
- First model load: ~10–15 seconds

---

## 🏗️ Architecture
```
MediaPipe LLM Inference API
        ↓
GemmaAIService.kt  (singleton, manages LlmInference lifecycle)
        ↓
ChatScreen / WriteScreen / StudyScreen / JournalScreen
```

## 📦 Key Dependencies
```gradle
implementation "com.google.mediapipe:tasks-genai:0.10.14"
implementation "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3"
```

---

## 💡 Troubleshooting

| Problem | Fix |
|---------|-----|
| "Model file not found" | Make sure `gemma-2b-it-cpu-int4.bin` is in `assets/` and rebuild |
| App crashes on load | Enable `android:largeHeap="true"` (already set in Manifest) |
| Very slow responses | Normal for on-device AI — first response ~5–15s |
| Out of memory | Close other apps; model needs ~2GB RAM |
