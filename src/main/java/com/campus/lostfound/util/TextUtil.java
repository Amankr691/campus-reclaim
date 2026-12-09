package com.campus.lostfound.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Text normalization, tokenization, light stemming, and edit distance utilities
 * used by MatchingService and VerificationService.
 */
public final class TextUtil {

    private static final Set<String> STOPWORDS = new HashSet<>(Arrays.asList(
            "a", "an", "the", "and", "or", "but", "in", "on", "at", "to", "for",
            "of", "with", "by", "from", "near", "around", "inside", "outside",
            "is", "was", "are", "were", "be", "been", "has", "have", "had",
            "it", "its", "this", "that", "my", "our", "your", "some", "found", "lost"
    ));

    private TextUtil() {}

    /**
     * Normalizes verification answers: trim, lowercase, strip punctuation, collapse whitespace.
     */
    public static String normalizeAnswer(String input) {
        if (input == null) {
            return "";
        }
        String cleaned = input.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s]", " ")
                .trim()
                .replaceAll("\\s+", " ");
        return cleaned;
    }

    /**
     * Tokenizes item title/description: lowercase, strip punctuation, remove stopwords, light stemming.
     */
    public static List<String> tokenize(String text) {
        String normalized = normalizeAnswer(text);
        if (normalized.isEmpty()) {
            return List.of();
        }
        String[] rawTokens = normalized.split(" ");
        List<String> tokens = new ArrayList<>();
        for (String token : rawTokens) {
            if (token.length() <= 1 || STOPWORDS.contains(token)) {
                continue;
            }
            tokens.add(lightStem(token));
        }
        return tokens;
    }

    /**
     * Applies lightweight suffix stripping so plural/inflected forms match (e.g. chargers -> charger).
     */
    public static String lightStem(String word) {
        if (word == null || word.length() <= 3) {
            return word;
        }
        if (word.endsWith("ies") && word.length() > 4) {
            return word.substring(0, word.length() - 3) + "y";
        }
        if (word.endsWith("ing") && word.length() > 5) {
            return word.substring(0, word.length() - 3);
        }
        if (word.endsWith("ed") && word.length() > 4) {
            return word.substring(0, word.length() - 2);
        }
        if (word.endsWith("es") && word.length() > 4) {
            return word.substring(0, word.length() - 2);
        }
        if (word.endsWith("s") && !word.endsWith("ss") && word.length() > 3) {
            return word.substring(0, word.length() - 1);
        }
        return word;
    }

    /**
     * Computes Levenshtein edit distance between two strings.
     */
    public static int levenshteinDistance(String a, String b) {
        if (a == null) a = "";
        if (b == null) b = "";
        int m = a.length();
        int n = b.length();
        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];

        for (int j = 0; j <= n; j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= m; i++) {
            curr[0] = i;
            for (int j = 1; j <= n; j++) {
                int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                curr[j] = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }
        return prev[n];
    }
}
