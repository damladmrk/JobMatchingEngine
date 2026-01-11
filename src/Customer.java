/**
 * Represents a Customer user in the GigMatch Pro system.
 * This class extends the base User and adds properties for tracking
 * spending, loyalty status, blacklisted freelancers, and employment history.
 */
public class Customer extends User {

    // --- Class Fields ---

    /** The total amount of money this customer has ever spent. */
    private long totalSpent;
    /** The current loyalty tier based on spending. */
    private String loyaltyTier;
    /** A set of freelancer IDs that this customer has personally blacklisted. */
    private MyHashSet<String> blacklist;
    /** A counter for cancellations made by this customer within the current month. */
    private int cancelledCountThisMonth;
    /** The total number of times this customer has cancelled a job. */
    private int cancelledTotal;
    /** The total number of jobs this customer has ever initiated. */
    private int totalEmploymentCount;

    /**
     * Constructs a new Customer with default values.
     *
     * @param id The unique ID for this customer.
     */
    public Customer(String id) {
        super(id);
        this.totalSpent = 0;
        this.loyaltyTier = "BRONZE"; // All customers start at BRONZE
        this.blacklist = new MyHashSet<>();
        this.cancelledCountThisMonth = 0;
        this.cancelledTotal = 0;
        this.totalEmploymentCount = 0;
    }

    // --- Getters and Setters ---

    /**
     * @return The total, unmodified amount spent by the customer.
     */
    public long getTotalSpent() { return totalSpent; }

    /**
     * @param totalSpent The new total amount spent.
     */
    public void setTotalSpent(long totalSpent) {
        this.totalSpent = totalSpent;
    }

    /**
     * @return The customer's current loyalty tier string.
     */
    public String getLoyaltyTier() { return loyaltyTier; }

    /**
     * @return The set containing blacklisted freelancer IDs.
     */
    public MyHashSet<String> getBlacklist() { return blacklist; }

    /**
     * @return The total number of jobs this customer has ever cancelled.
     */
    public int getCancelledTotal() { return cancelledTotal; }

    /**
     * @param cancelledCount The new total cancellation count.
     */
    public void setCancelledTotal(int cancelledCount) {
        this.cancelledTotal = cancelledCount;
    }

    /**
     * @return The number of jobs cancelled *this month*.
     */
    public int getCancelledCountThisMonth() { return cancelledCountThisMonth; }

    /**
     * @param cancelledCountThisMonth The new count for cancellations this month.
     */
    public void setCancelledCountThisMonth(int cancelledCountThisMonth) {
        this.cancelledCountThisMonth = cancelledCountThisMonth;
    }

    /**
     * @return The total number of jobs this customer has ever started.
     */
    public int getTotalEmploymentCount() { return totalEmploymentCount; }

    /**
     * @param totalEmploymentCount The new total employment count.
     */
    public void setTotalEmploymentCount(int totalEmploymentCount) {
        this.totalEmploymentCount = totalEmploymentCount;
    }

    // --- Business Logic ---

    /**
     * Updates the customer's loyalty tier based on their "effective spending".
     * Effective spending is their 'totalSpent' *minus* a $250 penalty
     * for every job they have ever cancelled.
     * This method is called by 'simulate_month'.
     */
    public void updateLoyaltyTier() {
        // Calculate the 'effective' spending used only for loyalty calculation.
        // This does not modify the actual 'totalSpent' field.
        long totalWithPenalty = totalSpent - (250 * cancelledTotal);

        // Determine the tier based on the project's specified thresholds.
        if (totalWithPenalty >= 5000) {
            loyaltyTier = "PLATINUM";
        } else if (totalWithPenalty >= 2000) {
            loyaltyTier = "GOLD";
        } else if (totalWithPenalty >= 500) {
            loyaltyTier = "SILVER";
        } else {
            loyaltyTier = "BRONZE";
        }
    }
}
