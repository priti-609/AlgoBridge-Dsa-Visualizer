package com.dsavisualizer.service;

import java.util.List;
import java.util.Map;

/**
 * Teaching text for every algorithm: introduction, explanation, pseudocode and complexity.
 * The pseudocode line numbers match the "line" numbers the algorithms report in their steps.
 */
public record AlgorithmInfo(String name, String introduction, String howItWorks, List<String> stepByStep,
                            List<String> pseudocode, String best, String average, String worst,
                            String space, String notes) {

    private static final Map<String, AlgorithmInfo> CATALOG = Map.of(
            "Bubble Sort", new AlgorithmInfo("Bubble Sort",
                    "Bubble Sort compares two neighbouring values at a time and swaps them when they are in the wrong order. "
                            + "Big values slowly \"bubble\" to the right end of the array.",
                    "The array is scanned again and again. In each pass every pair of neighbours is compared and the bigger value "
                            + "moves right. After a pass, the biggest unsorted value is in its final place. "
                            + "If a pass makes no swap, the array is already sorted and we stop.",
                    List.of("Start with the first two values.",
                            "If the left value is bigger than the right value, swap them.",
                            "Move one step right and repeat until the end of the unsorted part.",
                            "The last value of the pass is now in its final place (green).",
                            "Start a new pass. Stop when a pass has no swaps."),
                    List.of("for i from 0 to n-2",
                            "  swapped = false",
                            "  for j from 0 to n-i-2",
                            "    if a[j] > a[j+1]",
                            "      swap a[j], a[j+1]; swapped = true",
                            "  if swapped is false: stop (already sorted)"),
                    "O(n) - array already sorted (because of the early stop)", "O(n\u00b2)", "O(n\u00b2) - array in reverse order",
                    "O(1) - sorts in place",
                    "Stable: equal values keep their original order."),
            "Selection Sort", new AlgorithmInfo("Selection Sort",
                    "Selection Sort repeatedly selects the smallest value of the unsorted part and moves it to the front.",
                    "For each position i, the unsorted part is scanned to find its smallest value. "
                            + "That value is swapped into position i, which is then final.",
                    List.of("Assume the first unsorted value is the smallest (purple).",
                            "Compare it with every other unsorted value; remember any smaller one.",
                            "Swap the smallest value into the first unsorted position.",
                            "That position is now sorted (green). Repeat for the next position."),
                    List.of("for i from 0 to n-2",
                            "  min = i",
                            "  for j from i+1 to n-1",
                            "    if a[j] < a[min]: min = j",
                            "  if min != i: swap a[i], a[min]",
                            "  a[i] is now in its final place"),
                    "O(n\u00b2)", "O(n\u00b2)", "O(n\u00b2)",
                    "O(1) - sorts in place",
                    "Always O(n\u00b2) comparisons, even for a sorted array. Makes at most n-1 swaps. Not stable."),
            "Insertion Sort", new AlgorithmInfo("Insertion Sort",
                    "Insertion Sort builds the sorted part one value at a time, like sorting playing cards in your hand.",
                    "Take the next value and move it left, swapping with bigger neighbours, until it sits in the right place "
                            + "inside the sorted part on its left.",
                    List.of("The first value alone is already sorted.",
                            "Take the next value (purple).",
                            "While the value on its left is bigger, swap them.",
                            "When the left neighbour is not bigger, the value has found its place.",
                            "Repeat until every value has been inserted."),
                    List.of("for i from 1 to n-1",
                            "  j = i",
                            "  while j > 0 and a[j-1] > a[j]",
                            "    swap a[j-1], a[j]",
                            "    j = j - 1",
                            "  a[0..i] is now sorted"),
                    "O(n) - array already sorted", "O(n\u00b2)", "O(n\u00b2) - array in reverse order",
                    "O(1) - sorts in place",
                    "Stable. This visualizer moves a value left using swaps; the classic version shifts values instead, "
                            + "with the same number of comparisons."),
            "Merge Sort", new AlgorithmInfo("Merge Sort",
                    "Merge Sort uses divide and conquer: split the array into halves, sort each half, then merge the two sorted halves.",
                    "Splitting continues until each part has one value, which is already sorted. Then neighbouring parts are merged: "
                            + "repeatedly the smaller of the two front values is taken and placed next.",
                    List.of("Split the range in the middle.",
                            "Sort the left half and the right half the same way.",
                            "Copy both sorted halves into temporary lists.",
                            "Compare the front values of both halves; write the smaller one back into the array.",
                            "Copy what is left over. The whole range is now sorted."),
                    List.of("mergeSort(low, high)",
                            "  if low >= high: return",
                            "  mid = (low + high) / 2",
                            "  mergeSort(low, mid); mergeSort(mid+1, high)",
                            "  merge: copy both halves into temporary lists",
                            "  while both halves have values: write the smaller to a[k]",
                            "  copy the remaining values of the left or right half"),
                    "O(n log n)", "O(n log n)", "O(n log n)",
                    "O(n) - extra space for the temporary halves",
                    "Stable. It writes values back instead of swapping, so the swap count is 0. "
                            + "In the animation the red bar is the slot being filled."),
            "Quick Sort", new AlgorithmInfo("Quick Sort",
                    "Quick Sort picks a pivot, moves smaller values to its left and bigger values to its right, "
                            + "then sorts both sides the same way.",
                    "This version uses the last value of each range as the pivot (Lomuto partition). "
                            + "After partitioning, the pivot is in its final place (green), and the two sides are sorted separately.",
                    List.of("Choose the last value of the range as the pivot (purple).",
                            "Compare every other value with the pivot.",
                            "Move values smaller than the pivot to the left part.",
                            "Swap the pivot into the gap between the two parts; it is now final (green).",
                            "Repeat for the left side and the right side."),
                    List.of("quickSort(low, high)",
                            "  if low >= high: return",
                            "  pivot = a[high]; i = low - 1",
                            "  for j from low to high-1",
                            "    if a[j] < pivot: i = i + 1; swap a[i], a[j] (skip if i == j)",
                            "  swap a[i+1], a[high]   (pivot is now final)",
                            "  quickSort(low, i); quickSort(i+2, high)"),
                    "O(n log n) - splits are balanced", "O(n log n)",
                    "O(n\u00b2) - e.g. an already sorted array with this pivot choice",
                    "O(log n) on average for the recursion stack (O(n) in the worst case)",
                    "Not stable. Choosing the last value as pivot is simple but is slow on sorted input."),
            "Linear Search", new AlgorithmInfo("Linear Search",
                    "Linear Search checks the elements one by one from the start until it finds the target or reaches the end.",
                    "Each element is compared with the target. If they are equal, the search stops and returns the index. "
                            + "If the end is reached, the target is not in the array.",
                    List.of("Start at index 0.",
                            "Compare the current element with the target.",
                            "If equal, stop: the target is found.",
                            "Otherwise move to the next element.",
                            "If the end is reached, the target is not present."),
                    List.of("for i from 0 to n-1",
                            "  if a[i] == target",
                            "    return i",
                            "return -1  (not found)"),
                    "O(1) - target is the first element", "O(n)", "O(n) - target is last or missing",
                    "O(1)",
                    "Works on any array, sorted or not."),
            "Binary Search", new AlgorithmInfo("Binary Search",
                    "Binary Search finds a target in a SORTED array by repeatedly halving the search range.",
                    "Look at the middle element. If it equals the target, done. If it is smaller than the target, "
                            + "the target can only be on the right, so ignore the left half. Otherwise ignore the right half.",
                    List.of("Start with the whole array as the search range.",
                            "Find the middle index of the range.",
                            "If the middle element equals the target, stop: found.",
                            "If it is smaller than the target, continue in the right half.",
                            "If it is bigger, continue in the left half.",
                            "If the range becomes empty, the target is not present."),
                    List.of("low = 0, high = n-1",
                            "while low <= high",
                            "  mid = low + (high - low) / 2",
                            "  if a[mid] == target: return mid",
                            "  else if a[mid] < target: low = mid + 1",
                            "  else: high = mid - 1",
                            "return -1  (not found)"),
                    "O(1) - target is the middle element", "O(log n)", "O(log n)",
                    "O(1) - iterative version",
                    "The array must be sorted. Each probe of the middle element is counted as one comparison."));

    public static AlgorithmInfo of(String name) {
        AlgorithmInfo info = CATALOG.get(name);
        if (info == null) {
            throw new IllegalArgumentException("No learning text for: " + name);
        }
        return info;
    }
}
