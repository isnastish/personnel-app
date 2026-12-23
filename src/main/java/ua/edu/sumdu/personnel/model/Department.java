package ua.edu.sumdu.personnel.model;

/**
 * A department of the company.
 */
public class Department extends Entity {
    private final String name;
    private final String location;
    private final String phone;

    /**
     * @param id       primary key, or {@code null} for a new department
     * @param name     unique name
     * @param location building and room
     * @param phone    phone number, may be {@code null}
     */
    public Department(Integer id, String name, String location, String phone) {
        super(id);
        this.name = name;
        this.location = location;
        this.phone = phone;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public String getPhone() {
        return phone;
    }

    @Override
    public String toString() {
        return name;
    }
}
