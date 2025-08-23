package csci468.demo;

import org.jetbrains.annotations.NotNull;

import java.util.*;

public class CatLisp {

    // parse tree elements
    interface LispElement{};
    record Write(Object arg) implements LispElement {}
    record Set(String name, Object arg) implements LispElement{}
    record Add(List<Object> args) implements LispElement{}
    record Subtract(List<Object> args) implements LispElement{}
    record Number(int val) implements LispElement{}
    record Symbol(String name) implements LispElement{}

    // runtime variable storage
    Map<String, Integer> vars = new HashMap<>();

    // REPL
    public static void main(String[] args) throws InterruptedException {
        CatLisp catLisp = new CatLisp();
        Scanner scanner = new Scanner(System.in);
        System.out.print("catlisp (q to quit) > ");
        String line = scanner.nextLine();
        while (!line.trim().equals("q")) {
            try {
                Object result = catLisp.tokenizeParseAndEval(line);
                if (result != null) {
                    System.out.println(result);
                }
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
            System.out.print("catlisp > ");
            line = scanner.nextLine();
        }
    }

    private Integer tokenizeParseAndEval(String src) {
        if (src.isBlank()) {
            return null;
        }
        LinkedList<String> tokens = tokenize(src);
        LispElement element = parseExpression(tokens);
        if (!tokens.isEmpty()) {
            throw new RuntimeException("Unexpected tokens: " + tokens);
        }
        return eval(element);
    }


    /*
        Main classes of tokens in catlisp are '(', ')', '+', '-', alphanumeric & whitespace
     */
    List<Character> syntax = List.of('(', ')', '+', '-');
    private LinkedList<String> tokenize(String src) {
        LinkedList<String> strings = new LinkedList<>();
        int charIndex = 0;
        while(charIndex < src.length()) {
            char c = src.charAt(charIndex);
            if (syntax.contains(c)) {
                // consume open paren
                charIndex++;
                strings.add(String.valueOf(c));
            } else if (!Character.isWhitespace(c)) {
                // consume until non-alphanumeric
                int start = charIndex;
                while(charIndex < src.length() &&
                        (Character.isAlphabetic(src.charAt(charIndex)) || Character.isDigit(src.charAt(charIndex)))) {
                    charIndex++;
                }
                String token = src.substring(start, charIndex);
                strings.add(token);
            }
            // consume any whitespace
            while(charIndex < src.length() && Character.isWhitespace(src.charAt(charIndex))) {
                charIndex++;
            }
        }
        return strings;
    }

    private LispElement parseExpression(LinkedList<String> tokens) {
        String nextToken = tokens.poll();
        if(nextToken.matches("[0-9]+")) {
            return new Number(Integer.parseInt(nextToken));
        } else if(nextToken.matches("[a-zA-Z]+")) {
            return new Symbol(nextToken);
        } else if ("(".equals(nextToken)) {
            LispElement returnValue = parseListExpression(tokens);
            // validate a closing paren
            String closingParen = tokens.poll();
            if (closingParen == null || !closingParen.equals(")")) {
                throw new RuntimeException("Expected ) to close expression ");
            }
            return returnValue;
        } else {
            throw new RuntimeException("Unknown syntax: " + nextToken);
        }
    }

    @NotNull
    private LispElement parseListExpression(LinkedList<String> tokens) {
        String nextToken = tokens.poll();
        if(nextToken == null) {
            throw new RuntimeException("Unexpected end of expression");
        }
        if(nextToken.equals("+") || nextToken.equals("-")) {
            List<Object> args = new ArrayList<>();
            while (!tokens.isEmpty() && !tokens.peek().matches("\\)")) {
                Object arg = parseExpression(tokens);
                args.add(arg);
            }
            if (args.size() < 2) {
                throw new RuntimeException("At least two arguments are expected for " + nextToken);
            }
            if(nextToken.equals("+")) {
                return new Add(args);
            } else {
                return new Subtract(args);
            }
        } else if(nextToken.equals("write")) {
            Object arg = parseExpression(tokens);
            return new Write(arg);
        } else if(nextToken.equals("set")) {
            String name = tokens.poll();
            if(name == null || !name.matches("[a-zA-Z]+")) {
                throw new RuntimeException("Illegal variable name : " + name);
            }
            Object arg = parseExpression(tokens);
            return new Set(name, arg);
        } else {
            throw new RuntimeException("Unexpected list start: " + nextToken);
        }
    }

    private Integer eval(Object element) {
        if (element instanceof Number i) {
            return i.val;
        } else if (element instanceof Symbol symbol) {
            return vars.get(symbol.name);
        } else if (element instanceof Add add) {
            List<Object> args = add.args;
            Integer result = 0;
            for (Object arg : args) {
                result += eval(arg);
            }
            return result;
        } else if (element instanceof Subtract sub) {
            List<Object> args = sub.args;
            Integer result = null;
            for (Object arg : args) {
                if(result == null) {
                    result = eval(arg);
                } else {
                    result -= eval(arg);
                }
            }
            return result;
        } else if (element instanceof Set set) {
            Integer value = eval(set.arg);
            vars.put(set.name, value);
            return value;
        } else if (element instanceof Write write) {
            Integer value = eval(write.arg);
            System.out.println(value);
            return value;
        }
        throw new RuntimeException("Unexpected element: " + element);
    }
}
