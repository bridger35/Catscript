public<T> List<T> filter(List<T> values, Predicate<T> filter) {
    List<T> returnList = new ArrayList<>();
    for (T value : values) {
        if (filter.test(value)) {
            returnList.add(value);
        }
    }
    return returnList;
}