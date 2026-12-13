package com.example.campusbite;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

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
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

/** Local staff order queue. Replace OrderManager with the API repository later. */
public class StaffDashboardActivity extends AppCompatActivity {
    private OrderHistoryAdapter adapter;
    private List<CampusOrder> allOrders;
    private ChipGroup filters;
    private View emptyState;
    private String activeStatus = "PLACED";
    private android.widget.TextView statusMessage;
    private android.widget.TextView emptyTitle;
    private RecyclerView list;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_staff_dashboard);
        View root = findViewById(R.id.staffDashboardRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        list = findViewById(R.id.staffOrdersRecyclerView);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderHistoryAdapter(this::openStaffOrder);
        list.setAdapter(adapter);
        filters = findViewById(R.id.staffOrderFilterGroup);
        emptyState = findViewById(R.id.staffOrdersEmptyState);
        statusMessage = findViewById(R.id.staffOrdersEmptyMessage);
        emptyTitle = findViewById(R.id.staffOrdersEmptyTitle);
        filters.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int selected = filters.getCheckedChipId();
            activeStatus = selected == R.id.staffFilterPreparing ? "PREPARING"
                    : selected == R.id.staffFilterReady ? "READY" : "PLACED";
            renderOrders();
        });
        findViewById(R.id.staffBackButton).setOnClickListener(v -> finish());
    }

    @Override protected void onResume() {
        super.onResume();
        showState("Loading orders…", "Fetching the staff queue…", false);
        new OrderRepository().getStaffOrders(new ApiCallback<List<CampusOrder>>() {
            @Override public void onSuccess(List<CampusOrder> orders) { if (!isFinishing() && !isDestroyed()) { allOrders = orders; renderOrders(); } }
            @Override public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                showState("Couldn't load orders", "Check your connection and retry.", false);
                com.google.android.material.snackbar.Snackbar.make(findViewById(R.id.staffDashboardRoot), message, com.google.android.material.snackbar.Snackbar.LENGTH_LONG).setAction("Retry", v -> loadOrders()).show();
            }
        });
    }

    private void loadOrders() {
        showState("Loading orders…", "Fetching the staff queue…", false);
        new OrderRepository().getStaffOrders(new ApiCallback<List<CampusOrder>>() {
            @Override public void onSuccess(List<CampusOrder> orders) { if (!isFinishing() && !isDestroyed()) { allOrders = orders; renderOrders(); } }
            @Override public void onError(String message) { if (!isFinishing() && !isDestroyed()) { showState("Couldn't load orders", "Check your connection and retry.", false); com.google.android.material.snackbar.Snackbar.make(findViewById(R.id.staffDashboardRoot), message, com.google.android.material.snackbar.Snackbar.LENGTH_LONG).setAction("Retry", v -> loadOrders()).show(); } }
        });
    }

    private void renderOrders() {
        if (allOrders == null || adapter == null) return;
        List<CampusOrder> visible = new ArrayList<>();
        for (CampusOrder order : allOrders) {
            if (activeStatus.equals(order.status)) visible.add(order);
        }
        adapter.submitList(visible);
        if (visible.isEmpty()) showState("Queue is clear", "No orders in this queue.", true);
        else { emptyState.setVisibility(View.GONE); list.setVisibility(View.VISIBLE); }
    }

    private void showState(String title, String message, boolean iconVisible) {
        emptyState.setVisibility(View.VISIBLE); list.setVisibility(View.GONE);
        emptyTitle.setText(title); statusMessage.setText(message);
        View icon = findViewById(R.id.staffOrdersEmptyIcon);
        if (icon != null) icon.setVisibility(iconVisible ? View.VISIBLE : View.GONE);
    }

    private void openStaffOrder(CampusOrder order) {
        Intent intent = new Intent(this, OrderDetailsActivity.class);
        intent.putExtra(OrderManager.EXTRA_ORDER_ID, order.id);
        intent.putExtra(OrderManager.EXTRA_STAFF_MODE, true);
        startActivity(intent);
    }
}
