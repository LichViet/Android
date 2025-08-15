# ProGuard rules cho Lich Viet
# Tối ưu để giảm dung lượng APK nhưng vẫn đảm bảo ứng dụng hoạt động

# ===== COMPOSE UI - CẦN GIỮ VÌ ỨNG DỤNG SỬ DỤNG JETPACK COMPOSE =====
# Compose cần reflection để hoạt động, nên phải giữ lại
-keep class androidx.compose.** { *; }
-keepclassmembers class androidx.compose.** { *; }

# ===== GLANCE WIDGETS - CẦN GIỮ VÌ ỨNG DỤNG CÓ WIDGETS =====
# Glance widgets cần các class này để render và update
-keep class androidx.glance.** { *; }
-keepclassmembers class androidx.glance.** { *; }

# ===== KOTLIN SERIALIZATION - CẦN GIỮ VÌ ĐỌC FILE JSON =====
# Ứng dụng đọc holidays.json nên cần serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Suppress R8 warnings for kotlinx-serialization internal types
-dontwarn kotlinx.serialization.**
-keep class kotlinx.serialization.** { *; }

# ===== DATA MODELS - CẦN GIỮ VÌ ĐƯỢC SỬ DỤNG TRONG SERIALIZATION =====
# Các data class cần được giữ để JSON parsing hoạt động
-keepclassmembers class me.lich.viet.data.models.** {
    *;
}

# ===== WIDGET CLASSES - CẦN GIỮ VÌ ANDROID SYSTEM CẦN TÌM CHÚNG =====
# Android system cần tìm các widget classes để khởi tạo widgets
-keep class me.lich.viet.widget.** { *; }
-keepclassmembers class me.lich.viet.widget.** { *; }

# ===== MAIN ACTIVITY - CẦN GIỮ VÌ ANDROID MANIFEST THAM CHIẾU =====
# Android manifest khai báo MainActivity nên không thể obfuscate
-keep class me.lich.viet.MainActivity { *; }
-keepclassmembers class me.lich.viet.MainActivity { *; }

# ===== APPLICATION CLASS - CẦN GIỮ VÌ ANDROID MANIFEST THAM CHIẾU =====
# Android manifest khai báo VietnamCalendarApplication
-keep class me.lich.viet.VietnamCalendarApplication { *; }
-keepclassmembers class me.lich.viet.VietnamCalendarApplication { *; }

# ===== WORKMANAGER - CẦN GIỮ VÌ CÓ BACKGROUND TASKS =====
# WorkManager cần tìm các Worker classes để thực thi
-keep class me.lich.viet.** extends androidx.work.Worker { *; }
-keep class me.lich.viet.** extends androidx.work.ListenableWorker { *; }

# ===== KOTLIN COROUTINES - CẦN GIỮ VÌ COMPOSE SỬ DỤNG =====
# Compose UI sử dụng coroutines nên cần giữ
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# ===== KOTLIN DATETIME - CẦN GIỮ VÌ ỨNG DỤNG XỬ LÝ NGÀY THÁNG =====
# Ứng dụng calendar cần xử lý ngày tháng
-keep class kotlinx.datetime.** { *; }
-keepclassmembers class kotlinx.datetime.** { *; }

# ===== OKHTTP - CẦN GIỮ VÌ CÓ NETWORK CALLS =====
# Ứng dụng có thể có network calls trong tương lai
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# ===== TỐI ƯU CHUNG =====
# Loại bỏ debug information để giảm dung lượng
-renamesourcefileattribute SourceFile
-keepattributes SourceFile,LineNumberTable

# Tối ưu hóa code
-optimizations !code/simplification/arithmetic,!code/simplification/cast,!field/*,!class/merging/*
-optimizationpasses 5
-allowaccessmodification

# Loại bỏ code không sử dụng
-dontwarn **
-ignorewarnings