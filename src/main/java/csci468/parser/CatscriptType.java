package csci468.parser;

import csci468.eval.ExpandoArray;

import java.util.List;
import java.util.Objects;

public class CatscriptType {

    public static final CatscriptType INT = new CatscriptType("int", Integer.class);
    public static final CatscriptType STRING = new CatscriptType("string", String.class);
    public static final CatscriptType BOOLEAN = new CatscriptType("bool", Boolean.class);
    public static final CatscriptType OBJECT = new CatscriptType("object", Object.class);
    public static final CatscriptType NULL = new CatscriptType("null", Object.class);
    public static final CatscriptType VOID = new CatscriptType("void", void.class);

    private final String name;
    private final Class javaClass;
    private ListType listType;

    public CatscriptType(String name, Class javaClass) {
        this.name = name;
        this.javaClass = javaClass;
    }

    public static CatscriptType getFunctionType(List<CatscriptType> parameterTypes, CatscriptType returnType) {
        return new CatscriptFunctionType(parameterTypes, returnType);
    }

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

    // TODO - lazily initialize the list type
    public CatscriptType getListType() {
        if(listType == null) {
            listType = new ListType(this);
        }
        return listType;
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CatscriptType that = (CatscriptType) o;
        return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    public Class getJavaType() {
        return javaClass;
    }

    public boolean isPrimitive() {
        return this == INT || this == BOOLEAN;
    }

    public static class ListType extends CatscriptType {
        private final CatscriptType componentType;

        ListType(CatscriptType componentType) {
            super("list", ExpandoArray.class);
            this.componentType = componentType;
        }

        @Override
        public boolean isAssignableFrom(CatscriptType type) {
            if (type == NULL) {
                return true;
            } else if (type instanceof ListType) {
                return this.componentType.isAssignableFrom(((ListType) type).componentType);
            }
            return false;
        }

        public CatscriptType getComponentType() {
            return componentType;
        }

        @Override
        public String toString() {
            return super.toString() + "<" + componentType.toString() + ">";
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof ListType listType)) return false;
            if (!super.equals(o)) return false;
            return Objects.equals(componentType, listType.componentType);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), componentType);
        }
    }

    public static class CatscriptFunctionType extends CatscriptType {

        private final List<CatscriptType> parameterTypes;
        private final CatscriptType returnType;

        public CatscriptFunctionType(List<CatscriptType> parameterTypes, CatscriptType returnType) {
            super(getName(parameterTypes, returnType), Object.class);
            this.parameterTypes = parameterTypes;
            this.returnType = returnType;
        }

        static String getName(List<CatscriptType> parameterTypes, CatscriptType returnType) {
            String paramTypes = String.join(", ", parameterTypes.stream().map(CatscriptType::toString).toList());
            return "function(" + paramTypes + "): " + returnType;
        }

        public List<CatscriptType> getParameterTypes() {
            return parameterTypes;
        }

        public CatscriptType getReturnType() {
            return returnType;
        }

        @Override
        public boolean isAssignableFrom(CatscriptType type) {
            if(type instanceof CatscriptFunctionType functionType) {
                return this.parameterTypes.equals(functionType.parameterTypes) &&
                        this.returnType.equals(functionType.returnType);
            }
            return false;
        }
    }

}
