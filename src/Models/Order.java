package Models;

import Exceptions.ValidationException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Order {

    private int id;
    private int patientId;
    private OrderStatus status = OrderStatus.CREATED;
    private LocalDate orderDate;
    private List<OrderItem> items = new ArrayList<>();

    public Order() {
        this.orderDate = LocalDate.now();
    }

    public Order(int id, int patientId, OrderStatus status, LocalDate orderDate) throws ValidationException {
        this.id = id;
        setPatientId(patientId);
        setStatus(status);
        setOrderDate(orderDate);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) throws ValidationException {
        if (patientId <= 0) {
            throw new ValidationException("Невалидно ID на пациент.");
        }
        this.patientId = patientId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) throws ValidationException {
        if (status == null) {
            throw new ValidationException("Статусът на заявката е задължителен.");
        }
        this.status = status;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) throws ValidationException {
        if (orderDate == null) {
            throw new ValidationException("Датата на заявката е задължителна.");
        }
        this.orderDate = orderDate;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void addItem(OrderItem item) throws ValidationException {
        if (item == null) {
            throw new ValidationException("Позицията в заявката не може да е празна.");
        }
        this.items.add(item);
    }

    public double getTotalPrice() {
        double total = 0.0;
        for (OrderItem item : items) {
            total += item.getPrice();
        }
        return total;
    }
}
