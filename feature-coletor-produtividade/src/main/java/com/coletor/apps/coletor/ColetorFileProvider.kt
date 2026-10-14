package com.coletor.apps.coletor

/**
 * Subclasse vazia só para dar um android:name distinto ao FileProvider deste
 * módulo — o merger de manifest trata <provider> por android:name, e dois
 * módulos declarando androidx.core.content.FileProvider diretamente colidem
 * mesmo com authorities diferentes.
 */
class ColetorFileProvider : androidx.core.content.FileProvider()
