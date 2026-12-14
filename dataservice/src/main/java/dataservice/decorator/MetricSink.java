package dataservice.decorator;

@FunctionalInterface
public interface MetricSink {
    void record(String operation, long elapsedNanos);
}
