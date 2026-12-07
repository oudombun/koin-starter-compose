# Copyright 2026 Bun Monyoudom
# https://github.com/oudombun
# SPDX-License-Identifier: Apache-2.0

-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.oudombun.starter.**$$serializer { *; }
-keepclassmembers class com.oudombun.starter.** { *** Companion; }
-keepclasseswithmembers class com.oudombun.starter.** { kotlinx.serialization.KSerializer serializer(...); }
