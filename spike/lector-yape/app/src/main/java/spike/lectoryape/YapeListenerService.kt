package spike.lectoryape

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import org.json.JSONObject

/**
 * Escucha todas las notificaciones del celular y registra solo las de Yape
 * (y las de prueba que publica este mismo spike). Las demás se descartan sin guardar nada.
 * En logcat (etiqueta SpikeYape) solo se anota si la notificación es propia, de Yape u "otra", nunca su contenido.
 */
class YapeListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        Registro.guardarEstadoServicio(this, "conectado")
        val activas = try {
            activeNotifications
        } catch (e: SecurityException) {
            Log.w(TAG, "sin acceso a las notificaciones activas", e)
            null
        }
        Log.i(TAG, "conectado; notificaciones activas: ${activas?.size}")
        Registro.agregar(this, JSONObject().apply {
            put("evento", "conectado")
            put("registrado_en", Registro.hora(System.currentTimeMillis()))
            put("es_prueba", true)
            put("activas", activas?.size ?: -1)
        })
        activas?.filter { deInteres(it) }?.forEach { registrar(it, "activa_al_conectar") }
    }

    override fun onListenerDisconnected() {
        Log.i(TAG, "desconectado")
        Registro.guardarEstadoServicio(this, "desconectado")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        Log.i(TAG, "publicada: ${origen(sbn)}")
        if (!deInteres(sbn)) return
        registrar(sbn, "publicada")
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn == null || !deInteres(sbn)) return
        Log.i(TAG, "eliminada: ${origen(sbn)}")
        try {
            Registro.agregar(this, JSONObject().apply {
                put("evento", "eliminada")
                put("registrado_en", Registro.hora(System.currentTimeMillis()))
                put("paquete", sbn.packageName)
                put("es_prueba", esPrueba(sbn))
                put("key", sbn.key)
                put("post_time", Registro.hora(sbn.postTime))
            })
        } catch (e: Exception) {
            Log.e(TAG, "no se pudo registrar la eliminación", e)
        }
    }

    private fun registrar(sbn: StatusBarNotification, evento: String) {
        try {
            Registro.agregar(this, Serializar.notificacion(sbn, evento, esPrueba(sbn)))
            Log.i(TAG, "registrada: $evento ${origen(sbn)}")
        } catch (e: Exception) {
            Log.e(TAG, "no se pudo registrar: $evento ${origen(sbn)}", e)
        }
    }

    private fun origen(sbn: StatusBarNotification) = when {
        esPrueba(sbn) -> "propia"
        sbn.packageName in Yape.paquetes(this) -> "yape"
        else -> "otra"
    }

    private fun esPrueba(sbn: StatusBarNotification) = sbn.packageName == packageName

    private fun deInteres(sbn: StatusBarNotification) = esPrueba(sbn) || sbn.packageName in Yape.paquetes(this)

    private companion object {
        const val TAG = "SpikeYape"
    }
}
