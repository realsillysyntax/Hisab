# ProGuard / R8 optimization rules for Hisab (com.zakiahasan.hisab)

# Keep line numbers & source file hints cleanly for production crash diagnostics
-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod
-renamesourcefileattribute SourceFile

# Preserve @Keep annotated classes and members (including CloudTransactionDoc & social Firestore POJOs)
-keep class androidx.annotation.Keep
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Preserve Firestore POJO fields & no-arg constructors for toObject()/toObjects()
-keepclassmembers class com.zakiahasan.hisab.data.remote.** {
    <fields>;
    <init>(...);
}
-keep @com.google.firebase.firestore.IgnoreExtraProperties class * { *; }

# Preserve Room Database, Entities, and DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Preserve manifest-declared Android components and WorkManager workers
-keep class * extends android.content.BroadcastReceiver
-keep class * extends android.app.Service
-keep class * extends androidx.work.CoroutineWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Strip verbose debug/verbose logging in release builds while keeping warnings and errors
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
