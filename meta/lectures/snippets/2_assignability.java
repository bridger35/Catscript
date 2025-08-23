public boolean isAssignableFrom(CatscriptType type) {
    if (this == VOID) {
        return type == VOID;
    } else if (type == NULL) {
        return type instanceof ListType || type == OBJECT;
    } else if (this.javaClass.isAssignableFrom(type.javaClass)) {
        return true;
    }
    return false;
}