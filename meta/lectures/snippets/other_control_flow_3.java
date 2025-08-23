function containsOne(lst : list<int>) : bool { 
    for(x in lst) {
        if(x == 1) {
            return true
        }
    }
    return false
}

