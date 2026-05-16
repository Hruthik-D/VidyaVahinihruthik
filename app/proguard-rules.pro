# Vidya-Vahini ProGuard Rules

# Firebase
-keep class com.google.firebase.** { *; }
-keep class com.vidyavahini.app.data.model.** { *; }

# Keep data classes for Firebase deserialization
-keepclassmembers class com.vidyavahini.app.data.model.** {
    public <init>();
    public <init>(...);
}
