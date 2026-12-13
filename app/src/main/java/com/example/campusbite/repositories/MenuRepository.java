package com.example.campusbite.repositories;

import com.example.campusbite.models.FoodItem;
import com.example.campusbite.network.ApiClient;
import com.example.campusbite.network.dto.MenuItemResponse;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MenuRepository {
    public void getMenu(ApiCallback<List<FoodItem>> callback) {
        ApiClient.api().getMenu().enqueue(new Callback<List<MenuItemResponse>>() {
            @Override public void onResponse(Call<List<MenuItemResponse>> call, Response<List<MenuItemResponse>> response) {
                if (!response.isSuccessful() || response.body() == null) { callback.onError(ApiErrorMessage.from(response)); return; }
                List<FoodItem> items = new ArrayList<>();
                for (MenuItemResponse item : response.body()) {
                    if (item == null || item.id == null || item.name == null || Boolean.FALSE.equals(item.available)) continue;
                    items.add(new FoodItem(item.id, item.name, item.description == null ? "" : item.description,
                            item.category == null ? "Other" : item.category, item.emoji == null ? "🍽️" : item.emoji, (int) Math.round(item.price)));
                }
                callback.onSuccess(items);
            }
            @Override public void onFailure(Call<List<MenuItemResponse>> call, Throwable t) { callback.onError(ApiErrorMessage.from(t)); }
        });
    }
}
