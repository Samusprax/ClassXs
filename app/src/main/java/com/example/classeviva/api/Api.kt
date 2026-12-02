package com.example.classeviva.api

import com.google.gson.JsonElement
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.net.CookieManager
import java.net.CookiePolicy

import okhttp3.logging.HttpLoggingInterceptor

val cookieManager = CookieManager().apply {
    setCookiePolicy(CookiePolicy.ACCEPT_ALL)
}




val logging = HttpLoggingInterceptor(
    object : HttpLoggingInterceptor.Logger {
        override fun log(message: String) {
            android.util.Log.d("HTTP", message)
        }
    }
).apply {
    level = HttpLoggingInterceptor.Level.HEADERS
    redactHeader("Cookie")
    redactHeader("Authorization")
}






val okHttpClient = OkHttpClient.Builder()
    .cookieJar(okhttp3.JavaNetCookieJar(cookieManager))

    .addInterceptor(logging)

    .addInterceptor { chain ->
        val request = chain.request()
        val referer = if (request.url.encodedPath.endsWith("/AuthApi4.php")) {
            "https://web.spaggiari.eu/home/app/default/login.php?target=atv&mode="
        } else {"https://web.spaggiari.eu/fe/fam/"}
        chain.proceed(
            request.newBuilder()
                .header("User-Agent","Mozilla/5.0 (Macintosh; Intel Mac OS X 15.8; rv:159.0) Gecko/20100101 Firefox/159.0")
                //.header("Host", "https://web.spaggiari.eu")
                .header("Accept", "application/json")
                .header("Accept-Language", "en-US,en;q=0.9")
                .header("Referer", referer)
                .build()
        )
    }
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

data class AgendaResponse(
    val agenda: List<Agenda> = emptyList()
)

data class Agenda(
    val evtId: Int? = null,
    val evtCode: String? = null,
    val evtDatetimeBegin: String? = null,
    val evtDatetimeEnd: String? = null,
    val isFullDay: Boolean? = null,
    val notes: String? = null,
    val authorName: String? = null,
    val classDesc: String? = null,
    val subjectId: Int? = null,
    val subjectDesc: String? = null,
    val homeworkId: Int? = null
)


data class GradeResponse(
    val grade: List<Grade> = emptyList()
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

    @GET("students/{studentId}/agendav2/all/{dateFrom}/{dateTo}")
    suspend fun agenda(
        @Path("studentId") studentId: String,
        @Path("dateFrom") dateFrom: String,
        @Path("dateTo") dateTo: String
    ): Response<AgendaResponse>

    @GET("students/{studentId}/grades26")
    suspend fun grades(
        @Path("studentId") studentId: Int
    ): Response<GradeResponse>
}


// funzioni

suspend fun whoAmI(): WhoAmI {
    val response = classeVivaApi.whoAmI()

    if (!response.isSuccessful) {
        throw Exception("whoAmI request failed: HTTP ${response.code()}")
    }

    val result = response.body()
        ?: throw Exception("whoAmI returned an empty response")

    return result
}

suspend fun agenda(studentId: String, dateFrom: String, dateTo: String): List<Agenda> {
    val response = classeVivaApi.agenda(studentId, dateFrom, dateTo)

    if (!response.isSuccessful) {
        throw Exception("Agenda request failed: HTTP ${response.code()}")
    }

    val result = response.body()
        ?: throw Exception("Agenda request returned an empty response")

    return result.agenda
}

suspend fun grades(studentId: Int): List<Grade> {
    val response = classeVivaApi.grades(studentId)

    if (!response.isSuccessful) {
        throw Exception("Agenda request failed: HTTP ${response.code()}")
    }

    val result = response.body()
        ?: throw Exception("Agenda request returned an empty response")

    return result.grade
}