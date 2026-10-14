# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Classe de bootstrap do invokedynamic usada pela concatenação de string do
# Kotlin; o D8/R8 já desugara isso pra Android, a ausência é inofensiva.
-dontwarn java.lang.invoke.StringConcatFactory
