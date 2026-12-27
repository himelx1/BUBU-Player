# Keep data models for Gson serialization
-keep class com.bubuplayer.app.data.model.** { *; }
-keep class com.bubuplayer.app.player.EqState { *; }

# Gson generic type signatures
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn sun.misc.**
-keep class com.google.gson.** { *; }

# Media3 / ExoPlayer
-dontwarn androidx.media3.**
-keep class androidx.media3.exoplayer.** { *; }
-keep class androidx.media3.ui.** { *; }

# Coil
-dontwarn coil.**
-keep class coil.decode.VideoFrameDecoder$Factory { *; }

# Android AudioFX
-keep class android.media.audiofx.** { *; }
