# Puffin AI

Private AI for Android that runs entirely on-device. Puffin AI uses small language models (SLMs) to triage notifications, rewrite text, draft emails, create calendar events, and turn voice notes into summaries, with no account and no cloud. Your content never leaves the phone.

This repository is the app's source code. To **download and install the app**, see the [user guide and releases](https://github.com/kvn3511/puffinai-models).

## How it works

The app picks a model that fits the device, using a two-step check at first launch:

1. **Static pre-filter:** RAM and 64-bit support, with no download.
2. **Timed benchmark:** if the phone passes, the app downloads the larger model, warms it up, and times a short generation. If it's fast enough the phone gets the advanced tier. Otherwise the app deletes the download and uses the lightweight one.

| Tier | Model | Runtime | Features |
|---|---|---|---|
| Lightweight | LFM 2.5 350M | ExecuTorch | Notification triage, language identification |
| Advanced | Gemma 3 1B | MediaPipe LLM Inference | Everything above, plus chat, rewrite/shorten/summarize/grammar, email drafts, calendar events, voice notes |

Voice notes also use a Whisper model through [whisper.cpp](https://github.com/ggml-org/whisper.cpp) for speech-to-text, and the transcript is passed to the Gemma model for summarizing.

Models aren't bundled in the APK. They're downloaded on first use from [GitHub Releases](https://github.com/kvn3511/puffinai-models/releases/tag/v1.0.0), with resumable downloads.

## Architecture

- **UI:** Jetpack Compose, Material 3, MVVM with `StateFlow`
- **DI:** Hilt
- **Storage:** Room (activity log), DataStore (tier, onboarding, settings)
- **Inference:** an `InferenceEngine` interface with two implementations (`ExecuTorchInferenceEngine`, `MediaPipeInferenceEngine`). `InferenceEngineProvider` picks one based on the resolved tier.
- **Entry points:**
  - `NotificationListenerService` for background notification triage
  - A share-sheet activity (`ACTION_SEND`) for acting on text from any app
  - A foreground service so voice-note processing survives the screen turning off
  - Hand-offs to the user's own email and calendar apps (`ACTION_SENDTO`, `CalendarContract`), so nothing is saved or sent without their action

Roughly, the code is organized as:

```
app/src/main/java/com/example/puffinai/
  inference/    engines, model download manager, prompt builder
  tier/         device checks, benchmark, tier resolution and persistence
  features/     notification triage, chat, agent features (email, calendar, voice)
  data/         Room database and settings
  ui/           screens, components, view models, theme
  navigation/   nav graph and onboarding flow
  analytics/    anonymous usage analytics
whisper.cpp/    vendored whisper.cpp, used as a local Gradle module
```

## Building

**Requirements**
- Android Studio (recent version) and a device or emulator on Android 8.0+ (API 26). A real device is strongly recommended, because emulators are very slow for on-device models.
- NDK `25.2.9519653` (the whisper module pins this version). Install it in SDK Manager, under SDK Tools, with "Show Package Details" ticked.

**Steps**
1. Clone the repo and open it in Android Studio.
2. Let Gradle sync finish, then run the `app` configuration.
3. On first launch the app downloads its models, so use Wi-Fi.

The first build compiles whisper.cpp natively, so it takes a while.

## Analytics

The app collects anonymous usage timings (screen time and session length) through PostHog, and users can turn it off in Settings. No message, note, recording, or model output is ever included. The project key isn't included in this repo, so builds you make yourself send nothing.

## Known limitations

- **16 KB page size:** some native libraries (whisper.cpp, ExecuTorch, MediaPipe, and an AndroidX dependency) aren't 16 KB aligned, so Android shows a compatibility warning on newer devices. The app works on current phones. Fixing it needs a newer NDK and updated dependencies.
- **Small-model accuracy:** the models make mistakes, especially with facts, names, and relative dates. The app is designed so that the user reviews anything with real-world effects.
- **Android only**, and updates are manual because the app is distributed outside the Play Store for now.

## What I learned

This was a project to learn edge AI end to end. A few things that shaped it:
- Very small models (270M) were reliable only for narrow classification tasks, which led to the tiered design.
- Device capability can't be guessed from specs alone, so the app times a real generation after warming the model up.
- Native code needs careful lifecycle handling. Several crashes came from closing a model mid-generation or releasing audio buffers while another thread was still reading.
- Streaming text and animations need to be designed together, because index-based animation state breaks when streamed text changes underneath it.

## Contributing

Issues and pull requests are welcome. Please don't add anything that sends user content off the device.

## Credits and licenses

The app's code is released under the [MIT License](LICENSE).

It builds on:
- [MediaPipe LLM Inference](https://ai.google.dev/edge/mediapipe) (Google)
- [ExecuTorch](https://pytorch.org/executorch) (PyTorch)
- [whisper.cpp](https://github.com/ggml-org/whisper.cpp) (MIT)

The language and speech models (Gemma 3, LFM 2.5, Whisper) are **not** covered by this repository's MIT license. Each has its own license from its creators, which applies to the model files the app downloads.
