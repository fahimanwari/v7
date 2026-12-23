# Offline Wake Word — sherpa-onnx integration (V8 status)

The service source captures Android `AudioRecord` at 16 kHz mono PCM in a microphone foreground service. It does not yet load sherpa-onnx or detect a keyword. Add the sherpa-onnx Android runtime/native libraries and connect `KeywordSpotter` to the audio frame loop before describing wake-word detection as implemented.

The official sherpa-onnx KWS Android sample demonstrates:
- `KeywordSpotter` / `KeywordSpotterConfig`
- `OnlineStream`
- `createStream(keywords)`
- `acceptWaveform(floatArray, sampleRate)`
- `isReady`, `decode`, `getResult(stream).keyword`, and `reset`

Official references:
- https://k2-fsa.github.io/sherpa/onnx/kws/index.html
- https://github.com/k2-fsa/sherpa-onnx/tree/master/android/SherpaOnnxKws
- https://k2-fsa.github.io/sherpa/onnx/kws/apk.html

## Required model assets

Place the model files in `android/app/src/main/assets/kws/` and configure the model paths in the adapter:
- encoder / decoder / joiner or the exact model files required by the selected KWS model
- tokens file
- keywords file

The exact model configuration is model-specific. Do not mix files from different model releases.

## Dari/Persian phrase

No model is bundled as a verified detector for the Dari wake phrase "فهیم". sherpa-onnx provides open-vocabulary KWS, but a phrase working in a given language/accent is not guaranteed merely because the API accepts custom keywords. Evaluate false accept / false reject rates with recordings from the target speaker, dialect, phone microphone, and noisy environments.

## Device validation checklist

1. Grant microphone permission explicitly.
2. Start and stop the foreground service from a visible user control.
3. Verify detection with screen on and screen off.
4. Test battery optimization / OEM background restrictions.
5. Record at least 100 positive and 100 negative utterances.
6. Measure false accepts, missed detections, CPU use, battery drain, and warm-up latency.
7. Confirm microphone notification is visible and service stops when disabled.
