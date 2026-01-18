package ie.atu.sw;

/**
 * Cosine - utility class for computing cosine similarity between two vectors.
 * Big-O: O(D) where D = vector length.
 */
public class Cosine {

    /**
     * Compute cosine similarity between two vectors.
     *
     * @param a first vector
     * @param b second vector
     * @return cosine similarity in range [-1, 1], or -1 if invalid
     */
    public static double similarity(double[] a, double[] b) {
        if (a == null || b == null || a.length != b.length) return -1;

        double dot = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }

        if (normA == 0 || normB == 0) return -1;

        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
