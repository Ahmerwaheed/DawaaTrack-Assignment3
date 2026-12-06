# DawaaTrack - Assignment 3 (extends Assignment 2)

Android (Java + XML) medicine tracker for Szabist.

- Package: `com.szabist.dawaatrack`
- minSdk 23, targetSdk / compileSdk 35
- UI: Material 3 (Day/Night themes)

## Assignment 2 features (kept intact)

All 7 screens and the `Session` authentication from Assignment 2 are unchanged:
`SplashActivity`, `LoginActivity`, `RegisterActivity`, `ForgotPasswordActivity`,
`ResetPasswordActivity`, `DashboardActivity`, `ProfileActivity`.

Flow: `Splash -> Login -> (Register | ForgotPassword -> ResetPassword | Dashboard) -> Profile -> Logout -> Login`.

`Session` stores name, email, a salted password hash and the `logged_in` flag in `SharedPreferences`.
Logout only sets `logged_in = false`. Until someone registers, the default user shown is
**Ahmer / ahmerwaheed0@gmail.com**. Register once, then log in.

`DashboardActivity` is the screen that evolved in Assignment 3 (see below): the six Assignment 2 modules map to
Medicine Manager -> *Medicines* tab, Refill Alerts -> *Refill Alerts* tab, Dose History -> *Dose History* tab,
Strip Scanner -> toolbar action, Profile -> toolbar action / drawer item. Smart Reminders and Drug Info remain future work.

## Assignment 3 features

### SQLite data source
- `Medicine.java` - model (id, name, strength, time, stock, threshold, status). `isLowStock()` is `stock <= threshold`.
- `MedicineDbHelper.java` - `SQLiteOpenHelper` (singleton). Table `medicines` is created and **pre-seeded with 6 sample records** on first run.
  CRUD: `insertMedicine`, `getAllMedicines`, `getLowStockMedicines`, `getHistoryMedicines`, `getMedicine`,
  `updateStock`, `updateStatus`, `updateStockAndStatus`, `updateMedicine` (edit), `deleteMedicine`.
- Status values: `Pending`, `Taken`, `Snoozed`, `Skipped`. Dose History lists every medicine whose status is not `Pending`.

### Data flow
```
user action (dialog / menu / popup)
        |
DashboardActivity -> MedicineDbHelper (SQLite write)
        |
notifyDataChanged() -> refresh() on every attached list fragment
        |
Medicines / Refill Alerts / Dose History re-query SQLite and update their RecyclerView
```
Fragments also re-query in `onResume()`, so a tab that was not attached during a change is current when shown.

### Custom RecyclerView adapter
`MedicineAdapter` + `ViewHolder` with `item_medicine.xml`: name, strength and time, stock, status,
a **Low stock** badge and a 3-dot button. Refill Alerts and Dose History reuse it read-only (no 3-dot button / context menu).

### Menus
| Menu | File | Items |
|------|------|-------|
| Options menu (toolbar) | `menu/dashboard_menu.xml` | Add Medicine (dialog -> INSERT), Filter Low Stock (toggle), Strip Scanner, Profile |
| Context menu (long press) | `menu/medicine_context_menu.xml` | Edit Medicine (dialog -> UPDATE), Delete Medicine (confirm -> DELETE); registered with `registerForContextMenu` and handled in `onCreateContextMenu` / `onContextItemSelected` |
| Popup menu (3-dot button) | `menu/medicine_popup_menu.xml` | Mark Taken (stock - 1, status Taken), Snooze 15 min (status Snoozed), Skip Dose (status Skipped) |

### Tab navigation
`TabLayout` + `ViewPager2` + `DawaaPagerAdapter` (a `FragmentStateAdapter`) with three tabs:
`Medicines` (`MedicineListFragment`), `Refill Alerts` (`RefillFragment`), `Dose History` (`HistoryFragment`).
All three extend `BaseListFragment`.

### Navigation drawer
`DrawerLayout` + `NavigationView` (`menu/drawer_menu.xml`): Medicines, Refill Alerts, Dose History switch the tab;
Profile opens `ProfileActivity`; Logout clears the `logged_in` flag and returns to Login. The drawer selection follows the swiped tab.

## Build

Open the folder in Android Studio (Ladybug or newer, JDK 17) and run the `app` configuration.
Android Gradle Plugin 8.7.3, Gradle 8.9. Database access runs on the main thread, which is fine for this small local dataset.
