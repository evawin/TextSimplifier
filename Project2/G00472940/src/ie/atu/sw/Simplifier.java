package ie.atu.sw;

import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTaggerME;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Simplifier - uses embeddings + POS tagging to simplify text intelligently.
 * Only replaces words with others of the same POS (noun→noun, verb→verb, etc.).
 */
public class Simplifier {
    private final EmbeddingStore store;
    private final POSTaggerME tagger;
    private static final double SIMILARITY_THRESHOLD = 0.80; // stricter to avoid nonsense

    // POS categories (simplified)
    private enum POSClass { NOUN, VERB, ADJ, ADV, OTHER }

    public Simplifier(EmbeddingStore store) throws IOException {
        this.store = store;

        // Load POS model automatically
        try (InputStream modelIn = Files.newInputStream(Paths.get("models/en-pos-maxent.bin"))) {
            POSModel model = new POSModel(modelIn);
            this.tagger = new POSTaggerME(model);
            System.out.println("POS tagger loaded successfully.");
        } catch (IOException e) {
            throw new IOException("Could not load POS model. Ensure models/en-pos-maxent.bin exists.");
        }

        // Pre-tag Google-1000 words for faster lookup
        precomputeGooglePOS();
    }

    public void simplifyFile(Path input, Path output) throws IOException {
        try (BufferedReader br = Files.newBufferedReader(input);
             BufferedWriter bw = Files.newBufferedWriter(output)) {

            String line;
            while ((line = br.readLine()) != null) {
                bw.write(simplifyLine(line));
                bw.newLine();
            }
        }
    }

    private void precomputeGooglePOS() {
        for (String word : store.getGoogle1000().keySet()) {
            String[] tag = tagger.tag(new String[]{word});
            store.setGooglePOS(word, tag[0]);
        }
        System.out.println("Pre-tagged Google-1000 words for POS filtering.");
    }

    public String simplifyLine(String line) {
        String[] words = line.split(" ");
        String[] tags = tagger.tag(words); // automatically tag entire sentence
        StringBuilder simplified = new StringBuilder();

        for (int i = 0; i < words.length; i++) {
            simplified.append(simplifyToken(words[i], tags[i])).append(" ");
        }

        return simplified.toString().trim();
    }

    private String simplifyToken(String word, String tag) {
        String lower = word.toLowerCase();
        POSClass originalPOS = toPOSClass(tag);

        // If already a simple word
        if (store.getGoogle1000().containsKey(lower)) return word;

        // Manual overrides (optional, can be set in store)
        String override = store.getOverride(lower);
        if (override != null) return preserveCase(word, override);

        // Get vector
        double[] vec = store.get(lower);
        if (vec == null) return word;

        // Find best same-POS match
        String best = lower;
        double bestSim = -1.0;

        for (Map.Entry<String, double[]> e : store.getGoogle1000().entrySet()) {
            String candidate = e.getKey();
            String candTag = store.getGooglePOS(candidate);
            POSClass candPOS = toPOSClass(candTag);

            // ✅ only allow same POS replacements
            if (candPOS != originalPOS) continue;

            double sim = Cosine.similarity(vec, e.getValue());
            if (sim > bestSim) {
                bestSim = sim;
                best = candidate;
            }
        }

        // Only replace if similarity high enough
        if (!best.equals(lower) && bestSim >= SIMILARITY_THRESHOLD) {
            System.out.println("[POS Replace] " + word + " (" + tag + ") -> " + best + " (sim=" + bestSim + ")");
            return preserveCase(word, best);
        }

        return word;
    }

    private POSClass toPOSClass(String tag) {
        if (tag == null) return POSClass.OTHER;
        if (tag.startsWith("NN")) return POSClass.NOUN;
        if (tag.startsWith("VB")) return POSClass.VERB;
        if (tag.startsWith("JJ")) return POSClass.ADJ;
        if (tag.startsWith("RB")) return POSClass.ADV;
        return POSClass.OTHER;
    }

    private String preserveCase(String original, String replacement) {
        return Character.isUpperCase(original.charAt(0))
                ? Character.toUpperCase(replacement.charAt(0)) + replacement.substring(1)
                : replacement;
    }
}

