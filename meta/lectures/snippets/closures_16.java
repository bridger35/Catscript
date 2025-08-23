List<String> strings = Arrays.asList("a", "ab", "abc");
List<Integer> lengths = new ArrayList<>();
for (String string: strings) {
    lengths.add(string.length());
}
System.out.println(lengths);