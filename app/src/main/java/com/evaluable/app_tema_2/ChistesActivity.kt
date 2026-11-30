package com.evaluable.app_tema_2

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.evaluable.app_tema_2.databinding.ActivityChistesBinding
import java.util.Locale

class ChistesActivity : AppCompatActivity() {

    //Componentes con ViewBinding
    private lateinit var chistesBinding: ActivityChistesBinding

    //Objeto que se encarga de hablar (lo usamos para describir el boton y contar el chiste)
    private lateinit var textToSpeech: TextToSpeech

    //El handler es el mensajero que lleva las ordenes al hilo principal (el unico que puede cambiar la pantalla)
    private val handler = Handler(Looper.getMainLooper())

    //El hilo que espera mientras sale la barra de progreso
    private var hilo: Thread? = null

    //Si el usuario marco en Ajustes que quiere escuchar los chistes en voz alta
    private var vozChistes = true

    /*
    Para saber si el usuario ha pulsado el boton dos veces seguidas:
    guardamos el momento de la ultima pulsacion y, si la nueva llega en menos de 500 milisegundos, es doble pulsacion
     */
    private val TOUCH_MAX_TIME = 300
    private var touchLastTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        chistesBinding = ActivityChistesBinding.inflate(layoutInflater)
        setContentView(chistesBinding.root)

        //Leemos del cuaderno (SharedPreferences) si el usuario quiere que se lean los chistes en voz alta
        val sharedFich = getSharedPreferences("shared_fich", Context.MODE_PRIVATE)
        vozChistes = sharedFich.getBoolean("voz_chistes", true)

        configurarTextToSpeech()
        iniciarCarga()
        iniciarBoton()

        //Boton para volver a la pantalla principal. finish() cierra esta pantalla y se ve la anterior
        chistesBinding.buttonChistesVolver.setOnClickListener {
            finish()
        }
    }

    /*
    TextToSpeech

    Preparamos al "locutor". Cuando Android termina de arrancarlo nos avisa, y si no ha dado error
    le ponemos el idioma del movil (Locale.getDefault()), que en tu caso sera español
     */

    private fun configurarTextToSpeech() {
        textToSpeech = TextToSpeech(applicationContext, TextToSpeech.OnInitListener {
            if (it != TextToSpeech.ERROR) {
                textToSpeech.language = Locale.forLanguageTag("es-ES")            }
        })
    }

    //Esta funcion hace que el movil diga el texto que le pasamos en voz alta
    private fun hablar(texto: String) {
        textToSpeech.speak(texto, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    /*
    BARRA DE CARGA (ProgressBar), como en el ejemplo de clase

    1. Al entrar en la pantalla hacemos visible el ProgressBar y escondemos el boton,
       para que el usuario vea que algo esta cargando y no piense que la app se ha bloqueado.
    2. Un hilo espera 3 segundos (Thread.sleep) sin bloquear la pantalla.
    3. Cuando pasan, el handler (el mensajero) nos lleva al hilo principal, donde ya podemos
       tocar la pantalla, quitamos la barra y enseñamos otra vez el boton.
    4. Si el usuario dejo marcada la voz en Ajustes, el movil explica que hace la pantalla
     */

    private fun iniciarCarga() {
        chistesBinding.progressBarChistes.visibility = View.VISIBLE
        chistesBinding.textViewChistesTexto.visibility = View.INVISIBLE
        chistesBinding.buttonChistesContar.visibility = View.INVISIBLE

        hilo = Thread {
            try {
                Thread.sleep(3000)
            } catch (e: InterruptedException) {
                //Si la pantalla se cierra mientras se espera, paramos sin hacer nada mas
                return@Thread
            }

            handler.post {
                chistesBinding.progressBarChistes.visibility = View.GONE
                chistesBinding.textViewChistesTexto.visibility = View.VISIBLE
                chistesBinding.buttonChistesContar.visibility = View.VISIBLE

                if (vozChistes) {
                    hablar("Pantalla de chistes. Toca el botón una vez para oír qué hace, y dos veces seguidas para escuchar un chiste")
                }
            }
        }
        hilo?.start()
    }

    /*
    EL BOTON

    Sacamos la hora actual de la pulsacion y la comparamos con la anterior:
    - Si han pasado menos de 500 ms, es doble pulsacion: contamos un chiste.
    - Si no, es una sola pulsacion: el movil describe lo que hace el boton.
    Despues guardamos la hora para comparar con la siguiente pulsacion.
     */

    private fun iniciarBoton() {
        chistesBinding.buttonChistesContar.setOnClickListener {
            val ahora = System.currentTimeMillis()

            if (ahora - touchLastTime < TOUCH_MAX_TIME) {
                contarChiste()
            } else {
                if (vozChistes) {
                    hablar("Botón para escuchar un chiste. Púlsalo dos veces seguidas")
                }
            }

            touchLastTime = ahora
        }
    }

    /*
    Cogemos un chiste al azar del object Chistes, lo enseñamos en la tarjeta, es decir un texto y,
    si el usuario dejo marcada la voz en Ajustes, lo decimos en voz alta
     */

    private fun contarChiste() {
        val chiste = Chistes.aleatorio()
        chistesBinding.textViewChistesTexto.text = chiste

        if (vozChistes) {
            hablar(chiste)
        }
    }

    /*
    Al cerrar la pantalla limpiamos todo. Paramos el hilo si seguia esperando,
    quitamos los mensajes del handler y apagamos el locutor
     */

    override fun onDestroy() {
        hilo?.interrupt()
        handler.removeCallbacksAndMessages(null)

        //Si hemos inicializado la propiedad textToSpeech, es porque existe
        if (::textToSpeech.isInitialized) {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
        super.onDestroy()
    }
}