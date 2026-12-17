# Talkie Scene Generator (prototype 0.1.0)

Android companion app: share Talkie screenshots, OCR text locally with ML Kit, edit the scene prompt, and submit an image request to AI Horde.

## Build an APK
GitHub Actions builds a debug APK on pushes. Open Actions, select the latest successful Android APK run, and download the TalkieSceneGenerator-debug-apk artifact.

## Use
1. In Talkie, take screenshots and choose Share -> Talkie Scene Generator.
2. Tap Read shared screenshot(s).
3. Review OCR and edit the scene prompt.
4. Leave API key as 0000000000 for anonymous access or enter your own AI Horde key.
5. Generate and wait for a volunteer worker.

## Limitations and privacy
- Prototype only; it has not yet been device-tested.
- AI Horde is volunteer-powered; free availability and speed are not guaranteed.
- OCR happens on-device, but prompts are sent to volunteer workers. Avoid private or identifying content.
- Explicit mode requires adult confirmation and blocks obvious school/age-ambiguous text cues. This is not reliable age verification; do not use explicit mode for minors, school-age characters, or unclear ages. Provider rules still apply.
- One image is generated from the combined OCR text. Character profile extraction and consistent character references are future work.
- Direct insertion into Talkie is not supported; save/share the generated image from this companion app.
