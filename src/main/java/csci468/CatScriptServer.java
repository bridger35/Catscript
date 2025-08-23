package csci468;

import csci468.bytecode.ByteCodeGenerator;
import csci468.js.JSTranspiler;
import csci468.parser.CatScriptParser;
import csci468.parser.ParseErrorException;
import csci468.parser.statements.CatScriptProgram;
import csci468.tokenizer.CatScriptTokenizer;
import csci468.tokenizer.Token;
import csci468.util.HTMLParseTreeRenderer;
import io.javalin.Javalin;
import io.pebbletemplates.pebble.PebbleEngine;
import io.pebbletemplates.pebble.template.PebbleTemplate;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

class CatScriptServer {

    public static final PebbleEngine PEBBLE_ENGINE = new PebbleEngine.Builder().cacheActive(false).build();

    public static void main(String[] args) {

        Javalin app = Javalin.create();


        app.before((ctx) -> {
            HttpServletRequest request = ctx.req();
            System.out.println(">> REQUEST " + request.getMethod() + " " + request.getPathInfo() + "?" + request.getQueryString());
        });

        app.after((ctx) -> {
            HttpServletRequest request = ctx.req();
            System.out.println("  >> REQUEST " + request.getMethod() + " " + request.getPathInfo() + "?" + request.getQueryString());
        });

        app.exception(Exception.class, (e, ctx) -> {
            System.out.println("################################################################");
            System.out.println("#  ERROR ");
            System.out.println("################################################################");
            System.out.println("An error occured: " + e.getMessage());
            e.printStackTrace();

            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            ctx.status(500);
            ctx.html(renderTemplate("templates/error.html",
                    "error", e,
                    "stacktrace", sw.getBuffer().toString()));
        });

        app.get("/", (ctx) -> {
            String name = ctx.queryParam("file");
            String code;
            if (name != null && !name.isBlank()) {
                URL resource = CatScriptServer.class.getResource("/scripts/" + name );
                Path path = Paths.get(resource.toURI());
                code = Files.lines(path).collect(Collectors.joining("\n"));
            } else {
                code = "\n" +
                        "  // welcome to cs446!!!\n" +
                        "  var x = \"hello catscript!\"\n" +
                        "  print(x)\n";
            }

            ctx.html(renderTemplate("templates/index.html", "code", code));
        });

        app.get("/tokenize", (ctx) -> {
            String source = ctx.queryParam("src");
            List<Token> tokens = new CatScriptTokenizer(source).tokenize();
            ctx.html("<pre>" +
                    tokens.stream().map(token -> token.toString() + "\n").collect(Collectors.toList()) +
                    "</pr>");
        });

        app.get("/parse", (ctx) -> {
            String source = ctx.queryParam("src");
            CatScriptProgram program = new CatScriptParser().parse(source);
            ctx.html(HTMLParseTreeRenderer.render(program));
        });

        app.get("/evaluate", (ctx) -> {
            String source = ctx.queryParam("src");
            CatScriptProgram program = new CatScriptParser().parse(source);
            try {
                program.verify();
                program.execute();
                ctx.html(program.getOutput());
            } catch (ParseErrorException parseErrorException) {
                parseErrorException.printStackTrace();
                ctx.html("<pre>" + parseErrorException.getMessage() + "</pre>");
            }
        });

        app.get("/transpile", (ctx) -> {
            String source = ctx.queryParam("src");
            CatScriptProgram program = new CatScriptParser().parse(source);
            try {
                program.verify();
                JSTranspiler jsTranspiler = new JSTranspiler(program);
                String jsSource = jsTranspiler.getJavascriptSource();
                String output = jsTranspiler.evaluate();
                ctx.html("<pre>" + "\n\n  Source =================\n\n" + jsSource + "\n\n  Output =================\n\n" + output + "</pre>");
            } catch (ParseErrorException parseErrorException) {
                parseErrorException.printStackTrace();
                ctx.html("<pre>" + parseErrorException.getMessage() + "</pre>");
            }
        });

        app.get("/compile", (ctx) -> {
            String source = ctx.queryParam("src");
            CatScriptProgram program = new CatScriptParser().parse(source);
            try {
                program.verify();
                ByteCodeGenerator byteCodeGenerator = new ByteCodeGenerator();
                program.compile(byteCodeGenerator);
                CatScriptProgram compiledProgram = byteCodeGenerator.compileAndLoad();
                compiledProgram.execute();
                ctx.html(compiledProgram.getOutput());
            } catch (ParseErrorException parseErrorException) {
                parseErrorException.printStackTrace();
                ctx.html("<pre>" + parseErrorException.getMessage() + "</pre>");
            }
        });

        app.start(8080);

    }

    public static String renderTemplate(String templateName, Object... args) {
        HashMap<String, Object> map = new HashMap<>();
        for (int i = 0; i < args.length; i++) {
            String arg = String.valueOf(args[i]);
            if (++i < args.length) {
                map.put(arg, args[i]);
            }
        }
        PebbleTemplate template = PEBBLE_ENGINE.getTemplate(templateName);
        Writer writer = new StringWriter();
        try {
            template.evaluate(writer, map);
            String result = writer.toString();
            return result;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}