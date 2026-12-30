
# ==========================================
# BillNest - Custom ProGuard / R8 Rules
# ==========================================

# Keep source and line information for readable crash reports.
-keepattributes SourceFile,LineNumberTable

# Preserve Kotlin metadata where required by libraries.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# ==========================================
# Project-specific rules
# ==========================================

# Add custom keep rules here only when required.
# Examples:
# -keep class com.mobile.billnest.SomeReflectiveClass { *; }

# ==========================================
# Debugging
# ==========================================

# Print warnings during R8 processing.
# Uncomment when investigating R8 issues:
# -printconfiguration
