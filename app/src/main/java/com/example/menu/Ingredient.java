package com.example.menu;

import java.util.Locale;

public class Ingredient {
    private String name;
    private double amountPerPortion;
    private String unit;
    private String category;
    private String preferredStore;

    public Ingredient() {}

    public Ingredient(String name, double amountPerPortion, String unit, String category, String preferredStore) {
        this.name = name;
        this.amountPerPortion = amountPerPortion;
        this.unit = unit;
        this.category = category;
        this.preferredStore = preferredStore;
    }

    public String getName() { return name; }
    public double getAmountPerPortion() { return amountPerPortion; }
    public String getUnit() { return unit; }
    public String getCategory() { return category; }
    public String getPreferredStore() { return preferredStore; }

    public void setName(String name) { this.name = name; }
    public void setAmountPerPortion(double amountPerPortion) { this.amountPerPortion = amountPerPortion; }
    public void setUnit(String unit) { this.unit = unit; }
    public void setCategory(String category) { this.category = category; }
    public void setPreferredStore(String preferredStore) { this.preferredStore = preferredStore; }

    public String formatForPortions(int portions) {
        double total = amountPerPortion * Math.max(1, portions);
        if (unit == null || unit.trim().isEmpty()) {
            return "- " + name;
        }
        String amountStr;
        if (Math.abs(total - Math.round(total)) < 0.01) {
            amountStr = String.valueOf(Math.round(total));
        } else {
            amountStr = String.format(Locale.US, "%.1f", total);
        }
        return "- " + amountStr + " " + unit + " " + name;
    }

    public String toEditableLine(int portions) {
        String base = formatForPortions(portions);
        if (base.startsWith("- ")) {
            base = base.substring(2);
        }
        if (preferredStore != null && !preferredStore.trim().isEmpty()) {
            return base + " | " + preferredStore;
        }
        return base;
    }

    public static Ingredient parseLine(String rawLine, int portions) {
        String line = rawLine.trim();
        if (line.startsWith("-")) {
            line = line.substring(1).trim();
        }
        String store = "Lidl";
        int pipeIdx = line.lastIndexOf('|');
        if (pipeIdx != -1) {
            String candidateStore = line.substring(pipeIdx + 1).trim();
            if (!candidateStore.isEmpty()) {
                store = candidateStore;
            }
            line = line.substring(0, pipeIdx).trim();
        }

        int safePortions = Math.max(1, portions);
        String[] parts = line.split("\\s+");
        if (parts.length >= 3) {
            try {
                double amount = Double.parseDouble(parts[0].replace(",", "."));
                String unit = parts[1];
                StringBuilder nameBuilder = new StringBuilder();
                for (int i = 2; i < parts.length; i++) {
                    if (i > 2) nameBuilder.append(" ");
                    nameBuilder.append(parts[i]);
                }
                return new Ingredient(nameBuilder.toString(), amount / safePortions, unit, "", store);
            } catch (NumberFormatException ignored) {
            }
        }
        return new Ingredient(line, 1.0 / safePortions, "", "", store);
    }
}
