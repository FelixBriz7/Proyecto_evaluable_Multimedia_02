package com.evaluable.app_tema_2

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.provider.AlarmClock
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.evaluable.app_tema_2.databinding.ActivityMainBinding
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var mainBinding: ActivityMainBinding

    //El cuaderno donde Ajustes apunta los datos (el mismo archivo que usa Config_Activity)
    private lateinit var sharedFich: SharedPreferences

    /*
    Aqui guardamos los datos que vienen de Ajustes. Los dejamos como variables de la clase
    (y no dentro de onCreate) para que los botones siempre usen el dato mas nuevo,
    aunque el usuario vaya a Ajustes y cambie algo
     */
    private var nombre = ""
    private var telefono = ""
    private var url = ""
    private var fecha = ""
    private var mostrarNombre = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mainBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        sharedFich = getSharedPreferences("shared_fich", Context.MODE_PRIVATE)

        //Guardamos la información que proviene de Config_Activity
        cargarDatos(intent)

        //Boton de regreso hacia los ajustes
        /*
        Para especificar un poco mas lo que hacemos con este metodo es que evitamos la
        duplicidad de pantallas o de "Activitys", haciendo que las interfaces gráficas se muevan o roten
        dependiendo de donde esté situado el usuario
         */

        mainBinding.buttonMainActivityConfig.setOnClickListener {

            val intentVolver = Intent(this, Config_Activity::class.java)
            intentVolver.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intentVolver)

        }

        //Boton que redirige la url hacia el navegador
        /*
        Al pulsar el botón, la app abre el navegador del móvil en la dirección web
        que el usuario guardó en Ajustes, usando un Intent implícito.
        Antes miramos que haya una url guardada, para que la app no se cierre si esta vacia
         */

        mainBinding.buttonMainActivityUrl.setOnClickListener {
            if (url.isEmpty()) {
                Toast.makeText(this, "Primero guarda una URL en Ajustes", Toast.LENGTH_SHORT).show()
            } else {
                try {
                    val intentUrl = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    startActivity(intentUrl)
                } catch (e: Exception) {
                    Toast.makeText(this, "No hay ninguna aplicación para abrir la URL", Toast.LENGTH_SHORT).show()
                }
            }
        }

        /*
        Aqui le decimos al programa que habra dentro de nuestra propia aplicación
        el correo o el porgrama predefinido de correo que tenga puesto es usuario, normalmente
        Gmail, pero para que abra otra aplicación añadimos la siguiente linea
        "intentCorreo.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)"
         */

        mainBinding.buttonMainActivityCorreo.setOnClickListener {
            try {
                val intentCorreo =
                    Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_EMAIL)
                intentCorreo.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intentCorreo)
            } catch (e: Exception) {
                Toast.makeText(this, "No hay ninguna aplicación de correo", Toast.LENGTH_SHORT).show()
            }
        }

        //Boton que programará 2 minutos de alarma

        mainBinding.buttonMainActivityAlarma.setOnClickListener {

            //Extrae la hora exacta del telefono

            val calendario = Calendar.getInstance()

            //Le suma 2 minutos a esa hora, es decir si son las 8:34, le suma a 8:36

            calendario.add(Calendar.MINUTE, 2)

            //Extraen la hora (formato 24 h) y los minutos de la hora ya sumada

            val hora = calendario.get(Calendar.HOUR_OF_DAY)
            val minutos = calendario.get(Calendar.MINUTE)

            /*
            Ahora creamos un Intent implícito que no indica qué app lo abre si no
            solo la acción (“poner una alarma”), y Android elige la app Reloj
             */

            val intentAlarma = Intent(AlarmClock.ACTION_SET_ALARM)

            // Le pasa al Reloj la hora y los minutos de la alarma

            intentAlarma.putExtra(AlarmClock.EXTRA_HOUR, hora)
            intentAlarma.putExtra(AlarmClock.EXTRA_MINUTES, minutos)

            // indica que cree la alarma directamente, sin abrir la pantalla del Reloj.

            intentAlarma.putExtra(AlarmClock.EXTRA_SKIP_UI, true)

            try {
                startActivity(intentAlarma)
            } catch (e: Exception) {
                Toast.makeText(this, "No hay ninguna aplicación de reloj", Toast.LENGTH_SHORT).show()
            }

        }

        //Boton de llamar, este irá al menu para que puedas llamar

        mainBinding.buttonMainActivityLlamar.setOnClickListener {

            if (telefono.isEmpty()) {
                Toast.makeText(this, "Primero guarda tu teléfono en Ajustes", Toast.LENGTH_SHORT).show()
            } else {
                val intentLlamada = Intent(this, LlamadaActivity::class.java)
                intentLlamada.putExtra("extra_telefono", telefono)
                intentLlamada.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                startActivity(intentLlamada)
            }

        }

        //Estas dos pantallas (Dados y Chistes) todavia no estan hechas, de momento solo avisan
        mainBinding.buttonMainActivityDados.setOnClickListener {
            Toast.makeText(this, "La pantalla de Dados todavía no está hecha", Toast.LENGTH_SHORT).show()
        }

        mainBinding.buttonMainActivityChistes.setOnClickListener {
            Toast.makeText(this, "La pantalla de Chistes todavía no está hecha", Toast.LENGTH_SHORT).show()
        }

    }

    /*
    Cuando volvemos desde Ajustes, como la pantalla principal ya estaba abierta, Android no la crea
    de nuevo, sino que nos manda el Intent nuevo por aqui. Si no lo cogieramos, la principal
    seguiria enseñando los datos viejos
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        cargarDatos(intent)
    }

    /*
    Esta funcion recoge los datos que llegan desde Ajustes.
    Primero mira si vienen en el Intent (putExtra). Si no vienen, por ejemplo porque la app
    se ha abierto de nuevo desde cero, los lee del cuaderno (SharedPreferences),
    asi que nunca se pierden. Al final actualiza el saludo
     */

    private fun cargarDatos(origen: Intent) {
        nombre = origen.getStringExtra("extra_nombre") ?: sharedFich.getString("nombre", "") ?: ""
        telefono = origen.getStringExtra("extra_telefono") ?: sharedFich.getString("numero_de_telefono", "") ?: ""
        url = origen.getStringExtra("extra_url") ?: sharedFich.getString("web_url", "") ?: ""
        fecha = origen.getStringExtra("extra_fecha") ?: sharedFich.getString("fecha_nacimiento", "") ?: ""

        mostrarNombre = if (origen.hasExtra("extra_mostrar_nombre")) {
            origen.getBooleanExtra("extra_mostrar_nombre", true)
        } else {
            sharedFich.getBoolean("mostrar_nombre", true)
        }

        actualizarSaludo()
    }

    /*
    Aqui escribimos el texto de arriba de la pantalla. Si el usuario dejó marcada la opcion
    "Mostrar mi nombre", saludamos con su nombre. Y si hay fecha de nacimiento guardada,
    en una segunda linea le decimos la edad que tiene \n significa salto de linea
     */

    private fun actualizarSaludo() {
        var saludo = if (mostrarNombre && nombre.isNotEmpty()) {
            "¡Hola, $nombre!"
        } else {
            "¡Hola!"
        }

        if (fecha.isNotEmpty()) {
            saludo += "\nTienes ${calcularEdad(fecha)} años"
        }

        mainBinding.textViewMainActivitySaludo.text = saludo
    }

    /*
    La fecha esta guardada como texto "dia/mes/año". La partimos por las barras y sacamos los 3 numeros.
    La edad es el año de hoy menos el año de nacimiento, pero si este año todavia no ha llegado
    su cumpleaños, le restamos 1 porque aun no los ha cumplido.
    PERO CUIDADO los meses de Calendar empiezan en 0, por eso a hoy le sumamos 1 para compararlo con el mes guardado
     */

    private fun calcularEdad(fechaNacimiento: String): Int {
        val partes = fechaNacimiento.split("/")
        val diaNac = partes[0].toInt()
        val mesNac = partes[1].toInt()
        val anioNac = partes[2].toInt()

        val hoy = Calendar.getInstance()
        var edad = hoy.get(Calendar.YEAR) - anioNac
        val mesHoy = hoy.get(Calendar.MONTH) + 1
        val diaHoy = hoy.get(Calendar.DAY_OF_MONTH)

        if (mesHoy < mesNac || (mesHoy == mesNac && diaHoy < diaNac)) {
            edad--
        }
        return edad
    }
}