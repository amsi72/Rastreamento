// data/remote/CorreiosApi.kt
interface CorreiosApi {
    @GET("srorastro/v1/objetos/{codigo}")
    suspend fun rastrear(
        @Path("codigo") codigo: String,
        @Query("resultado") resultado: String = "T",
        @Header("Authorization") token: String
    ): CorreiosResponse
}

object ApiClient {
    private const val BASE = "https://api.correios.com.br/"
    val correios: CorreiosApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE)
            .addConverterFactory(GsonConverterFactory.create())
            .client(OkHttpClient.Builder()
                .addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                })
                .build())
            .build()
            .create(CorreiosApi::class.java)
    }
}