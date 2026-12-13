package com.example.campusbite;

import android.os.Bundle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusbite.adapters.FoodAdapter;
import com.example.campusbite.models.FoodItem;
import com.example.campusbite.utils.CartManager;
import com.example.campusbite.repositories.MenuRepository;
import com.example.campusbite.repositories.ApiCallback;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private final List<FoodItem> menu = new ArrayList<>();
    private FoodAdapter menuAdapter;
    private FoodAdapter featuredAdapter;
    private TextInputEditText searchInput;
    private ChipGroup categoryGroup;
    private TextView cartBadge;
    private TextView menuCount;
    private TextView emptyMessage;
    private CartManager cartManager;
    private String activeCategory = "All";
    private String searchQuery = "";
    private final ActivityResultLauncher<String> localNetworkPermissionRequest = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) loadMenu();
                else showMenuError("Allow local network access to load the CampusBite menu and orders.");
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        cartBadge = findViewById(R.id.cartBadge);
        cartManager = CartManager.getInstance();
        getSupportFragmentManager().setFragmentResultListener(
                FoodDetailsBottomSheet.RESULT_KEY, this, (requestKey, result) -> {
                    updateCartBadge();
                    String name = result.getString(FoodDetailsBottomSheet.RESULT_ITEM_NAME, "Item");
                    int quantity = result.getInt(FoodDetailsBottomSheet.RESULT_QUANTITY, 1);
                    boolean removed = result.getBoolean(FoodDetailsBottomSheet.RESULT_REMOVED, false);
                    String message = removed ? name + " removed from cart"
                            : quantity + " × " + name + " saved in cart";
                    Snackbar.make(findViewById(R.id.main),
                            message, Snackbar.LENGTH_SHORT).show();
                });
        menuCount = findViewById(R.id.menuCount);
        emptyMessage = findViewById(R.id.emptyMessage);
        searchInput = findViewById(R.id.searchInput);
        categoryGroup = findViewById(R.id.categoryGroup);

        RecyclerView featuredList = findViewById(R.id.featuredRecyclerView);
        featuredList.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        featuredAdapter = new FoodAdapter(true, this::showFoodDetails);
        featuredList.setAdapter(featuredAdapter);

        RecyclerView menuList = findViewById(R.id.menuRecyclerView);
        menuList.setLayoutManager(new LinearLayoutManager(this));
        menuAdapter = new FoodAdapter(false, this::showFoodDetails);
        menuList.setAdapter(menuAdapter);

        categoryGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            Chip selected = findViewById(checkedIds.get(0));
            activeCategory = selected.getText().toString();
            applyFilters();
        });

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim().toLowerCase(Locale.ROOT);
                applyFilters();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        findViewById(R.id.cartButton).setOnClickListener(v -> {
            startActivity(new android.content.Intent(this, CartActivity.class));
        });

        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_home);
        bottomNavigation.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) return true;
            if (item.getItemId() == R.id.nav_orders) {
                startActivity(new android.content.Intent(this, MyOrdersActivity.class));
                return true;
            }
            if (item.getItemId() == R.id.nav_profile) {
                new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.title_choose_role)
                        .setItems(new CharSequence[]{getString(R.string.role_student), getString(R.string.role_staff)},
                                (dialog, which) -> {
                                    if (which == 1) startActivity(new android.content.Intent(this, StaffDashboardActivity.class));
                                    else Snackbar.make(root, R.string.student_mode_active, Snackbar.LENGTH_SHORT).show();
                                }).show();
                bottomNavigation.setSelectedItemId(R.id.nav_home);
                return false;
            }
            bottomNavigation.setSelectedItemId(R.id.nav_home);
            return false;
        });

        requestMenuLoad();
    }

    private void requestMenuLoad() {
        if (Build.VERSION.SDK_INT >= 37
                && checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK) != PackageManager.PERMISSION_GRANTED) {
            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setTitle("Connect to CampusBite")
                    .setMessage("CampusBite needs local network access to contact its menu and order server on this computer.")
                    .setPositiveButton("Continue", (dialog, which) ->
                            localNetworkPermissionRequest.launch(Manifest.permission.ACCESS_LOCAL_NETWORK))
                    .setNegativeButton("Not now", (dialog, which) -> showMenuError("Local network access is needed to load the menu."))
                    .show();
            return;
        }
        loadMenu();
    }

    private void loadMenu() {
        emptyMessage.setText("Loading menu…"); emptyMessage.setVisibility(View.VISIBLE);
        new MenuRepository().getMenu(new ApiCallback<List<FoodItem>>() {
            @Override public void onSuccess(List<FoodItem> items) { if (isFinishing() || isDestroyed()) return; menu.clear(); menu.addAll(items); featuredAdapter.submitList(menu.subList(0, Math.min(4, menu.size()))); applyFilters(); }
            @Override public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                showMenuError(message);
                com.google.android.material.snackbar.Snackbar.make(findViewById(R.id.main), message, com.google.android.material.snackbar.Snackbar.LENGTH_LONG)
                        .setAction("Retry", v -> requestMenuLoad()).show();
            }
        });
    }

    private void showMenuError(String message) {
        emptyMessage.setText(message);
        emptyMessage.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (cartManager != null && cartBadge != null) updateCartBadge();
    }

    private void updateCartBadge() {
        int count = cartManager.getItemCount();
        cartBadge.setText(count > 99 ? "99+" : String.valueOf(count));
        cartBadge.setVisibility(count == 0 ? View.GONE : View.VISIBLE);
    }

    private void showFoodDetails(FoodItem item) {
        if (isFinishing() || isDestroyed()) return;
        androidx.fragment.app.FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.executePendingTransactions();
        androidx.fragment.app.Fragment existing = fragmentManager.findFragmentByTag(FoodDetailsBottomSheet.RESULT_KEY);
        if (existing instanceof FoodDetailsBottomSheet
                && ((FoodDetailsBottomSheet) existing).getDialog() != null
                && ((FoodDetailsBottomSheet) existing).getDialog().isShowing()) return;
        if (existing != null) {
            fragmentManager.beginTransaction().remove(existing).commitNowAllowingStateLoss();
        }
        FoodDetailsBottomSheet.newInstance(item).show(fragmentManager, FoodDetailsBottomSheet.RESULT_KEY);
    }

    private void applyFilters() {
        List<FoodItem> filtered = new ArrayList<>();
        for (FoodItem item : menu) {
            boolean categoryMatches = activeCategory.equals("All") || item.category.equals(activeCategory);
            boolean queryMatches = searchQuery.isEmpty()
                    || item.name.toLowerCase(Locale.ROOT).contains(searchQuery)
                    || item.description.toLowerCase(Locale.ROOT).contains(searchQuery)
                    || item.category.toLowerCase(Locale.ROOT).contains(searchQuery);
            if (categoryMatches && queryMatches) filtered.add(item);
        }
        menuAdapter.submitList(filtered);
        menuCount.setText(filtered.size() + (filtered.size() == 1 ? " dish" : " dishes"));
        emptyMessage.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        if (filtered.isEmpty() && !menu.isEmpty()) emptyMessage.setText("No dishes match your search.");
        else if (menu.isEmpty()) emptyMessage.setText("No menu items available.");
    }
}
