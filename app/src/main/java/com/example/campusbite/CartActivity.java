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

import com.example.campusbite.adapters.CartAdapter;
import com.example.campusbite.utils.CartManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;

import java.util.Locale;

public class CartActivity extends AppCompatActivity {
    private CartManager cartManager;
    private CartAdapter adapter;
    private TextView itemsLabel;
    private TextView subtotalText;
    private View emptyState;
    private RecyclerView recyclerView;
    private MaterialCardView summaryCard;
    private MaterialButton proceedButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cart);

        View root = findViewById(R.id.cartRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        cartManager = CartManager.getInstance();
        itemsLabel = findViewById(R.id.cartItemsLabel);
        subtotalText = findViewById(R.id.subtotalText);
        emptyState = findViewById(R.id.emptyCartState);
        recyclerView = findViewById(R.id.cartRecyclerView);
        summaryCard = findViewById(R.id.cartSummary);
        proceedButton = findViewById(R.id.proceedButton);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(cartManager, this::refreshCart);
        recyclerView.setAdapter(adapter);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        findViewById(R.id.browseMenuButton).setOnClickListener(v -> finish());
        proceedButton.setOnClickListener(v -> {
            if (cartManager.isEmpty()) return;
            startActivity(new android.content.Intent(this, CheckoutActivity.class));
        });
        refreshCart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) refreshCart();
    }

    private void refreshCart() {
        adapter.refresh();
        int count = cartManager.getItemCount();
        itemsLabel.setText(getResources().getQuantityString(R.plurals.cart_item_count, count, count));
        subtotalText.setText(String.format(Locale.getDefault(), "₹%d", cartManager.getSubtotal()));
        boolean isEmpty = cartManager.isEmpty();
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        summaryCard.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }
}
