package com.net.quaso;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class Superbase {
    private static final String URL = BuildConfig.SUPABASE_URL;
    private static final String KEY = BuildConfig.SUPABASE_KEY;

    public static String rol = "";
    private static final Handler ui = new Handler(Looper.getMainLooper());

    private static final MediaType JSON = MediaType.get("application/json");
    private static final OkHttpClient cliente = new OkHttpClient();
    public static String token ="";

    public interface Respuesta {
        void ok(String rol);
        void error(String mensaje);
    }

    public static void registrar(String email,String pass, Respuesta r){
        pedirAuth("/auth/v1/signup" , email , pass ,true,r);
    }

    public static void ingresar(String email, String pass , Respuesta r){
        pedirAuth("/auth/v1/token?grant_type=password",email,pass,false,r);
    }
    private static void pedirAuth(String ruta , String email , String pass , boolean esRegistro, Respuesta r){
        try{
            JSONObject cuerpo = new JSONObject();
            cuerpo.put("email",email);
            cuerpo.put("password",pass);
            Request pedido = new Request.Builder()
                    .url(URL + ruta)
                    .addHeader("apikey",KEY)
                    .post(RequestBody.create(cuerpo.toString(),JSON))
                    .build();
            cliente.newCall(pedido).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    fallo(r , "Sin conexión");
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response resp) throws IOException {
                    String texto =resp.body().string();
                    try{
                        JSONObject json = new JSONObject(texto);
                        if (!resp.isSuccessful()){
                            fallo(r,json.optString("msg","error"));
                        }else if(esRegistro){
                            ingresar(email,pass,r);
                        }else {
                            token = json.getString("access_token");
                            leerRol(r);
                        }
                    } catch (Exception e) {
                        fallo(r,"Respuesta inesperada");
                    }
                }
            });
        }catch (Exception e){
            fallo(r,"Error al armar el pedido");
        }
    }

    private static void leerRol(Respuesta r){
        Request pedido = new Request.Builder()
                .url(URL+"/rest/v1/perfiles?select=rol")
                .addHeader("apikey",KEY)
                .addHeader("Authorization", "Bearer " + token)
                .build();
        cliente.newCall(pedido).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                fallo(r,"Sin conexión");
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response resp) throws IOException {
                String texto = resp.body().string();
                try{
                    Superbase.rol = new JSONArray(texto).getJSONObject(0).getString("rol");
                    ui.post(() -> r.ok(Superbase.rol));
                } catch (JSONException e) {
                    fallo(r,"No se pudo leer el rol");
                }
            }
        });
    }

    private static void fallo(Respuesta r , String mensaje){
        ui.post(()->r.error(mensaje));
    }


    public interface Resultado {
        void ok(String json);
        void error(String mensaje);
    }

    public static void pedir(String metodo, String ruta, String cuerpo, Resultado r) {
        RequestBody body = (cuerpo == null) ? null : RequestBody.create(cuerpo, JSON);
        Request pedido = new Request.Builder()
                .url(URL + ruta)
                .addHeader("apikey", KEY)
                .addHeader("Authorization", "Bearer " + token)
                .addHeader("Prefer", "return=representation")
                .method(metodo, body)
                .build();
        cliente.newCall(pedido).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                ui.post(() -> r.error("Sin conexión"));
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response resp) throws IOException {
                String texto = resp.body().string();
                if (resp.isSuccessful()) {
                    ui.post(() -> r.ok(texto));
                } else {
                    String msg = "Error";
                    try {
                        msg = new JSONObject(texto).optString("message", "Error");
                    } catch (JSONException e) { }
                    String m = msg;
                    ui.post(() -> r.error(m));
                }
            }
        });
    }


    public static void cerrarSesion() {
        token = "";
        rol = "";
    }
}
