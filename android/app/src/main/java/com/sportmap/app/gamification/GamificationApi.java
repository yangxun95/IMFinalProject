package com.sportmap.app.gamification;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * 遊戲化 API，對應後端 gamification/GamificationController。用法：ApiClient.create(GamificationApi.class)。
 * Gamification API, matching the backend gamification/GamificationController.
 */
public interface GamificationApi {

    @GET("api/achievements")
    Call<GamificationModels.Achievements> achievements();

    @GET("api/stamps")
    Call<GamificationModels.Stamps> stamps();

    @GET("api/titles")
    Call<GamificationModels.Titles> titles();

    /** 換稱號，只能換成已擁有的（否則 409）/ Equip a title; it must be owned (409 otherwise) */
    @PUT("api/me/title")
    Call<GamificationModels.Titles> equip(@Body GamificationModels.EquipRequest request);

    /**
     * 別人已獲得的徽章；對方不公開時回 403。
     * Badges someone else earned; 403 when they keep them private.
     */
    @GET("api/users/{username}/achievements")
    Call<GamificationModels.Achievements> achievementsOf(@Path("username") String username);

    /** 我的好友（第 5 份的 API）/ My friends (share 5's API) */
    @GET("api/friends")
    Call<List<GamificationModels.FriendAccount>> friends();

    /** 好友邀請（第 5 份的 API），這裡只用收到幾則 / Friend requests (share 5's API); only the received count is used here */
    @GET("api/friends/requests")
    Call<GamificationModels.FriendRequests> friendRequests();
}
