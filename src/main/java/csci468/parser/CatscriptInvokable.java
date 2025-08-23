package csci468.parser;

import csci468.eval.CatscriptRuntime;

import java.util.List;

public interface CatscriptInvokable {
    List<CatscriptType> getParameterTypes();
    CatscriptType getReturnType();
    String getName();
    Object invoke(CatscriptRuntime runtime, List<Object> args);
}
