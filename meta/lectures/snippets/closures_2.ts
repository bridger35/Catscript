function createAdder() {
    var count = 0;
    return function () {
        return count++;
    }
}