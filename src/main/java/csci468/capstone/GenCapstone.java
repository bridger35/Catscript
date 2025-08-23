package csci468.capstone;

import com.lowagie.text.DocumentException;
import com.lowagie.text.pdf.PdfRendition;
import org.commonmark.parser.*;
import org.commonmark.node.*;
import org.commonmark.renderer.html.*;
import org.eclipse.jgit.api.Git;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.xhtmlrenderer.layout.SharedContext;
import org.xhtmlrenderer.pdf.Html2Pdf;
import org.xhtmlrenderer.pdf.ITextRenderer;
import org.xhtmlrenderer.resource.FSEntityResolver;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class GenCapstone {

    public static final String CAPSTONE_PORTFOLIO_FOLDER = "capstone/portfolio/";
    public static final String SOURCE_DIR = "src";
    public static final String CAPSTONE_DOC_NAME = "capstone.pdf";
    public static final String CAPSTONE_SOURCE_ZIP_NAME = "source.zip";

    public static void main(String[] args) throws Exception {

        Path.of(CAPSTONE_PORTFOLIO_FOLDER).toFile().mkdirs();

        Parser parser = Parser.builder().build();
        Node document = parser.parse(Files.readString(Path.of("capstone/Capstone.md")));
        HtmlRenderer renderer = HtmlRenderer.builder().build();
        String inputHTML = renderer.render(document);

        org.jsoup.nodes.Document jsoupDoc = Jsoup.parse(inputHTML, "UTF-8");
        jsoupDoc.outputSettings().syntax(org.jsoup.nodes.Document.OutputSettings.Syntax.xml);

        Elements imgTags = jsoupDoc.getElementsByTag("img");
        for (Element img : imgTags) {
            String relativeSrc = img.attr("src");
            if (!relativeSrc.endsWith(".png")) {
                throw new IllegalArgumentException("images must be PNG format: " + relativeSrc + " is not a PNG");
            }
            Path path = Path.of("capstone/" + relativeSrc);
            if(!Files.exists(path)) {
                throw new IllegalArgumentException("File " + path.toAbsolutePath() + " referenced as '" + relativeSrc + "' does not exist");
            }
            byte[] bytes = Files.readAllBytes(path);
            img.attr("src", "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes));
        }

        String xhtml = jsoupDoc.html();

//        System.out.println(xhtml);

        File outputPdf = new File(CAPSTONE_PORTFOLIO_FOLDER + CAPSTONE_DOC_NAME);

        ITextRenderer pdfRenderer = new ITextRenderer();
        pdfRenderer.getSharedContext().setMedia("pdf");
        pdfRenderer.getSharedContext().setInteractive(false);
        pdfRenderer.getSharedContext().getTextRenderer().setSmoothingThreshold(0.0F);

        DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        builder.setEntityResolver(FSEntityResolver.instance());
        InputStream stream = new ByteArrayInputStream(xhtml.getBytes(StandardCharsets.UTF_8));
        org.w3c.dom.Document doc = builder.parse(stream);
        byte[] pdf = pdfRenderer.createPDF(doc);

        Files.write(outputPdf.toPath(), pdf);

        var fos = new FileOutputStream(CAPSTONE_PORTFOLIO_FOLDER + CAPSTONE_SOURCE_ZIP_NAME);
        ZipOutputStream zipOut = new ZipOutputStream(fos);

        File fileToZip = new File(SOURCE_DIR);
        zipFile(fileToZip, fileToZip.getName(), zipOut);
        zipOut.close();
        fos.close();

        Git open = Git.open(new File("."));
        open.add().addFilepattern(CAPSTONE_PORTFOLIO_FOLDER).call();
    }

    private static void zipFile(File fileToZip, String fileName, ZipOutputStream zipOut) throws IOException {
        if (fileToZip.isHidden()) {
            return;
        }
        if (fileToZip.isDirectory()) {
            if (fileName.endsWith("/")) {
                zipOut.putNextEntry(new ZipEntry(fileName));
                zipOut.closeEntry();
            } else {
                zipOut.putNextEntry(new ZipEntry(fileName + "/"));
                zipOut.closeEntry();
            }
            File[] children = fileToZip.listFiles();
            if(children != null) {
                for (File childFile : children) {
                    zipFile(childFile, fileName + "/" + childFile.getName(), zipOut);
                }
            }
            return;
        }
        FileInputStream fis = new FileInputStream(fileToZip);
        ZipEntry zipEntry = new ZipEntry(fileName);
        zipOut.putNextEntry(zipEntry);
        byte[] bytes = new byte[1024];
        int length;
        while ((length = fis.read(bytes)) >= 0) {
            zipOut.write(bytes, 0, length);
        }
        fis.close();
    }
}
