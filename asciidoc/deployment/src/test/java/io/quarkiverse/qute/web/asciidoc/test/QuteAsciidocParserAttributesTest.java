package io.quarkiverse.qute.web.asciidoc.test;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.inject.Inject;

import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.qute.Engine;
import io.quarkus.test.QuarkusUnitTest;

/**
 * <code>quarkus.asciidoc.parser-attributes.*</code> reaches the parser of the application.
 */
public class QuteAsciidocParserAttributesTest {

    @RegisterExtension
    static final QuarkusUnitTest quarkusApp = new QuarkusUnitTest()
            .overrideConfigKey("quarkus.asciidoc.parser-attributes.callout-mismatch", "ignore")
            .withApplicationRoot(app -> app
                    .addAsResource(new StringAsset(
                            "{#ascii}\n[source,java]\n----\nint a; // <1>\n----\n\n1. A plain list.\n{/ascii}"),
                            "templates/mismatch.txt"));

    @Inject
    Engine engine;

    @Test
    void calloutMismatchIsIgnoredWhenConfigured() {
        assertThat(engine.getTemplate("mismatch").render()).contains("int a;");
    }
}
