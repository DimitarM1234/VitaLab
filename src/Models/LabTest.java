package Models;

import Exceptions.ValidationException;
public abstract class LabTest implements TestBehavior {
    private int id;
    private String code;
    private String name;
    private double price;
    private String unit;
    private Double minReference;
    private Double maxReference;
    private boolean active = true;
    protected LabTest() {
    }
    protected LabTest(int id, String code, String name, double price,
                      String unit, Double minReference, Double maxReference, boolean active)
            throws ValidationException {
        this.id = id;
        setCode(code);
        setName(name);
        setPrice(price);
        setUnit(unit);
        setReferenceRange(minReference, maxReference);
        this.active = active;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getCode() {
        return code;
    }
    public void setCode(String code) throws ValidationException {
        if (code == null || code.isBlank()) {
            throw new ValidationException("Кодът на изследването е задължителен.");
        }
        this.code = code.trim().toUpperCase();
    }
    public String getName() {
        return name;
    }
    public void setName(String name) throws ValidationException {
        if (name == null || name.trim().length() < 2) {
            throw new ValidationException("Наименованието на изследването е задължително.");
        }
        this.name = name.trim();
    }
    public double getPrice() {
        return price;
    }
    public void setPrice(double price) throws ValidationException {
        if (price < 0) {
            throw new ValidationException("Цената не може да е отрицателна.");
        }
        this.price = price;
    }
    public String getUnit() {
        return unit;
    }
    public void setUnit(String unit) {
        this.unit = unit == null ? "" : unit.trim();
    }
    public Double getMinReference() {
        return minReference;
    }
    public Double getMaxReference() {
        return maxReference;
    }
    public void setReferenceRange(Double minReference, Double maxReference) throws ValidationException {
        if (minReference != null && maxReference != null && minReference > maxReference) {
            throw new ValidationException("Минималната референтна стойност не може да е по-голяма от максималната.");
        }
        this.minReference = minReference;
        this.maxReference = maxReference;
    }
    public boolean isActive() {
        return active;
    }
    public void setActive(boolean active) {
        this.active = active;
    }
    public boolean isOutOfRange(double numericValue) {
        if (minReference != null && numericValue < minReference) {
            return true;
        }
        if (maxReference != null && numericValue > maxReference) {
            return true;
        }
        return false;
    }
    @Override
    public String formatReferenceRange() {
        if (minReference == null && maxReference == null) {
            return "Няма числов интервал";
        }
        String minText = minReference != null ? minReference.toString() : "-";
        String maxText = maxReference != null ? maxReference.toString() : "-";
        String unitText = (unit == null || unit.isBlank()) ? "" : " " + unit;
        return minText + " - " + maxText + unitText;
    }
    public abstract String getSummary();
}