List<String> strings = Arrays.asList("a", "ab", "abc");

List<Integer> lengths = strings
        .stream()
        .map(s -> s.length())
        .collect(Collectors.toList());

System.out.println(lengths);