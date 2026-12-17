/**
 * Abstract base class for everybody who uses the app (inheritance, abstraction).
 */
public abstract class Person {
    private final String id;
    private String name;
    private String phone;

    protected Person(String id, String name, String phone) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id is required");
        this.id = id;
        setName(name);
        setPhone(phone);
    }

    public String getId()    { return id; }
    public String getName()  { return name; }
    public String getPhone() { return phone; }

    public final void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name is required");
        this.name = name.trim();
    }

    /** Indian mobile number: 10 digits starting with 6-9. */
    public final void setPhone(String phone) {
        if (phone == null || !phone.matches("[6-9][0-9]{9}")) {
            throw new IllegalArgumentException("Invalid phone number: " + phone);
        }
        this.phone = phone;
    }

    /** Each kind of person describes its own role (polymorphism). */
    public abstract String getRole();

    @Override
    public String toString() {
        return getRole() + "[" + id + ", " + name + "]";
    }
}
