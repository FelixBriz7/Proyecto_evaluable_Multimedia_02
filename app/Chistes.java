package com.evaluable.app_tema_2

import kotlin.random.Random

/*
Un object es una clase que solo existe una vez, y no hace falta crearla con "Chistes()".
Aqui guardamos la lista de chistes y una funcion que devuelve uno al azar.
Lo llamamos directamente con Chistes.aleatorio()
 */
object Chistes {

        private val lista = listOf(
                "¿Por qué los programadores prefieren el modo oscuro? Porque la luz atrae a los bugs.",
                "Un SQL entra en un bar, se acerca a dos mesas y pregunta: ¿puedo unirme?",
                "¿Cuántos programadores hacen falta para cambiar una bombilla? Ninguno, eso es un problema de hardware.",
                "¿Qué le dice un bit a otro? Nos vemos en el bus.",
                "¿Por qué el programador no iba a la playa? Porque no encontraba el comando para salir de Vim.",
                "¿Cuál es el café favorito de un programador? El Java.",
                "Mi código funciona y no sé por qué. Mi código no funciona y tampoco sé por qué.",
                "¿Qué hace un programador en el gimnasio? Pull requests.",
                "¿Por qué los pájaros vuelan hacia el sur en invierno? Porque caminando tardarían mucho.",
                "¿Qué le dice un jardinero a otro? Disfrutemos mientras podamos."
        )

        //Guardamos cual fue el ultimo chiste que salio, para que no se repita dos veces seguidas
        private var ultimo = -1

        fun aleatorio(): String {
    var indice = Random.nextInt(lista.size)
    while (indice == ultimo) {
        indice = Random.nextInt(lista.size)
    }
    ultimo = indice
    return lista[indice]
}
}