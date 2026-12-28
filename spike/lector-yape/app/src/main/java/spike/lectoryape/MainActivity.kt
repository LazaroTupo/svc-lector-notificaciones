package spike.lectoryape

import android.Manifest
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ComponentName
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/** Pantalla mínima: estado del permiso y de Yape, notificación de prueba, exportar y compartir el registro. */
class MainActivity : Activity() {

    private lateinit var estado: TextView
    private lateinit var ultimos: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val margen = (16 * resources.displayMetrics.density).toInt()
        val columna = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(margen, margen, margen, margen)
        }
        estado = TextView(this).apply { textSize = 16f }
        columna.addView(estado)
        columna.addView(boton("Dar acceso a notificaciones") { abrirAjustesDeAcceso() })
        columna.addView(boton("Enviar notificación de prueba") { enviarPrueba() })
        columna.addView(boton("Exportar a Descargas") { exportar() })
        columna.addView(boton("Compartir registro") { compartir() })
        columna.addView(boton("Borrar registro") {
            Registro.borrar(this)
            refrescar()
        })
        columna.addView(boton("Actualizar") { refrescar() })
        ultimos = TextView(this).apply {
            typeface = Typeface.MONOSPACE
            textSize = 11f
            setTextIsSelectable(true)
        }
        columna.addView(ultimos)
        setContentView(ScrollView(this).apply {
            fitsSystemWindows = true
            addView(columna)
        })
        if (intent?.getBooleanExtra(EXTRA_PRUEBA, false) == true) enviarPrueba()
    }

    override fun onResume() {
        super.onResume()
        refrescar()
    }

    private fun boton(texto: String, accion: () -> Unit) = Button(this).apply {
        text = texto
        isAllCaps = false
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        setOnClickListener { accion() }
    }

    private fun accesoConcedido(): Boolean =
        getSystemService(NotificationManager::class.java)
            .isNotificationListenerAccessGranted(ComponentName(this, YapeListenerService::class.java))

    private fun refrescar() {
        val registros = Registro.leer(this)
        val deYape = registros.count { !it.optBoolean("es_prueba") }
        val paquetes = Yape.paquetes(this, forzar = true)
        estado.text = buildString {
            appendLine("Acceso a notificaciones: " + if (accesoConcedido()) "concedido" else "NO concedido")
            appendLine("Servicio: " + Registro.estadoServicio(this@MainActivity))
            appendLine("Yape detectado: " + if (paquetes.isEmpty()) "no encontrado" else paquetes.joinToString())
            appendLine("Registros: ${registros.size} (de Yape: $deYape, de prueba: ${registros.size - deYape})")
        }
        ultimos.text = registros.takeLast(5).reversed().joinToString("\n\n") { it.toString(2) }
    }

    private fun abrirAjustesDeAcceso() {
        val componente = ComponentName(this, YapeListenerService::class.java)
        val general = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        val detalle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
                .putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, componente.flattenToString())
        } else {
            general
        }
        try {
            startActivity(detalle)
        } catch (e: Exception) {
            startActivity(general)
        }
    }

    private fun enviarPrueba() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), PEDIR_NOTIFICACIONES)
            return
        }
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CANAL_PRUEBA, "Pruebas del spike", NotificationManager.IMPORTANCE_DEFAULT)
        )
        // Texto inventado con un "código de seguridad", para ver si Android lo oculta a la app que escucha.
        val n = Notification.Builder(this, CANAL_PRUEBA)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Prueba del spike")
            .setContentText("Te enviaron un pago por S/ 1.00. Código de seguridad: 482")
            .setAutoCancel(true)
            .build()
        nm.notify((System.currentTimeMillis() % 100_000).toInt(), n)
        toast("Notificación de prueba enviada")
        estado.postDelayed({ refrescar() }, 1_000)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PEDIR_NOTIFICACIONES && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            enviarPrueba()
        }
    }

    private fun exportar() {
        val nombre = "notificaciones-yape-${Registro.marcaDeTiempo()}.json"
        val valores = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, nombre)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores)
        if (uri == null) {
            toast("No se pudo crear el archivo en Descargas")
            return
        }
        contentResolver.openOutputStream(uri)?.use { it.write(Registro.comoJsonLegible(this).toByteArray()) }
        valores.clear()
        valores.put(MediaStore.MediaColumns.IS_PENDING, 0)
        contentResolver.update(uri, valores, null, null)
        toast("Guardado en Descargas: $nombre")
    }

    private fun compartir() {
        val envio = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Notificaciones de Yape (spike)")
            putExtra(Intent.EXTRA_TEXT, Registro.comoJsonLegible(this@MainActivity))
        }
        startActivity(Intent.createChooser(envio, "Compartir registro"))
    }

    private fun toast(texto: String) = Toast.makeText(this, texto, Toast.LENGTH_LONG).show()

    companion object {
        const val EXTRA_PRUEBA = "prueba"
        private const val CANAL_PRUEBA = "prueba"
        private const val PEDIR_NOTIFICACIONES = 1
    }
}
