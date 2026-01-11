/**
 * Represents a pending request for a freelancer to change their service type.
 * This class acts as a simple data container.
 */
public class ServiceChangeRequest {

    // --- Class Fields ---
    private String freelancerId;
    private String newService;
    private int newPrice;

    /**
     * Constructs a new ServiceChangeRequest.
     *
     * @param freelancerId The ID of the freelancer requesting the change.
     * @param newService   The target service type (e.g., "web_dev").
     * @param newPrice     The new price for the target service.
     */
    public ServiceChangeRequest(String freelancerId, String newService, int newPrice) {
        this.freelancerId = freelancerId;
        this.newService = newService;
        this.newPrice = newPrice;
    }

    // --- Getters and Setters ---

    /**
     * @return The ID of the freelancer.
     */
    public String getFreelancerId() { return freelancerId; }

    /**
     * @param freelancerId The ID of the freelancer.
     */
    public void setFreelancerId(String freelancerId) { this.freelancerId = freelancerId; }

    /**
     * @return The name of the new service.
     */
    public String getNewService() { return newService; }

    /**
     * @param newService The name of the new service.
     */
    public void setNewService(String newService) { this.newService = newService; }

    /**
     * @return The new price for the service.
     */
    public int getNewPrice() { return newPrice; }

    /**
     * @param newPrice The new price for the service.
     */
    public void setNewPrice(int newPrice) { this.newPrice = newPrice; }
}