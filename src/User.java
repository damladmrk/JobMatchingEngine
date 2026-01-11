/**
 * An abstract base class representing a user in the GigMatch Pro system.
 * This class provides the common properties and methods shared by
 * all user types (e.g., Customer, Freelancer), primarily a unique ID.
 * It also enforces ID-based equality.
 */
public abstract class User {

    /** The unique identifier for this user. */
    protected String id;

    /**
     * Constructs a new User with the specified ID.
     * @param id The unique ID for the user.
     */
    public User(String id) {
        this.id = id;
    }

    /**
     * @return The unique ID of this user.
     */
    public String getId() {
        return id;
    }

    /**
     * Checks if this User is equal to another object.
     * Equality is determined only by the 'id' field.
     * @param o The object to compare with.
     * @return true if the objects are of the same class and have the same ID.
     */
    @Override
    public boolean equals(Object o) {
        // Standard identity check
        if (this == o) return true;

        // Check if the other object is a User
        if (!(o instanceof User)) return false;

        // Cast and compare the IDs
        User other = (User) o;
        return this.id.equals(other.id);
    }

    /**
     * Generates a hash code for the User.
     * @return The hash code of the user's ID.
     */
    @Override
    public int hashCode() {
        return id.hashCode();
    }
}