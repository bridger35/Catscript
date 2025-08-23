package csci468.demo.esof322APIDesign;

public class NiceFileDemo {

    public static void main(String[] args) {
        NiceFile niceFile = new NiceFile("./demo");
        niceFile.watch((child, kind) -> {
            System.out.println("File event of type " + kind + " on file "  + child);
        });
    }
}
