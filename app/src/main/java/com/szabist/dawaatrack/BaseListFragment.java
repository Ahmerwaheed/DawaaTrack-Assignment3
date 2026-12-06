package com.szabist.dawaatrack;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Base class of the three tab fragments. Each subclass only decides which SQLite
 * query to run; loading, display and refreshing live here.
 */
public abstract class BaseListFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView emptyView;
    private MedicineAdapter adapter;

    protected abstract List<Medicine> loadMedicines(MedicineDbHelper db, DashboardActivity host);

    @StringRes
    protected abstract int getEmptyTextRes();

    /** Whether rows offer the 3-dot popup menu and the long-press context menu. */
    protected boolean isActionsEnabled() {
        return false;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recyclerView = view.findViewById(R.id.recycler_medicines);
        emptyView = view.findViewById(R.id.text_empty);
        emptyView.setText(getEmptyTextRes());

        FragmentActivity activity = requireActivity();
        adapter = new MedicineAdapter(activity, (MedicineAdapter.Listener) activity, isActionsEnabled());
        recyclerView.setLayoutManager(new LinearLayoutManager(activity));
        recyclerView.setAdapter(adapter);
        refresh();
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    public void onDestroyView() {
        if (recyclerView != null) {
            recyclerView.setAdapter(null);
        }
        recyclerView = null;
        emptyView = null;
        adapter = null;
        super.onDestroyView();
    }

    /** Re-queries SQLite and redraws the list. Safe to call at any time. */
    public void refresh() {
        if (adapter == null || !isAdded()) {
            return;
        }
        FragmentActivity activity = getActivity();
        if (!(activity instanceof DashboardActivity)) {
            return;
        }
        DashboardActivity host = (DashboardActivity) activity;
        List<Medicine> data = loadMedicines(host.getDb(), host);
        adapter.submit(data);
        boolean empty = data.isEmpty();
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}
