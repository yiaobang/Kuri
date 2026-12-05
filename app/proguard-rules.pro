# Keep source/line information and signatures for readable release crash stacks.
-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod

# JavaMail / Jakarta Mail and Activation are discovered reflectively at runtime.
-keep class javax.mail.** { *; }
-keep class com.sun.mail.** { *; }
-keep class javax.activation.** { *; }
-keep class com.sun.activation.** { *; }
-keepnames class * implements javax.activation.DataContentHandler
-keepclassmembers class * implements javax.activation.DataContentHandler {
    public <init>(...);
}
# JavaMail's mailcap/provider/charset metadata is packaged as ordinary META-INF
# resources and is not affected by Android resource shrinking.
-dontwarn javax.mail.**
-dontwarn com.sun.mail.**
-dontwarn javax.activation.**
-dontwarn com.sun.activation.**
-dontwarn java.awt.**
-dontwarn javax.imageio.**
-dontwarn javax.annotation.**

# AndroidX Security / Tink: EncryptedSharedPreferences and key reflection.
-keep class androidx.security.crypto.** { *; }
-keep class com.google.crypto.tink.** { *; }
-dontwarn com.google.crypto.tink.**

# WorkManager instantiates workers through its generated factory/reflection path.
-keep public class * extends androidx.work.Worker
-keep public class * extends androidx.work.CoroutineWorker
-keepclassmembers class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Manifest-declared Android components are instantiated by the framework.
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.app.Service
-keep public class * extends android.service.notification.NotificationListenerService

# R8 may remove verbose/debug logging in optimized release builds.
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}
