package io.quarkiverse.qute.web.asciidoc.runtime;

import java.util.Map;

import io.quarkus.runtime.annotations.ConfigPhase;
import io.quarkus.runtime.annotations.ConfigRoot;
import io.smallrye.config.ConfigMapping;

@ConfigMapping(prefix = "quarkus.asciidoc")
@ConfigRoot(phase = ConfigPhase.BUILD_AND_RUN_TIME_FIXED)
public interface AsciidocConfig {

    /**
     * Defines the Asciidoc attributes to be applied during rendering.
     * <p>
     * Default values:
     * <ul>
     * <li><code>noheader=true</code></li>
     * </ul>
     */
    Map<String, String> attributes();

    /**
     * Defines the attributes of the parser, applied to every document.
     * <p>
     * They change how the AsciiDoc is read, as opposed to {@link #attributes()} which are the attributes of the document
     * and its rendering. A parser attribute can be set in a document too, except those read only once by the parser,
     * such as <code>include-extension-&lt;extension&gt;-maxdepth</code>, which only work here.
     * <p>
     * For example <code>quarkus.asciidoc.parser-attributes.callout-mismatch=ignore</code> keeps a code block whose callout
     * markers do not match the callout list after it, instead of failing. See the documentation of the parser for the list
     * of attributes.
     */
    Map<String, String> parserAttributes();

}
