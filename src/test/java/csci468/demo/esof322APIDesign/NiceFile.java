package csci468.demo.esof322APIDesign;

import java.io.IOException;
import java.nio.file.*;

public class NiceFile {

    Path pathForFile = null;

    public NiceFile(Path path) {
        pathForFile = path;
    }

    public NiceFile(String path) {
        this(Path.of(path));
    }

    public void watch(Callback callback) {
        try {
            WatchService watcher = FileSystems.getDefault().newWatchService();
            pathForFile.register(watcher,
                    StandardWatchEventKinds.ENTRY_CREATE,
                    StandardWatchEventKinds.ENTRY_DELETE,
                    StandardWatchEventKinds.ENTRY_MODIFY);

            while (true) {
                System.out.println("Watching...");
                WatchKey key = watcher.take();
                for (WatchEvent<?> event : key.pollEvents()) {
                    WatchEvent.Kind<?> kind = event.kind();
                    Path child = null;
                    if(kind == StandardWatchEventKinds.ENTRY_CREATE ||
                       kind == StandardWatchEventKinds.ENTRY_DELETE ||
                       kind == StandardWatchEventKinds.ENTRY_MODIFY) {
                        WatchEvent<Path> ev = (WatchEvent<Path>) event;
                        Path filename = ev.context();
                        child = pathForFile.resolve(filename);
                    }
                    callback.call(new NiceFile(child), kind);
                }
                boolean valid = key.reset();
                if (!valid) {
                    break;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public String read() {
        try {
            return Files.readString(pathForFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public byte[] readBytes() {
        try {
            return Files.readAllBytes(pathForFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void readLines(LineCallback lineHandler) {
        try {
            Files.lines(pathForFile).forEach(line -> lineHandler.call(line));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void write(CharSequence chars) {
        try {
            Files.writeString(pathForFile, chars);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public interface Callback {
        public void call(NiceFile file, WatchEvent.Kind<?> kind);
    }

    public interface LineCallback {
        public void call(String line);
    }

    public enum WatchEventType {
        CREATE,
        DELETE,
        MODIFY,
        OVERFLOW,
        UNKNOWN;
        public static WatchEventType from(WatchEvent.Kind<?> kind) {
            if (kind == StandardWatchEventKinds.ENTRY_CREATE) {
                return CREATE;
            }
            if (kind == StandardWatchEventKinds.ENTRY_DELETE) {
                return DELETE;
            }
            if (kind == StandardWatchEventKinds.ENTRY_MODIFY) {
                return MODIFY;
            }
            if (kind == StandardWatchEventKinds.OVERFLOW) {
                return OVERFLOW;
            }
            return UNKNOWN;
        }
    }
}
