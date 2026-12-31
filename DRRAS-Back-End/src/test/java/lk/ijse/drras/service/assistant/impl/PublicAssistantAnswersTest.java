package lk.ijse.drras.service.assistant.impl;

import lk.ijse.drras.dto.assistant.PublicGuidanceDTO;
import lk.ijse.drras.dto.assistant.RiskAssessmentDTO;
import lk.ijse.drras.enums.disaster.RiskLevel;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PublicAssistantAnswersTest {

    @Test
    void questionsSelectDistrictRiskShelterAndLevelIntent() {
        assertThat(AssistantQuestion.parse("Which areas have critical disaster risks?").kind)
                .isEqualTo(AssistantQuestion.Kind.RISKS);
        assertThat(AssistantQuestion.parse("Which areas have critical disaster risks?").levels)
                .containsExactly(RiskLevel.CRITICAL);
        assertThat(AssistantQuestion.parse("What is happening in Kandy?").districts).containsExactly("Kandy");
        assertThat(AssistantQuestion.parse("Are there any flood-prone areas in Colombo?").types)
                .extracting(Enum::name).containsExactly("FLOOD");
        assertThat(AssistantQuestion.parse("Which shelters are available in an affected district?").kind)
                .isEqualTo(AssistantQuestion.Kind.SHELTERS);
        assertThat(AssistantQuestion.parse("Which shelters are available in an affected district?").affectedDistricts)
                .isTrue();
        assertThat(AssistantQuestion.parse("What precautions should people take during flooding?").kind)
                .isEqualTo(AssistantQuestion.Kind.PRECAUTIONS);
        assertThat(AssistantQuestion.parse("Explain the difference between HIGH and CRITICAL risk.").kind)
                .isEqualTo(AssistantQuestion.Kind.RISK_LEVELS);
        assertThat(AssistantQuestion.parse("Explain").kind).isEqualTo(AssistantQuestion.Kind.CLARIFY);
        assertThat(AssistantQuestion.parse("hi").kind).isEqualTo(AssistantQuestion.Kind.GREETING);
        assertThat(AssistantQuestion.parse("hello!").kind).isEqualTo(AssistantQuestion.Kind.GREETING);
        assertThat(AssistantQuestion.parse("Thanks").kind).isEqualTo(AssistantQuestion.Kind.ACKNOWLEDGEMENT);
        assertThat(AssistantQuestion.parse("Thank you").kind).isEqualTo(AssistantQuestion.Kind.ACKNOWLEDGEMENT);
        assertThat(AssistantQuestion.parse("Help").kind).isEqualTo(AssistantQuestion.Kind.CLARIFY);
        assertThat(AssistantQuestion.parse("I need help").kind).isEqualTo(AssistantQuestion.Kind.CLARIFY);
        AssistantQuestion flood = AssistantQuestion.parse("Flood in Galle");
        assertThat(flood.kind).isEqualTo(AssistantQuestion.Kind.PLACE);
        assertThat(flood.districts).containsExactly("Galle");
        assertThat(flood.types).extracting(Enum::name).containsExactly("FLOOD");
        assertThat(AssistantQuestion.parse("deploy rescue teams to 0771234567").kind)
                .isEqualTo(AssistantQuestion.Kind.OPERATIONAL);
        assertThat(AssistantQuestion.parse("What is DRRAS?").kind)
                .isEqualTo(AssistantQuestion.Kind.GENERAL);
        assertThat(AssistantQuestion.parse("How does this chatbot work?").kind)
                .isEqualTo(AssistantQuestion.Kind.GENERAL);
        AssistantQuestion named = AssistantQuestion.parse("allocate stock in Kandy");
        assertThat(named.kind).isEqualTo(AssistantQuestion.Kind.PLACE);
        assertThat(named.operationalRequest).isTrue();
        assertThat(named.districts).containsExactly("Kandy");
    }

    @Test
    void recordedAnswerUsesOnlySuppliedLevelsAndDoesNotInventAPlace() {
        PublicGuidanceDTO guidance = PublicAssistantAnswers.compose(
                AssistantQuestion.parse("Which areas have critical disaster risks?"),
                List.of(risk("Low plain", "Galle", RiskLevel.LOW), risk("Kelani flood plain", "Colombo", RiskLevel.CRITICAL)),
                List.of(),
                List.of(),
                List.of()
        );

        assertThat(guidance.getRecordedAnswer()).contains("Kelani flood plain", "Colombo", "CRITICAL");
        assertThat(guidance.getRecordedAnswer()).doesNotContain("Low plain", "Galle");
        assertThat(guidance.getDataUsed()).containsExactly("risks");
        assertThat(guidance.isInsufficientData()).isFalse();
    }

    @Test
    void nullMinimumSelectionKeepsALowerRecordedLevel() {
        PublicGuidanceDTO guidance = PublicAssistantAnswers.compose(
                AssistantQuestion.parse("What is recorded in Galle?"),
                List.of(risk("Low plain", "Galle", RiskLevel.LOW)),
                List.of(),
                List.of(),
                List.of()
        );

        assertThat(guidance.getRecordedAnswer()).contains("LOW RISK", "Low plain", "Galle");
        assertThat(guidance.getRecordedAnswer()).contains("below HIGH");
    }

    @Test
    void narratedFallbackIsDistinctAndOmitsAPhoneNumber() {
        RiskAssessmentDTO risk = risk("Kelani flood plain", "Colombo", RiskLevel.CRITICAL);
        risk.setDisasterStatusName("ACTIVE");
        risk.setZoneUpdatedAt(LocalDateTime.of(2026, 12, 2, 9, 0));
        PublicGuidanceDTO guidance = PublicAssistantAnswers.compose(
                AssistantQuestion.parse("Explain the disaster situation in Colombo and call 0771234567"),
                List.of(risk),
                List.of(),
                List.of(),
                List.of()
        );

        assertThat(guidance.getFallbackExplanation()).isNotEqualTo(guidance.getRecordedAnswer());
        assertThat(guidance.getFallbackExplanation()).doesNotContain("DISASTER RISK SUMMARY");
        assertThat(guidance.getRecordedAnswer()).doesNotContain("0771234567", "deploy", "reserved");
        assertThat(guidance.getFactBrief()).doesNotContain("0771234567");
        assertThat(guidance.getRecordedAnswer()).contains("2026-12-02T09:00", "current");

        PublicGuidanceDTO mixed = PublicAssistantAnswers.compose(
                AssistantQuestion.parse("allocate stock in Colombo"),
                List.of(risk),
                List.of(),
                List.of(),
                List.of()
        );
        assertThat(mixed.getRecordedAnswer()).contains("OPERATIONAL LIMIT", "Kelani flood plain");
        assertThat(mixed.getRecordedAnswer()).doesNotContain("stock units");
        assertThat(mixed.getFactBrief()).doesNotContain("quantity");
    }

    @Test
    void emptyAndAmbiguousQuestionsDoNotInventAnEmergency() {
        PublicGuidanceDTO empty = PublicAssistantAnswers.compose(
                AssistantQuestion.parse("where is the flood"),
                List.of(),
                List.of(),
                List.of(),
                List.of()
        );
        assertThat(empty.isInsufficientData()).isTrue();
        assertThat(empty.getRecordedAnswer()).contains("does not invent");

        PublicGuidanceDTO vague = PublicAssistantAnswers.compose(
                AssistantQuestion.parse("that area"),
                List.of(risk("Kelani flood plain", "Colombo", RiskLevel.CRITICAL)),
                List.of(),
                List.of(),
                List.of()
        );
        assertThat(vague.getRecordedAnswer()).isEqualTo(AIChatServiceImpl.CLARIFY_REPLY);
        assertThat(vague.getRecordedAnswer()).doesNotContain("Kelani", "CLARIFICATION");
        assertThat(vague.getFactBrief()).doesNotContain("Kelani");

        PublicGuidanceDTO greeting = PublicAssistantAnswers.compose(
                AssistantQuestion.parse("hi"),
                List.of(risk("Kelani flood plain", "Colombo", RiskLevel.CRITICAL)),
                List.of(),
                List.of(),
                List.of()
        );
        assertThat(greeting.getRecordedAnswer()).isEqualTo(AIChatServiceImpl.GREETING_REPLY);
        assertThat(greeting.getRecordedAnswer()).doesNotContain("Kelani", "CLARIFICATION");
        assertThat(greeting.getFallbackExplanation()).doesNotContain("Kelani");
        assertThat(greeting.getFactBrief()).doesNotContain("Kelani");

        PublicGuidanceDTO general = PublicAssistantAnswers.compose(
                AssistantQuestion.parse("What is DRRAS?"),
                List.of(risk("Kelani flood plain", "Colombo", RiskLevel.CRITICAL)),
                List.of(),
                List.of(),
                List.of()
        );
        assertThat(general.getRecordedAnswer()).isEqualTo(AIChatServiceImpl.GENERAL_REPLY);
        assertThat(general.getRecordedAnswer()).doesNotContain("Kelani", "DISASTER RISK SUMMARY", "CRITICAL");
        assertThat(general.getFallbackExplanation()).doesNotContain("Kelani");
        assertThat(general.getFactBrief()).doesNotContain("Kelani");
    }

    @Test
    void narratedFallbackExplainsEachLevelOnce() {
        PublicGuidanceDTO guidance = PublicAssistantAnswers.compose(
                AssistantQuestion.parse("What is recorded?"),
                List.of(
                        risk("Kandy Peradeniya cutting", "Kandy", RiskLevel.CRITICAL),
                        risk("Kolonnawa flood pocket", "Colombo", RiskLevel.CRITICAL),
                        risk("Low plain", "Galle", RiskLevel.LOW)
                ),
                List.of(),
                List.of(),
                List.of()
        );

        String explanation = guidance.getFallbackExplanation();
        assertThat(explanation).contains("Kandy Peradeniya cutting", "Kolonnawa flood pocket", "Low plain");
        assertThat(explanation).containsOnlyOnce("highest stored classification");
        assertThat(explanation).containsOnlyOnce("below HIGH");
        assertThat(explanation).contains("\n\nThis applies to");
        assertThat(explanation).doesNotContain("That is the highest recorded classification");
    }

    @Test
    void shelterAnswerUsesPublicShelterFactsOnly() {
        PublicGuidanceDTO guidance = PublicAssistantAnswers.compose(
                AssistantQuestion.parse("Which shelters are available in Colombo?"),
                List.of(),
                List.of(),
                List.of(new PublicAssistantAnswers.ShelterFact(
                        "School hall", "Colombo", "OPEN", 100, 40, 60, LocalDateTime.of(2026, 12, 1, 8, 0))),
                List.of()
        );

        assertThat(guidance.getRecordedAnswer()).contains("School hall", "OPEN", "free beds 60");
        assertThat(guidance.getRecordedAnswer()).doesNotContain("077", "latitude", "address");
        assertThat(guidance.getDataUsed()).containsExactly("shelters");
        assertThat(guidance.getFallbackExplanation()).isNotEqualTo(guidance.getRecordedAnswer());
    }

    private static RiskAssessmentDTO risk(String zone, String district, RiskLevel level) {
        RiskAssessmentDTO dto = new RiskAssessmentDTO();
        dto.setZoneName(zone);
        dto.setDistrict(district);
        dto.setEffectiveLevel(level);
        dto.setCalculatedLevel(level);
        return dto;
    }
}
