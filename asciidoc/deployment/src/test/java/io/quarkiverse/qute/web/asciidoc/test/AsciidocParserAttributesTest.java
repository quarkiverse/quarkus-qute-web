package io.quarkiverse.qute.web.asciidoc.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.Test;

import io.quarkiverse.qute.web.asciidoc.runtime.AsciidocConfig;
import io.quarkiverse.qute.web.asciidoc.runtime.AsciidocConverter;
import io.quarkiverse.qute.web.asciidoc.runtime.AsciidocConverter.TemplateAttributes;

/**
 * The parser attributes of the configuration change how the AsciiDoc is read.
 */
public class AsciidocParserAttributesTest {

    // a code block whose callout marker has no callout list, only a plain list: asciidoctor writes it, the parser fails by default
    private static final String CALLOUT_MISMATCH = "[source,java]\n----\nint a; // <1>\n----\n\n1. A plain list.\n";

    private static AsciidocConverter converter(Map<String, String> parserAttributes) {
        return new AsciidocConverter(new AsciidocConfig() {
            @Override
            public Map<String, String> attributes() {
                return Map.of();
            }

            @Override
            public Map<String, String> parserAttributes() {
                return parserAttributes;
            }
        });
    }

    private static TemplateAttributes noTemplate() {
        return new TemplateAttributes(null, null, null, null, null);
    }

    @Test
    void calloutMismatchFailsByDefault() {
        assertThatThrownBy(() -> converter(Map.of()).apply(CALLOUT_MISMATCH, Map.of(), noTemplate()))
                .hasStackTraceContaining("Invalid callout references");
    }

    @Test
    void calloutMismatchCanBeIgnored() {
        final String html = converter(Map.of("callout-mismatch", "ignore")).apply(CALLOUT_MISMATCH, Map.of(), noTemplate());
        assertThat(html).contains("int a;");
    }
}
