package com.anncode.aplicacioncontactos.restApi;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface RegistroApi {
    // 10.0.2.2 = tu computadora vista desde el emulador
    String URL_BASE = "http://10.0.2.2:3000/";

    @FormUrlEncoded
    @POST("registrar-usuario")
    Call<ResponseBody> registrarUsuario(@Field("id_dispositivo") String idDispositivo,
                                        @Field("id_usuario_instagram") String idUsuario);

    static RegistroApi crear() {
        return new Retrofit.Builder().baseUrl(URL_BASE).build().create(RegistroApi.class);
    }
}
