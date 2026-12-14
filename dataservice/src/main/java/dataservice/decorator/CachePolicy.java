package dataservice.decorator;

import java.util.Optional;

@FunctionalInterface
public interface CachePolicy {
    boolean shouldCache(String key, Optional<String> result);
}
