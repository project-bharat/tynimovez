# Bilan Pregnancy Tracker — R8 / ProGuard rules

# Sherpa-ONNX JNI classes & native callbacks
-keep class com.k2fsa.sherpa.onnx.** { *; }

# Gson model serialization for backups
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-keep class com.projectbharat.counterapp.data.** { *; }
-keep class com.app.core.backup.** { *; }

# Room entities and DAOs
-keep class * extends androidx.room.RoomDatabase { *; }

# Lottie JSON models
-keep class com.airbnb.lottie.** { *; }

# Play Billing & Credentials / Auth
-dontwarn com.android.billingclient.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Preserve line numbers for Play Console crash deobfuscation
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
