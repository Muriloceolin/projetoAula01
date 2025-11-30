package com.testeaula.projetotesteaulamurilo02

import android.content.Context
import com.google.ar.core.ArCoreApk
import com.google.ar.core.ArCoreApk.Availability
import android.util.Log

object ARCoreChecker {
    
    /**
     * Verifica se o dispositivo tem suporte ao ARCore
     * 
     * @param context Contexto da aplicação
     * @return true se o dispositivo suporta ARCore, false caso contrário
     */
    fun isARCoreSupported(context: Context): Boolean {
        return try {
            val availability = ArCoreApk.getInstance().checkAvailability(context)
            val isSupported = availability == Availability.SUPPORTED_INSTALLED || 
                             availability == Availability.SUPPORTED_APK_TOO_OLD ||
                             availability == Availability.SUPPORTED_NOT_INSTALLED
            
            Log.d("ARCoreChecker", "ARCore disponibilidade: $availability")
            Log.d("ARCoreChecker", "ARCore suportado: $isSupported")
            
            when (availability) {
                Availability.SUPPORTED_INSTALLED -> {
                    Log.d("ARCoreChecker", "✅ ARCore está instalado e funcionando")
                    true
                }
                Availability.SUPPORTED_NOT_INSTALLED -> {
                    Log.w("ARCoreChecker", "⚠️ ARCore suportado mas não instalado")
                    true // Dispositivo suporta, mas precisa instalar
                }
                Availability.SUPPORTED_APK_TOO_OLD -> {
                    Log.w("ARCoreChecker", "⚠️ ARCore instalado mas versão antiga")
                    true // Dispositivo suporta, mas precisa atualizar
                }
                Availability.UNSUPPORTED_DEVICE_NOT_CAPABLE -> {
                    Log.e("ARCoreChecker", "❌ Dispositivo não suporta ARCore")
                    false
                }
                Availability.UNKNOWN_CHECKING -> {
                    Log.w("ARCoreChecker", "⏳ Verificando suporte ao ARCore...")
                    false
                }
                Availability.UNKNOWN_ERROR -> {
                    Log.e("ARCoreChecker", "❌ Erro ao verificar ARCore")
                    false
                }
                Availability.UNKNOWN_TIMED_OUT -> {
                    Log.e("ARCoreChecker", "❌ Timeout ao verificar ARCore")
                    false
                }
                else -> {
                    Log.w("ARCoreChecker", "⚠️ Status desconhecido: $availability")
                    false
                }
            }
        } catch (e: Exception) {
            Log.e("ARCoreChecker", "Erro ao verificar ARCore: ${e.message}", e)
            false
        }
    }
    
    /**
     * Obtém uma mensagem descritiva sobre o status do ARCore
     */
    fun getARCoreStatusMessage(context: Context): String {
        return try {
            val availability = ArCoreApk.getInstance().checkAvailability(context)
            when (availability) {
                Availability.SUPPORTED_INSTALLED -> "✅ ARCore instalado e funcionando"
                Availability.SUPPORTED_NOT_INSTALLED -> "⚠️ ARCore suportado mas não instalado. Instale do Play Store."
                Availability.SUPPORTED_APK_TOO_OLD -> "⚠️ ARCore instalado mas versão antiga. Atualize do Play Store."
                Availability.UNSUPPORTED_DEVICE_NOT_CAPABLE -> "❌ Dispositivo não suporta ARCore"
                Availability.UNKNOWN_CHECKING -> "⏳ Verificando suporte ao ARCore..."
                Availability.UNKNOWN_ERROR -> "❌ Erro ao verificar ARCore"
                Availability.UNKNOWN_TIMED_OUT -> "❌ Timeout ao verificar ARCore"
                else -> "⚠️ Status desconhecido: $availability"
            }
        } catch (e: Exception) {
            "❌ Erro: ${e.message}"
        }
    }
}

