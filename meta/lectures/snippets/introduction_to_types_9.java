String[] strs = new String[]{"foo", "bar"};
printArray(strs);

private static void printArray(Object[] objs) {
    for (int i = 0; i < objs.length; i++) {
        Object obj = objs[i];
        System.out.println(obj);
    }
}

