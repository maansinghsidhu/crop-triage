# R8 / ProGuard surgical keep rules for CropTriage (com.northfield.croptriage)
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,AnnotationDefault

-dontwarn kotlin.annotations.jvm.**
-dontwarn kotlinx.coroutines.debug.**
-dontwarn kotlinx.serialization.**

# kotlinx.serialization models serialized at runtime (pathology reports, AI triage JSON, cloud backups)
-keepattributes *Annotation*, InnerClasses
-keep,includedescriptorclasses class com.northfield.croptriage.domain.model.** { *; }
-keep,includedescriptorclasses class com.northfield.croptriage.domain.model.**$$serializer { *; }
-keep,includedescriptorclasses class com.northfield.croptriage.domain.model.**$Companion { *; }
-keepclassmembers class com.northfield.croptriage.domain.model.** {
    *** Companion;
}
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1>$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers enum com.northfield.croptriage.domain.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Room Database: keep subclass names + no-arg constructor
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}

# Glance AppWidget & Receiver
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver {
    <init>();
}
-keep class com.northfield.croptriage.platform.HarvestSafeWidgetReceiver {
    <init>();
}

# WorkManager Workers
-keep class * extends androidx.work.CoroutineWorker {
    <init>(...);
}

# CameraX / Firebase / Play Billing / Guava R8 guards
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn com.android.billingclient.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn javax.lang.model.**
-dontwarn com.google.auto.value.**
-dontwarn autovalue.shaded.**
