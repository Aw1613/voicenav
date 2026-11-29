# Keep rules for ElderAssist
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep kotlinx.serialization models & serializers
-keepattributes RuntimeVisibleAnnotations
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class com.elderassist.app.intelligence.*Dto** { *; }
-keep,includedescriptorclasses class com.elderassist.app.core.model.ScreenSnapshot** { *; }
-keep,includedescriptorclasses class com.elderassist.app.core.model.AccessibleNodeSummary** { *; }

# Keep AccessibilityService entry point
-keep class com.elderassist.app.accessibility.ElderAssistAccessibilityService { *; }
