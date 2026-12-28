package spike.lectoryape

import android.app.Notification
import android.graphics.Bitmap
import android.os.Bundle
import android.service.notification.StatusBarNotification
import org.json.JSONArray
import org.json.JSONObject

/** Convierte una notificación en JSON con todo lo que trae: metadatos, título, texto y todos los extras. */
object Serializar {

    fun notificacion(sbn: StatusBarNotification, evento: String, esPrueba: Boolean): JSONObject {
        val n = sbn.notification
        val extras = n.extras ?: Bundle()
        return JSONObject().apply {
            put("evento", evento)
            put("registrado_en", Registro.hora(System.currentTimeMillis()))
            put("paquete", sbn.packageName)
            put("es_prueba", esPrueba)
            put("key", sbn.key)
            put("id", sbn.id)
            put("tag", sbn.tag ?: JSONObject.NULL)
            put("post_time", Registro.hora(sbn.postTime))
            put("post_time_ms", sbn.postTime)
            put("when", Registro.hora(n.`when`))
            put("canal", n.channelId ?: JSONObject.NULL)
            put("categoria", n.category ?: JSONObject.NULL)
            put("grupo", n.group ?: JSONObject.NULL)
            put("resumen_de_grupo", (n.flags and Notification.FLAG_GROUP_SUMMARY) != 0)
            put("en_curso", sbn.isOngoing)
            put("flags", n.flags)
            put("visibilidad", n.visibility)
            put("tiene_version_publica", n.publicVersion != null)
            put("ticker", n.tickerText?.toString() ?: JSONObject.NULL)
            put("titulo", extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: JSONObject.NULL)
            put("texto", extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: JSONObject.NULL)
            put("acciones", JSONArray(n.actions?.map { it.title?.toString() ?: "" } ?: emptyList<String>()))
            put("extras", bundle(extras))
        }
    }

    private fun bundle(b: Bundle): JSONObject {
        val o = JSONObject()
        for (clave in b.keySet().sorted()) {
            val v = runCatching {
                @Suppress("DEPRECATION")
                valor(b.get(clave))
            }.getOrElse { "no se pudo leer: ${it.javaClass.simpleName}" }
            runCatching { o.put(clave, v) }.onFailure { o.put(clave, v.toString()) }
        }
        return o
    }

    private fun valor(v: Any?): Any = when (v) {
        null -> JSONObject.NULL
        is CharSequence -> v.toString()
        is Boolean -> v
        is Number -> v
        is Bundle -> bundle(v)
        is Array<*> -> JSONArray(v.map { valor(it) })
        is IntArray -> JSONArray(v.toList())
        is LongArray -> JSONArray(v.toList())
        is BooleanArray -> JSONArray(v.toList())
        is FloatArray -> JSONArray(v.map { it.toDouble() })
        is DoubleArray -> JSONArray(v.toList())
        is List<*> -> JSONArray(v.map { valor(it) })
        is Bitmap -> "Bitmap ${v.width}x${v.height}"
        else -> "${v.javaClass.name}: $v".take(500)
    }
}
