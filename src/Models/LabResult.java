package Models;

import Exceptions.ValidationException;
import java.time.LocalDate;

public class LabResult {

    private int id;
    private int orderItemId;
    private Double numericValue;
    private String textValue;
    private boolean outOfRange;
    private String notes;
    private LocalDate resultDate;

    public LabResult() {
        this.resultDate = LocalDate.now();
    }

    public LabResult(int id, int orderItemId, Double numericValue, String textValue,
                     LabTest test, String notes, LocalDate resultDate) throws ValidationException {
        this.id = id;
        setOrderItemId(orderItemId);
        setResultValues(numericValue, textValue, test);
        this.notes = notes == null ? "" : notes.trim();
        setResultDate(resultDate);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(int orderItemId) throws ValidationException {
        if (orderItemId <= 0) {
            throw new ValidationException("Невалидно ID на позиция от заявка.");
        }
        this.orderItemId = orderItemId;
    }

    public Double getNumericValue() {
        return numericValue;
    }

    public String getTextValue() {
        return textValue;
    }

    public boolean isOutOfRange() {
        return outOfRange;
    }

    public void setResultValues(Double numericValue, String textValue, LabTest test) throws ValidationException {
        boolean hasText = textValue != null && !textValue.isBlank();
        if (numericValue == null && !hasText) {
            throw new ValidationException("Резултатът трябва да съдържа числова или текстова стойност.");
        }
        this.numericValue = numericValue;
        this.textValue = hasText ? textValue.trim() : null;

        if (numericValue != null && test != null) {
            this.outOfRange = test.isOutOfRange(numericValue);
        } else {
            this.outOfRange = false;
        }
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes.trim();
    }

    public LocalDate getResultDate() {
        return resultDate;
    }

    public void setResultDate(LocalDate resultDate) throws ValidationException {
        if (resultDate == null) {
            throw new ValidationException("Датата на резултата е задължителна.");
        }
        this.resultDate = resultDate;
    }
}
