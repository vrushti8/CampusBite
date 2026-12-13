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

import com.example.campusbite.models.CampusOrder;
import com.example.campusbite.utils.OrderManager;
import com.example.campusbite.repositories.OrderRepository;
import com.example.campusbite.repositories.ApiCallback;

import java.util.Locale;
import com.google.android.material.button.MaterialButton;

public class OrderConfirmationActivity extends AppCompatActivity {
    private CampusOrder order;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_order_confirmation);

        View root = findViewById(R.id.confirmationRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        String orderId = getIntent().getStringExtra(OrderManager.EXTRA_ORDER_ID);
        if (orderId == null) { finish(); return; }
        MaterialButton viewOrderButton = findViewById(R.id.viewOrderButton);
        viewOrderButton.setEnabled(false);
        viewOrderButton.setOnClickListener(v -> {
            if (order == null) return;
            Intent intent = new Intent(this, OrderDetailsActivity.class);
            intent.putExtra(OrderManager.EXTRA_ORDER_ID, order.id);
            startActivity(intent);
        });
        findViewById(R.id.returnHomeButton).setOnClickListener(v -> returnHome(this));
        findViewById(R.id.viewAllOrdersButton).setOnClickListener(v -> {
            Intent ordersIntent = new Intent(this, MyOrdersActivity.class);
            startActivity(ordersIntent);
        });
        loadOrder(orderId);
    }

    private void loadOrder(String orderId) {
        TextView state = findViewById(R.id.confirmationLoadState);
        state.setVisibility(View.VISIBLE);
        state.setText("Loading order details…");
        new OrderRepository().getOrder(orderId, new ApiCallback<CampusOrder>() {
            @Override public void onSuccess(CampusOrder value) {
                if (isFinishing() || isDestroyed()) return;
                order = value;
                ((TextView) findViewById(R.id.confirmedOrderId)).setText(order.id);
                ((TextView) findViewById(R.id.confirmedPickupTime)).setText(order.pickupTime);
                ((TextView) findViewById(R.id.confirmedTotal)).setText(String.format(Locale.getDefault(), "₹%d", order.total));
                state.setVisibility(View.GONE);
                findViewById(R.id.viewOrderButton).setEnabled(true);
            }
            @Override public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                state.setVisibility(View.VISIBLE);
                state.setText("Couldn't load order details. Tap Retry to try again.");
                com.google.android.material.snackbar.Snackbar.make(findViewById(R.id.confirmationRoot), message, com.google.android.material.snackbar.Snackbar.LENGTH_LONG).setAction("Retry", v -> loadOrder(orderId)).show();
            }
        });
    }

    public static void returnHome(AppCompatActivity activity) {
        Intent intent = new Intent(activity, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        activity.startActivity(intent);
        activity.finish();
    }
}
