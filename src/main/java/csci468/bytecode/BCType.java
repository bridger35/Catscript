package csci468.bytecode;

import csci468.parser.statements.CatScriptProgram;

import java.util.List;
import java.util.Objects;

public sealed abstract class BCType {
    private static class Null {}

    public abstract boolean isAssignableFrom(BCType other);
    public abstract String getQualifiedName();
    public abstract String getSimpleName();

    public static BCType NULL = BCType.of(Null.class);

    public static BCType of(Class<?> clazz) {
        Objects.requireNonNull(clazz);
        if (clazz.equals(int.class)) return JavaType.INT;
        if (clazz.equals(boolean.class)) return JavaType.BOOLEAN;
        if (clazz.equals(void.class)) return JavaType.VOID;
        if (clazz.equals(Object.class)) return JavaType.OBJECT;
        if (clazz.equals(CatScriptProgram.class)) return JavaType.CATSCRIPT_PGM;
        if (clazz.equals(Null.class)) return JavaType.NULL;
        return new JavaType(clazz);
    }

    public static List<BCType> of(List<Class<?>> classes) {
       var out = classes.stream().map(BCType::of).toList();
       return out;
    }

    public static String qnameFor(BCType type) {
        return type.getQualifiedName().replace(".", "/");
    }

    public static String descriptorFor(BCType type) {
        if (type.equals(JavaType.INT)) return "I";
        if (type.equals(JavaType.BOOLEAN)) return "Z";
        if (type.equals(JavaType.VOID)) return "V";
        return "L" + type.getQualifiedName() + ";";
    }

    public static String descriptorFor(List<BCType> args, BCType ret) {
        StringBuilder out = new StringBuilder();
        out.append("(");
        for (var arg : args) {
            out.append(descriptorFor(arg));
        }
        out.append(")");
        out.append(descriptorFor(ret));
        return out.toString();
    }

    public static final class ProgramType extends BCType {
        public final String qualifiedName;

        public ProgramType(String qualifiedName) {
            this.qualifiedName = qualifiedName;
        }

        @Override
        public boolean isAssignableFrom(BCType other) {
            return switch (other) {
                case JavaType ty -> ty == JavaType.NULL; // only null can be assigned to this technically
                case ProgramType programType -> qualifiedName.equals(programType.qualifiedName);
            };
        }

        @Override
        public String getSimpleName() {
            var parts = qualifiedName.split("/");
            return parts[parts.length - 1];
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof ProgramType that)) return false;
            return Objects.equals(qualifiedName, that.qualifiedName);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(qualifiedName);
        }

        @Override
        public String getQualifiedName() {
            return qualifiedName;
        }
    }

    public static final class JavaType extends BCType {
        static final BCType INT = new JavaType(int.class);
        static final BCType BOOLEAN = new JavaType(boolean.class);
        static final BCType VOID = new JavaType(void.class);
        static final BCType OBJECT = new JavaType(Object.class);
        static final BCType CATSCRIPT_PGM = new JavaType(CatScriptProgram.class);
        static final BCType NULL = new JavaType(Null.class);

        public final Class<?> clazz;

        public JavaType(Class<?> clazz) {
            this.clazz = clazz;
        }

        @Override
        public boolean isAssignableFrom(BCType other) {
            return switch (other) {
                case JavaType javaType -> {
                    if (clazz == int.class && javaType.clazz == boolean.class) yield true; // bool -> int is valid but not vice-versa
                    if (clazz == boolean.class && javaType.clazz == int.class) yield true; // bool -> int is valid but not vice-versa
                    if ((clazz != int.class && clazz != boolean.class && clazz != char.class && clazz != short.class && clazz != long.class) && javaType == NULL) yield true; // all non-primitives are assignable from null
                    yield clazz.isAssignableFrom(javaType.clazz);
                }
                case ProgramType ignored -> clazz.isAssignableFrom(CatScriptProgram.class);
            };
        }

        @Override
        public String getQualifiedName() {
            return clazz.getName();
        }

        @Override
        public String getSimpleName() {
            return clazz.getSimpleName();
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof JavaType javaType)) return false;
            return Objects.equals(clazz, javaType.clazz);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(clazz);
        }
    }
}
