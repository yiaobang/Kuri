# JavaMail / Jakarta Mail and Activation are discovered reflectively at runtime.
-keep class javax.mail.** { *; }
-keep class com.sun.mail.** { *; }
-keep class javax.activation.** { *; }
-dontwarn javax.mail.**
-dontwarn com.sun.mail.**
-dontwarn javax.activation.**
-dontwarn java.awt.**
-dontwarn javax.annotation.**

# WorkManager Workers and Android components are instantiated reflectively.
-keep class * extends androidx.work.CoroutineWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class * extends android.content.BroadcastReceiver {
    public <init>();
}
-keep class * extends android.app.Service {
    public <init>();
}
