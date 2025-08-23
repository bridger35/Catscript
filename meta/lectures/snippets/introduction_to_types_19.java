List<String> strs = Arrays.asList("foo", "bar");
List<? extends Object> objects = strs; 
for (Object object : objects) {
    System.out.println(object);
}
((List) objects).add("foo");
