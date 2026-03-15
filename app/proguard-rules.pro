# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Keep Room entities and DAOs
-keep class com.samarali.skillboostai.data.db.** { *; }

# Keep data classes used in serialization
-keepclassmembers class * {
    @androidx.room.* <fields>;
}
