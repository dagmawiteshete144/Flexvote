# Proguard rules for Flex-Vote
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Firebase Firestore / Auth proguard rules
-keep class com.google.firebase.** { *; }
-keep class com.asamen.felexvote.data.model.** { *; }

# Glide proguard rules
-keep public class * extends com.bumptech.glide.module.AppGlideModule
-keep class com.bumptech.glide.GeneratedAppGlideModuleImpl
-dontwarn com.bumptech.glide.load.resource.gif.GifFrameLoader
