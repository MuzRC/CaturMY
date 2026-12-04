# Peraturan R8 / ProGuard untuk CaturMY
-dontwarn java.lang.invoke.StringConcatFactory

# Kekalkan komponen Android & Service kemas kini latar belakang
-keep public class com.muzrc.caturmy.MainActivity { *; }
-keep public class com.muzrc.caturmy.updater.ApkUpdateService { *; }

# Kekalkan Compose & Coroutines metadata asas
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Buang log debug dalam binaan release untuk prestasi & saiz optimum
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
    public static int i(...);
}
