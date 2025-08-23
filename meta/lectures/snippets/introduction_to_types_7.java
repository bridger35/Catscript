Object x = 10;
x = "foo";
x = Arrays.asList(1, 2, 3);
System.out.println(((String) x).length());
System.out.println(((List)x).size());

