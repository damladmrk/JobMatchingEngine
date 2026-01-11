import java.util.ArrayList;
import java.util.LinkedList;

/**
 * The main controller class for the GigMatch Pro system.
 * It manages all users, services, data structures, and core business logic.
 * This class is the main controller of the application, handling
 * all commands from the Main.java file.
 */
public class GigMatchPro {

    // --- 1. CORE DATA STRUCTURES ---

    /** Stores all users (Customers and Freelancers) by their unique ID. */
    private MyHashMap<String, User> allUsers;
    /** Stores the 10 predefined service profiles by name. */
    private MyHashMap<String, ServiceProfile> serviceDefinitions;
    /**Maps a service name to a sorted tree of freelancers. */
    private MyHashMap<String, MyTreeSet<Freelancer>> rankedFreelancersByService;
    /** Tracks all *active* jobs, mapping a Freelancer ID to their Employment record. */
    private MyHashMap<String, Employment> activeEmploymentByFreelancerId;
    /** Queues service changes to be processed by simulateMonth. */
    private LinkedList<ServiceChangeRequest> pendingServiceChanges;


    // --- 2. CONSTRUCTOR ---

    /**
     * Initializes the GigMatchPro system.
     * Sets up the data structures and pre-loads the service types.
     */
    public GigMatchPro() {
        this.allUsers = new MyHashMap<>();
        this.serviceDefinitions = new MyHashMap<>();
        this.rankedFreelancersByService = new MyHashMap<>();
        this.activeEmploymentByFreelancerId = new MyHashMap<>();
        this.pendingServiceChanges = new LinkedList<>();
        loadServiceDefinitions();
        // Pre-populate the rankedFreelancers map with an empty tree for each service
        for (String serviceName : serviceDefinitions.keySet()) {
            rankedFreelancersByService.put(serviceName, new MyTreeSet<Freelancer>());
        }
    }

    /**
     * Private helper to load the 10 predefined service types and their
     * skill requirements [T, C, R, E, A] into the 'serviceDefinitions' map.
     */
    private void loadServiceDefinitions() {
        serviceDefinitions.put("paint", new ServiceProfile("paint", new int[]{70, 60, 50, 85, 90}));
        serviceDefinitions.put("web_dev", new ServiceProfile("web_dev", new int[]{95, 75, 85, 80, 90}));
        serviceDefinitions.put("graphic_design",new ServiceProfile("graphic_design", new int[]{75, 85, 95, 70, 85}));
        serviceDefinitions.put("data_entry", new ServiceProfile("data_entry", new int[]{50, 50, 30, 95, 95}));
        serviceDefinitions.put("tutoring", new ServiceProfile("tutoring", new int[]{80, 95, 70, 90, 75}));
        serviceDefinitions.put("cleaning",new ServiceProfile("cleaning", new int[]{40, 60, 40, 90, 85}));
        serviceDefinitions.put("writing", new ServiceProfile("writing", new int[]{70, 85, 90, 80, 95}));
        serviceDefinitions.put("photography", new ServiceProfile("photography", new int[]{85, 80, 90, 75, 90}));
        serviceDefinitions.put("plumbing",new ServiceProfile("plumbing", new int[]{85, 65, 60, 90, 85}));
        serviceDefinitions.put("electrical", new ServiceProfile("electrical", new int[]{90, 65, 70, 95, 95}));
    }

    // --- 3. CORE LOGIC HELPERS ---

    /**
     * Calculates the integer composite score for a freelancer.
     * This score is used for ranking in 'request_job' and is based on
     * skills, rating, reliability, and burnout status.
     *
     * @param f The Freelancer to calculate the score for.
     * @return The calculated integer composite score.
     */
    private int calculateCompositeScore(Freelancer f) {
        // Get the service requirements (S vector)
        ServiceProfile prof = serviceDefinitions.get(f.getService());
        int[] req = prof.getRequirements();
        // Get the freelancer's skills (F vector)
        int[] skl = f.getSkills();

        // 1. Calculate Skill Score (Dot product / Max possible score)
        double dot = 0, sumReq = 0;
        for (int i = 0; i < 5; i++) {
            dot += skl[i] * req[i];
            sumReq += req[i];
        }
        double skillScore = dot / (100 * sumReq);

        // 2. Calculate Rating Score (Normalized 0.0-1.0)
        double ratingScore = f.getAvgRating() / 5.0;

        // 3. Calculate Reliability Score (1.0 - (cancelled / total))
        double reliabilityScore = (f.getCompletedTotal() + f.getCancelledTotal() == 0)
                ? 1.0 // Default to 1.0 if no job history
                : 1.0 - ((double) f.getCancelledTotal() /
                (f.getCompletedTotal() + f.getCancelledTotal()));

        // 4. Determine Burnout Penalty
        double penalty = f.isBurnout() ? 0.45 : 0.0;

        // 5. Apply the final weighted formula and floor to an integer
        int composite = (int) Math.floor(10000 * (0.55 * skillScore + 0.25 * ratingScore + 0.20 * reliabilityScore - penalty));

        // Store the calculated score in the freelancer object for quick retrieval
        f.setCompositeScore(composite);
        return composite;
    }

    // --- 4. PUBLIC COMMAND METHODS ---

    /**
     * Queues a service change request for a freelancer.
     * The change will be applied during the next 'simulateMonth'.
     *
     * @param freelancerId The ID of the freelancer.
     * @param newService The name of the new service.
     * @param newPrice The new price.
     * @return A formatted log string (success or error).
     */
    public String changeService(String freelancerId, String newService, int newPrice) {
        // 1. Validate freelancer exists
        User user = allUsers.get(freelancerId);
        if (user == null || !(user instanceof Freelancer)) {
            return "Some error occurred in change_service.";
        }

        Freelancer f = (Freelancer) user;

        // 2. Validate service exists
        if (!serviceDefinitions.containsKey(newService)) {
            return "Some error occurred in change_service.";
        }

        // 3. Validate price is positive
        if (newPrice <= 0) {
            return "Some error occurred in change_service.";
        }

        // 4. Add the request to the pending queue (using allowed LinkedList)
        ServiceChangeRequest req = new ServiceChangeRequest(freelancerId, newService, newPrice);
        pendingServiceChanges.add(req);

        // 5. Log success
        return "service change for " + freelancerId + " queued from " +
                f.getService() + " to " + newService;
    }

    /**
     * Immediately updates a freelancer's skills and recalculates their
     * composite score and position in the tree.
     *
     * @param freelancerId The ID of the freelancer.
     * @param newSkills The new int[5] skill array.
     * @return A formatted log string (success or error).
     */
    public String updateSkill(String freelancerId, int[] newSkills) {
        // 1. Validate freelancer
        User user = allUsers.get(freelancerId);
        if (user == null || !(user instanceof Freelancer)) {
            return "Some error occurred in update_skill.";
        }

        Freelancer f = (Freelancer) user;

        // 2. Validate all skill values are in the [0, 100] range
        for (int s : newSkills) {
            if (s < 0 || s > 100) {
                return "Some error occurred in update_skill.";
            }
        }

        // 3. Must remove from the tree before changing the score
        MyTreeSet<Freelancer> serviceTree = rankedFreelancersByService.get(f.getService());
        if (serviceTree != null) {
            serviceTree.remove(f); // Remove using the old score and ID
        }

        // 4. Apply the new skills
        f.setSkills(newSkills);

        // 5. Recalculate score based on new skills
        calculateCompositeScore(f);

        // 6. Add back to the tree with the *new* score
        if (serviceTree != null) {
            serviceTree.add(f);
        }

        // 7. Log success
        return "updated skills of " + freelancerId + " for " + f.getService();
    }

    /**
     * Registers a new Freelancer in the system.
     * Calculates their initial composite score and adds them to the appropriate
     * service type group.
     *
     * @param id The unique ID.
     * @param service The initial service name.
     * @param price The initial price.
     * @param skills The initial int[5] skill array.
     * @return A formatted log string (success or error).
     */
    public String registerFreelancer(String id, String service, int price, int[] skills) {
        // Validate ID uniqueness, service existence, and positive price
        if (allUsers.containsKey(id) || !serviceDefinitions.containsKey(service) || price <= 0) {
            return "Some error occurred in register_freelancer.";
        }

        // Create and initialize the new Freelancer
        Freelancer f = new Freelancer(id, service, price, skills);
        calculateCompositeScore(f); // Calculate initial score

        // Add to the main user map for O(1) lookup
        allUsers.put(id, f);

        // Add to the service-specific sorted tree for O(log N) sorted access
        rankedFreelancersByService.get(service).add(f);

        return "registered freelancer " + id;
    }

    /**
     * Registers a new Customer in the system.
     *
     * @param id The unique ID.
     * @return A formatted log string (success or error).
     */
    public String registerCustomer(String id) {
        // Validate ID uniqueness
        if (allUsers.containsKey(id)) {
            return "Some error occurred in register_customer.";
        }

        Customer c = new Customer(id);
        allUsers.put(id, c); // Add to the main user map
        return "registered customer " + id;
    }


    /**
     * Finds, lists, and auto-employs the top N available freelancers for a service.
     * This is the core matching logic of the system.
     *
     * @param customerId The ID of the customer requesting the job.
     * @param serviceType The name of the service requested.
     * @param numCandidates The maximum number of candidates to list.
     * @return A multi-line log string with the list and auto-employ confirmation.
     */
    public String requestJob(String customerId, String serviceType, int numCandidates) {

        // 1. Validate customer
        User u = allUsers.get(customerId);
        if (u == null || !(u instanceof Customer)) {
            return "Some error occurred in request_job.";
        }
        Customer customer = (Customer) u;

        // 2. Validate service
        if (!serviceDefinitions.containsKey(serviceType)) {
            return "Some error occurred in request_job.";
        }

        // 3. Get the sorted tree of freelancers for this service
        MyTreeSet<Freelancer> tree = rankedFreelancersByService.get(serviceType);
        if (tree == null) {
            return "Some error occurred in request_job.";
        }

        // 4. Find the top N eligible candidates
        ArrayList<Freelancer> candidates = new ArrayList<>();
        MyTreeSet.MyIterator<Freelancer> it = tree.iterator();

        // Iterate through the sorted tree (highest score first)
        while (it.hasNext() && candidates.size() < numCandidates) {
            Freelancer f = it.next();

            // Apply eligibility filters
            if (!f.isAvailable()) continue; // Skip if on another job
            if (f.isPlatformBanned()) continue; // Skip if banned
            if (customer.getBlacklist().contains(f.getId())) continue; // Skip if blacklisted by this customer

            // This freelancer is eligible
            candidates.add(f);
        }

        // 5. Handle "no results" case
        if (candidates.isEmpty()) {
            return "no freelancers available";
        }

        // 6. Build the output string for the candidate list
        String output = "";

        output += "available freelancers for " + serviceType + " (top " + numCandidates + "):\n";

        for (Freelancer f : candidates) {
            output += f.getId()
                    + " - composite: " + f.getCompositeScore()
                    + ", price: " + f.getPrice()
                    + ", rating: " + String.format("%.1f", f.getAvgRating())
                    + "\n";
        }

        // 7. Auto-employ the best candidate (the first one in the list)
        Freelancer best = candidates.get(0);

        // 8. Create the employment record
        Employment job = new Employment(customerId, best.getId(), best.getService());
        activeEmploymentByFreelancerId.put(best.getId(), job); // Track as active
        best.setAvailable(false); // Mark freelancer as busy
        customer.setTotalEmploymentCount(customer.getTotalEmploymentCount() + 1); // Increment job count

        // 9. Add the final confirmation line
        output += "auto-employed best freelancer: " + best.getId() + " for customer " + customerId;
        return output;
    }


    /**
     * Manually employs a specific freelancer for a customer.
     * Bypasses the ranking system but still checks for availability and blacklists.
     *
     * @param customerId The ID of the customer.
     * @param freelancerId The ID of the freelancer to employ.
     * @return A formatted log string (success or error).
     */
    public String employ_freelancer(String customerId, String freelancerId) {
        // 1. Validate both customer and freelancer
        User userC = allUsers.get(customerId);
        User userF = allUsers.get(freelancerId);

        if (userC == null || !(userC instanceof Customer) ||
                userF == null || !(userF instanceof Freelancer)) {
            return "Some error occurred in employ.";
        }

        Customer c = (Customer) userC;
        Freelancer f = (Freelancer) userF;

        // 2. Check customer's personal blacklist
        if (c.getBlacklist().contains(freelancerId)) {
            return "Some error occurred in employ.";
        }

        // 3. Check freelancer's availability and ban status
        if (!f.isAvailable() || f.isPlatformBanned()) {
            return "Some error occurred in employ.";
        }

        // 4. Create the new employment record
        Employment job = new Employment(customerId, freelancerId, f.getService());
        activeEmploymentByFreelancerId.put(freelancerId, job);

        // 5. Update freelancer and customer status
        f.setAvailable(false); // Mark as busy
        c.setTotalEmploymentCount(c.getTotalEmploymentCount() + 1);

        // 6. Log success
        return customerId + " employed " + freelancerId + " for " + f.getService();
    }

    /**
     * Cancels an active job, initiated by the Customer.
     * The customer receives a penalty via 'cancelledTotal' counter,
     *
     * @param customerId The ID of the customer cancelling.
     * @param freelancerId The ID of the freelancer on the job.
     * @return A formatted log string (success or error).
     */
    public String cancelByCustomer(String customerId, String freelancerId) {

        // 1. Validate both users
        User uc = allUsers.get(customerId);
        User uf = allUsers.get(freelancerId);

        if (uc == null || !(uc instanceof Customer) ||
                uf == null || !(uf instanceof Freelancer)) {
            return "Some error occurred in cancel_by_customer.";
        }

        Customer c = (Customer) uc;
        Freelancer f = (Freelancer) uf;

        // 2. Validate that this is an active, correct employment
        Employment job = activeEmploymentByFreelancerId.get(freelancerId);
        if (job == null || !job.isActive() || !job.getCustomerId().equals(customerId)) {
            // Error if no active job, or if the job belongs to another customer
            return "Some error occurred in cancel_by_customer.";
        }

        // 3. End the job
        job.end(); // Mark as inactive
        activeEmploymentByFreelancerId.remove(freelancerId); // Remove from active map

        // 4. Make the freelancer available again
        f.setAvailable(true);

        // 5. Apply penalty to customer (increment cancellation counter)
        c.setCancelledTotal(c.getCancelledTotal() + 1);

        // 6. Re-calculate freelancer score and update the tree
        MyTreeSet<Freelancer> tree = rankedFreelancersByService.get(f.getService());
        tree.remove(f);
        calculateCompositeScore(f);
        tree.add(f);

        // 7. Log success
        return "cancelled by customer: " + customerId + " cancelled " + freelancerId;
    }

    /**
     * Cancels an active job, initiated by the Freelancer.
     * The freelancer receives multiple penalties (rating, skills, reliability).
     *
     * @param freelancerId The ID of the freelancer cancelling.
     * @return A formatted log string (can be multi-line if banned).
     */
    public String cancelByFreelancer(String freelancerId) {

        // 1. Validate freelancer
        User uf = allUsers.get(freelancerId);
        if (uf == null || !(uf instanceof Freelancer)) {
            return "Some error occurred in cancel_by_freelancer.";
        }
        Freelancer f = (Freelancer) uf;

        // 2. Validate active employment
        Employment job = activeEmploymentByFreelancerId.get(freelancerId);
        if (job == null || !job.isActive()) {
            return "Some error occurred in cancel_by_freelancer.";
        }
        String customerId = job.getCustomerId();

        // 3. End the job
        job.end();
        activeEmploymentByFreelancerId.remove(freelancerId);

        // 4. Make freelancer available
        f.setAvailable(true);

        // 5. Apply Rating Penalty (add a 0-star review)
        int n_old = f.getCompletedTotal() + f.getCancelledTotal() + 1;
        double newAvg = ((f.getAvgRating() * n_old) + 0) / (n_old + 1);
        f.setAvgRating(newAvg);

        // 6. Apply Skill Degradation Penalty (-3 to all skills)
        int[] s = f.getSkills();
        for (int i = 0; i < s.length; i++) {
            s[i] = Math.max(0, s[i] - 3); // Skills cannot drop below 0
        }
        f.setSkills(s);

        // 7. Increment freelancer's cancellation counters
        f.setCancelledTotal(f.getCancelledTotal() + 1);
        f.setCancelledThisMonth(f.getCancelledThisMonth() + 1); // For ban check

        // 8. Update the MyTreeSet (score changed due to rating, skills, reliability)
        MyTreeSet<Freelancer> tree = rankedFreelancersByService.get(f.getService());
        tree.remove(f);
        calculateCompositeScore(f);
        tree.add(f);

        // 9. Check for platform ban
        boolean banned = false;
        if (f.getCancelledThisMonth() >= 5) {
            f.setPlatformBanned(true);
            banned = true;
            // Permanently remove from the sorted tree so they cannot be found
            tree.remove(f);
        }

        // 10. Build the output log
        String output = "cancelled by freelancer: " + freelancerId + " cancelled " + customerId;
        if (banned) {
            // Append ban message if the freelancer was banned
            output += "\nplatform banned freelancer: " + freelancerId;
        }
        return output;
    }


    /**
     * Completes an active job and applies a customer-given rating.
     * Applies skill gains (if rating >= 4) and handles payment.
     *
     * @param freelancerId The ID of the freelancer who completed the job.
     * @param rating The integer rating (0-5) given by the customer.
     * @return A formatted log string (success or error).
     */
    public String completeAndRate(String freelancerId, int rating) {

        // 1. Validate freelancer
        User u = allUsers.get(freelancerId);
        if (u == null || !(u instanceof Freelancer)) {
            return "Some error occurred in complete_and_rate.";
        }
        Freelancer f = (Freelancer) u;

        // 2. Validate rating range [0, 5]
        if (rating < 0 || rating > 5) {
            return "Some error occurred in complete_and_rate.";
        }

        // 3. Validate active employment
        Employment job = activeEmploymentByFreelancerId.get(freelancerId);
        if (job == null || !job.isActive()) {
            return "Some error occurred in complete_and_rate.";
        }
        String customerId = job.getCustomerId();
        Customer c = (Customer) allUsers.get(customerId);

        // 4. End the job
        job.end();
        activeEmploymentByFreelancerId.remove(freelancerId);

        // 5. Apply the new rating
        // This formula is based on the "5-star start" logic
        int n_old = f.getCompletedTotal() + f.getCancelledTotal() + 1;
        double newAvg = ((f.getAvgRating() * n_old) + rating) / (n_old + 1);
        f.setAvgRating(newAvg);

        // 6. Increment completion counters
        f.setCompletedTotal(f.getCompletedTotal() + 1);
        f.setCompletedThisMonth(f.getCompletedThisMonth() + 1); // For burnout check

        // 7. Apply Skill Gains (if rating is 4 or 5)
        if (rating >= 4) {
            ServiceProfile profile = serviceDefinitions.get(f.getService());
            f.gainSkill(profile.getRequirements()); // Calls helper in Freelancer
        }

        // 8. Process Payment
        double discountRate = 0.0;
        // Get customer's loyalty tier and set the discount percentage
        switch (c.getLoyaltyTier()) {
            case "SILVER": discountRate = 0.05; break;
            case "GOLD": discountRate = 0.10; break;
            case "PLATINUM": discountRate = 0.15; break;
            // BRONZE has 0.0 discount
        }

        // Calculate final payment
        double discounted = f.getPrice() * (1 - discountRate);
        long payment = (long) Math.floor(discounted);

        // Add payment to customer's total spending (for loyalty)
        c.setTotalSpent(c.getTotalSpent() + payment);

        // 9. Make freelancer available again
        f.setAvailable(true);

        // 10. Update the MyTreeSet (score changed due to rating, skills, reliability)
        MyTreeSet<Freelancer> tree = rankedFreelancersByService.get(f.getService());
        tree.remove(f);
        calculateCompositeScore(f);
        tree.add(f);

        // 11. Log success
        return freelancerId + " completed job for " + customerId + " with rating " + rating;
    }


    /**
     * Advances the system by one month.
     * 1. Processes all pending service changes.
     * 2. Updates burnout statuses for all freelancers.
     * 3. Recalculates loyalty tiers for all customers.
     *
     * @return A "month complete" log string.
     */
    public String simulateMonth() {

        // 1. Process all pending service change requests
        for (ServiceChangeRequest req : pendingServiceChanges) {

            User u = allUsers.get(req.getFreelancerId());
            if (u == null || !(u instanceof Freelancer)) continue;
            Freelancer f = (Freelancer) u;

            // Remove from the *old* service's tree (using old score)
            MyTreeSet<Freelancer> oldTree = rankedFreelancersByService.get(f.getService());
            if (oldTree != null) oldTree.remove(f);

            // Update freelancer's details
            f.setService(req.getNewService());
            f.setPrice(req.getNewPrice());

            // Recalculate score based on *new* service requirements
            calculateCompositeScore(f);

            // Add to the *new* service's tree (with new score)
            MyTreeSet<Freelancer> newTree = rankedFreelancersByService.get(f.getService());
            if (newTree != null) newTree.add(f);
        }
        // Clear the queue for the next month
        pendingServiceChanges.clear();


        // 2. Update Burnout Status for all freelancers
        // (Iterate over the .values() list from our MyHashMap)
        for (User u : allUsers.values()) {
            if (!(u instanceof Freelancer)) continue; // Skip customers
            Freelancer f = (Freelancer) u;

            boolean previousBurnout = f.isBurnout();
            boolean newBurnout = previousBurnout; // Assume no change initially

            if (!previousBurnout) {
                // Rule: Trigger burnout if not burned out and completed >= 5 jobs
                if (f.getCompletedThisMonth() >= 5) {
                    newBurnout = true;
                }
            } else {
                // Rule: Recover from burnout if burned out and completed <= 2 jobs
                if (f.getCompletedThisMonth() <= 2) {
                    newBurnout = false;
                }
            }

            // If status changed, we *must* update the tree (score is affected)
            if (previousBurnout != newBurnout) {
                MyTreeSet<Freelancer> tree = rankedFreelancersByService.get(f.getService());
                if (tree != null) {
                    tree.remove(f); // Remove with old score
                    f.setBurnout(newBurnout); // Set new status
                    calculateCompositeScore(f); // Recalculate score (penalty changes)
                    tree.add(f); // Add back with new score
                }
            }

            // Reset monthly counters for *all* freelancers, regardless of status change
            f.setCompletedThisMonth(0);
            f.setCancelledThisMonth(0);
        }


        // 3. Update Loyalty Tiers for all customers
        for (User u : allUsers.values()) {
            if (!(u instanceof Customer)) continue; // Skip freelancers
            Customer c = (Customer) u;

            // Delegate the calculation logic to the Customer class
            // This method calculates loyalty based on totalSpent - (cancellations * 250)
            c.updateLoyaltyTier();
        }

        // 4. Log success
        return "month complete";
    }

    /**
     * Queries and returns a formatted string of a freelancer's current status.
     *
     * @param freelancerId The ID of the freelancer to query.
     * @return A formatted log string with freelancer details (or error).
     */
    public String queryFreelancer(String freelancerId) {
        // 1. Validate freelancer
        User user = allUsers.get(freelancerId);
        if (user == null || !(user instanceof Freelancer)) {
            return "Some error occurred in query_freelancer.";
        }
        Freelancer f = (Freelancer) user;

        // 2. Build the output string
        StringBuilder sb = new StringBuilder();
        sb.append(f.getId()).append(": ");
        sb.append(f.getService())
                .append(", price: ").append(f.getPrice())
                // WARNING: This format might produce a comma (e.g., "4,5")
                // depending on system locale. Use String.format(Locale.US, ...) to fix.
                .append(", rating: ").append(String.format("%.1f", f.getAvgRating()))
                .append(", completed: ").append(f.getCompletedTotal())
                .append(", cancelled: ").append(f.getCancelledTotal())
                .append(", skills: (");

        // Format the skills array (T,C,R,E,A)
        int[] skills = f.getSkills();
        for (int i = 0; i < skills.length; i++) {
            sb.append(skills[i]);
            if (i < skills.length - 1) sb.append(",");
        }
        sb.append("), available: ").append(f.isAvailable() ? "yes" : "no");
        sb.append(", burnout: ").append(f.isBurnout() ? "yes" : "no");

        return sb.toString();
    }

    /**
     * Queries and returns a formatted string of a customer's current status.
     *
     * @param customerId The ID of the customer to query.
     * @return A formatted log string with customer details (or error).
     */
    public String queryCustomer(String customerId) {
        // 1. Validate customer
        User user = allUsers.get(customerId);
        if (user == null || !(user instanceof Customer)) {
            return "Some error occurred in query_customer.";
        }
        Customer c = (Customer) user;

        // 2. Build the output string
        StringBuilder sb = new StringBuilder();
        sb.append(c.getId())
                .append(": total spent: $").append(c.getTotalSpent())
                .append(", loyalty tier: ").append(c.getLoyaltyTier())
                .append(", blacklisted freelancer count: ")
                .append(c.getBlacklist().size()) // Get size from MyHashSet
                .append(", total employment count: ")
                .append(c.getTotalEmploymentCount());

        return sb.toString();
    }

    // -------------- BLACKLIST MANAGEMENT ---

    /**
     * Adds a freelancer to a customer's personal blacklist.
     *
     * @param customerId The customer's ID.
     * @param freelancerId The freelancer's ID to blacklist.
     * @return A formatted log string (success or error).
     */
    public String blacklist(String customerId, String freelancerId) {
        // 1. Validate customer
        User userC = allUsers.get(customerId);
        if (userC == null || !(userC instanceof Customer)) {
            return "Some error occurred in blacklist.";
        }

        // 2. Validate freelancer
        User userF = allUsers.get(freelancerId);
        if (userF == null || !(userF instanceof Freelancer)) {
            return "Some error occurred in blacklist.";
        }

        Customer c = (Customer) userC;

        // 3. Attempt to add to the blacklist
        boolean wasAdded = c.getBlacklist().add(freelancerId);

        // 4. Check if the add was successful
        if (wasAdded) {
            // Success: The freelancer was not in the list and was added.
            return customerId + " blacklisted " + freelancerId;
        } else {
            // Failure: This handles the "already blacklisted" case.
            return "Some error occurred in blacklist.";
        }
    }


    /**
     * Removes a freelancer from a customer's personal blacklist.
     *
     * @param customerId The customer's ID.
     * @param freelancerId The freelancer's ID to unblacklist.
     * @return A formatted log string (success or error).
     */
    public String unblacklist(String customerId, String freelancerId) {
        // 1. Validate customer
        User userC = allUsers.get(customerId);
        if (userC == null || !(userC instanceof Customer)) {
            return "Some error occurred in unblacklist.";
        }

        // 2. Validate freelancer
        User userF = allUsers.get(freelancerId);
        if (userF == null || !(userF instanceof Freelancer)) {
            return "Some error occurred in unblacklist.";
        }

        Customer c = (Customer) userC;

        // 3. Attempt to remove from the blacklist
        // .remove() returns 'true' if the item existed and was removed
        boolean wasRemoved = c.getBlacklist().remove(freelancerId);

        // 4. Check if the removal was successful
        if (wasRemoved) {
            // Success: The freelancer was in the list and was removed.
            return customerId + " unblacklisted " + freelancerId;
        } else {
            // Failure: The freelancer was not in the blacklist to begin with.
            return "Some error occurred in unblacklist.";
        }
    }
}