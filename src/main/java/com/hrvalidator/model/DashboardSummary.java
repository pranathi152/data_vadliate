package com.hrvalidator.model;

import java.util.Map;

public class DashboardSummary {
    private final int total;
    private final int valid;
    private final int invalid;
    private final double quality;
    private final Map<String, Integer> departments;

    public DashboardSummary(int total, int valid, int invalid,
                            double quality, Map<String, Integer> departments) {
        this.total = total;
        this.valid = valid;
        this.invalid = invalid;
        this.quality = quality;
        this.departments = departments;
    }

    public int getTotal() { return total; }
    public int getValid() { return valid; }
    public int getInvalid() { return invalid; }
    public double getQuality() { return quality; }
    public Map<String, Integer> getDepartments() { return departments; }
}
