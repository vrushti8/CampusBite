package com.example.campusbite.network;

import com.example.campusbite.network.dto.CreateOrderRequest;
import com.example.campusbite.network.dto.MenuItemResponse;
import com.example.campusbite.network.dto.OrderResponse;
import com.example.campusbite.network.dto.StatusUpdateRequest;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface CampusBiteApi {
    @GET("api/menu") Call<List<MenuItemResponse>> getMenu();
    @POST("api/orders") Call<OrderResponse> createOrder(@Body CreateOrderRequest request);
    @GET("api/orders/{id}") Call<OrderResponse> getOrder(@Path("id") String id);
    @GET("api/orders/student/{studentId}") Call<List<OrderResponse>> getStudentOrders(@Path("studentId") String studentId);
    @GET("api/orders") Call<List<OrderResponse>> getStaffOrders();
    @PATCH("api/orders/{id}/status") Call<OrderResponse> updateStatus(@Path("id") String id, @Body StatusUpdateRequest request);
}
