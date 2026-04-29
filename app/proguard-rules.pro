# RandWise ProGuard rules

# Keep Room entities
-keep class com.randwise.app.data.model.** { *; }

# Keep BCrypt
-keep class at.favre.lib.crypto.bcrypt.** { *; }

# Keep MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }

# Keep Glide
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class com.bumptech.glide.** { *; }

# Keep Navigation Safe Args generated classes
-keep class com.randwise.app.ui.expenses.*Args { *; }
-keep class com.randwise.app.ui.expenses.*Directions { *; }
