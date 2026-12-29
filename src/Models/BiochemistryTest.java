package Models;

import Exceptions.ValidationException;
public class BiochemistryTest extends LabTest {
    private int fastingHours;
    public BiochemistryTest() {
    }
    public BiochemistryTest(int id, String code, String name, double price,
                            String unit, Double minReference, Double maxReference,
                            boolean active, int fastingHours) throws ValidationException {
        super(id, code, name, price, unit, minReference, maxReference, active);
        setFastingHours(fastingHours);
    }
    public int getFastingHours() {
        return fastingHours;
    }
    public void setFastingHours(int fastingHours) throws ValidationException {
        if (fastingHours < 0) {
            throw new ValidationException("Часовете на гладуване не могат да са отрицателни.");
        }
        this.fastingHours = fastingHours;
    }
    @Override
    public String getCategoryName() {
        return "Биохимия";
    }
    @Override
    public String getSampleInstructions() {
        return fastingHours > 0
                ? "Кръвен серум след " + fastingHours + " часа без храна."
                : "Кръвен серум без специални изисквания за гладуване.";
    }
    @Override
    public String getSummary() {
        return "[" + getCode() + "] " + getName() + " (" + getCategoryName() + ") - " + getPrice() + " EUR";
    }
}
