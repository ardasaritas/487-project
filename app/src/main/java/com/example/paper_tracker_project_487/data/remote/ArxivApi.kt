package com.example.paper_tracker_project_487.data.remote

import com.example.paper_tracker_project_487.data.remote.dto.PapersResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path

// Retrofit turns this interface into real HTTP code. Each function is one request.
interface ArxivApi {

    // GET https://api.jsonbin.io/v3/b/{binId}/latest
    // "X-Bin-Meta: false" makes jsonbin send our JSON as it is, without its "record" wrapper.
    // suspend: the call waits without blocking the thread, so we can use it from a coroutine
    @GET("v3/b/{binId}/latest")
    suspend fun getPapers(
        @Path("binId") binId: String,
        @Header("X-Bin-Meta") meta: Boolean = false
    ): PapersResponse
}
