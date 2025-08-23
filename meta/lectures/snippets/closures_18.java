List<String> strings = Arrays.asList("a", "ab", "abc");

List<Integer> lengths = strings.map(s -> s.length());

System.out.println(lengths);