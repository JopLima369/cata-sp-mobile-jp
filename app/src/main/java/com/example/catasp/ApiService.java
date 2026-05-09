package com.example.catasp;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface ApiService {
    @GET("consulta/{regiao}/{cep}")
    Call<CollectionResponse> getCollectionSchedule(
        @Path("regiao") String regiao,
        @Path("cep") String cep
    );
}