package ua.edu.sumdu.personnel.model;

import java.util.Objects;

/**
 * Base class for objects stored in the database and identified by a primary key.
 */
public abstract class Entity {
    private final Integer id;

    /**
     * @param id primary key, or {@code null} if the object has not been saved yet
     */
    protected Entity(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    /**
     * @return {@code true} if the object has not been saved to the database yet
     */
    public boolean isNew() {
        return id == null;
    }

    /** Saved entities are equal if they have the same class and key; unsaved ones are equal only to themselves. */
    @Override
    public boolean equals(Object otherObject) {
        if (this == otherObject) {
            return true;
        }
        if (otherObject == null || getClass() != otherObject.getClass()) {
            return false;
        }
        Entity other = (Entity) otherObject;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass().getName(), id);
    }
}
