/**
 * Represents a service type offered on the platform (e.t., "paint", "web_dev").
 * This class acts as a data to hold the name of the service and its corresponding skill requirement profile.
 */
public class ServiceProfile {

    // --- Class Fields ---
    private String name;

    /** * Stores the skill *requirements* for this service.
     * This is always an int[5] array in the order:
     * [Technical, Communication, Creativity, Efficiency, Attention to Detail]
     */
    private int[] requirements; // [T, C, R, E, A]

    /**
     * Constructs a new ServiceProfile.
     * @param name The name of the service (e.g., "paint").
     * @param requirements The int[5] array of skill requirements.
     */
    public ServiceProfile(String name, int[] requirements) {
        this.name = name;
        this.requirements = requirements;
    }

    // --- Getters and Setters ---

    /**
     * @return The name of the service.
     */
    public String getName() { return name; }

    /**
     * @param name The new name for the service.
     */
    public void setName(String name) { this.name = name; }

    /**
     * @return The int[5] array of skill requirements.
     */
    public int[] getRequirements() { return requirements; }

    /**
     * @param requirements The new int[5] array of skill requirements.
     */
    public void setRequirements(int[] requirements) { this.requirements = requirements; }
}
