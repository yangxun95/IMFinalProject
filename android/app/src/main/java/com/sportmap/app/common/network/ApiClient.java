package com.sportmap.app.common.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * 連到後端的共用設定，全 App 只建立一個。
 * Shared connection to the backend; the whole app uses a single instance.
 */
public final class ApiClient {

    /*
     * 後端網址 / Backend address
     * - Android 模擬器：10.0.2.2 代表「跑模擬器的這台電腦」/ On the emulator, 10.0.2.2 is the host computer
     * - 實體手機：改成電腦的區網 IP，例如 http://192.168.1.23:8080/ / On a real phone, use the laptop's LAN IP
     */
    public static final String BASE_URL = "http://10.0.2.2:8080/";

    private static Retrofit retrofit;

    private ApiClient() {
    }

    public static synchronized Retrofit get() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    // 取得某個 API 介面的實作 / Create an implementation of an API interface
    public static <T> T create(Class<T> api) {
        return get().create(api);
    }
}
