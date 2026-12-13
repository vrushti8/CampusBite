package com.example.campusbite;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusbite.adapters.OrderHistoryAdapter;
import com.example.campusbite.models.CampusOrder;
import com.example.campusbite.utils.OrderManager;
import com.example.campusbite.repositories.OrderRepository;
import com.example.campusbite.repositories.ApiCallback;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class MyOrdersActivity extends AppCompatActivity {
    private OrderHistoryAdapter adapter;
    private List<CampusOrder> allOrders;
    private ChipGroup filters;
    private View emptyState;
    private android.widget.TextView statusMessage;
    private TextView emptyTitle;
    private View emptyIcon;
    private RecyclerView list;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_orders);
        View root = findViewById(R.id.ordersRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        list = findViewById(R.id.ordersRecyclerView);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderHistoryAdapter(this::openOrder);
        list.setAdapter(adapter);
        emptyState = findViewById(R.id.ordersEmptyState);
        statusMessage = findViewById(R.id.ordersEmptyMessage);
        emptyTitle = findViewById(R.id.ordersEmptyTitle);
        emptyIcon = findViewById(R.id.ordersEmptyIcon);
        filters = findViewById(R.id.orderFilterGroup);
        filters.setOnCheckedStateChangeListener((group, checkedIds) -> renderOrders());
        findViewById(R.id.ordersHomeButton).setOnClickListener(v -> returnHome());
        BottomNavigationView nav = findViewById(R.id.ordersBottomNavigation);
        nav.setSelectedItemId(R.id.nav_orders);
        nav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_orders) return true;
            if (item.getItemId() == R.id.nav_home) returnHome();
            else nav.setSelectedItemId(R.id.nav_orders);
            return item.getItemId() == R.id.nav_home;
        });
    }

    @Override protected void onResume() {
        super.onResume();
        loadOrders();
    }

    private void loadOrders() {
        String studentId = getSharedPreferences("campusbite", MODE_PRIVATE).getString("student_id", "");
        if (studentId.isEmpty()) { allOrders = new ArrayList<>(); showState("No orders to show", "Your orders will appear here.", true); return; }
        showState("Loading orders…", "Fetching your orders…", false);
        new OrderRepository().getStudentOrders(studentId, new ApiCallback<List<CampusOrder>>() {
            @Override public void onSuccess(List<CampusOrder> orders) { if (isFinishing() || isDestroyed()) return; allOrders = orders; renderOrders(); }
            @Override public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                showState("Couldn't load orders", "Check your connection and retry.", false);
                com.google.android.material.snackbar.Snackbar.make(findViewById(R.id.ordersRoot), message, com.google.android.material.snackbar.Snackbar.LENGTH_LONG).setAction("Retry", v -> loadOrders()).show();
            }
        });
    }

    private void renderOrders() {
        if (allOrders == null || filters == null) return;
        boolean showPast = filters.getCheckedChipId() == R.id.filterPast;
        List<CampusOrder> visible = new ArrayList<>();
        for (CampusOrder order : allOrders) {
            boolean completed = "COMPLETED".equals(order.status);
            if (completed == showPast) visible.add(order);
        }
        adapter.submitList(visible);
        if (visible.isEmpty()) showState("No orders to show", "Your orders will appear here.", true);
        else { emptyState.setVisibility(View.GONE); list.setVisibility(View.VISIBLE); }
    }

    private void showState(String title, String message, boolean iconVisible) {
        emptyState.setVisibility(View.VISIBLE); list.setVisibility(View.GONE);
        emptyTitle.setText(title); statusMessage.setText(message);
        emptyIcon.setVisibility(iconVisible ? View.VISIBLE : View.GONE);
    }

    private void openOrder(CampusOrder order) {
        Intent intent = new Intent(this, OrderDetailsActivity.class);
        intent.putExtra(OrderManager.EXTRA_ORDER_ID, order.id);
        startActivity(intent);
    }

    private void returnHome() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
