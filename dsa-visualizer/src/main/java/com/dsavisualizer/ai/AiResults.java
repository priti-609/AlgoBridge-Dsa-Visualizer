package com.dsavisualizer.ai;

import java.util.List;

/** The typed answers of the AI features. Every field is a plain string or list; a missing field is "" or empty. */
public final class AiResults {

    private AiResults() {
    }

    /** "Explain this algorithm" - beginner friendly. */
    public record Explanation(String overview, List<String> steps, String example, List<String> pitfalls,
                              String takeaway) {
    }

    /** Time and space complexity with the reasoning. */
    public record Complexity(String best, String average, String worst, String space, String whyTime,
                             String whySpace, String example, String tip) {
    }

    /** One finding of the code review. severity is "error", "warning" or "tip". line may be "". */
    public record Issue(String severity, String line, String title, String explanation, String fix) {
    }

    public record CodeReview(String summary, List<Issue> issues, List<String> improvements, String improvedCode) {
    }

    /** How one algorithm scores on each comparison point. */
    public record Side(String working, String time, String space, String useCases) {
    }

    public record Comparison(String nameA, String nameB, Side a, Side b, String verdict) {
    }
}
