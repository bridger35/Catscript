package csci468.demo.esof322APIDesign;

import java.util.List;
import java.util.stream.Collectors;

public class ListDemo {

    public static void main(String[] args) {

        List<String> strings = List.of("Red", "Yellow", "Blue");

        List<Integer> collect = strings
                .stream()
                .map(string -> string.length())
                .collect(Collectors.toList());
    }

}
