package Models;
import Exceptions.ValidationException;
import java.time.LocalDate;

public class Patient {
    private int id;
    private Integer userId;
    private String fullName;
    private String egn;
    private String phone;
    private String email;
    private LocalDate birthDate;
    public Patient() {
    }
    public Patient(int id, Integer userId, String fullName, String egn,
                   String phone, String email, LocalDate birthDate) throws ValidationException {
        this.id = id;
        this.userId = userId;
        setFullName(fullName);
        setEgn(egn);
        setPhone(phone);
        setEmail(email);
        setBirthDate(birthDate);
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public Integer getUserId() {
        return userId;
    }
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    public String getFullName() {
        return fullName;
    }
    public void setFullName(String fullName) throws ValidationException {
        if (fullName == null || fullName.trim().length() < 2) {
            throw new ValidationException("Името на пациента е задължително.");
        }
        this.fullName = fullName.trim();
    }
    public String getEgn() {
        return egn;
    }
    public void setEgn(String egn) throws ValidationException {
        if (egn == null || !egn.matches("\\d{10}")) {
            throw new ValidationException("ЕГН трябва да съдържа точно 10 цифри.");
        }
        this.egn = egn;
    }
    public String getPhone() {
        return phone;
    }
    public void setPhone(String phone) throws ValidationException {
        if (phone == null || phone.isBlank()) {
            throw new ValidationException("Телефонът е задължителен.");
        }
        this.phone = phone.trim();
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) throws ValidationException {
        if (email == null || !email.contains("@") || !email.contains(".")) {
            throw new ValidationException("Невалиден имейл адрес.");
        }
        this.email = email.trim();
    }
    public LocalDate getBirthDate() {
        return birthDate;
    }
    public void setBirthDate(LocalDate birthDate) throws ValidationException {
        if (birthDate == null || birthDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Невалидна дата на раждане.");
        }
        this.birthDate = birthDate;
    }
}
