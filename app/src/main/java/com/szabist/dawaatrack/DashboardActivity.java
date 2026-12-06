package com.szabist.dawaatrack;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.core.view.WindowCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Main screen: toolbar (options menu), navigation drawer and three tabs.
 * It owns the SQLite helper and tells every list fragment to refresh after a change.
 */
public class DashboardActivity extends AppCompatActivity implements MedicineAdapter.Listener {

    private static final String STATE_LOW_STOCK_ONLY = "state_low_stock_only";

    private static final int[] TAB_TITLES = {
            R.string.tab_medicines, R.string.tab_refill_alerts, R.string.tab_dose_history
    };
    private static final int[] NAV_IDS = {
            R.id.nav_medicines, R.id.nav_refill, R.id.nav_history
    };

    private Session session;
    private MedicineDbHelper db;
    private DrawerLayout drawer;
    private NavigationView navigationView;
    private ViewPager2 pager;

    private boolean lowStockOnly = false;
    private Medicine contextMedicine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new Session(this);
        if (!session.isLoggedIn()) {
            openLoginAndFinish();
            return;
        }

        Ui.enableEdgeToEdge(this);
        setContentView(R.layout.activity_dashboard);
        Ui.applyInsets(findViewById(R.id.app_bar), true, false);
        Ui.applyInsets(findViewById(R.id.content_root), false, true);

        if (savedInstanceState != null) {
            lowStockOnly = savedInstanceState.getBoolean(STATE_LOW_STOCK_ONLY, false);
        }
        db = MedicineDbHelper.getInstance(this);

        // The app bar is teal in light mode and light teal in night mode, so pick matching icon colours.
        boolean night = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(night);

        setupToolbarAndDrawer();
        setupTabs();
        setupBackPress();
        updateFilterSubtitle();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_LOW_STOCK_ONLY, lowStockOnly);
    }

    // ------------------------------------------------------------------ setup

    private void setupToolbarAndDrawer() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setTitle(getString(R.string.dashboard_greeting, session.getFirstName()));

        drawer = findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.nav_open, R.string.nav_close);
        toggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, R.color.color_on_primary));
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        navigationView = findViewById(R.id.nav_view);
        View header = navigationView.getHeaderView(0);
        ((TextView) header.findViewById(R.id.nav_header_name)).setText(session.getName());
        ((TextView) header.findViewById(R.id.nav_header_email)).setText(session.getEmail());
        navigationView.setCheckedItem(R.id.nav_medicines);
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            boolean tabItem = false;
            if (id == R.id.nav_medicines) {
                pager.setCurrentItem(DawaaPagerAdapter.TAB_MEDICINES);
                tabItem = true;
            } else if (id == R.id.nav_refill) {
                pager.setCurrentItem(DawaaPagerAdapter.TAB_REFILL);
                tabItem = true;
            } else if (id == R.id.nav_history) {
                pager.setCurrentItem(DawaaPagerAdapter.TAB_HISTORY);
                tabItem = true;
            } else if (id == R.id.nav_profile) {
                openProfile();
            } else if (id == R.id.nav_logout) {
                logout();
            }
            drawer.closeDrawer(GravityCompat.START);
            return tabItem;
        });
    }

    private void setupTabs() {
        TabLayout tabLayout = findViewById(R.id.tab_layout);
        pager = findViewById(R.id.view_pager);
        pager.setAdapter(new DawaaPagerAdapter(this));
        // Keep all three fragments alive so they stay in sync when SQLite data changes.
        pager.setOffscreenPageLimit(DawaaPagerAdapter.TAB_COUNT - 1);
        new TabLayoutMediator(tabLayout, pager,
                (tab, position) -> tab.setText(TAB_TITLES[position])).attach();
        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                navigationView.setCheckedItem(NAV_IDS[position]);
            }
        });
    }

    private void setupBackPress() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else {
                    finish();
                }
            }
        });
    }

    // ----------------------------------------------------- shared data access

    public MedicineDbHelper getDb() {
        return db;
    }

    public boolean isLowStockOnly() {
        return lowStockOnly;
    }

    /** Asks every attached list fragment to re-query SQLite. */
    public void notifyDataChanged() {
        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            if (fragment instanceof BaseListFragment) {
                ((BaseListFragment) fragment).refresh();
            }
        }
    }

    // ----------------------------------------------------------- options menu

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.dashboard_menu, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem filter = menu.findItem(R.id.action_filter_low_stock);
        if (filter != null) {
            filter.setChecked(lowStockOnly);
        }
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_add_medicine) {
            showMedicineDialog(null);
            return true;
        } else if (id == R.id.action_filter_low_stock) {
            lowStockOnly = !lowStockOnly;
            item.setChecked(lowStockOnly);
            updateFilterSubtitle();
            pager.setCurrentItem(DawaaPagerAdapter.TAB_MEDICINES);
            notifyDataChanged();
            Toast.makeText(this,
                    lowStockOnly ? R.string.toast_filter_on : R.string.toast_filter_off,
                    Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_strip_scanner) {
            Toast.makeText(this,
                    getString(R.string.toast_module_coming_soon, getString(R.string.module_strip_scanner)),
                    Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_profile) {
            openProfile();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void updateFilterSubtitle() {
        if (getSupportActionBar() == null) {
            return;
        }
        if (lowStockOnly) {
            getSupportActionBar().setSubtitle(R.string.filter_active_subtitle);
        } else {
            getSupportActionBar().setSubtitle(null);
        }
    }

    // ----------------------------------------------------------- context menu

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        Object tag = v.getTag();
        if (tag instanceof Medicine) {
            contextMedicine = (Medicine) tag;
            menu.setHeaderTitle(contextMedicine.getName());
            getMenuInflater().inflate(R.menu.medicine_context_menu, menu);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (contextMedicine == null) {
            return super.onContextItemSelected(item);
        }
        int id = item.getItemId();
        if (id == R.id.action_edit_medicine) {
            showMedicineDialog(contextMedicine);
            return true;
        } else if (id == R.id.action_delete_medicine) {
            confirmDelete(contextMedicine);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void confirmDelete(final Medicine medicine) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, medicine.getName()))
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    db.deleteMedicine(medicine.getId());
                    Toast.makeText(this,
                            getString(R.string.toast_medicine_deleted, medicine.getName()),
                            Toast.LENGTH_SHORT).show();
                    notifyDataChanged();
                })
                .show();
    }

    // ------------------------------------------------------------- popup menu

    @Override
    public void onPopupAction(Medicine medicine, int menuItemId) {
        if (menuItemId == R.id.action_mark_taken) {
            if (medicine.getStock() <= 0) {
                Toast.makeText(this, getString(R.string.toast_out_of_stock, medicine.getName()),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            db.updateStockAndStatus(medicine.getId(), medicine.getStock() - 1, Medicine.STATUS_TAKEN);
            Toast.makeText(this, getString(R.string.toast_marked_taken, medicine.getName()),
                    Toast.LENGTH_SHORT).show();
        } else if (menuItemId == R.id.action_snooze) {
            db.updateStatus(medicine.getId(), Medicine.STATUS_SNOOZED);
            Toast.makeText(this, getString(R.string.toast_snoozed, medicine.getName()),
                    Toast.LENGTH_SHORT).show();
        } else if (menuItemId == R.id.action_skip) {
            db.updateStatus(medicine.getId(), Medicine.STATUS_SKIPPED);
            Toast.makeText(this, getString(R.string.toast_skipped, medicine.getName()),
                    Toast.LENGTH_SHORT).show();
        } else {
            return;
        }
        notifyDataChanged();
    }

    // ------------------------------------------------------ add / edit dialog

    /** Shows the add dialog (existing == null) or the edit dialog for an existing medicine. */
    private void showMedicineDialog(@Nullable final Medicine existing) {
        View view = getLayoutInflater().inflate(R.layout.dialog_medicine, null);
        final TextInputLayout nameLayout = view.findViewById(R.id.layout_med_name);
        final TextInputLayout strengthLayout = view.findViewById(R.id.layout_med_strength);
        final TextInputLayout timeLayout = view.findViewById(R.id.layout_med_time);
        final TextInputLayout stockLayout = view.findViewById(R.id.layout_med_stock);
        final TextInputLayout thresholdLayout = view.findViewById(R.id.layout_med_threshold);
        final TextInputEditText nameInput = view.findViewById(R.id.input_med_name);
        final TextInputEditText strengthInput = view.findViewById(R.id.input_med_strength);
        final TextInputEditText timeInput = view.findViewById(R.id.input_med_time);
        final TextInputEditText stockInput = view.findViewById(R.id.input_med_stock);
        final TextInputEditText thresholdInput = view.findViewById(R.id.input_med_threshold);

        if (existing != null) {
            nameInput.setText(existing.getName());
            strengthInput.setText(existing.getStrength());
            timeInput.setText(existing.getTime());
            stockInput.setText(String.valueOf(existing.getStock()));
            thresholdInput.setText(String.valueOf(existing.getThreshold()));
        }

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(existing == null ? R.string.dialog_add_title : R.string.dialog_edit_title)
                .setView(view)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_save, null)
                .create();
        dialog.show();

        // Override the click so the dialog stays open while validation fails.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            nameLayout.setError(null);
            strengthLayout.setError(null);
            timeLayout.setError(null);
            stockLayout.setError(null);
            thresholdLayout.setError(null);

            String name = Ui.text(nameInput);
            String strength = Ui.text(strengthInput);
            String time = Ui.text(timeInput);
            int stock = parseNonNegative(Ui.text(stockInput));
            int threshold = parseNonNegative(Ui.text(thresholdInput));

            boolean valid = true;
            if (name.isEmpty()) {
                nameLayout.setError(getString(R.string.error_field_required));
                valid = false;
            }
            if (strength.isEmpty()) {
                strengthLayout.setError(getString(R.string.error_field_required));
                valid = false;
            }
            if (time.isEmpty()) {
                timeLayout.setError(getString(R.string.error_field_required));
                valid = false;
            }
            if (stock < 0) {
                stockLayout.setError(getString(R.string.error_number_invalid));
                valid = false;
            }
            if (threshold < 0) {
                thresholdLayout.setError(getString(R.string.error_number_invalid));
                valid = false;
            }
            if (!valid) {
                return;
            }

            if (existing == null) {
                Medicine created = new Medicine(name, strength, time, stock, threshold);
                if (db.insertMedicine(created) == -1L) {
                    Toast.makeText(this, R.string.toast_save_failed, Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(this, getString(R.string.toast_medicine_added, name),
                        Toast.LENGTH_SHORT).show();
            } else {
                existing.setName(name);
                existing.setStrength(strength);
                existing.setTime(time);
                existing.setStock(stock);
                existing.setThreshold(threshold);
                if (db.updateMedicine(existing) == 0) {
                    Toast.makeText(this, R.string.toast_save_failed, Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(this, getString(R.string.toast_medicine_updated, name),
                        Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
            notifyDataChanged();
        });
    }

    /** @return the parsed value, or -1 if the text is empty, not a number, or negative. */
    private static int parseNonNegative(String text) {
        if (text.isEmpty()) {
            return -1;
        }
        try {
            int value = Integer.parseInt(text);
            return value >= 0 ? value : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // --------------------------------------------------------------- navigation

    private void openProfile() {
        startActivity(new Intent(this, ProfileActivity.class));
    }

    private void logout() {
        // Only the flag changes; saved credentials stay on the device.
        session.setLoggedIn(false);
        Toast.makeText(this, R.string.toast_logged_out, Toast.LENGTH_SHORT).show();
        openLoginAndFinish();
    }

    private void openLoginAndFinish() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
