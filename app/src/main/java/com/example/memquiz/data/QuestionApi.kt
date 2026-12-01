package com.example.memquiz.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

/** Pobieranie pytań z GitHuba przez Retrofit (zewnętrzna biblioteka, wymaganie b). */
interface QuestionApi {

    @GET("garfieldwroszko/memguiz-data/refs/heads/main/questions.json")
    suspend fun getQuestions(): List<Question>

    companion object {
        private const val BASE_URL = "https://raw.githubusercontent.com/"

        fun create(): QuestionApi =
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(QuestionApi::class.java)
    }
}
