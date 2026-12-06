package com.szabist.dawaatrack;

import java.util.List;

/** Tab 3: medicines that were marked Taken, Snoozed or Skipped. */
public class HistoryFragment extends BaseListFragment {

    @Override
    protected List<Medicine> loadMedicines(MedicineDbHelper db, DashboardActivity host) {
        return db.getHistoryMedicines();
    }

    @Override
    protected int getEmptyTextRes() {
        return R.string.empty_history;
    }
}
