package Models;

import Exceptions.ValidationException;

public class OrderItem {

    private int id;
    private int orderId;
    private int labTestId;
    private double price;

    public OrderItem() {
    }

    public OrderItem(int id, int orderId, int labTestId, double price) throws ValidationException {
        this.id = id;
        this.orderId = orderId;
        setLabTestId(labTestId);
        setPrice(price);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getLabTestId() {
        return labTestId;
    }

    public void setLabTestId(int labTestId) throws ValidationException {
        if (labTestId <= 0) {
            throw new ValidationException("Невалидно ID на изследване.");
        }
        this.labTestId = labTestId;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) throws ValidationException {
        if (price < 0) {
            throw new ValidationException("Цената на изследването не може да е отрицателна.");
        }
        this.price = price;
    }
}