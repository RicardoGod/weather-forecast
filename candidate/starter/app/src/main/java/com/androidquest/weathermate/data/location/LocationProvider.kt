package com.androidquest.weathermate.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Erro de localização com mensagem pensada para o utilizador. */
class LocationException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Obtém a posição atual do celular. A permissão tem de ser pedida antes pela UI.
 */
class LocationProvider(context: Context) {

    private val client = LocationServices.getFusedLocationProviderClient(context.applicationContext)

    @SuppressLint("MissingPermission") // a UI verifica a permissão antes de chamar
    suspend fun currentLocation(): Location = suspendCancellableCoroutine { continuation ->
        val cancellation = CancellationTokenSource()
        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY)
            .setMaxUpdateAgeMillis(60_000)
            .build()

        client.getCurrentLocation(request, cancellation.token)
            .addOnSuccessListener { location ->
                if (location != null) {
                    continuation.resume(location)
                } else {
                    continuation.resumeWithException(
                        LocationException("Não foi possível obter a localização. Ative o GPS e tente de novo.")
                    )
                }
            }
            .addOnFailureListener { error ->
                continuation.resumeWithException(
                    LocationException("Erro ao obter a localização.", error)
                )
            }

        continuation.invokeOnCancellation { cancellation.cancel() }
    }
}
