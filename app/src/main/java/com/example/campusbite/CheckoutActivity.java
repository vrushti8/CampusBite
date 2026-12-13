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
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusbite.adapters.OrderSummaryAdapter;
import com.example.campusbite.models.CampusOrder;
import com.example.campusbite.models.CartEntry;
import com.example.campusbite.utils.CartManager;
import com.example.campusbite.utils.OrderManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import androidx.appcompat.app.AlertDialog;

public class CheckoutActivity extends AppCompatActivity {
    private CartManager cartManager;
    private TextInputLayout nameLayout;
    private TextInputLayout studentIdLayout;
    private TextInputLayout pickupTimeLayout;
    private TextInputEditText nameInput;
    private TextInputEditText studentIdInput;
    private MaterialAutoCompleteTextView pickupTimeInput;
    private MaterialButton confirmButton;
    private View root;
    private CheckoutViewModel checkoutViewModel;
    private AlertDialog pickupTimeDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_checkout);

        root = findViewById(R.id.checkoutRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        cartManager = CartManager.getInstance();
        nameLayout = findViewById(R.id.studentNameLayout);
        studentIdLayout = findViewById(R.id.studentIdLayout);
        pickupTimeLayout = findViewById(R.id.pickupTimeLayout);
        nameInput = findViewById(R.id.studentNameInput);
        studentIdInput = findViewById(R.id.studentIdInput);
        pickupTimeInput = findViewById(R.id.pickupTimeInput);
        confirmButton = findViewById(R.id.confirmPreorderButton);
        checkoutViewModel = new ViewModelProvider(this).get(CheckoutViewModel.class);
        checkoutViewModel.getState().observe(this, this::renderSubmissionState);

        // Keep form fields directly editable when entering checkout. Explicitly
        // enabling touch focus also avoids the error-validation path being the
        // first thing that gives these fields focus on some emulator keyboards.
        enableTextEntry(nameInput);
        enableTextEntry(studentIdInput);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        setupPickupTimeOptions();
        setupOrderSummary();
        confirmButton.setOnClickListener(v -> confirmPreorder());

        nameInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) nameLayout.setError(null);
        });
        studentIdInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) studentIdLayout.setError(null);
        });
        pickupTimeInput.setOnItemClickListener((parent, view, position, id) -> pickupTimeLayout.setError(null));
    }

    private void setupPickupTimeOptions() {
        List<String> slots = new ArrayList<>();
        Calendar slotTime = Calendar.getInstance();
        int nextQuarterHour = ((slotTime.get(Calendar.MINUTE) / 15) + 1) * 15;
        slotTime.set(Calendar.MINUTE, 0);
        slotTime.add(Calendar.HOUR_OF_DAY, nextQuarterHour / 60);
        slotTime.set(Calendar.MINUTE, nextQuarterHour % 60);
        slotTime.set(Calendar.SECOND, 0);
        slotTime.set(Calendar.MILLISECOND, 0);

        SimpleDateFormat format = new SimpleDateFormat("EEE, h:mm a", Locale.getDefault());
        for (int i = 0; i < 6; i++) {
            slots.add(format.format(slotTime.getTime()));
            slotTime.add(Calendar.MINUTE, 15);
        }
        pickupTimeInput.setKeyListener(null);
        pickupTimeInput.setFocusable(false);
        pickupTimeInput.setClickable(true);
        pickupTimeInput.setOnClickListener(v -> showPickupTimePicker(slots));
        pickupTimeLayout.setEndIconOnClickListener(v -> showPickupTimePicker(slots));
    }

    private void showPickupTimePicker(List<String> slots) {
        if (pickupTimeDialog != null && pickupTimeDialog.isShowing()) return;
        String selected = pickupTimeInput.getText() == null ? "" : pickupTimeInput.getText().toString();
        pickupTimeDialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.hint_pickup_time)
                .setSingleChoiceItems(slots.toArray(new String[0]), slots.indexOf(selected), (dialog, which) -> {
                    pickupTimeInput.setText(slots.get(which), false);
                    pickupTimeLayout.setError(null);
                    dialog.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .create();
        pickupTimeDialog.show();
    }

    private void enableTextEntry(TextInputEditText input) {
        input.setFocusable(true);
        input.setFocusableInTouchMode(true);
        input.setClickable(true);
        input.setShowSoftInputOnFocus(true);
    }

    private void setupOrderSummary() {
        if (cartManager.isEmpty()) {
            Snackbar.make(root, R.string.cart_empty_message, Snackbar.LENGTH_SHORT).show();
            finish();
            return;
        }
        RecyclerView summary = findViewById(R.id.checkoutSummaryList);
        summary.setLayoutManager(new LinearLayoutManager(this));
        summary.setNestedScrollingEnabled(false);
        summary.setAdapter(new OrderSummaryAdapter(cartManager.getItems()));
        TextView total = findViewById(R.id.checkoutTotalText);
        total.setText(String.format(Locale.getDefault(), "₹%d", cartManager.getSubtotal()));
    }

    private void confirmPreorder() {
        String studentName = nameInput.getText() == null ? "" : nameInput.getText().toString().trim();
        String studentId = studentIdInput.getText() == null ? "" : studentIdInput.getText().toString().trim();
        String pickupTime = pickupTimeInput.getText() == null ? "" : pickupTimeInput.getText().toString().trim();

        boolean valid = true;
        if (studentName.isEmpty()) {
            nameLayout.setError(getString(R.string.error_student_name_required));
            nameInput.requestFocus();
            valid = false;
        } else {
            nameLayout.setError(null);
        }
        if (studentId.isEmpty()) {
            studentIdLayout.setError(getString(R.string.error_student_id_required));
            if (valid) studentIdInput.requestFocus();
            valid = false;
        } else {
            studentIdLayout.setError(null);
        }
        if (pickupTime.isEmpty()) {
            pickupTimeLayout.setError(getString(R.string.pickup_time_required));
            if (valid) pickupTimeInput.requestFocus();
            valid = false;
        } else {
            pickupTimeLayout.setError(null);
        }
        if (!valid) return;
        if (cartManager.isEmpty()) {
            Snackbar.make(root, R.string.cart_empty_message, Snackbar.LENGTH_SHORT).show();
            finish();
            return;
        }

        checkoutViewModel.submit(studentName, studentId, pickupTime, cartManager.getItems());
    }

    private void renderSubmissionState(CheckoutViewModel.State state) {
        if (state == null) return;
        if (state.phase == CheckoutViewModel.Phase.SUBMITTING) {
            confirmButton.setEnabled(false);
            confirmButton.setText(R.string.state_submitting_order);
        } else if (state.phase == CheckoutViewModel.Phase.ERROR) {
            confirmButton.setEnabled(true);
            confirmButton.setText(R.string.action_confirm_preorder);
            checkoutViewModel.consumeResult();
            Snackbar.make(root, state.error == null ? getString(R.string.state_error_message) : state.error,
                    Snackbar.LENGTH_LONG).show();
        } else if (state.phase == CheckoutViewModel.Phase.SUCCESS && state.order != null) {
            checkoutViewModel.consumeResult();
            getSharedPreferences("campusbite", MODE_PRIVATE).edit()
                    .putString("student_id", state.order.studentId).apply();
            cartManager.clear();
            Intent intent = new Intent(this, OrderConfirmationActivity.class);
            intent.putExtra(OrderManager.EXTRA_ORDER_ID, state.order.id);
            startActivity(intent);
            finish();
        } else {
            confirmButton.setEnabled(true);
            confirmButton.setText(R.string.action_confirm_preorder);
        }
    }
}
