package com.semyqofu.exschool.data.api

import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HeaderMap
import retrofit2.http.POST
import retrofit2.http.Query

/** REST API endpoints for Gosuslugi / Моя школа account & diary data. */
interface MySchoolApi {

    @GET("auth-provider/check-session")
    fun checkSession(@HeaderMap headers: Map<String, String>): Call<ResponseBody>

    @GET("api/lk/v1/users/data")
    fun userData(@HeaderMap headers: Map<String, String>): Call<LkUserDataDto>

    @GET("api/myschool/v2/auth/student")
    fun authStudents(
        @Query("role") role: String = "student",
        @HeaderMap headers: Map<String, String>,
    ): Call<List<StudentDto>>

    @GET("api/myschool/v1/current_year")
    fun currentYear(@HeaderMap headers: Map<String, String>): Call<CurrentYearDto>

    @POST("api/myschool/v1/datamart")
    fun datamart(
        @Body body: List<DatamartQuery>,
        @HeaderMap headers: Map<String, String>,
    ): Call<List<DatamartBlockDto>>
}
