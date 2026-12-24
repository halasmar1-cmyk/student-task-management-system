package com.codetitans.studenttaskmanagement.network;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static final String BASE_URL =
            "http://10.0.2.2:8080/StudentTaskAPI/";

    private static Retrofit retrofit;

    public static Retrofit getClient() {

        if (retrofit == null) {

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(20, TimeUnit.SECONDS)
                    .readTimeout(20, TimeUnit.SECONDS)
                    .addInterceptor(chain -> {

                        Request.Builder request =
                                chain.request().newBuilder();

                        String cookie =
                                com.codetitans.studenttaskmanagement
                                        .ApiClient.getSessionCookie();

                        if (cookie != null && !cookie.isEmpty()) {
                            request.header("Cookie", cookie);
                        }

                        return chain.proceed(request.build());
                    })
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit;
    }
}
