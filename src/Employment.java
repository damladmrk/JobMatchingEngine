/**
 * Represents an active, ongoing employment between
 * a Customer and a Freelancer.
 * This class primarily implemented to track who is working for whom.
 */
public class Employment {

    // --- Class Fields ---
    private String customerId;
    private String freelancerId;
    private String service;
    private boolean active; // Status flag to track if the job is ongoing

    /**
     * Constructs a new, active Employment record.
     *
     * @param customerId The ID of the customer who hired.
     * @param freelancerId The ID of the freelancer who was hired.
     * @param service The name of the service being performed.
     */
    public Employment(String customerId, String freelancerId, String service) {
        this.customerId = customerId;
        this.freelancerId = freelancerId;
        this.service = service;
        this.active = true; // All new employments start as 'active'.
    }

    // --- Getters and Setters ---

    /**
     * @return The customer's ID.
     */
    public String getCustomerId() { return customerId; }

    /**
     * @param customerId The customer's ID.
     */
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    /**
     * @return The freelancer's ID.
     */
    public String getFreelancerId() { return freelancerId; }

    /**
     * @param freelancerId The freelancer's ID.
     */
    public void setFreelancerId(String freelancerId) { this.freelancerId = freelancerId; }

    /**
     * @return The name of the service.
     */
    public String getService() { return service; }

    /**
     * @param service The name of the service.
     */
    public void setService(String service) { this.service = service; }

    /**
     * @return True if the job is currently active, false otherwise.
     */
    public boolean isActive() { return active; }

    /**
     * @param active The new active status.
     */
    public void setActive(boolean active) { this.active = active; }

    /**
     * A helper method to quickly mark an employment as 'inactive'
     * when a job is completed or cancelled.
     */
    public void end() {
        this.active = false;
    }
}
