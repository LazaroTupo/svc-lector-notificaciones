package spike.lectoryape

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Registro en JSON Lines dentro del almacenamiento privado de la app: una notificación por línea. */
object Registro {
    const val ARCHIVO = "notificaciones-yape.jsonl"
    private const val PREFS = "estado"
    private const val SIN_CONECTAR = "sin conectar todavía"

    private fun archivo(context: Context) = File(context.filesDir, ARCHIVO)

    @Synchronized
    fun agregar(context: Context, registro: JSONObject) {
        archivo(context).appendText(registro.toString() + "\n")
    }

    @Synchronized
    fun leer(context: Context): List<JSONObject> {
        val f = archivo(context)
        if (!f.exists()) return emptyList()
        return f.readLines().filter { it.isNotBlank() }.mapNotNull { runCatching { JSONObject(it) }.getOrNull() }
    }

    @Synchronized
    fun borrar(context: Context) {
        archivo(context).delete()
    }

    fun comoJsonLegible(context: Context): String = JSONArray(leer(context)).toString(2)

    fun hora(ms: Long): String =
        Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)

    fun marcaDeTiempo(): String =
        Instant.now().atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))

    fun guardarEstadoServicio(context: Context, estado: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("servicio", "$estado (${hora(System.currentTimeMillis())})")
            .apply()
    }

    fun estadoServicio(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("servicio", SIN_CONECTAR) ?: SIN_CONECTAR
}
