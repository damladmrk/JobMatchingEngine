import java.io.*;
import java.util.Locale;
/**
 * Main entry point for the GigMatch Pro platform.
 * This class is responsible for reading commands from an input file,
 * processing them through the GigMatchPro system, and writing the
 * results to an output file.
 */
public class Main {

    /**
     * The main method to run the application.
     *
     * @param args Command line arguments: args[0] is the input file path,
     * args[1] is the output file path.
     */
    public static void main(String[] args) {
        // Set default locale to US to ensure decimal points ('.')
        // are used for formatting (e.g., in ratings).
        Locale.setDefault(Locale.US);

        // 1. Validate command line arguments
        if (args.length != 2) {
            System.err.println("Usage: java Main <input_file> <output_file>");
            System.exit(1);
        }
        String inputFile = args[0];
        String outputFile = args[1];

        // 2. Initialize the main system controller
        GigMatchPro system = new GigMatchPro();

        // 3. Use try-with-resources for automatic file closing
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {

            String line;
            // 4. Read the input file line by line
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue; // Skip empty lines
                }

                // 5. Process each command
                processCommand(system, line, writer);
            }

        } catch (IOException e) {
            // Handle file I/O errors
            System.err.println("Error reading/writing files: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Parses a single command line and delegates it to the GigMatchPro system.
     * Writes the string result of the command to the output file.
     *
     * @param system  The instance of the GigMatchPro controller.
     * @param command The full command string read from the file.
     * @param writer  The BufferedWriter to write the result to.
     * @throws IOException If a file writing error occurs.
     */
    private static void processCommand(GigMatchPro system, String command, BufferedWriter writer)
            throws IOException {

        // Split the command line into parts by one or more whitespace characters
        String[] parts = command.split("\\s+");
        String operation = parts[0];

        try {
            String result = ""; // This will hold the log output from the system

            // 6. Use a switch-case to identify and delegate the command
            switch (operation) {
                case "register_customer": {
                    String id = parts[1];
                    result = system.registerCustomer(id);
                    break;
                }

                case "register_freelancer": {
                    // Parse all parameters for freelancer registration
                    String id = parts[1];
                    String service = parts[2];
                    int price = Integer.parseInt(parts[3]);
                    int[] skills = new int[]{
                            Integer.parseInt(parts[4]), // T
                            Integer.parseInt(parts[5]), // C
                            Integer.parseInt(parts[6]), // R
                            Integer.parseInt(parts[7]), // E
                            Integer.parseInt(parts[8])  // A
                    };
                    result = system.registerFreelancer(id, service, price, skills);
                    break;
                }

                case "request_job": {
                    String customerId = parts[1];
                    String service = parts[2];
                    int topK = Integer.parseInt(parts[3]); // numCandidates
                    result = system.requestJob(customerId, service, topK);
                    break;
                }

                case "employ_freelancer": {
                    String customerId = parts[1];
                    String freelancerId = parts[2];
                    result = system.employ_freelancer(customerId, freelancerId);
                    break;
                }

                case "complete_and_rate": {
                    String freelancerId = parts[1];
                    int rating = Integer.parseInt(parts[2]);
                    result = system.completeAndRate(freelancerId, rating);
                    break;
                }

                case "cancel_by_customer": {
                    String customerId = parts[1];
                    String freelancerId = parts[2];
                    result = system.cancelByCustomer(customerId, freelancerId);
                    break;
                }

                case "cancel_by_freelancer": {
                    String freelancerId = parts[1];
                    result = system.cancelByFreelancer(freelancerId);
                    break;
                }

                case "blacklist": {
                    String customerId = parts[1];
                    String freelancerId = parts[2];
                    result = system.blacklist(customerId, freelancerId);
                    break;
                }

                case "unblacklist": {
                    String customerId = parts[1];
                    String freelancerId = parts[2];
                    result = system.unblacklist(customerId, freelancerId);
                    break;
                }

                case "change_service": {
                    String freelancerId = parts[1];
                    String newService = parts[2];
                    int newPrice = Integer.parseInt(parts[3]);
                    result = system.changeService(freelancerId, newService, newPrice);
                    break;
                }

                case "simulate_month": {
                    // This command has no parameters
                    result = system.simulateMonth();
                    break;
                }

                case "query_freelancer": {
                    String freelancerId = parts[1];
                    result = system.queryFreelancer(freelancerId);
                    break;
                }

                case "query_customer": {
                    String customerId = parts[1];
                    result = system.queryCustomer(customerId);
                    break;
                }

                case "update_skill": {
                    // Parse all 5 skill parameters
                    String freelancerId = parts[1];
                    int[] newSkills = new int[]{
                            Integer.parseInt(parts[2]),
                            Integer.parseInt(parts[3]),
                            Integer.parseInt(parts[4]),
                            Integer.parseInt(parts[5]),
                            Integer.parseInt(parts[6])
                    };
                    result = system.updateSkill(freelancerId, newSkills);
                    break;
                }

                default:
                    // Handle any unknown commands gracefully
                    result = "Unknown command: " + operation;
            }

            // 7. Write the resulting log string to the output file
            writer.write(result);
            writer.newLine();

        } catch (Exception e) {
            // Catch parsing errors (e.g., NumberFormatException) or null pointers
            writer.write("Error processing command: " + command);
            writer.newLine();
        }
    }
}