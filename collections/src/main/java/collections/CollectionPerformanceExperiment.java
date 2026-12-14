package collections;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/** Compares the same six list operations without timing preparation of the inputs. */
public final class CollectionPerformanceExperiment {
    private static final int COUNT = 10_000;
    private static final int WARMUP = 3;
    private static final int REPEATS = 7;

    private CollectionPerformanceExperiment() {
    }

    /**
     * Prints median times for ArrayList and LinkedList on 10,000 elements.
     *
     * @param args command-line arguments; not used
     */
    public static void main(String[] args) {
        Integer[] input = new Integer[COUNT];
        long expectedChecksum = 0;
        for (int i = 0; i < input.length; i++) {
            input[i] = i;
            expectedChecksum += i;
        }
        System.out.printf("%-23s %10s %17s %17s%n",
                "Operation", "Elements", "ArrayList, ms", "LinkedList, ms");
        System.out.println("-----------------------------------------------------------------------");
        long checksum = 0;
        for (Operation operation : Operation.values()) {
            Comparison result = compare(operation, input, expectedChecksum);
            checksum += result.checksum();
            System.out.printf(Locale.ROOT, "%-23s %,10d %17.3f %17.3f%n",
                    operation.label, COUNT, median(result.arrayTimes()) / 1_000_000.0,
                    median(result.linkedTimes()) / 1_000_000.0);
        }
        System.out.println("Checksum (measured runs): " + checksum);
    }

    private static Comparison compare(Operation operation, Integer[] input, long expectedChecksum) {
        long[] arrayTimes = new long[REPEATS];
        long[] linkedTimes = new long[REPEATS];
        long checksum = 0;
        for (int round = 0; round < WARMUP + REPEATS; round++) {
            Measurement array;
            Measurement linked;
            if (round % 2 == 0) {
                array = measure(ArrayList::new, operation, input);
                linked = measure(LinkedList::new, operation, input);
            } else {
                linked = measure(LinkedList::new, operation, input);
                array = measure(ArrayList::new, operation, input);
            }
            if (array.checksum() != expectedChecksum || linked.checksum() != expectedChecksum) {
                throw new IllegalStateException("Wrong checksum for " + operation.label);
            }
            if (round >= WARMUP) {
                int index = round - WARMUP;
                arrayTimes[index] = array.nanos();
                linkedTimes[index] = linked.nanos();
                checksum += array.checksum() + linked.checksum();
            }
        }
        return new Comparison(arrayTimes, linkedTimes, checksum);
    }

    static Measurement measure(Supplier<List<Integer>> newList, Operation operation, Integer[] input) {
        List<Integer> list = newList.get();
        if (operation.prefill) {
            for (Integer n : input) {
                list.add(n);
            }
        }
        long start = System.nanoTime();
        long checksum = runOperation(list, operation, input);
        long elapsed = System.nanoTime() - start;
        if (!operation.prefill) {
            for (Integer n : list) {
                checksum += n;
            }
        }
        return new Measurement(elapsed, checksum);
    }

    private static long runOperation(List<Integer> list, Operation operation, Integer[] input) {
        long sum = 0;
        switch (operation) {
            case ADD_END -> {
                for (Integer n : input) {
                    list.add(n);
                }
            }
            case ADD_START -> {
                for (Integer n : input) {
                    list.add(0, n);
                }
            }
            case ADD_MIDDLE -> {
                for (Integer n : input) {
                    list.add(list.size() / 2, n);
                }
            }
            case READ_BY_INDEX -> {
                for (int i = 0; i < input.length; i++) {
                    sum += list.get(i);
                }
            }
            case REMOVE_START -> {
                while (!list.isEmpty()) {
                    sum += list.remove(0);
                }
            }
            case REMOVE_END -> {
                while (!list.isEmpty()) {
                    sum += list.remove(list.size() - 1);
                }
            }
        }
        return sum;
    }

    private static long median(long[] times) {
        Arrays.sort(times);
        return times[times.length / 2];
    }

    enum Operation {
        ADD_END("Add at end", false),
        ADD_START("Add at start", false),
        ADD_MIDDLE("Insert in middle", false),
        READ_BY_INDEX("Read by index", true),
        REMOVE_START("Remove from start", true),
        REMOVE_END("Remove from end", true);

        private final String label;
        private final boolean prefill;

        Operation(String label, boolean prefill) {
            this.label = label;
            this.prefill = prefill;
        }
    }

    record Measurement(long nanos, long checksum) {
    }

    private record Comparison(long[] arrayTimes, long[] linkedTimes, long checksum) {
    }
}
