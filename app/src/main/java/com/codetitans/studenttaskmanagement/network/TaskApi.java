package com.codetitans.studenttaskmanagement.network;

import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface TaskApi {

    @FormUrlEncoded
    @POST("api/tasks")
    Call<JsonObject> listTasks(@Field("action") String action);

    @FormUrlEncoded
    @POST("api/tasks")
    Call<JsonObject> createTask(
            @Field("action") String action,
            @Field("title") String title,
            @Field("description") String description,
            @Field("dueDate") String dueDate,
            @Field("priority") String priority,
            @Field("status") String status
    );

    @FormUrlEncoded
    @POST("api/tasks")
    Call<JsonObject> updateTask(
            @Field("action") String action,
            @Field("taskId") int taskId,
            @Field("title") String title,
            @Field("description") String description,
            @Field("dueDate") String dueDate,
            @Field("priority") String priority,
            @Field("status") String status
    );

    @FormUrlEncoded
    @POST("api/tasks")
    Call<JsonObject> deleteTask(
            @Field("action") String action,
            @Field("taskId") int taskId
    );
}
