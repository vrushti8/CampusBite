package com.example.campusbite;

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

import com.example.campusbite.adapters.OrderSummaryAdapter;
import com.example.campusbite.models.CampusOrder;
import com.example.campusbite.utils.OrderManager;
import com.example.campusbite.repositories.OrderRepository;
import com.example.campusbite.repositories.ApiCallback;

import java.util.Locale;
import java.text.SimpleDateFormat;
import java.util.Date;
import com.google.android.material.button.MaterialButton;

public class OrderDetailsActivity extends AppCompatActivity {
    private String orderId;
    private CampusOrder order;
    private boolean staffMode;
    private RecyclerView itemsList;
    private OrderSummaryAdapter summaryAdapter;
    private MaterialButton staffStatusButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_order_details);

        View root = findViewById(R.id.orderDetailsRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        orderId = getIntent().getStringExtra(OrderManager.EXTRA_ORDER_ID);
        staffMode = getIntent().getBooleanExtra(OrderManager.EXTRA_STAFF_MODE, false);
        staffStatusButton = findViewById(R.id.staffStatusButton);
        itemsList = findViewById(R.id.orderDetailsItems);
        itemsList.setLayoutManager(new LinearLayoutManager(this));
        itemsList.setNestedScrollingEnabled(false);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        findViewById(R.id.orderReturnHomeButton).setOnClickListener(v ->
                OrderConfirmationActivity.returnHome(this));
        staffStatusButton.setOnClickListener(v -> advanceOrderStatus());
        findViewById(R.id.staffBackToQueueButton).setOnClickListener(v -> finish());
        findViewById(R.id.orderReturnHomeButton).setVisibility(staffMode ? View.GONE : View.VISIBLE);
        staffStatusButton.setVisibility(staffMode ? View.VISIBLE : View.GONE);
        findViewById(R.id.staffBackToQueueButton).setVisibility(staffMode ? View.VISIBLE : View.GONE);
    }

    @Override protected void onResume() {
        super.onResume();
        if (orderId != null) loadOrder();
    }

    private void loadOrder() {
        if (orderId == null) { finish(); return; }
        staffStatusButton.setEnabled(false);
        new OrderRepository().getOrder(orderId, new ApiCallback<CampusOrder>() {
            @Override public void onSuccess(CampusOrder value) { if (isFinishing() || isDestroyed()) return; order = value; renderOrder(); }
            @Override public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                com.google.android.material.snackbar.Snackbar.make(findViewById(R.id.orderDetailsRoot), message,
                        com.google.android.material.snackbar.Snackbar.LENGTH_LONG).setAction("Retry", v -> loadOrder()).show();
            }
        });
    }

    private void renderOrder() {
        if (order == null) return;
        ((TextView) findViewById(R.id.orderStudentName)).setText(
                getString(R.string.label_order_for, order.studentName));
        ((TextView) findViewById(R.id.orderDetailsId)).setText(order.id);
        ((TextView) findViewById(R.id.orderDetailsDate)).setText(
                new SimpleDateFormat("EEE, d MMM yyyy · h:mm a", Locale.getDefault())
                        .format(new Date(order.createdAt)));
        ((TextView) findViewById(R.id.orderDetailsPickup)).setText(order.pickupTime);
        ((TextView) findViewById(R.id.orderDetailsTotal)).setText(
                String.format(Locale.getDefault(), "₹%d", order.total));

        summaryAdapter = new OrderSummaryAdapter(order.items);
        itemsList.setAdapter(summaryAdapter);
        bindProgress(order.status);
    }

    private void advanceOrderStatus() {
        if (order == null) return;
        String next;
        switch (order.status) {
            case "PLACED": next = "PREPARING"; break;
            case "PREPARING": next = "READY"; break;
            case "READY": next = "COMPLETED"; break;
            default: return;
        }
        staffStatusButton.setEnabled(false);
        new OrderRepository().updateStatus(order.id, next, new ApiCallback<CampusOrder>() {
            @Override public void onSuccess(CampusOrder updated) { if (isFinishing() || isDestroyed()) return; order = updated; renderOrder(); }
            @Override public void onError(String message) { if (isFinishing() || isDestroyed()) return; staffStatusButton.setEnabled(true); com.google.android.material.snackbar.Snackbar.make(findViewById(R.id.orderDetailsRoot), message, com.google.android.material.snackbar.Snackbar.LENGTH_LONG).show(); }
        });
    }

    private void bindProgress(String status) {
        int active = "COMPLETED".equals(status) ? 3 : "READY".equals(status) ? 2
                : "PREPARING".equals(status) ? 1 : 0;
        int[] ids = {R.id.progressPlaced, R.id.progressPreparing, R.id.progressReady, R.id.progressCompleted};
        for (int i = 0; i < ids.length; i++) {
            TextView step = findViewById(ids[i]);
            step.setTextColor(getColor(i <= active ? R.color.orange_primary : R.color.text_secondary));
            step.setAlpha(i <= active ? 1f : 0.55f);
        }
        com.google.android.material.chip.Chip chip = findViewById(R.id.orderStatusChip);
        String label;
        int color;
        int container;
        switch (status) {
            case "PREPARING": label = getString(R.string.status_preparing); color = R.color.status_preparing; container = R.color.status_preparing_container; break;
            case "READY": label = getString(R.string.status_ready); color = R.color.status_ready; container = R.color.status_ready_container; break;
            case "COMPLETED": label = getString(R.string.status_completed); color = R.color.status_completed; container = R.color.status_completed_container; break;
            default: label = getString(R.string.status_placed); color = R.color.status_placed; container = R.color.status_placed_container;
        }
        chip.setText(label);
        chip.setTextColor(getColor(color));
        chip.setChipBackgroundColorResource(container);
        if (staffStatusButton != null && staffMode) {
            if ("PLACED".equals(status)) {
                staffStatusButton.setText(R.string.action_mark_preparing);
                staffStatusButton.setEnabled(true);
            } else if ("PREPARING".equals(status)) {
                staffStatusButton.setText(R.string.action_mark_ready_pickup);
                staffStatusButton.setEnabled(true);
            } else if ("READY".equals(status)) {
                staffStatusButton.setText(R.string.action_mark_completed);
                staffStatusButton.setEnabled(true);
            } else {
                staffStatusButton.setText(R.string.order_completed_staff);
                staffStatusButton.setEnabled(false);
            }
        }
    }
}
