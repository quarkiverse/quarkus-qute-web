package io.quarkiverse.qute.web.asciidoc.test;

import java.util.Map;

import jakarta.inject.Inject;

import org.assertj.core.api.Assertions;
import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.qute.Engine;
import io.quarkus.test.QuarkusExtensionTest;

public class QuteWebAsciidocExtensionsTest {

    @RegisterExtension
    static final QuarkusExtensionTest quarkusApp = new QuarkusExtensionTest()
            .withApplicationRoot(
                    app -> app
                            .addAsResource(new StringAsset("{data.asciidocify}"), "templates/foo.txt")
                            .addAsResource(new StringAsset("{data.asciidocify(attributes)}"), "templates/baz.txt")
                            .addAsResource(new StringAsset("{data.asciidocToHtml}"), "templates/bar.txt"));

    @Inject
    Engine engine;

    @Test
    void shouldUseAsciidocify() {
        String asciidoc = "=Qute and Roq";
        Assertions.assertThat(engine.getTemplate("foo").data("data", asciidoc).render())
                .contains("<h1 id=\"_qute_and_roq\">Qute and Roq</h1>");
        Assertions.assertThat(engine.getTemplate("bar").data("data", asciidoc).render())
                .contains("<h1 id=\"_qute_and_roq\">Qute and Roq</h1>");
    }

    @Test
    void shouldUseAsciidocifyWithAttributes() {
        String asciidoc = """
                = Qute and Roq

                {baz}
                """;
        Assertions.assertThat(engine.getTemplate("baz")
                .data("data", asciidoc)
                .data("attributes", Map.of("notitle", true, "baz", "== Qute and Asciidoc"))
                .render()).containsIgnoringWhitespaces("<h2 id=\"_qute_and_asciidoc\">Qute and Asciidoc</h2>")
                .doesNotContain("Qute and Asciidoc</h1>");
    }
}
