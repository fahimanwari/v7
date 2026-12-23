# V8 Test Plan

## Android unit tests
- Intent aliases: WhatsApp, Telegram, YouTube, Camera, Settings
- Unknown/empty input handling
- Risk classification for calls/messages/deletion/payments
- Safety policy rejects low-confidence and payment actions

## Backend integration tests
- Health endpoint
- Missing server API key
- Provider timeout / upstream error mapping (extend with mocked httpx transport)
- Invalid upstream response mapping

## Device tests still required
- Android app install, launch, Room persistence after process death/reboot
- Backend HTTPS connectivity and token validation
- KWS model loading and actual wake phrase detection
- microphone service behavior on target Android version/OEM
- battery and false-positive measurements
