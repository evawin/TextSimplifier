package ie.atu.sw;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * EmbeddingStore - holds word embeddings in memory.
 * Big-O:
 *  - put/get: O(1) average
 *  - buildGoogle1000Index: O(G) for G = 1000 words.
 */
public class EmbeddingStore {
    private final Map<String, double[]> embeddings = new HashMap<>();
    private final Map<String, double[]> google1000 = new HashMap<>();
    
    
    private final Map<String, String> googlePOS = new HashMap<>();

    public void setGooglePOS(String word, String posTag) {
    googlePOS.put(word, posTag);
}

public String getGooglePOS(String word) {
    return googlePOS.get(word);
}


    public void put(String word, double[] vector) { embeddings.put(word, vector); }
    public double[] get(String word) { return embeddings.get(word); }
    public boolean contains(String word) { return embeddings.containsKey(word); }
    public Map<String, double[]> getGoogle1000() { return google1000; }


private final Map<String, String> overrides = new HashMap<>();

public void loadOverrides(Path overridesFile) throws IOException {
    if (!Files.exists(overridesFile)) {
        System.out.println("No overrides file found at " + overridesFile);
        return;
    }

    try (BufferedReader r = Files.newBufferedReader(overridesFile)) {
        String line;
        while ((line = r.readLine()) != null) {
            line = line.trim().toLowerCase();
            if (line.isEmpty() || !line.contains(",")) continue;
            String[] parts = line.split(",", 2);
            overrides.put(parts[0].trim(), parts[1].trim());
        }
    }

    System.out.println("Overrides loaded: " + overrides.size());
}

public String getOverride(String word) {
    return overrides.get(word.toLowerCase());
}


    public void addGoogle1000(String word, double[] vector) {
        google1000.put(word, vector);
    }

   public void buildGoogle1000Index(Path googleList) throws IOException {
    try (BufferedReader reader = Files.newBufferedReader(googleList)) {
        String word;
        int total = 0, found = 0;
        while ((word = reader.readLine()) != null) {
            total++;
            word = word.trim().toLowerCase(); // ✅ Convert to lowercase
            if (word.isEmpty()) continue;

            double[] vec = embeddings.get(word);
            if (vec != null) {
                addGoogle1000(word, vec);
                found++;
            }
        }
        System.out.println("Google-1000: total=" + total + ", found=" + found);
    }
}

}

