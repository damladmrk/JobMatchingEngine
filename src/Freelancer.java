/**
 * Represents a Freelancer user in the GigMatch Pro system.
 * This class holds all data related to a freelancer's skills, job history,
 * and current status (e.g., availability, burnout).
 * It implements Comparable to allow for sorting in MyTreeSet
 * based on the composite score.
 */
public class Freelancer extends User implements Comparable<Freelancer>{

    // --- Class Fields ---
    private String service;
    private int price;
    private int[] skills; // An array [T, C, R, E, A]
    private double avgRating;

    // Job history counters
    private int completedTotal;
    private int cancelledTotal;

    // Monthly counters (reset by simulate_month)
    private int completedThisMonth;
    private int cancelledThisMonth;

    // Status flags
    private boolean available;
    private boolean burnout;
    private boolean platformBanned;

    // Stores the last calculated score to avoid re-calculation.
    private int compositeScore;

    /**
     * Constructs a new Freelancer with their initial service, price, and skills.
     *
     * @param id The unique ID for this freelancer.
     * @param service The name of the service they offer.
     * @param price The fixed price for their service.
     * @param skills An int[5] array of their initial skills (T,C,R,E,A).
     */
    public Freelancer(String id, String service, int price, int[] skills) {
        super(id);
        this.service = service;
        this.price = price;
        this.skills = skills;

        // 5-star rating upon registration.
        this.avgRating = 5.0;

        // Initialize all job counters to 0
        this.completedTotal = 0;
        this.cancelledTotal = 0;
        this.completedThisMonth = 0;
        this.cancelledThisMonth = 0;

        // Initialize status
        this.available = true;
        this.burnout = false;
        this.platformBanned = false;
        this.compositeScore = 0; // Will be calculated by GigMatchPro
    }

    // --- Standard Getters and Setters ---

    /** @return The freelancer's current service type. */
    public String getService() { return service; }
    /** @param service The new service type. */
    public void setService(String service) { this.service = service; }

    /** @return The freelancer's fixed price. */
    public int getPrice() { return price; }
    /** @param price The new fixed price. */
    public void setPrice(int price) { this.price = price; }

    /** @return The int[5] array of skills. */
    public int[] getSkills() { return skills; }
    /** @param skills The new int[5] array of skills. */
    public void setSkills(int[] skills) { this.skills = skills; }

    /** @return The freelancer's current average rating. */
    public double getAvgRating() { return avgRating; }
    /** @param avgRating The new average rating. */
    public void setAvgRating(double avgRating) { this.avgRating = avgRating; }

    /** @return Total completed jobs (lifetime). */
    public int getCompletedTotal() { return completedTotal; }
    /** @param completedTotal The new total. */
    public void setCompletedTotal(int completedTotal) { this.completedTotal = completedTotal; }

    /** @return Total cancelled jobs (lifetime). */
    public int getCancelledTotal() { return cancelledTotal; }
    /** @param cancelledTotal The new total. */
    public void setCancelledTotal(int cancelledTotal) { this.cancelledTotal = cancelledTotal; }

    /** @return Jobs completed this simulated month. */
    public int getCompletedThisMonth() { return completedThisMonth; }
    /** @param completedThisMonth The new count for this month. */
    public void setCompletedThisMonth(int completedThisMonth) {
        this.completedThisMonth = completedThisMonth;
    }

    /** @return Jobs cancelled this simulated month. */
    public int getCancelledThisMonth() { return cancelledThisMonth; }
    /** @param cancelledThisMonth The new count for this month. */
    public void setCancelledThisMonth(int cancelledThisMonth) {
        this.cancelledThisMonth = cancelledThisMonth;
    }

    /** @return True if the freelancer is not on an active job. */
    public boolean isAvailable() { return available; }
    /** @param available The new availability status. */
    public void setAvailable(boolean available) { this.available = available; }

    /** @return True if the freelancer is suffering from burnout. */
    public boolean isBurnout() { return burnout; }
    /** @param burnout The new burnout status. */
    public void setBurnout(boolean burnout) { this.burnout = burnout; }

    /** @return True if the freelancer is permanently banned. */
    public boolean isPlatformBanned() { return platformBanned; }
    /** @param platformBanned The new banned status. */
    public void setPlatformBanned(boolean platformBanned) { this.platformBanned = platformBanned; }

    /** @return The last calculated composite score. */
    public int getCompositeScore() { return compositeScore; }
    /** @param compositeScore The new composite score (set by GigMatchPro). */
    public void setCompositeScore(int compositeScore) { this.compositeScore = compositeScore; }

    // --- Logic Methods ---

    /**
     * Compares this freelancer to another, defining the sorting order for the tree.
     *
     * @param other The other freelancer to compare against.
     * @return A negative integer, zero, or a positive integer as this object
     * is less than, equal to, or greater than the specified object.
     */
    @Override
    public int compareTo(Freelancer other) {
        // Primary sort: compositeScore (descending).
        if (this.compositeScore != other.compositeScore) {
            return Integer.compare(other.compositeScore, this.compositeScore);
        }

        // Secondary sort (tie-breaker): freelancer ID (ascending).
        // This uses standard alphabetical order.
        return this.getId().compareTo(other.getId());
    }

    /**
     * Checks if two Freelancer objects are equal.
     * Consistent with compareTo, equality is based *only* on the ID.
     *
     * @param obj The object to compare with.
     * @return True if the IDs are the same, false otherwise.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Freelancer that = (Freelancer) obj;
        // Two freelancers are 'equal' if they have the same ID.
        return this.id.equals(that.id);
    }

    /**
     * Generates a hash code for the Freelancer.
     * Must be consistent with equals() (based on ID).
     *
     * @return The hash code of the freelancer's ID.
     */
    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    /**
     * Increases freelancer skills after a job is completed with a 4+ star rating.
     * Finds the top 3 required skills from the *service* (req array)
     * and applies gains to the freelancer's *own* skills.
     *
     * @param req The int[5] requirement array of the *service* that was completed.
     */
    public void gainSkill(int[] req) {
        int primaryIdx = -1;
        int sec1Idx = -1;
        int sec2Idx = -1;

        // 1. Find the primary skill (highest requirement value).
        int maxVal = -1;
        for (int i = 0; i < 5; i++) {
            if (req[i] > maxVal) {
                maxVal = req[i];
                primaryIdx = i;
            }
        }

        // 2. Find the first secondary skill (second-highest value).
        maxVal = -1;
        for (int i = 0; i < 5; i++) {
            // Skip the primary index we already found
            if (i == primaryIdx) continue;

            if (req[i] > maxVal) {
                maxVal = req[i];
                sec1Idx = i;
            }
        }

        // 3. Find the second secondary skill (third-highest value).
        maxVal = -1;
        for (int i = 0; i < 5; i++) {
            // Skip both indices we've already found
            if (i == primaryIdx || i == sec1Idx) continue;

            if (req[i] > maxVal) {
                maxVal = req[i];
                sec2Idx = i;
            }
        }

        // 4. Apply the skill gains to this freelancer's 'skills' array, with a 100-point cap.
        if (primaryIdx != -1) {
            skills[primaryIdx] = Math.min(100, skills[primaryIdx] + 2);
        }
        if (sec1Idx != -1) {
            skills[sec1Idx] = Math.min(100, skills[sec1Idx] + 1);
        }
        if (sec2Idx != -1) {
            skills[sec2Idx] = Math.min(100, skills[sec2Idx] + 1);
        }
    }
}