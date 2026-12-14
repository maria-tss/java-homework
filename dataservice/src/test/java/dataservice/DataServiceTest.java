package dataservice;

import dataservice.api.DataService;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.*;
import dataservice.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class DataServiceTest {
    private static final class RecordingService implements DataService {
        final DataService storage = new InMemoryDataService();
        int reads;
        int writes;
        int deletes;
        RuntimeException failure;

        @Override
        public Optional<String> findDataByKey(String key) {
            reads++;
            checkFailure();
            return storage.findDataByKey(key);
        }

        @Override
        public void saveData(String key, String data) {
            writes++;
            checkFailure();
            storage.saveData(key, data);
        }

        @Override
        public boolean deleteData(String key) {
            deletes++;
            checkFailure();
            return storage.deleteData(key);
        }

        private void checkFailure() {
            if (failure != null) {
                throw failure;
            }
        }
    }

    private record Metric(String operation, long elapsed) {
    }

    @Test
    void storageSavesReplacesAndDeletesAnExistingKey() {
        var service = new InMemoryDataService();
        assertEquals(Optional.empty(), service.findDataByKey("key"));
        service.saveData("key", "first");
        assertEquals(Optional.of("first"), service.findDataByKey("key"));
        service.saveData("key", "");
        assertEquals(Optional.of(""), service.findDataByKey("key"));
        assertTrue(service.deleteData("key"));
        assertFalse(service.deleteData("key"));
        assertEquals(Optional.empty(), service.findDataByKey("key"));
    }

    @Test
    void storageAndDecoratorRejectNullArguments() {
        var service = new InMemoryDataService();
        assertThrows(NullPointerException.class, () -> service.findDataByKey(null));
        assertThrows(NullPointerException.class, () -> service.saveData(null, "data"));
        assertThrows(NullPointerException.class, () -> service.saveData("key", null));
        assertThrows(NullPointerException.class, () -> service.deleteData(null));
        assertThrows(NullPointerException.class, () -> new ValidationDataServiceDecorator(null));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "  \t"})
    void validationRejectsInvalidKeysAndValuesBeforeDelegating(String invalid) {
        var delegate = new RecordingService();
        var service = new ValidationDataServiceDecorator(delegate);
        Class<? extends RuntimeException> error = invalid == null
                ? NullPointerException.class : IllegalArgumentException.class;
        assertThrows(error, () -> service.findDataByKey(invalid));
        assertThrows(error, () -> service.saveData(invalid, "data"));
        assertThrows(error, () -> service.saveData("key", invalid));
        assertThrows(error, () -> service.deleteData(invalid));
        assertEquals(0, delegate.reads + delegate.writes + delegate.deletes);
    }

    @Test
    void validationAcceptsExactlyOneThousandCharacters() {
        var delegate = new RecordingService();
        var service = new ValidationDataServiceDecorator(delegate);
        String data = "a".repeat(1000);
        service.saveData("key", data);
        assertThrows(IllegalArgumentException.class, () -> service.saveData("key", data + "a"));
        assertEquals(1, delegate.writes);
        assertEquals(Optional.of(data), service.findDataByKey("key"));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void cachePolicyDecidesWhetherToKeepEmptyResults(boolean cacheEmpty) {
        var delegate = new RecordingService();
        delegate.storage.saveData("present", "data");
        var policy = cacheEmpty ? CachePolicies.allResults() : CachePolicies.presentResultsOnly();
        var service = new CachingDataServiceDecorator(delegate, policy);

        assertEquals(Optional.of("data"), service.findDataByKey("present"));
        assertEquals(Optional.of("data"), service.findDataByKey("present"));
        assertEquals(1, delegate.reads);
        assertEquals(Optional.empty(), service.findDataByKey("missing"));
        assertEquals(Optional.empty(), service.findDataByKey("missing"));
        assertEquals(cacheEmpty ? 2 : 3, delegate.reads);
    }

    @Test
    void cacheRefreshesOnSaveAndInvalidatesAfterBothDeleteOutcomes() {
        var delegate = new RecordingService();
        var service = new CachingDataServiceDecorator(delegate, CachePolicies.allResults());
        assertEquals(Optional.empty(), service.findDataByKey("key"));
        service.saveData("key", "new");
        assertEquals(Optional.of("new"), service.findDataByKey("key"));
        assertEquals(1, delegate.reads);
        assertTrue(service.deleteData("key"));
        assertEquals(Optional.empty(), service.findDataByKey("key"));
        assertEquals(2, delegate.reads);
        assertFalse(service.deleteData("key"));
        assertEquals(Optional.empty(), service.findDataByKey("key"));
        assertEquals(3, delegate.reads);
    }

    @Test
    void cacheKeepsOldValueWhenMutationsThrow() {
        var delegate = new RecordingService();
        var service = new CachingDataServiceDecorator(delegate, CachePolicies.allResults());
        service.saveData("key", "old");
        delegate.failure = new IllegalStateException("storage failed");
        assertSame(delegate.failure, assertThrows(IllegalStateException.class,
                () -> service.saveData("key", "new")));
        assertSame(delegate.failure, assertThrows(IllegalStateException.class,
                () -> service.deleteData("key")));
        assertEquals(Optional.of("old"), service.findDataByKey("key"));
        assertEquals(0, delegate.reads);
        assertEquals(2, delegate.writes);
        assertEquals(1, delegate.deletes);
    }

    @Test
    void loggingReflectsResultsButSkipsFailedCalls() {
        var delegate = new RecordingService();
        var logs = new ArrayList<String>();
        var service = new LoggingDataServiceDecorator(delegate, logs::add);
        assertEquals(Optional.empty(), service.findDataByKey("key"));
        service.saveData("key", "data");
        assertEquals(Optional.of("data"), service.findDataByKey("key"));
        assertTrue(service.deleteData("key"));
        assertFalse(service.deleteData("key"));
        delegate.failure = new IllegalStateException("storage failed");
        assertSame(delegate.failure, assertThrows(IllegalStateException.class,
                () -> service.findDataByKey("key")));
        assertEquals(List.of("find key=key found=false", "save key=key", "find key=key found=true",
                "delete key=key deleted=true", "delete key=key deleted=false"), logs);
    }

    @Test
    void metricsMeasureSuccessfulAndFailedCallsWithoutReplacingTheError() {
        var delegate = new RecordingService();
        var metrics = new ArrayList<Metric>();
        long[] times = {10, 14, 20, 32, 40, 42};
        int[] index = {0};
        var service = new MetricsDataServiceDecorator(delegate, () -> times[index[0]++],
                (op, nanos) -> metrics.add(new Metric(op, nanos)));

        service.saveData("key", "data");
        assertEquals(Optional.of("data"), service.findDataByKey("key"));
        delegate.failure = new IllegalStateException("storage failed");
        assertSame(delegate.failure, assertThrows(IllegalStateException.class,
                () -> service.deleteData("key")));
        assertEquals(List.of(new Metric("save", 4), new Metric("find", 12), new Metric("delete", 2)), metrics);
        assertEquals(6, index[0]);
    }

    @Test
    void observerPublishesOnlySuccessfulChangesToRegisteredListeners() {
        var delegate = new RecordingService();
        var service = new ObservableDataServiceDecorator(delegate);
        var events = new ArrayList<DataEvent>();
        DataServiceListener listener = events::add;
        assertTrue(service.addListener(listener));
        assertFalse(service.addListener(listener));
        assertThrows(NullPointerException.class, () -> service.addListener(null));
        service.saveData("key", "data");
        assertEquals(Optional.of("data"), service.findDataByKey("key"));
        assertFalse(service.deleteData("missing"));
        assertTrue(service.deleteData("key"));
        delegate.failure = new IllegalStateException("storage failed");
        assertSame(delegate.failure, assertThrows(IllegalStateException.class,
                () -> service.saveData("another", "data")));
        delegate.failure = null;
        assertTrue(service.removeListener(listener));
        assertFalse(service.removeListener(listener));
        service.saveData("key", "again");
        assertEquals(List.of(new DataEvent(DataOperation.SAVED, "key", Optional.of("data")),
                new DataEvent(DataOperation.DELETED, "key", Optional.empty())), events);
    }

    @Test
    void observerDeliversInRegistrationOrderUsingASnapshot() {
        var service = new ObservableDataServiceDecorator(new InMemoryDataService());
        var calls = new ArrayList<String>();
        DataServiceListener second = event -> calls.add("second " + event.key());
        DataServiceListener third = event -> calls.add("third " + event.key());
        service.addListener(event -> {
            calls.add("first " + event.key());
            service.removeListener(second);
            service.addListener(third);
        });
        service.addListener(second);
        service.saveData("1", "data");
        service.saveData("2", "data");
        assertEquals(List.of("first 1", "second 1", "first 2", "third 2"), calls);
    }

    @Test
    void chainValidatesFirstAndRecordsOnlyTheExpectedSideEffects() {
        var storage = new RecordingService();
        var observable = new ObservableDataServiceDecorator(
                new CachingDataServiceDecorator(storage, CachePolicies.presentResultsOnly()));
        var events = new ArrayList<DataEvent>();
        var logs = new ArrayList<String>();
        var metrics = new ArrayList<Metric>();
        var clock = new AtomicLong();
        observable.addListener(events::add);
        DataService service = new ValidationDataServiceDecorator(
                new LoggingDataServiceDecorator(new MetricsDataServiceDecorator(
                        observable, () -> clock.getAndAdd(10),
                        (op, nanos) -> metrics.add(new Metric(op, nanos))), logs::add));

        assertThrows(IllegalArgumentException.class, () -> service.saveData(" ", "data"));
        assertTrue(logs.isEmpty() && metrics.isEmpty() && events.isEmpty());
        assertEquals(0, storage.writes);

        service.saveData("key", "data");
        assertEquals(List.of("save key=key"), logs);
        assertEquals(List.of(new Metric("save", 10)), metrics);
        assertEquals(List.of(new DataEvent(DataOperation.SAVED, "key", Optional.of("data"))), events);
        assertEquals(Optional.of("data"), service.findDataByKey("key"));
        assertEquals(0, storage.reads);

        assertTrue(service.deleteData("key"));
        assertEquals(new DataEvent(DataOperation.DELETED, "key", Optional.empty()), events.get(1));
        assertEquals(2, events.size());
        assertEquals(Optional.empty(), service.findDataByKey("key"));
        assertEquals(1, storage.reads);
    }
}
