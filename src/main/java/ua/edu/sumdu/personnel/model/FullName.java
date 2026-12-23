package ua.edu.sumdu.personnel.model;

/**
 * Last, first and middle name of a person.
 *
 * @param lastName   last name
 * @param firstName  first name
 * @param middleName middle name, may be {@code null}
 */
public record FullName(String lastName, String firstName, String middleName) {

    @Override
    public String toString() {
        String name = lastName + " " + firstName;
        return middleName == null ? name : name + " " + middleName;
    }
}
