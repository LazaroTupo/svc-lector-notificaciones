package spike.lectoryape

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

/** Qué paquetes cuentan como Yape: el paquete conocido, si está instalado, y cualquier app del lanzador llamada "Yape". */
object Yape {
    /** Paquete de Yape en Google Play. El spike lo confirma; por si fuera otro, también se busca por nombre. */
    const val PAQUETE_CONOCIDO = "com.bcp.innovacxion.yapeapp"

    private var cache: Set<String> = emptySet()
    private var cacheEn = 0L

    @Synchronized
    @Suppress("DEPRECATION")
    fun paquetes(context: Context, forzar: Boolean = false): Set<String> {
        val ahora = System.currentTimeMillis()
        if (!forzar && ahora - cacheEn < 60_000) return cache
        val pm = context.packageManager
        val encontrados = mutableSetOf<String>()
        if (instalado(pm, PAQUETE_CONOCIDO)) encontrados += PAQUETE_CONOCIDO
        val lanzadores = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        for (info in pm.queryIntentActivities(lanzadores, 0)) {
            val paquete = info.activityInfo.packageName
            if (paquete != context.packageName && info.loadLabel(pm).toString().contains("yape", ignoreCase = true)) {
                encontrados += paquete
            }
        }
        cache = encontrados
        cacheEn = ahora
        return encontrados
    }

    @Suppress("DEPRECATION")
    private fun instalado(pm: PackageManager, paquete: String) = try {
        pm.getPackageInfo(paquete, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }
}
