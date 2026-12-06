package com.szabist.dawaatrack;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/** Supplies the three tab fragments to the ViewPager2. */
public class DawaaPagerAdapter extends FragmentStateAdapter {

    public static final int TAB_MEDICINES = 0;
    public static final int TAB_REFILL = 1;
    public static final int TAB_HISTORY = 2;
    public static final int TAB_COUNT = 3;

    public DawaaPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case TAB_REFILL:
                return new RefillFragment();
            case TAB_HISTORY:
                return new HistoryFragment();
            case TAB_MEDICINES:
            default:
                return new MedicineListFragment();
        }
    }

    @Override
    public int getItemCount() {
        return TAB_COUNT;
    }
}
