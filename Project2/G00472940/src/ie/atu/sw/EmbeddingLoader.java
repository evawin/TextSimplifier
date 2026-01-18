package ie.atu.sw;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * EmbeddingLoader - loads comma-separated embeddings (word + vector).
 * Big-O: O(E * D) where E = number of embeddings and D = vector dimension.
 */
public class EmbeddingLoader {

    public EmbeddingStore loadEmbeddings(Path file) throws IOException {
        EmbeddingStore store = new EmbeddingStore();

        try (BufferedReader br = Files.newBufferedReader(file)) {
            String line;
            int count = 0;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // Split by comma and optional spaces
                String[] parts = line.split("\\s*,\\s*");
                if (parts.length < 2) continue; // must have at least word + 1 value

                String word = parts[0].toLowerCase();
                double[] vec = new double[parts.length - 1];

                try {
                    for (int i = 1; i < parts.length; i++) {
                        vec[i - 1] = Double.parseDouble(parts[i]);
                    }
                    store.put(word, vec);
                    count++;
                } catch (NumberFormatException e) {
                    // Skip malformed lines but continue loading
                    System.err.println("Skipping bad line: " + line);
                }
            }

            System.out.println("Embeddings loaded: " + count);
        }

        return store;
    }
}
