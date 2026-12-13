package com.example.campusbite;

import android.app.Dialog;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.campusbite.adapters.FoodAdapter;
import com.example.campusbite.models.FoodItem;
import com.example.campusbite.utils.CartManager;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

/** Details and quantity selection for one menu item. */
public class FoodDetailsBottomSheet extends BottomSheetDialogFragment {
    public static final String RESULT_KEY = "food_details_cart_updated";
    public static final String RESULT_ITEM_NAME = "item_name";
    public static final String RESULT_QUANTITY = "item_quantity";
    public static final String RESULT_REMOVED = "item_removed";
    private static final String ARG_ID = "food_id";
    private static final String ARG_NAME = "food_name";
    private static final String ARG_DESCRIPTION = "food_description";
    private static final String ARG_CATEGORY = "food_category";
    private static final String ARG_PRICE = "food_price";

    public static FoodDetailsBottomSheet newInstance(FoodItem item) {
        FoodDetailsBottomSheet sheet = new FoodDetailsBottomSheet();
        Bundle args = new Bundle();
        args.putString(ARG_ID, item.id);
        args.putString(ARG_NAME, item.name);
        args.putString(ARG_DESCRIPTION, item.description);
        args.putString(ARG_CATEGORY, item.category);
        args.putInt(ARG_PRICE, item.price);
        sheet.setArguments(args);
        return sheet;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext(), getTheme());
        dialog.setDismissWithAnimation(false);
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_food_detail, container, false);
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog instanceof BottomSheetDialog) {
            BottomSheetDialog bottomSheetDialog = (BottomSheetDialog) dialog;
            bottomSheetDialog.getBehavior().setSkipCollapsed(true);
            bottomSheetDialog.getBehavior().setDraggable(true);
            bottomSheetDialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        final int originalBottomPadding = view.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(view, (target, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            target.setPadding(target.getPaddingLeft(), target.getPaddingTop(),
                    target.getPaddingRight(), originalBottomPadding + bars.bottom);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(view);

        Bundle args = requireArguments();
        FoodItem item = new FoodItem(
                args.getString(ARG_ID, ""),
                args.getString(ARG_NAME, ""),
                args.getString(ARG_DESCRIPTION, ""),
                args.getString(ARG_CATEGORY, ""),
                "",
                args.getInt(ARG_PRICE, 0));

        ImageView image = view.findViewById(R.id.detailImage);
        TextView name = view.findViewById(R.id.detailName);
        TextView description = view.findViewById(R.id.detailDescription);
        TextView price = view.findViewById(R.id.detailPrice);
        TextView quantity = view.findViewById(R.id.detailQuantity);
        MaterialButton minus = view.findViewById(R.id.detailMinus);
        MaterialButton plus = view.findViewById(R.id.detailPlus);
        MaterialButton add = view.findViewById(R.id.detailAddToCart);
        ColorStateList defaultAddBackground = add.getBackgroundTintList();
        ColorStateList defaultAddText = add.getTextColors();

        image.setImageResource(FoodAdapter.imageFor(item.id));
        image.setContentDescription(item.name);
        name.setText(item.name);
        description.setText(item.description);
        price.setText(String.format(Locale.getDefault(), "₹%d each", item.price));

        CartManager cartManager = CartManager.getInstance();
        int existingQuantity = cartManager.getQuantity(item.id);
        final boolean[] editingCartItem = {existingQuantity > 0};
        final int[] selectedQuantity = {existingQuantity > 0 ? existingQuantity : 1};
        Runnable updateQuantityDisplay = () -> {
            quantity.setText(String.valueOf(selectedQuantity[0]));
            if (editingCartItem[0]) {
                add.setBackgroundTintList(ColorStateList.valueOf(requireContext().getColor(R.color.card_background)));
                add.setStrokeColor(ColorStateList.valueOf(requireContext().getColor(R.color.orange_primary)));
                add.setStrokeWidth(Math.round(2 * getResources().getDisplayMetrics().density));
                add.setTextColor(requireContext().getColor(R.color.orange_primary));
            } else {
                add.setBackgroundTintList(defaultAddBackground);
                add.setStrokeWidth(0);
                add.setTextColor(defaultAddText);
            }
            if (editingCartItem[0] && selectedQuantity[0] == 0) {
                add.setText(R.string.action_remove_from_cart);
            } else if (editingCartItem[0]) {
                add.setText(getString(R.string.action_update_cart_total,
                        selectedQuantity[0], selectedQuantity[0] * item.price));
            } else {
                add.setText(getString(R.string.action_add_quantity_total,
                        selectedQuantity[0], selectedQuantity[0] * item.price));
            }
        };
        updateQuantityDisplay.run();
        minus.setOnClickListener(v -> {
            int minimum = editingCartItem[0] ? 0 : 1;
            if (selectedQuantity[0] > minimum) selectedQuantity[0]--;
            updateQuantityDisplay.run();
        });
        plus.setOnClickListener(v -> {
            editingCartItem[0] = editingCartItem[0] || cartManager.getQuantity(item.id) > 0;
            selectedQuantity[0]++;
            updateQuantityDisplay.run();
        });
        view.findViewById(R.id.detailClose).setOnClickListener(v -> dismiss());
        add.setOnClickListener(v -> {
            boolean removed = editingCartItem[0] && selectedQuantity[0] == 0;
            cartManager.setQuantity(item, selectedQuantity[0]);
            Bundle result = new Bundle();
            result.putString(RESULT_ITEM_NAME, item.name);
            result.putInt(RESULT_QUANTITY, selectedQuantity[0]);
            result.putBoolean(RESULT_REMOVED, removed);
            getParentFragmentManager().setFragmentResult(RESULT_KEY, result);
            dismissAllowingStateLoss();
        });
    }
}
