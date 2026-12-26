package ua.edu.sumdu.personnel.model;

/**
 * Order in which employees are sorted by full name.
 */
public enum SortOrder {
    ASCENDING("Name: A → Z"),
    DESCENDING("Name: Z → A");

    private final String title;

    SortOrder(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}
