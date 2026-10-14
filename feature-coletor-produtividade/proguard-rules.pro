# Classe de bootstrap do invokedynamic usada pela concatenação de string do
# Kotlin; o D8/R8 já desugara isso pra Android, a ausência é inofensiva.
-dontwarn java.lang.invoke.StringConcatFactory

# Classes serializadas/desserializadas via Gson (Retrofit) — precisam manter
# nomes de campo originais, senão o R8 renomeia e o JSON trocado com o
# backend (que espera "deviceId", "cdb", "ean" etc.) para de bater.
-keep class com.coletor.apps.coletor.network.** { *; }
-keepclassmembers class com.coletor.apps.coletor.network.** { *; }
