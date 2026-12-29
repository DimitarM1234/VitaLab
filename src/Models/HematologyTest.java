package Models;

import Exceptions.ValidationException;
public class HematologyTest extends LabTest {
    private boolean fastingRequired;
    public HematologyTest() {
    }
    public HematologyTest(int id, String code, String name, double price,
                          String unit, Double minReference, Double maxReference,
                          boolean active, boolean fastingRequired) throws ValidationException {
        super(id, code, name, price, unit, minReference, maxReference, active);
        this.fastingRequired = fastingRequired;
    }
    public boolean isFastingRequired() {
        return fastingRequired;
    }
    public void setFastingRequired(boolean fastingRequired) {
        this.fastingRequired = fastingRequired;
    }
    @Override
    public String getCategoryName() {
        return "Хематология";
    }
    @Override
    public String getSampleInstructions() {
        return fastingRequired
                ? "Венозна кръв на гладно (8-12 часа преди пробата)."
                : "Венозна кръв (не се изисква гладуване).";
    }
    @Override
    public String getSummary() {
        return "[" + getCode() + "] " + getName() + " (" + getCategoryName() + ") - " + getPrice() + " EUR";
    }
}