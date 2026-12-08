package com.androidquest.weathermate.domain

/** Converte o código WMO devolvido pela Open-Meteo numa descrição em português. */
fun describeWeatherCode(code: Int): String = when (code) {
    0 -> "Céu limpo"
    1 -> "Quase limpo"
    2 -> "Parcialmente nublado"
    3 -> "Nublado"
    45, 48 -> "Nevoeiro"
    51, 53, 55 -> "Chuvisco"
    56, 57 -> "Chuvisco gelado"
    61, 63, 65 -> "Chuva"
    66, 67 -> "Chuva gelada"
    71, 73, 75, 77 -> "Neve"
    80, 81, 82 -> "Aguaceiros"
    85, 86 -> "Aguaceiros de neve"
    95, 96, 99 -> "Trovoada"
    else -> "Desconhecido"
}
