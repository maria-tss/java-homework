package dataservice.event;

import dataservice.api.DataService;
import dataservice.decorator.DataServiceDecorator;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class ObservableDataServiceDecorator extends DataServiceDecorator {
    private final List<DataServiceListener> listeners = new ArrayList<>();

    public ObservableDataServiceDecorator(DataService delegate) {
        super(delegate);
    }

    public boolean addListener(DataServiceListener listener) {
        Objects.requireNonNull(listener, "listener");
        if (listenerIndex(listener) >= 0) {
            return false;
        }
        return listeners.add(listener);
    }

    public boolean removeListener(DataServiceListener listener) {
        int index = listenerIndex(Objects.requireNonNull(listener, "listener"));
        if (index < 0) {
            return false;
        }
        listeners.remove(index);
        return true;
    }

    private int listenerIndex(DataServiceListener listener) {
        for (int i = 0; i < listeners.size(); i++) {
            if (listeners.get(i) == listener) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void saveData(String key, String data) {
        super.saveData(key, data);
        publish(new DataEvent(DataOperation.SAVED, key, Optional.of(data)));
    }

    @Override
    public boolean deleteData(String key) {
        boolean deleted = super.deleteData(key);
        if (deleted) {
            publish(new DataEvent(DataOperation.DELETED, key, Optional.empty()));
        }
        return deleted;
    }

    private void publish(DataEvent event) {
        for (DataServiceListener listener : List.copyOf(listeners)) {
            listener.onDataChanged(event);
        }
    }
}
