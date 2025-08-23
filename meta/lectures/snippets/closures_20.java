List<String> strings = Arrays.asList("a", "ab", "abc");

List<Integer> longStrings = filter(strings, s -> s.length() < 1);

System.out.println(longStrings);

String prefix = "a";
List<String> stringsThatStratWith = filter(strings, s -> s.startWith(prefix));
System.out.println(stringsThatStartWith);