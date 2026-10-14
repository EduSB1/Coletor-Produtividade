package com.coletor.apps.contagem

/**
 * Subclasse vazia só para dar um android:name distinto ao FileProvider deste
 * módulo — o merger de manifest trata <provider> por android:name, e dois
 * módulos declarando androidx.core.content.FileProvider diretamente colidem
 * mesmo com authorities diferentes.
 */
class ContagemFileProvider : androidx.core.content.FileProvider()
