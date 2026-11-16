package io.quarkiverse.qute.web.image.it;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.arrayWithSize;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;

/**
 * A packaged application, also run against the native binary by {@link QuteImageIT}: the recorded tags are read back
 * from the serialized resource and the generated variants are served.
 */
@QuarkusTest
public class QuteImageTest {

    private static final String GENERATED = "/static/images/generated/";

    @Test
    public void testImgWithSrcset() {
        Element img = page().selectFirst("img[data-test=thumb]");
        assertThat(img.attr("alt"), is("A photo"));
        assertThat(img.attr("src"), startsWith(GENERATED));
        assertThat(img.attr("src"), endsWith(".jpg"));
        assertThat(img.attr("srcset").split(", "), arrayWithSize(2));
        assertServed(img.attr("src"), "image/jpeg");
    }

    @Test
    public void testPictureWithTwoFormats() {
        Element picture = page().selectFirst("picture:has(img[data-test=dual])");
        assertThat(picture.select("source[type=image/png]"), hasSize(1));
        assertThat(picture.select("source[type=image/jpeg]"), hasSize(1));
        assertServed(picture.selectFirst("source[type=image/png]").attr("srcset").split(" ")[0], "image/png");
    }

    @Test
    public void testVectorPassesThrough() {
        Element img = page().selectFirst("img[data-test=vector]");
        assertThat(img.attr("src"), is("/images/logo.svg"));
        assertServed("/images/logo.svg", "image/svg+xml");
    }

    @Test
    public void testNamespacePath() {
        String path = page().selectFirst("#path").text();
        assertThat(path, startsWith(GENERATED));
        assertServed(path, "image/jpeg");
    }

    private static Document page() {
        return Jsoup.parse(RestAssured.get("/").then().statusCode(200).extract().asString());
    }

    private static void assertServed(String url, String contentType) {
        RestAssured.get(url).then().statusCode(200).contentType(contentType);
    }
}
