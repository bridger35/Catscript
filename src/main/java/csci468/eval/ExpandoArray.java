package csci468.eval;

import java.util.*;

public class ExpandoArray extends Vector<Object> {
    public ExpandoArray() {}

    public ExpandoArray(Collection<Object> c) {
        super(c);
    }

    public ExpandoArray(List<Object> l) {
        super(l);
    }

    public ExpandoArray(int size) {
        super(size);
        setSize(size);
    }

    @Override
    public synchronized void insertElementAt(Object obj, int index) {
        if (index >= size()) {
            set(index, obj);
        } else {
            super.insertElementAt(obj, index);
        }
    }

    @Override
    public synchronized Object set(int index, Object element) {
        if (index >= size()) setSize(index + 1);
        return super.set(index, element);
    }

    @Override
    public synchronized Object get(int index) {
        if (index < 0 || index >= size()) return null;
        return super.get(index);
    }

    public synchronized int getInt(int index) {
        if (index < 0 || index >= size()) return 0;
        var item = super.get(index);
        return item instanceof Integer ? (int) item : 0;
    }

    public synchronized boolean getBoolean(int index) {
        if (index < 0 || index >= size()) return false;
        var item = super.get(index);
        return item instanceof Boolean && (boolean) item;
    }
}
