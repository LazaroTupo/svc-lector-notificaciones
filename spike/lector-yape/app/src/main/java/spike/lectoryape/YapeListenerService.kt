package spike.lectoryape

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONObject

/**
 * Escucha todas las notificaciones del celular y registra solo las de Yape
 * (y las de prueba que publica este mismo spike). Las demás se descartan sin guardar nada.
 */
class YapeListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        Registro.guardarEstadoServicio(this, "conectado")
        val activas = try {
            activeNotifications
        } catch (e: SecurityException) {
            null
        }
        activas?.filter { deInteres(it) }?.forEach {
            Registro.agregar(this, Serializar.notificacion(it, "activa_al_conectar", esPrueba(it)))
        }
    }

    override fun onListenerDisconnected() {
        Registro.guardarEstadoServicio(this, "desconectado")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null || !deInteres(sbn)) return
        Registro.agregar(this, Serializar.notificacion(sbn, "publicada", esPrueba(sbn)))
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn == null || !deInteres(sbn)) return
        Registro.agregar(this, JSONObject().apply {
            put("evento", "eliminada")
            put("registrado_en", Registro.hora(System.currentTimeMillis()))
            put("paquete", sbn.packageName)
            put("es_prueba", esPrueba(sbn))
            put("key", sbn.key)
            put("post_time", Registro.hora(sbn.postTime))
        })
    }

    private fun esPrueba(sbn: StatusBarNotification) = sbn.packageName == packageName

    private fun deInteres(sbn: StatusBarNotification) = esPrueba(sbn) || sbn.packageName in Yape.paquetes(this)
}
