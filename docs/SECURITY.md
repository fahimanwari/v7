# Security and permissions

- xAI API key is server-side only (`XAI_API_KEY`); never commit `.env`.
- Android talks to the backend; Release builds do not enable cleartext HTTP. Production must use HTTPS and authenticate each app user.
- The sample backend currently does not implement end-user authentication or per-user rate limits. Add these, request size limits, abuse monitoring, and secret rotation before public deployment.
- Room stores chat history on-device. Add encryption if threat model requires it; provide clear-history and retention controls.
- Dangerous intents require confirmation. Payment intent is blocked and cannot be executed.
- Accessibility is not enabled or abused by default. Any future Accessibility automation must be user-enabled, visible, scoped, and revocable.
- Microphone capture requires explicit permission and a foreground notification.
- Do not collect or upload raw microphone audio for wake-word detection; local KWS should process PCM on-device.
