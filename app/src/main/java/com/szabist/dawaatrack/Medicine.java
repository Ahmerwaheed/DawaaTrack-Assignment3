package com.szabist.dawaatrack;

/** One medicine row of the SQLite {@code medicines} table. */
public class Medicine {

    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_TAKEN = "Taken";
    public static final String STATUS_SNOOZED = "Snoozed";
    public static final String STATUS_SKIPPED = "Skipped";

    private long id;
    private String name;
    private String strength;
    private String time;
    private int stock;
    private int threshold;
    private String status;

    public Medicine(long id, String name, String strength, String time,
                    int stock, int threshold, String status) {
        this.id = id;
        this.name = name;
        this.strength = strength;
        this.time = time;
        this.stock = stock;
        this.threshold = threshold;
        this.status = status;
    }

    /** Creates a not-yet-saved medicine (id is assigned by SQLite). */
    public Medicine(String name, String strength, String time, int stock, int threshold) {
        this(-1L, name, strength, time, stock, threshold, STATUS_PENDING);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStrength() {
        return strength;
    }

    public void setStrength(String strength) {
        this.strength = strength;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getThreshold() {
        return threshold;
    }

    public void setThreshold(int threshold) {
        this.threshold = threshold;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /** A medicine needs a refill when its stock is at or below the alert threshold. */
    public boolean isLowStock() {
        return stock <= threshold;
    }
}
