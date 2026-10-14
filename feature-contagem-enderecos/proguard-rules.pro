# Classe de bootstrap do invokedynamic usada pela concatenação de string do
# Kotlin; o D8/R8 já desugara isso pra Android, a ausência é inofensiva.
-dontwarn java.lang.invoke.StringConcatFactory
