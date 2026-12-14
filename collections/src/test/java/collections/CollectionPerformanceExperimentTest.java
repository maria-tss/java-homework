package collections;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Supplier;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CollectionPerformanceExperimentTest {
    @ParameterizedTest
    @EnumSource(CollectionPerformanceExperiment.Operation.class)
    void consumesEveryInputForBothLists(CollectionPerformanceExperiment.Operation operation) {
        Integer[] numbers = {3, 10, -5, 0, 7};
        for (Supplier<List<Integer>> factory : List.<Supplier<List<Integer>>>of(ArrayList::new, LinkedList::new)) {
            assertEquals(15, CollectionPerformanceExperiment.measure(factory, operation, numbers).checksum());
            assertEquals(0, CollectionPerformanceExperiment.measure(factory, operation, new Integer[0]).checksum());
        }
    }
}
