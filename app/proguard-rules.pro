# Regras customizadas do Radio Free Wave (R8/ProGuard)

# Preserva stacktraces legíveis em builds release
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Kotlinx Serialization (DTOs da API RadioBrowser)
-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class com.radiofree.wave.data.remote.** {
    *** Companion;
}
-keep,includedescriptorclasses class com.radiofree.wave.data.remote.**$$serializer { *; }

# Retrofit (interface RadioBrowserApi)
-keepattributes Signature,InnerClasses,EnclosingMethod
-keep,allowobfuscation,allowshrinking interface com.radiofree.wave.data.remote.RadioBrowserApi { *; }
