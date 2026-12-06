package com.szabist.dawaatrack;

import java.util.List;

/** Tab 2: medicines whose stock is at or below their threshold. */
public class RefillFragment extends BaseListFragment {

    @Override
    protected List<Medicine> loadMedicines(MedicineDbHelper db, DashboardActivity host) {
        return db.getLowStockMedicines();
    }

    @Override
    protected int getEmptyTextRes() {
        return R.string.empty_refill;
    }
}
