package app.model;

public class User {
    private String name;
    private String email;
    private String city;
    private String phone;

    public User() {}

    public User(String name, String email, String city, String phone) {
        this.name = name;
        this.email = email;
        this.city = city;
        this.phone = phone;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getCity() { return city; }
    public String getPhone() { return phone; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setCity(String city) { this.city = city; }
    public void setPhone(String phone) { this.phone = phone; }
}
