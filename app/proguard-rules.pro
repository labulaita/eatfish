# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in the SDK tools proguard configuration.

# Room
-keep class com.labulaita.eatfish.data.** { *; }

# Kotlin
-keepattributes *Annotation*
-keep class kotlin.Metadata { *; }
