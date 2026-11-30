package com.evaluable.app_tema_2

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.evaluable.app_tema_2.databinding.ActivityDadosBinding
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class DadosActivity : AppCompatActivity() {

    //Componentes con ViewBinding
    private lateinit var dadosBinding: ActivityDadosBinding

    //Objeto que se encarga de hablar (lo usamos para decir el resultado en voz alta)
    private lateinit var textToSpeech: TextToSpeech

    /*
    El handler es el mensajero que lleva las ordenes al hilo principal, que es el unico
    que puede cambiar lo que se ve en pantalla. El ejecutor es el trabajador que
    programa las tiradas por tiempo, sin bloquear la app
     */
    private val handler = Handler(Looper.getMainLooper())
    private var ejecutor: ScheduledExecutorService? = null

    /*
    Datos que vienen de Ajustes. Les ponemos un valor por defecto por si el usuario
    todavia no ha guardado nada
     */
    private var tiempo = 2
    private var numDados = 3
    private var vozDados = true

    //Aqui guardamos lo que ha salido en cada dado (empiezan todos en 1)
    private val valores = IntArray(3) { 1 }

    //Los 3 dados de la pantalla, para poder recorrerlos de uno en uno
    private lateinit var imagenes: List<ImageView>

    //Los dibujos de las 6 caras. La posicion 0 es el dado 1, la 1 es el dado 2, etc.
    private val caras = intArrayOf(
        R.drawable.dado_1,
        R.drawable.dado_2,
        R.drawable.dado_3,
        R.drawable.dado_4,
        R.drawable.dado_5,
        R.drawable.dado_6
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        dadosBinding = ActivityDadosBinding.inflate(layoutInflater)
        setContentView(dadosBinding.root)

        /*
        Leemos del cuaderno (SharedPreferences) lo que el usuario eligió en Ajustes:
        cuantos segundos dura la tirada, cuantos dados quiere y si quiere que se lea el resultado.
        coerceIn sirve para que el numero siempre este entre 1 y 3 aunque haya algo raro guardado
         */
        val sharedFich = getSharedPreferences("shared_fich", Context.MODE_PRIVATE)
        tiempo = sharedFich.getInt("tiempo_tirada", 2).coerceIn(1, 3)
        numDados = sharedFich.getInt("num_dados", 3).coerceIn(1, 3)
        vozDados = sharedFich.getBoolean("voz_dados", true)

        imagenes = listOf(
            dadosBinding.imageViewDadosDado1,
            dadosBinding.imageViewDadosDado2,
            dadosBinding.imageViewDadosDado3
        )

        //Si el usuario eligió menos de 3 dados, escondemos los que sobran (GONE los quita del todo)
        for (i in 0 until 3) {
            if (i >= numDados) {
                imagenes[i].visibility = View.GONE
            }
        }

        configurarTextToSpeech()

        //Al pulsar el cubilete se tiran los dados
        dadosBinding.imageViewDadosCubilete.setOnClickListener {
            tirarDados()
        }

        //Boton para volver a la pantalla principal. finish() cierra esta pantalla y se ve la anterior
        dadosBinding.buttonDadosVolver.setOnClickListener {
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
                //Forzamos el idioma a español de España, para que lea siempre en español aunque el movil este en otro idioma
                textToSpeech.language = Locale.forLanguageTag("es-ES")
            }
        })
    }

    //Esta funcion hace que el movil diga el texto que le pasamos en voz alta
    private fun hablar(texto: String) {
        textToSpeech.speak(texto, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    /*
    TIRAR LOS DADOS

    Funciona como en el ejemplo de clase:
    1. Bloqueamos el cubilete (para que no lo pulsen dos veces mientras se tiran) y escondemos el total.
    2. Programamos varios cambios de dados, uno cada 200 milisegundos, durante el tiempo que
       eligió el usuario en Ajustes. Si eligió 2 segundos son 2000 / 200 = 10 cambios.
    3. El ultimo trabajo es mostrar el resultado, un poquito despues de que acabe el ultimo cambio.
    4. Cada trabajo se ejecuta en el hilo del trabajador, pero lo que cambia la pantalla lo pasamos
       por handler.post, que es quien tiene permiso para tocarla.
    5. shutdown() significa "no aceptes mas trabajos nuevos", pero los ya programados se siguen haciendo.
     */

    private fun tirarDados() {
        dadosBinding.imageViewDadosCubilete.isEnabled = false
        dadosBinding.imageViewDadosCubilete.alpha = 0.5f
        dadosBinding.textViewDadosResultado.visibility = View.INVISIBLE

        val intervalo = 200L
        val cambios = (tiempo * 1000L / intervalo).toInt()

        val nuevoEjecutor = Executors.newSingleThreadScheduledExecutor()
        ejecutor = nuevoEjecutor

        for (i in 1..cambios) {
            nuevoEjecutor.schedule({
                handler.post { cambiarDados() }
            }, intervalo * i, TimeUnit.MILLISECONDS)
        }

        //El ultimo hilo es mostrar el resultado
        nuevoEjecutor.schedule({
            handler.post { mostrarResultado() }
        }, tiempo * 1000L + 300L, TimeUnit.MILLISECONDS)

        nuevoEjecutor.shutdown()
    }

    /*
    Cambia el valor de cada dado a uno al azar entre 1 y 6 (el 7 no cuenta, por eso se pone nextInt(1, 7))
    y le pone el dibujo de esa cara. Solo cambia los dados que el usuario eligió en Ajustes
     */

    private fun cambiarDados() {
        for (i in 0 until numDados) {
            valores[i] = Random.nextInt(1, 7)
            imagenes[i].setImageResource(caras[valores[i] - 1])
        }
    }

    /*
    Cuando acaba la tirada: sumamos los dados que estan en juego, enseñamos el total,
    volvemos a activar el cubilete y, si el usuario dejó marcada la opcion en Ajustes, lo decimos en voz alta
     */

    private fun mostrarResultado() {
        val suma = valores.take(numDados).sum()

        dadosBinding.textViewDadosResultado.text = "Total: $suma"
        dadosBinding.textViewDadosResultado.visibility = View.VISIBLE

        dadosBinding.imageViewDadosCubilete.isEnabled = true
        dadosBinding.imageViewDadosCubilete.alpha = 1f

        if (vozDados) {
            hablar("Has sacado $suma")
        }
    }

    /*
    Al cerrar la pantalla limpiamos todo, paramos los trabajos que queden pendientes,
    quitamos los mensajes del handler y apagamos el locutor, para que no quede nada funcionando por detras
     */

    override fun onDestroy() {
        ejecutor?.shutdownNow()
        handler.removeCallbacksAndMessages(null)

        //Si hemos inicializado la propiedad textToSpeech, es porque existe
        if (::textToSpeech.isInitialized) {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
        super.onDestroy()
    }
}