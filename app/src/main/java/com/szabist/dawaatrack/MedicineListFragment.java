package com.szabist.dawaatrack;

import java.util.List;

/** Tab 1: all medicines (or only low-stock ones when the toolbar filter is on). */
public class MedicineListFragment extends BaseListFragment {

    @Override
    protected List<Medicine> loadMedicines(MedicineDbHelper db, DashboardActivity host) {
        return host.isLowStockOnly() ? db.getLowStockMedicines() : db.getAllMedicines();
    }

    @Override
    protected int getEmptyTextRes() {
        return R.string.empty_medicines;
    }

    @Override
    protected boolean isActionsEnabled() {
        return true;
    }
}
