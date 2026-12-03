package com.samusprax.classeviva.api

import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

// data

data class LoginResponse(
    val time: String? = null,
    val data: LoginData? = null,
    val error: List<JsonElement> = emptyList()
)

data class LoginData(
    val auth: Auth? = null
)

data class Auth(
    val verified: Boolean? = null,
    val loggedIn: Boolean? = null
)

// interfaccia

interface AuthApi {
    @FormUrlEncoded
    @POST("auth-p7/app/default/AuthApi4.php?a=aLoginPwd")
    suspend fun login(
        @Field("uid") username: String,
        @Field("pwd") password: String,
        @Field("cid") schoolCode: String = "",
        @Field("pin") pin: String = "",
        @Field("target") target: String = ""
    ): Response<LoginResponse>

    /*@FormUrlEncoded
    @POST("auth-p7/app/default/AuthApi4.php?a=aLoginSam")
    suspend fun chooseAccount(                   piu di un account
        @Field("uid") account: String
    ): Response<LoginResponse> */
}

// funzione login

suspend fun login(username: String, password: String): LoginResponse {
    val response = authApi.login(username,password)

    if (!response.isSuccessful) {
        val errorBody = response.errorBody()?.string()
        throw Exception("Login failed: HTTP ${response.code()} — $errorBody")
    }

    val result = response.body()
        ?: throw Exception("Login returned an empty response")

    if (result.data?.auth?.loggedIn != true) {
        throw Exception("Login failed: ${result.error}")
    }

    return result
}
