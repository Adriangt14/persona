package com.example.persona
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ServicioApi {
    @GET("personas")
    suspend fun obtenerPersonas(): List<Persona>

    @POST("personas")
    suspend fun guardarPersona(@Body persona: Persona): Persona
}