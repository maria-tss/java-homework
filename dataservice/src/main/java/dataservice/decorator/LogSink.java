package dataservice.decorator;

@FunctionalInterface
public interface LogSink {
    void log(String message);
}
