package com.example.gamevault.data.remote

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MockDataInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        // Try network request. When Wi-Fi/internet is off, chain.proceed() throws IOException.
        val response = try {
            chain.proceed(request)
        } catch (e: Exception) {
            throw e
        }

        val mockJson = """
            [
                {
                    "id": 1,
                    "title": "ARK: Survival Evolved",
                    "genre": "Survival",
                    "rating": 4.3,
                    "releaseYear": 2017,
                    "description": "Stranded on the shores of a mysterious island, you must learn to survive, tame primeval creatures, and build a shelter."
                },
                {
                    "id": 2,
                    "title": "Detroit: Become Human",
                    "genre": "Adventure",
                    "rating": 4.7,
                    "releaseYear": 2018,
                    "description": "Travel to the near-future metropolis of Detroit, where androids and humans live in a fragile, emotion-fueled balance."
                },
                {
                    "id": 3,
                    "title": "Dark Souls III",
                    "genre": "Action RPG",
                    "rating": 4.8,
                    "releaseYear": 2016,
                    "description": "Journey into a realm filled with colossal enemies and dangerous environments as the fire fades and world falls into ruin."
                },
                {
                    "id": 4,
                    "title": "Hollow Knight",
                    "genre": "Metroidvania",
                    "rating": 4.8,
                    "releaseYear": 2017,
                    "description": "Forge your own path in Hollow Knight! An epic action adventure through a vast ruined kingdom of insects and heroes."
                },
                {
                    "id": 5,
                    "title": "Kenshi",
                    "genre": "RPG",
                    "rating": 4.6,
                    "releaseYear": 2018,
                    "description": "A free-roaming squad-based RPG focusing on open-ended sandbox gameplay features rather than a linear story."
                },
                {
                    "id": 6,
                    "title": "Monster Hunter Rise",
                    "genre": "Action RPG",
                    "rating": 4.6,
                    "releaseYear": 2021,
                    "description": "Rise to the challenge and join the hunt! Take down fearsome monsters and craft new weapons and armor."
                },
                {
                    "id": 7,
                    "title": "Subnautica",
                    "genre": "Survival",
                    "rating": 4.7,
                    "releaseYear": 2018,
                    "description": "Descend into the depths of an alien underwater world filled with wonder and peril. Craft equipment, pilot submarines, and outsmart wildlife."
                },
                {
                    "id": 8,
                    "title": "Sons of the Forest",
                    "genre": "Survival Horror",
                    "rating": 4.4,
                    "releaseYear": 2024,
                    "description": "Sent to find a missing billionaire on a remote island, you find yourself in a cannibal-infested hellscape in this survival horror simulator."
                },
                {
                    "id": 9,
                    "title": "Stardew Valley",
                    "genre": "Simulation",
                    "rating": 4.9,
                    "releaseYear": 2016,
                    "description": "You've inherited your grandfather's old farm plot in Stardew Valley. Armed with hand-me-down tools and a few coins, you set out to begin your new life."
                },
                {
                    "id": 10,
                    "title": "Terraria",
                    "genre": "Sandbox",
                    "rating": 4.8,
                    "releaseYear": 2011,
                    "description": "Dig, fight, explore, build! Nothing is impossible in this action-packed adventure game. The world is your canvas and the ground itself is your paint."
                }
            ]
        """.trimIndent()

        return response.newBuilder()
            .code(200)
            .message("OK")
            .body(mockJson.toResponseBody("application/json".toMediaType()))
            .build()
    }
}

object RetrofitClient {
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(MockDataInterceptor())
            .build()
    }

    val apiService: GameApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GameApiService::class.java)
    }
}
