package com.example.campusbite.repositories;

import com.example.campusbite.models.CampusOrder;
import com.example.campusbite.models.CartEntry;
import com.example.campusbite.models.FoodItem;
import com.example.campusbite.network.ApiClient;
import com.example.campusbite.network.dto.CreateOrderRequest;
import com.example.campusbite.network.dto.OrderResponse;
import com.example.campusbite.network.dto.StatusUpdateRequest;
import com.example.campusbite.repositories.ApiErrorMessage;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderRepository {
    public void createOrder(String studentName, String studentId, String pickupTime, List<CartEntry> cart, ApiCallback<CampusOrder> callback) {
        CreateOrderRequest request = new CreateOrderRequest();
        request.studentName = studentName; request.studentId = studentId; request.pickupTime = pickupTime;
        request.items = new ArrayList<>();
        for (CartEntry entry : cart) request.items.add(new CreateOrderRequest.Item(entry.foodItem.id, entry.quantity));
        execute(ApiClient.api().createOrder(request), callback);
    }
    public void getOrder(String id, ApiCallback<CampusOrder> callback) { execute(ApiClient.api().getOrder(id), callback); }
    public void getStudentOrders(String studentId, ApiCallback<List<CampusOrder>> callback) { executeList(ApiClient.api().getStudentOrders(studentId), callback); }
    public void getStaffOrders(ApiCallback<List<CampusOrder>> callback) { executeList(ApiClient.api().getStaffOrders(), callback); }
    public void updateStatus(String id, String status, ApiCallback<CampusOrder> callback) {
        execute(ApiClient.api().updateStatus(id, new StatusUpdateRequest(status)), callback);
    }
    private void execute(Call<OrderResponse> call, ApiCallback<CampusOrder> callback) {
        call.enqueue(new Callback<OrderResponse>() {
            @Override public void onResponse(Call<OrderResponse> c, Response<OrderResponse> r) {
                if (!r.isSuccessful() || r.body() == null) callback.onError(ApiErrorMessage.from(r));
                else callback.onSuccess(map(r.body()));
            }
            @Override public void onFailure(Call<OrderResponse> c, Throwable t) { callback.onError(ApiErrorMessage.from(t)); }
        });
    }
    private void executeList(Call<List<OrderResponse>> call, ApiCallback<List<CampusOrder>> callback) {
        call.enqueue(new Callback<List<OrderResponse>>() {
            @Override public void onResponse(Call<List<OrderResponse>> c, Response<List<OrderResponse>> r) {
                if (!r.isSuccessful() || r.body() == null) { callback.onError(ApiErrorMessage.from(r)); return; }
                List<CampusOrder> result = new ArrayList<>(); for (OrderResponse item : r.body()) if (item != null) result.add(map(item));
                callback.onSuccess(result);
            }
            @Override public void onFailure(Call<List<OrderResponse>> c, Throwable t) { callback.onError(ApiErrorMessage.from(t)); }
        });
    }
    private CampusOrder map(OrderResponse dto) {
        List<CartEntry> items = new ArrayList<>();
        if (dto.items != null) for (OrderResponse.Item item : dto.items) {
            if (item == null) continue;
            FoodItem food = new FoodItem(item.menuItemId == null ? "" : item.menuItemId, item.name == null ? "Menu item" : item.name,
                    item.description == null ? "" : item.description, item.category == null ? "Other" : item.category,
                    item.emoji == null ? "🍽️" : item.emoji, (int) Math.round(item.price));
            items.add(new CartEntry(food, Math.max(1, item.quantity)));
        }
        long created = System.currentTimeMillis();
        if (dto.createdAt != null) try { created = Long.parseLong(dto.createdAt); if (created < 100000000000L) created *= 1000; }
        catch (NumberFormatException ignored) { try { created = Instant.parse(dto.createdAt).toEpochMilli(); } catch (Exception ignoredAgain) { } }
        return new CampusOrder(dto.id == null ? "" : dto.id, dto.studentName == null ? "" : dto.studentName,
                dto.studentId == null ? "" : dto.studentId, dto.pickupTime == null ? "" : dto.pickupTime,
                (int) Math.round(dto.total), items, created, dto.status == null ? "PLACED" : dto.status.toUpperCase());
    }
}
