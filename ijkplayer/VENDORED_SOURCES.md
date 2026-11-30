# Vendored sources (NOTICE)

The Maven artifacts these sources used to come from are no longer
downloadable (jcenter is dead; the artifacts are not on Maven Central),
so the sources are vendored here instead. All files keep their original
Apache License 2.0 headers.

## ijkplayer-java 0.8.4 + ijkplayer-exo 0.8.4
- Source: https://github.com/bilibili/ijkplayer, tag `k0.8.4`
- Location in this module: `src/main/java/tv/danmaku/ijk/media/`
- License: Apache 2.0
- `ijkplayer-java`: `android/ijkplayer/ijkplayer-java/src/main/java`
  (IMediaPlayer, IjkMediaPlayer, etc. — JNI wrapper for the prebuilt
  `libijkplayer.so` / `libijkffmpeg.so` / `libijksdl.so` in
  `src/main/jniLibs/armeabi-v7a/`).
- `ijkplayer-exo`: `android/ijkplayer/ijkplayer-exo/src/main/java`
  (IjkExoMediaPlayer + demo package), depends on the `:exoplayer` module.

## ExoPlayer r1.5.11 (for ijkplayer-exo)
- Source: https://github.com/google/ExoPlayer, tag `r1.5.11`
- Location: the `:exoplayer` module
  (`exoplayer/src/main/java/com/google/android/exoplayer/`)
- License: Apache 2.0
- The `com.google.android.exoplayer:exoplayer:r1.5.11` artifact is not
  available on Maven Central / Google Maven / jcenter anymore, so the
  whole `library/src/main/java` tree is vendored as source. It has no
  runtime dependencies of its own.

## Native libraries (NOT rebuilt)
- `ijkplayer/src/main/jniLibs/armeabi-v7a/` and
  `thunder/src/main/jniLibs/armeabi-v7a/` contain prebuilt 32-bit .so
  files from 2018. They were kept as-is; no arm64 build exists, so the
  app only runs on devices that still support 32-bit native code.
