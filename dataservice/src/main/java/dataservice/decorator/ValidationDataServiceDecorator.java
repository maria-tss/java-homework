package dataservice.decorator;

import dataservice.api.DataService;
import java.util.Objects;
import java.util.Optional;

public final class ValidationDataServiceDecorator extends DataServiceDecorator {
    private static final int MAX_DATA_LENGTH = 1000;

    public ValidationDataServiceDecorator(DataService delegate) {
        super(delegate);
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        checkNotBlank(key, "key");
        return super.findDataByKey(key);
    }

    @Override
    public void saveData(String key, String data) {
        checkNotBlank(key, "key");
        checkNotBlank(data, "data");
        if (data.length() > MAX_DATA_LENGTH) {
            throw new IllegalArgumentException("Data length exceeds " + MAX_DATA_LENGTH);
        }
        super.saveData(key, data);
    }

    @Override
    public boolean deleteData(String key) {
        checkNotBlank(key, "key");
        return super.deleteData(key);
    }

    private static void checkNotBlank(String value, String name) {
        if (Objects.requireNonNull(value, name).isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }
}
