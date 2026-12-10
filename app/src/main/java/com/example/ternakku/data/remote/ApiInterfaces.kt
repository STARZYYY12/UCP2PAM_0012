package com.example.ternakku.data.remote

import com.example.ternakku.data.model.HewanDetailResponseDto
import com.example.ternakku.data.model.HewanListResponseDto
import com.example.ternakku.data.model.HewanRequestDto
import com.example.ternakku.data.model.HewanActionResponseDto
import com.example.ternakku.data.model.DeleteResponseDto
import com.example.ternakku.data.model.LoginRequestDto
import com.example.ternakku.data.model.LoginResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): LoginResponseDto
}

interface HewanApi {
    @GET("hewan")
    suspend fun getHewan(): HewanListResponseDto

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): HewanDetailResponseDto

    @POST("hewan")
    suspend fun createHewan(@Body body: HewanRequestDto): HewanActionResponseDto

    @PUT("hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body body: HewanRequestDto): HewanActionResponseDto

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): DeleteResponseDto
}
