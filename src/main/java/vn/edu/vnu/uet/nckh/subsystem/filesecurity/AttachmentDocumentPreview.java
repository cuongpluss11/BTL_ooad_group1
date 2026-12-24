package vn.edu.vnu.uet.nckh.subsystem.filesecurity;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFileSecurityAndStorageSystem.DocumentPreview;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFileSecurityAndStorageSystem.Download;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFileSecurityAndStorageSystem.PreviewSection;

public final class AttachmentDocumentPreview {
    private static final int MAX_XML_BYTES = 512 * 1024;
    private static final int MAX_TEXT = 12000;
    private static final int MAX_SLIDES = 20;
    private static final int MAX_ENTRIES = 200;
    private static final Set<String> TEXT_NAMESPACES = Set.of(
            "http://schemas.openxmlformats.org/wordprocessingml/2006/main",
            "http://schemas.openxmlformats.org/drawingml/2006/main",
            "http://purl.oclc.org/ooxml/wordprocessingml/main",
            "http://purl.oclc.org/ooxml/drawingml/main");

    private AttachmentDocumentPreview() {}

    public static DocumentPreview read(Download file) {
        if ("application/vnd.rar".equals(file.contentType())) return rarEntries(file);
        try (var zip = new ZipFile(file.resource().getFile())) {
            return switch (file.contentType()) {
                case "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> {
                    var text = readText(zip, zip.getEntry("word/document.xml"));
                    yield new DocumentPreview(List.of(new PreviewSection(null, text.value())), text.truncated());
                }
                case "application/vnd.openxmlformats-officedocument.presentationml.presentation" -> slides(zip);
                case "application/zip" -> entries(zip);
                default -> throw new ResponseStatusException(
                        HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Không thể xem trước định dạng tệp này.");
            };
        } catch (IOException | XMLStreamException error) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY, "Không thể đọc nội dung xem trước của tệp.", error);
        }
    }

    private static DocumentPreview rarEntries(Download file) {
        String command = File.separatorChar == '\\' ? "tar.exe" : "bsdtar";
        Process process = null;
        try {
            process = new ProcessBuilder(
                            command, "-tf", file.resource().getFile().getAbsolutePath())
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            process.getOutputStream().close();
            final Process listingProcess = process;
            process.onExit().orTimeout(5, TimeUnit.SECONDS).exceptionally(error -> {
                listingProcess.destroyForcibly();
                return null;
            });
            try (var output = process.inputReader(StandardCharsets.UTF_8)) {
                var listing = new StringBuilder();
                int value;
                int entries = 0;
                while ((value = output.read()) != -1) {
                    if (entries >= MAX_ENTRIES || listing.length() >= MAX_TEXT)
                        return new DocumentPreview(List.of(new PreviewSection(null, listing.toString())), true);
                    listing.append((char) value);
                    if (value == '\n') entries++;
                }
                if (process.waitFor() != 0) throw new IOException("Cannot list RAR archive");
                return new DocumentPreview(
                        List.of(new PreviewSection(null, listing.toString().stripTrailing())), false);
            }
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Không thể đọc nội dung xem trước của tệp.", error);
        } catch (IOException error) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY, "Không thể đọc nội dung xem trước của tệp.", error);
        } finally {
            if (process != null) process.destroyForcibly();
        }
    }

    private static DocumentPreview slides(ZipFile zip) throws IOException, XMLStreamException {
        var slides = zip.stream()
                .filter(entry -> entry.getName().matches("ppt/slides/slide[0-9]{1,8}\\.xml"))
                .sorted(Comparator.comparingInt(AttachmentDocumentPreview::slideNumber))
                .limit(MAX_SLIDES + 1L)
                .toList();
        var sections = new ArrayList<PreviewSection>();
        boolean truncated = slides.size() > MAX_SLIDES;
        for (ZipEntry slide : slides.subList(0, Math.min(slides.size(), MAX_SLIDES))) {
            var text = readText(zip, slide);
            sections.add(new PreviewSection(slideNumber(slide), text.value()));
            truncated |= text.truncated();
        }
        return new DocumentPreview(sections, truncated);
    }

    private static int slideNumber(ZipEntry entry) {
        String name = entry.getName();
        return Integer.parseInt(name.substring("ppt/slides/slide".length(), name.length() - ".xml".length()));
    }

    private static DocumentPreview entries(ZipFile zip) {
        var names = zip.stream().limit(MAX_ENTRIES + 1L).map(ZipEntry::getName).toList();
        String listing = String.join("\n", names.subList(0, Math.min(names.size(), MAX_ENTRIES)));
        return new DocumentPreview(
                List.of(new PreviewSection(null, listing.substring(0, Math.min(listing.length(), MAX_TEXT)))),
                names.size() > MAX_ENTRIES || listing.length() > MAX_TEXT);
    }

    private record PreviewText(String value, boolean truncated) {}

    private static PreviewText readText(ZipFile zip, ZipEntry entry) throws IOException, XMLStreamException {
        if (entry == null) throw new IOException("Missing document entry");
        byte[] bytes;
        try (var input = zip.getInputStream(entry)) {
            bytes = input.readNBytes(MAX_XML_BYTES + 1);
        }
        boolean truncated = bytes.length > MAX_XML_BYTES;
        var factory = XMLInputFactory.newFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        var reader = factory.createXMLStreamReader(
                new ByteArrayInputStream(bytes, 0, Math.min(bytes.length, MAX_XML_BYTES)));
        var text = new StringBuilder();
        boolean insideText = false;
        try {
            while (reader.hasNext() && text.length() < MAX_TEXT) {
                int event = reader.next();
                if (event == XMLStreamConstants.START_ELEMENT || event == XMLStreamConstants.END_ELEMENT) {
                    String namespace = reader.getNamespaceURI();
                    if (namespace == null || !TEXT_NAMESPACES.contains(namespace)) continue;
                    if ("t".equals(reader.getLocalName())) insideText = event == XMLStreamConstants.START_ELEMENT;
                    if (event == XMLStreamConstants.END_ELEMENT && "p".equals(reader.getLocalName()) && !text.isEmpty())
                        text.append('\n');
                } else if (insideText && reader.isCharacters()) {
                    var value = reader.getText();
                    text.append(value, 0, Math.min(value.length(), MAX_TEXT - text.length()));
                }
            }
        } catch (XMLStreamException error) {
            if (!truncated) throw error;
        } finally {
            reader.close();
        }
        return new PreviewText(text.toString().strip(), truncated || text.length() >= MAX_TEXT);
    }
}
