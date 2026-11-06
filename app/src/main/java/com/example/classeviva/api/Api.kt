package com.example.classeviva.api

import com.google.gson.JsonElement
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.net.CookieManager
import java.net.CookiePolicy

val cookieManager = CookieManager().apply {
    setCookiePolicy(CookiePolicy.ACCEPT_ALL)
}

val okHttpClient = OkHttpClient.Builder()
    .cookieJar(okhttp3.JavaNetCookieJar(cookieManager))
    .build()

val gson = GsonConverterFactory.create()

val authRetrofit = Retrofit.Builder()
    .baseUrl("https://web.spaggiari.eu/")
    .client(okHttpClient)
    .addConverterFactory(gson)
    .build()

val apiRetrofit = Retrofit.Builder()
    .baseUrl("https://web.spaggiari.eu/rest/w1/")
    .client(okHttpClient)
    .addConverterFactory(gson)
    .build()

val authApi = authRetrofit.create(AuthApi::class.java)
val classeVivaApi = apiRetrofit.create(ClasseVivaApi::class.java)

// data

data class ApiResponse<T>(
    val data: T? = null
)

data class WhoAmI(
    val id: String? = null,
    val account_type: String? = null,
    val sede_codice: String? = null,
    val anno_scol: String? = null,
    val cognome: String? = null,
    val nome: String? = null,
    val classe_ident: String? = null,
    val classe_desc: String? = null,
    val data_nascita: String? = null,
    val codice_fisc: String? = null,
    val email: String? = null,
    val schoolpass: String? = null,
)

data class Grade(
    val subjectId: Int? = null,
    val subjectDesc: String? = null,
    val evtDate: String? = null,
    val decimalValue: Double? = null,
    val displayValue: String? = null,
    val periodPos: Int? = null,
    val periodDesc: String? = null,
    val componentPos: Int? = null,
    val teacherName: String? = null,
    val noAverage: Boolean? = null
)

// interfaccie

interface ClasseVivaApi {
    @GET("misc/whoami")
    suspend fun whoAmI(): Response<WhoAmI>

    @GET("students/{studentId}/grades26")
    suspend fun grades(
        @Path("studentId") studentId: Int
    ): Response<List<Grade>>

 /*   @GET("students/{studentId}/lessons/{dateFrom}/{dateTo}")
    suspend fun lessons(
        @Path("studentId") studentId: Int,
        @Path("dateFrom") dateFrom: String,
        @Path("dateTo") dateTo: String
    ): Response<List<Lesson>>

    @GET("students/{studentId}/homeworks/index")
    suspend fun homeworks(
        @Path("studentId") studentId: Int
    ): Response<List<Homework>>

    @GET("students/{studentId}/absences/details/{dateFrom}/{dateTo}")
    suspend fun absences(
        @Path("studentId") studentId: Int,
        @Path("dateFrom") dateFrom: String,
        @Path("dateTo") dateTo: String
    ): Response<List<Absence>>      */
}


// funzioni

suspend fun whoAmI(): WhoAmI {
    val response = classeVivaApi.whoAmI()

    if (!response.isSuccessful) {
        throw Exception("whoAmI request failed: HTTP ${response.code()}")
    }

    return response.body() ?: throw Exception("whoAmI returned an empty response")
}