package lk.ijse.drras.service.mail;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionalEmailHtmlTest {

    @Test
    void rendersATableHeaderWithBrandingOnTheLeftAndTheOfficialLogoOnTheRight() {
        String html = TransactionalEmailHtml.document("Preview text", "Notice", "<p>Body copy</p>");

        assertThat(html)
                .contains("DRRAS")
                .contains("Disaster Response &amp; Resource Allocation System")
                .contains("cid:drras-logo")
                .contains("alt=\"DRRAS logo\"")
                .contains("align=\"right\"")
                .contains("align=\"left\"")
                .contains("Body copy")
                .contains("width=device-width")
                .doesNotContain("display:flex")
                .doesNotContain("display:grid")
                .doesNotContain("/images/drras-logo.png")
                .doesNotContain("https://");
        assertThat(count(html, "<img")).isEqualTo(1);
        assertThat(html.indexOf("align=\"left\"")).isLessThan(html.indexOf("align=\"right\""));
        assertThat(html.indexOf("cid:drras-logo")).isLessThan(html.indexOf("Body copy"));
        assertThat(DrrasEmailLogo.present()).isTrue();
        assertThat(DrrasEmailLogo.bytes()).isNotEmpty();
    }

    private static int count(String html, String token) {
        int found = 0;
        int index = 0;
        while ((index = html.indexOf(token, index)) >= 0) {
            found++;
            index += token.length();
        }
        return found;
    }
}
