package Models;

import Exceptions.ValidationException;
public class MicrobiologyTest extends LabTest {
    private String specimenType;
    private int incubationDays;

    public MicrobiologyTest() {
    }
    public MicrobiologyTest(int id, String code, String name, double price,
                            String unit, Double minReference, Double maxReference,
                            boolean active, String specimenType, int incubationDays)
            throws ValidationException {
        super(id, code, name, price, unit, minReference, maxReference, active);
        setSpecimenType(specimenType);
        setIncubationDays(incubationDays);
    }
    public String getSpecimenType() {
        return specimenType;
    }
    public void setSpecimenType(String specimenType) throws ValidationException {
        if (specimenType == null || specimenType.isBlank()) {
            throw new ValidationException("Видът на микробиологичния материал е задължителен.");
        }
        this.specimenType = specimenType.trim();
    }
    public int getIncubationDays() {
        return incubationDays;
    }
    public void setIncubationDays(int incubationDays) throws ValidationException {
        if (incubationDays < 0) {
            throw new ValidationException("Дните за култивиране не могат да са отрицателни.");
        }
        this.incubationDays = incubationDays;
    }
    @Override
    public String getCategoryName() {
        return "Микробиология";
    }
    @Override
    public String getSampleInstructions() {
        return "Стерилен материал (" + specimenType + "), култивиране до " + incubationDays + " дни.";
    }
    @Override
    public String getSummary() {
        return "[" + getCode() + "] " + getName() + " (" + getCategoryName() + ") - " + getPrice() + " EUR";
    }
}