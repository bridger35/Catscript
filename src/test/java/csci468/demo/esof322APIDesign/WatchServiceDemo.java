package csci468.demo.esof322APIDesign;

import java.nio.file.*;

public class WatchServiceDemo {

    public static void main(String[] args) throws Exception {
        WatchService watcher = FileSystems.getDefault().newWatchService();

        Path dir = Path.of("./demo");

        dir.register(watcher,
                StandardWatchEventKinds.ENTRY_CREATE,
                StandardWatchEventKinds.ENTRY_DELETE,
                StandardWatchEventKinds.ENTRY_MODIFY);

        while (true) {
            System.out.println("Watching...");
            WatchKey key = watcher.take();
            for (WatchEvent<?> event: key.pollEvents()) {
                WatchEvent.Kind<?> kind = event.kind();
                WatchEvent<Path> ev = (WatchEvent<Path>)event;
                Path filename = ev.context();
                Path child = dir.resolve(filename);
                System.out.println("File event of type " + kind + " on file "  + child);
            }
            boolean valid = key.reset();
            if (!valid) {
                break;
            }
        }

    }
}
