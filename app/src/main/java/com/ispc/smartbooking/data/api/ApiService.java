package com.ispc.smartbooking.data.api;

import com.ispc.smartbooking.data.model.AuthResponse;
import com.ispc.smartbooking.data.model.LoginRequest;
import com.ispc.smartbooking.data.model.LogoutRequest;
import com.ispc.smartbooking.data.model.MensajeRequest;
import com.ispc.smartbooking.data.model.Perfil;
import com.ispc.smartbooking.data.model.PerfilUpdate;
import com.ispc.smartbooking.data.model.RefreshRequest;
import com.ispc.smartbooking.data.model.RegisterRequest;
import com.ispc.smartbooking.data.model.Reserva;
import com.ispc.smartbooking.data.model.ReservaRequest;
import com.ispc.smartbooking.data.model.SalaTexto;
import com.ispc.smartbooking.data.model.UsuarioAdmin;
import com.ispc.smartbooking.data.model.UsuarioPatch;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {

    @POST("api/auth/register/")
    Call<Void> register(@Body RegisterRequest request);

    @POST("api/auth/login/")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("api/auth/refresh/")
    Call<AuthResponse> refresh(@Body RefreshRequest request);

    @POST("api/auth/logout/")
    Call<Void> logout(@Body LogoutRequest request);

    @GET("api/perfil/")
    Call<Perfil> getPerfil();

    @PUT("api/perfil/")
    Call<Perfil> updatePerfil(@Body PerfilUpdate body);

    @GET("api/usuarios/")
    Call<List<UsuarioAdmin>> listUsuarios();

    @PATCH("api/usuarios/{id}/")
    Call<UsuarioAdmin> patchUsuario(@Path("id") int id, @Body UsuarioPatch body);

    @DELETE("api/usuarios/{id}/")
    Call<Void> deleteUsuario(@Path("id") int id);

    @GET("api/reservas/")
    Call<List<Reserva>> listReservas();

    @POST("api/reservas/")
    Call<Reserva> createReserva(@Body ReservaRequest request);

    @GET("api/reservas/{id}/")
    Call<Reserva> getReserva(@Path("id") int id);

    @PUT("api/reservas/{id}/")
    Call<Reserva> updateReserva(@Path("id") int id, @Body ReservaRequest request);

    @DELETE("api/reservas/{id}/")
    Call<Void> deleteReserva(@Path("id") int id);

    @POST("api/reservas/{id}/inscribirse/")
    Call<Reserva> inscribirse(@Path("id") int id);

    @DELETE("api/reservas/{id}/inscribirse/")
    Call<Reserva> desinscribirse(@Path("id") int id);

    @GET("api/reservas/{id}/mensajes/")
    Call<SalaTexto> getMensajes(@Path("id") int id);

    @POST("api/reservas/{id}/mensajes/")
    Call<SalaTexto> enviarMensaje(@Path("id") int id, @Body MensajeRequest body);
}
