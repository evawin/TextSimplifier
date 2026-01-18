package ie.atu.sw;
//this class has mofified from the ai orginal. could do with more changing
import java.nio.file.Paths;
import java.util.Scanner;

//CLI class gathering user input and starting simplification process
public class CLI {
    // Create a new instance of Scanner for user input
    private final Scanner scanner = new Scanner(System.in);

    // 👇 this method must exist exactly like this

    public void start() {
        //simple CLI to get paths
        System.out.println("=== Text Simplifier ===");
        System.out.print("Path to GloVe embeddings file: ");
        String embeddingPath = scanner.nextLine().trim();//.trim to remove leading/trailing spaces 
        System.out.print("Path to input text file: ");
        String inputPath = scanner.nextLine().trim();
        System.out.print("Path to output simplified file: ");
        String outputPath = scanner.nextLine().trim();
        
        try {
            System.out.println("Embeddings are loading...");
            EmbeddingLoader loader = new EmbeddingLoader(); // Create a new instance of embedding loader
            EmbeddingStore store = loader.loadEmbeddings(Paths.get(embeddingPath)); // Load embeddings from specified path
            System.out.println("Reading Google-1000 from: " + Paths.get("google-1000.txt").toAbsolutePath());//convert to absolute path for clarity

            System.out.println("Loading Google-1000 index...");
            store.buildGoogle1000Index(Paths.get("C:\\Users\\evann\\OneDrive - Atlantic TU\\Semester 2\\Software Design and Data Structures\\Project2\\G00472940\\google-1000.txt"));
            System.out.println("Google-1000 words loaded: " + store.getGoogle1000().size()); // Display count of loaded Google-1000 words
            
            System.out.println("Simplifying text...");
            Simplifier simplifier = new Simplifier(store); // Create a new instance of Simplifier with loaded embeddings
            simplifier.simplifyFile(Paths.get(inputPath), Paths.get(outputPath)); // Simplify the input file and write to output file

            System.out.println("Simplified text written to " + outputPath);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage()); // Print any errors encountered during the process
            e.printStackTrace(); // Print stack trace for debugging
        }
    }
}
