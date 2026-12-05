# Decent Video (prototype)

This is a small Android video-player app added on top of the supplied
`decent-player` repository. It uses Media3/ExoPlayer for video playback and
the repository's `UsbAudioSink` for USB Audio Class output.

## What it does

- Opens a locally stored video through Android's document picker (`video/*`).
- Plays video with Media3 `PlayerView`.
- Uses the repository's USB audio sink for decoded audio.
- Requests/claims a USB Audio device when Android launches the app for a
  `USB_DEVICE_ATTACHED` event.
- Prefers the FFmpeg Media3 decoder extension where applicable.

## Build

Open this `video-player` folder in Android Studio (a recent version with
Android Gradle Plugin 9.1.0 support), install Android SDK 36 and NDK
29.0.14206865, then build the `app` debug variant.

The project uses a Gradle composite build pointing to `../libs`, so keep
the `video-player` folder next to the repository's `libs` folder.

## Important limitations

- This is source code, not a tested APK. It has not been compiled or tested
  on a Pixel 8a or the user's USB DAC.
- The upstream driver documents verification on a small number of other
  Android/DAC combinations; Pixel 8a + Android 17 + the user's DAC still
  needs real-device verification.
- Direct output requires a compatible USB Audio Class 2.0 DAC, USB host
  permission, and the driver to successfully claim the device.
- The DAC's 32-bit/384 kHz rating is a maximum capability, not a target
  format. The sink should select a sample rate advertised by the DAC that
  matches the decoded audio track. It must not upsample every video to
  384 kHz.
- Lossy audio (for example AAC in MP4) is decoded to PCM. The original
  compressed bitstream cannot be sent as bit-perfect PCM; the goal is to
  avoid additional Android resampling/mixing after decoding.
- The app currently has a minimal interface and only opens video files.
  Subtitle selection, playlists, background playback, and detailed DAC
  status UI are not implemented.

## Source

The USB driver and Media3 integration are from the supplied `decent-player`
repository. See the upstream `README.md` and `docs/libs/INTEGRATION_GUIDE.md`
for architecture, licensing, and hardware verification details.
