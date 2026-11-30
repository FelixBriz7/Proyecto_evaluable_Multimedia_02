package com.evaluable.app_tema_2

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.evaluable.app_tema_2.databinding.ActivityConfigBinding
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.util.Calendar

class Config_Activity : AppCompatActivity() {

    //Componentes con ViewBinding
    private lateinit var configBinding: ActivityConfigBinding

    //Variable para guardar todos los datos de la app
    private lateinit var sharedFich: SharedPreferences

    /*
        Usamos variables con etiquetas para guardar y poder recuperar los datos
        que se guardan mediante el usuario lo valla poniendo
     */

    private val nameSharedFich = "shared_fich"
    private val nameSharedPhone = "numero_de_telefono"
    private val nameSharedURL = "web_url"

    //Etiquetas nuevas: son los nombres con los que apuntamos en el cuaderno el nombre, la fecha y el tiempo de la tirada
    private val nameSharedNombre = "nombre"
    private val nameSharedFecha = "fecha_nacimiento"
    private val nameSharedTiempo = "tiempo_tirada"

    //Etiquetas de los radios y los checks: cuantos dados quiere y que cosas quiere que se lean en voz alta
    private val nameSharedDados = "num_dados"
    private val nameSharedVozChistes = "voz_chistes"
    private val nameSharedVozDados = "voz_dados"
    private val nameSharedMostrarNombre = "mostrar_nombre"

    /*
    Aquí vamos a guardar la fecha que el usuario elija en el calendario (DatePicker).
    La dejamos vacia ("") porque al principio todavia no ha elegido ninguna,
    y luego se rellena con el formato dia/mes/año
     */
    private var fechaElegida = ""

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        //Funcion con la que vamos a inflar las vistas
        configBinding = ActivityConfigBinding.inflate(layoutInflater)
        setContentView(configBinding.root)

        /*
        Esta linea le dice andorid que genere o busque el archivo donde se guardan
        los datos de la aplicación,es decir como una mini memoria.
        Es como un especie de cuaderno donde va apuntar las cosas
        que el usuario guarde
         */

        sharedFich = getSharedPreferences(nameSharedFich, Context.MODE_PRIVATE)

        /*
        SPINNER CON ADAPTADOR

        El Spinner es la lista desplegable donde el usuario elige cuantos segundos dura la tirada.
        Pero el Spinner por si solo no sabe que textos mostrar, por eso necesita un adaptador.
        El adaptador es como el que coge la lista de textos (1 segundo, 2 segundos, 3 segundos)
        y se los va dando al Spinner uno a uno para que los pinte en pantalla.

        Las dos lineas de R.layout son los diseños que creamos nosotros:
        item_spinner es como se ve cuando esta cerrado, y item_spinner_dropdown es como
        se ve la lista cuando la abrimos
         */

        val tiempos = listOf("1 segundo", "2 segundos", "3 segundos")
        val adaptador = ArrayAdapter(this, R.layout.item_spinner, tiempos)
        adaptador.setDropDownViewResource(R.layout.item_spinner_dropdown)
        configBinding.spinnerTiempoConfig.adapter = adaptador

        /*
        En caso de que hubiera datos guardados este lo mostrará en pantalla

        Es decir si existe algun dato guardado lo devuelve, para no tener que poner los mimos datos
        siempre, pero en caso de que yo existan o haya datos, este lo dejará en vacio ("")
         */

        configBinding.editTextNombreConfig.setText(sharedFich.getString(nameSharedNombre, ""))
        configBinding.editTextPhoneConfig.setText(sharedFich.getString(nameSharedPhone, ""))
        configBinding.editTextTextURLConfig.setText(sharedFich.getString(nameSharedURL, ""))

        /*
        Lo mismo con la fecha, si ya habia una guardada, la recuperamos y la ponemos
        en el texto del boton, para que el usuario vea que ya la eligió
         */
        fechaElegida = sharedFich.getString(nameSharedFecha, "") ?: ""
        if (fechaElegida.isNotEmpty()) {
            configBinding.buttonFechaConfig.text = fechaElegida
        }

        /*
        Y lo mismo con el tiempo de la tirada. Si no hay nada guardado, por defecto ponemos 2 segundos.
        PERO CUIDADO, el Spinner cuenta las posiciones desde 0 es decir la primera es la 0, la segunda la 1
        y nosotros guardamos 1, 2 o 3 segundos, por eso le restamos 1
         */
        val tiempoGuardado = sharedFich.getInt(nameSharedTiempo, 2).coerceIn(1, 3)
        configBinding.spinnerTiempoConfig.setSelection(tiempoGuardado - 1)

        /*
        RADIOBUTTONS

        Los radios estan dentro de un RadioGroup, que es como una caja que solo deja
        tener marcado uno a la vez. Si habia un numero de dados guardado, marcamos ese radio.
        Si no habia nada guardado, por defecto marcamos los 3 dados
         */
        when (sharedFich.getInt(nameSharedDados, 3)) {
            1 -> configBinding.radioDados1Config.isChecked = true
            2 -> configBinding.radioDados2Config.isChecked = true
            else -> configBinding.radioDados3Config.isChecked = true
        }

        /*
        CHECKBOX

        Cada check es un interruptor de si/no (true/false). Recuperamos lo que el usuario dejo
        guardado. Si no habia nada, por defecto los dejamos todos marcados (true)
         */
        configBinding.checkBoxVozChistesConfig.isChecked = sharedFich.getBoolean(nameSharedVozChistes, true)
        configBinding.checkBoxVozDadosConfig.isChecked = sharedFich.getBoolean(nameSharedVozDados, true)
        configBinding.checkBoxMostrarNombreConfig.isChecked = sharedFich.getBoolean(nameSharedMostrarNombre, true)

        //Cuando el usuario pulsa el boton de la fecha, se abre el calendario
        configBinding.buttonFechaConfig.setOnClickListener {
            mostrarDatePicker()
        }

        //Configuración del boton

        configBinding.buttonGuardarConfig.setOnClickListener {

            //Estas variables es donde guardan los datos escritos por el usuario y quitanfo los espacios
            // del principio y final para para evitrar el minimo de errores

            val nombre = configBinding.editTextNombreConfig.text.toString().trim()
            val telefono = configBinding.editTextPhoneConfig.text.toString().trim()
            val url = configBinding.editTextTextURLConfig.text.toString().trim()

            when {
                //Si el nombre esta vacio, le avisamos y no dejamos que guarde
                nombre.isEmpty() -> {
                    Toast.makeText(this, "Debes de introducir tu nombre", Toast.LENGTH_SHORT).show()
                }

                telefono.isEmpty() -> {
                    Toast.makeText(this, "Debes de introducir un numero de telefono", Toast.LENGTH_SHORT).show()
                }
                //Distinto de true
                !esTelefonoEspanol(telefono) -> {
                    Toast.makeText(this, "Telefono no válido, debe ser un numero Español", Toast.LENGTH_SHORT).show()
                }

                url.isEmpty() -> {
                    Toast.makeText(this, "Debes de introducir una url", Toast.LENGTH_SHORT).show()
                }

                !esURLValida(url) -> {
                    Toast.makeText(this, "La URL no es valida. Ejemplo: https://www.google.com", Toast.LENGTH_LONG).show()
                }

                //Si todavia no ha elegido la fecha en el calendario, tambien le avisamos
                fechaElegida.isEmpty() -> {
                    Toast.makeText(this, "Debes de elegir tu fecha de nacimiento", Toast.LENGTH_SHORT).show()
                }

                else -> {
                    // Guardamos el teléfono en formato internacional Español
                    val telefonoFinal = formatearTelefono(telefono)

                    /*
                    Aqui miramos que opcion tiene elegida el Spinner. Nos da la posicion (0, 1 o 2)
                    y le sumamos 1 para tener los segundos de verdad (1, 2 o 3)
                     */
                    val tiempo = configBinding.spinnerTiempoConfig.selectedItemPosition + 1

                    /*
                    Aqui miramos cual de los radios esta marcado. checkedRadioButtonId nos dice
                    el id del radio que esta marcado en ese momento, y segun cual sea, apuntamos 1, 2 o 3 dados
                     */
                    val numDados = when (configBinding.radioGroupDadosConfig.checkedRadioButtonId) {
                        R.id.radio_Dados1_Config -> 1
                        R.id.radio_Dados2_Config -> 2
                        else -> 3
                    }

                    //Y de los checks, isChecked nos dice si esta marcado (true) o no (false)
                    val vozChistes = configBinding.checkBoxVozChistesConfig.isChecked
                    val vozDados = configBinding.checkBoxVozDadosConfig.isChecked
                    val mostrarNombre = configBinding.checkBoxMostrarNombreConfig.isChecked

                    // Guardamos en SharedPreferences, es decir apuntamos todo en el cuaderno
                    val editor = sharedFich.edit()
                    editor.putString(nameSharedNombre, nombre)
                    editor.putString(nameSharedPhone, telefonoFinal)
                    editor.putString(nameSharedURL, url)
                    editor.putString(nameSharedFecha, fechaElegida)
                    editor.putInt(nameSharedTiempo, tiempo)
                    editor.putInt(nameSharedDados, numDados)
                    editor.putBoolean(nameSharedVozChistes, vozChistes)
                    editor.putBoolean(nameSharedVozDados, vozDados)
                    editor.putBoolean(nameSharedMostrarNombre, mostrarNombre)
                    editor.apply()

                    //Abrir Main_Activity con Intent y pasar datos con putExtra

                    val intent = Intent(this, MainActivity::class.java)
                    intent.putExtra("extra_nombre", nombre)
                    intent.putExtra("extra_telefono", telefonoFinal)
                    intent.putExtra("extra_url", url)
                    intent.putExtra("extra_fecha", fechaElegida)
                    intent.putExtra("extra_tiempo", tiempo)
                    intent.putExtra("extra_dados", numDados)
                    intent.putExtra("extra_voz_chistes", vozChistes)
                    intent.putExtra("extra_voz_dados", vozDados)
                    intent.putExtra("extra_mostrar_nombre", mostrarNombre)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    startActivity(intent)
                }
            }
        }
    }

    /*
    DATEPICKER

    Esta funcion es la que abre el calendario para que el usuario elija su fecha de nacimiento.
    Cuando el usuario elige un dia y acepta, Android nos devuelve el año, el mes y el dia,
    y nosotros los juntamos en un texto con el formato dia/mes/año.

    Ojo con los meses: Android los cuenta desde 0 (enero es 0, febrero es 1...),
    por eso cuando lo mostramos le sumamos 1.
     */

    private fun mostrarDatePicker() {
        //Calendar nos da la fecha de hoy, que la usamos de punto de partida
        val hoy = Calendar.getInstance()

        //Si no hay fecha elegida, el calendario se abre en una fecha de hace 20 años, para no tener que ir hacia atras mucho rato
        var anio = hoy.get(Calendar.YEAR) - 20
        var mes = hoy.get(Calendar.MONTH)
        var dia = hoy.get(Calendar.DAY_OF_MONTH)

        /*
        Pero si ya habia una fecha elegida, el calendario se abre justo en esa fecha.
        Como la tenemos guardada como texto "dia/mes/año", la partimos por las barras (/)
        y sacamos cada numero por separado
         */
        if (fechaElegida.isNotEmpty()) {
            val partes = fechaElegida.split("/")
            dia = partes[0].toInt()
            mes = partes[1].toInt() - 1
            anio = partes[2].toInt()
        }

        //Aqui se crea el calendario y lo que ponemos entre llaves es lo que pasa cuando el usuario acepta
        val dialogo = DatePickerDialog(this, { _, anioElegido, mesElegido, diaElegido ->
            //padStart sirve para que el dia y el mes siempre tengan 2 numeros (5 pasa a ser 05)
            fechaElegida = diaElegido.toString().padStart(2, '0') + "/" +
                    (mesElegido + 1).toString().padStart(2, '0') + "/" + anioElegido
            //Ponemos la fecha elegida como texto del boton, para que el usuario la vea
            configBinding.buttonFechaConfig.text = fechaElegida
        }, anio, mes, dia)

        //Esto es para que no se pueda elegir un dia que todavia no ha llegado (nadie nace en el futuro)
        dialogo.datePicker.maxDate = System.currentTimeMillis()
        dialogo.show()
    }

    /*
    Metodos Cruds con lo que verificamos si la url, o el
    telefono movil son correstas, para evitar el minimo de los fallos
     */

    //Validacion de telefono

    private fun esTelefonoEspanol(telefono: String): Boolean {
        val phoneUtil = PhoneNumberUtil.getInstance()
        return try {
            val numero = phoneUtil.parse(telefono, "ES")
            phoneUtil.isValidNumberForRegion(numero, "ES")
        } catch (e: NumberParseException) {
            false
        }
    }

    private fun formatearTelefono(telefono: String): String {
        val telefonoMovil = PhoneNumberUtil.getInstance()
        val numero = telefonoMovil.parse(telefono, "ES")
        return telefonoMovil.format(numero, PhoneNumberUtil.PhoneNumberFormat.E164)
    }

    /*
    Android trae ya hecha una expresión regular
    que describe cómo es una dirección web válida
     */

    private fun esURLValida(url: String): Boolean {
        val empiezaHTTPS = url.startsWith("https://")
        return empiezaHTTPS && Patterns.WEB_URL.matcher(url).matches()
    }
}