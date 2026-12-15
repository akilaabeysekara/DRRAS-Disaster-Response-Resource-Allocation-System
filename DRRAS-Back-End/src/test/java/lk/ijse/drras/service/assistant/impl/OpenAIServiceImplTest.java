package lk.ijse.drras.service.assistant.impl;

import lk.ijse.drras.dto.assistant.ChatRequest;
import lk.ijse.drras.service.assistant.impl.OpenAIServiceImpl;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OpenAIServiceImplTest {

    private final OpenAIServiceImpl service = new OpenAIServiceImpl();

    @Test
    void missingMessageReturnsTheDefaultReply() {
        assertThat(service.askAI(null)).isEqualTo(OpenAIServiceImpl.DEFAULT_REPLY);

        ChatRequest blank = new ChatRequest();
        blank.setMessage("   ");
        assertThat(service.askAI(blank)).isEqualTo(OpenAIServiceImpl.DEFAULT_REPLY);
    }

    @Test
    void keywordsDoNotClaimLiveOperations() {
        ChatRequest request = new ChatRequest();
        request.setMessage("victim rescue teams are needed in the flood zone");

        String reply = service.askAI(request);

        assertThat(reply).isEqualTo(OpenAIServiceImpl.DEFAULT_REPLY);
        assertThat(reply).doesNotContain("deployed", "currently marked", "real time");
    }
}
