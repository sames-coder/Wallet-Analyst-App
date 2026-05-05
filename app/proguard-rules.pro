# ==============================================================================
# 1. R8 JARAYONINI BARQARORLASHTIRISH
# ==============================================================================
-dontoptimize
-ignorewarnings
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*, LineNumberTable, SourceFile

# ==============================================================================
# 2. ASOSIY LOYIHA KODINI HIMOYA QILISH
# ==============================================================================
-keep class dev.samandar.walletapp.** { *; }

# ==============================================================================
# 3. GOOGLE DRIVE VA GOOGLE PLAY SERVICES (GMS) - MUHIM!
# Aynan InstantiationException (M3.a) muammosini hal qilish uchun
# ==============================================================================
-keep class com.google.api.services.drive.** { *; }
-keep class com.google.api.client.** { *; }
-keep class com.google.android.gms.drive.** { *; }
-keep class com.google.android.gms.auth.** { *; }
-keep class com.google.android.gms.common.** { *; }
-keep class com.google.android.gms.tasks.** { *; }

# Google API Client JSON uchun reflection ruxsati
-keepclassmembers class * extends com.google.api.client.json.GenericJson {
    *;
}
-keepclassmembers class com.google.api.services.drive.model.** {
    <fields>;
}

# ==============================================================================
# 4. KOTLIN COROUTINES (Xiaomi va Android 11+ barqarorligi uchun)
# ==============================================================================
-keep class kotlinx.coroutines.** { *; }
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.coroutines.android.HandlerContext {
    java.lang.String name;
}

# ==============================================================================
# 5. HILT VA DAGGER
# ==============================================================================
-keep class dagger.hilt.** { *; }
-keep class com.google.dagger.** { *; }
-keep class * extends androidx.lifecycle.ViewModel { *; }
-keep @androidx.hilt.work.HiltWorker class * { *; }
-keep class androidx.hilt.work.** { *; }

# ==============================================================================
# 6. ROOM DATABASE
# ==============================================================================
-keep class * extends androidx.room.RoomDatabase
-keepclassmembers class * {
    @androidx.room.Entity *;
    @androidx.room.PrimaryKey *;
    @androidx.room.ColumnInfo *;
    @androidx.room.Ignore *;
    @androidx.room.TypeConverter *;
}

# ==============================================================================
# 7. RETROFIT, OKHTTP VA GSON
# ==============================================================================
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-keep class com.google.gson.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-dontwarn retrofit2.**
-dontwarn okhttp3.**

# ==============================================================================
# 8. EKSPERIMENTAL KUTUBXONALAR (PDF, EXCEL, CHART)
# ==============================================================================
-keep class com.github.PhilJay.charting.** { *; }
-keep class com.lowagie.** { *; }
-keep class jxl.** { *; }
-dontwarn com.lowagie.**
-dontwarn jxl.**
-dontwarn org.bouncycastle.**

# ==============================================================================
# 9. JETPACK COMPOSE VA FIREBASE
# ==============================================================================
-keep class androidx.compose.** { *; }
-keep class com.google.firebase.** { *; }
-keep class androidx.navigation.** { *; }
-dontwarn androidx.navigation.**

# RevenueCat
-keep class com.revenuecat.purchases.** { *; }
-dontwarn com.revenuecat.purchases.**

# ==============================================================================
# 10. RESURSLARNI SAQLASH
# ==============================================================================
-keepclassmembers class **.R$* {
    public static <fields>;
}