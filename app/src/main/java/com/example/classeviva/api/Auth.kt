package com.example.classeviva.api

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
//qua facciamo autenticazione

const val auth_url = "https://web.spaggiari.eu/auth-p7/app/default/AuthApi4.php?a=aLoginPwd"
// inizi retrofit?
val authRetrofit = Retrofit.Builder().build()
val authApi = authRetrofit.create(AuthApi::class.java)
// template di request con retrofit
interface AuthApi {
    @FormUrlEncoded
    @POST(auth_url)
    suspend fun login(
        @Field("uid") username: String,
        @Field("pwd") password: String,
        @Field("cid") schoolCode: String = "",
        @Field("pin") pin: String = "",
        @Field("target") target: String = ""
    ): Response<ResponseBody>
}