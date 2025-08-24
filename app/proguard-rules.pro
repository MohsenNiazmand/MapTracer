# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Keep Retrofit and networking classes
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes Exceptions
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Keep OkHttp classes
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**

# Keep Gson classes
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Keep your data classes
-keep class com.mohsenniazmand.maptracer.data.model.** { *; }
-keep class com.mohsenniazmand.maptracer.data.remote.** { *; }

# Keep AppModule for localhost SSL configuration
-keep class com.mohsenniazmand.maptracer.di.AppModule { *; }

# Keep all classes that might be used in reflection
-keep class * {
    @retrofit2.http.* <methods>;
}

# Keep Google API Client classes
-keep class com.google.api.client.** { *; }
-dontwarn com.google.api.client.**

# Keep Google Crypto Tink classes
-keep class com.google.crypto.tink.** { *; }
-dontwarn com.google.crypto.tink.**

# Keep Joda Time classes
-keep class org.joda.time.** { *; }
-dontwarn org.joda.time.**

# Additional dontwarn rules from missing_rules.txt
-dontwarn com.google.api.client.http.GenericUrl
-dontwarn com.google.api.client.http.HttpHeaders
-dontwarn com.google.api.client.http.HttpRequest
-dontwarn com.google.api.client.http.HttpRequestFactory
-dontwarn com.google.api.client.http.HttpResponse
-dontwarn com.google.api.client.http.HttpTransport
-dontwarn com.google.api.client.http.javanet.NetHttpTransport$Builder
-dontwarn com.google.api.client.http.javanet.NetHttpTransport
-dontwarn org.joda.time.Instant

# Keep Google Play Services classes
-keep class com.google.android.gms.** { *; }
-keep interface com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# Keep Google Play Services Location specifically
-keep class com.google.android.gms.internal.location.** { *; }
-keep class com.google.android.gms.location.** { *; }
-dontwarn com.google.android.gms.internal.location.**

# Ignore specific companion object warnings
-dontwarn com.google.android.gms.internal.location.zze$Companion

# Keep all companion objects
-keepclassmembers class * {
    public static final * Companion;
}

# Keep all static members
-keepclassmembers class * {
    public static *;
}

# Keep Socket.IO classes
-keep class io.socket.** { *; }
-keep interface io.socket.** { *; }
-dontwarn io.socket.**

# Suppress WorkSource warnings from Google Play Services
-dontwarn android.os.WorkSource
-dontwarn com.google.android.gms.common.util.WorkSourceUtil

# Keep JSON classes
-keep class org.json.** { *; }
-keep interface org.json.** { *; }
-dontwarn org.json.**

# Keep JSONObject methods
-keepclassmembers class org.json.JSONObject {
    public *;
}

# Keep line numbers for debugging
-keepattributes SourceFile,LineNumberTable