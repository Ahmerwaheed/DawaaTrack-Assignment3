package com.szabist.dawaatrack;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter that renders {@link Medicine} rows (item_medicine.xml). */
public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.ViewHolder> {

    /** Receives the item-level popup menu actions. */
    public interface Listener {
        void onPopupAction(Medicine medicine, int menuItemId);
    }

    private final Activity activity;
    private final Listener listener;
    private final boolean actionsEnabled;
    private final List<Medicine> items = new ArrayList<>();

    /**
     * @param actionsEnabled when true the row shows the 3-dot popup menu and supports the
     *                       long-press context menu; when false the row is read-only.
     */
    public MedicineAdapter(Activity activity, Listener listener, boolean actionsEnabled) {
        this.activity = activity;
        this.listener = listener;
        this.actionsEnabled = actionsEnabled;
    }

    public void submit(List<Medicine> data) {
        items.clear();
        items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_medicine, parent, false);
        if (actionsEnabled) {
            // Long press on the row opens the activity's context menu.
            activity.registerForContextMenu(view);
        }
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        private final TextView name;
        private final TextView details;
        private final TextView stock;
        private final TextView status;
        private final TextView lowBadge;
        private final ImageButton menuButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.item_name);
            details = itemView.findViewById(R.id.item_details);
            stock = itemView.findViewById(R.id.item_stock);
            status = itemView.findViewById(R.id.item_status);
            lowBadge = itemView.findViewById(R.id.item_low_badge);
            menuButton = itemView.findViewById(R.id.item_menu);
        }

        void bind(final Medicine medicine) {
            name.setText(medicine.getName());
            details.setText(itemView.getContext().getString(
                    R.string.item_strength_time, medicine.getStrength(), medicine.getTime()));
            stock.setText(itemView.getContext().getString(
                    R.string.item_stock, medicine.getStock(), medicine.getThreshold()));
            status.setText(itemView.getContext().getString(
                    R.string.item_status, medicine.getStatus()));
            lowBadge.setVisibility(medicine.isLowStock() ? View.VISIBLE : View.GONE);

            // The context menu callback reads the tag to know which row was long-pressed.
            itemView.setTag(medicine);

            if (actionsEnabled) {
                menuButton.setVisibility(View.VISIBLE);
                menuButton.setOnClickListener(v -> showPopup(v, medicine));
            } else {
                menuButton.setVisibility(View.GONE);
                menuButton.setOnClickListener(null);
            }
        }

        private void showPopup(View anchor, final Medicine medicine) {
            PopupMenu popup = new PopupMenu(anchor.getContext(), anchor);
            popup.getMenuInflater().inflate(R.menu.medicine_popup_menu, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                listener.onPopupAction(medicine, item.getItemId());
                return true;
            });
            popup.show();
        }
    }
}
