package com.nextround.nextroundapi.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.nextround.nextroundapi.BaseIntegrationTest;
import com.nextround.nextroundapi.dtos.InterviewStageRequest;
import com.nextround.nextroundapi.dtos.JobApplicationRequest;
import com.nextround.nextroundapi.dtos.RegisterRequest;
import com.nextround.nextroundapi.entity.InterviewStage;
import com.nextround.nextroundapi.enums.StageStatus;
import com.nextround.nextroundapi.enums.StageType;
import com.nextround.nextroundapi.repository.InterviewStageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class InterviewStageIntegrationTest extends BaseIntegrationTest {

    private static final String STAGES = "/api/v1/interview-stages";

    @Autowired private InterviewStageRepository interviewStageRepository;

    private String userAToken;
    private String userBToken;
    private UUID applicationId;
    private UUID companyId;

    private static final Instant DEC_20 = Instant.parse("2027-12-20T07:00:00Z");
    private static final Instant DEC_23 = Instant.parse("2027-12-23T07:00:00Z");

    @BeforeEach
    void setUp() throws Exception {
        // BaseIntegrationTest truncates all tables before each test
        userAToken = registerAndExtractJwt("alice@nextround.dev", "Alice", "Smith");
        userBToken = registerAndExtractJwt("bob@nextround.dev", "Bob", "Jones");

        JsonNode application = createApplication(userAToken, "Canva", "Backend Engineer");
        applicationId = UUID.fromString(application.get("id").asText());
        companyId = UUID.fromString(application.get("company").get("id").asText());
    }

    // ---------- helpers ----------

    private String registerAndExtractJwt(String email, String firstName, String lastName) throws Exception {
        RegisterRequest request = new RegisterRequest(email, "Password123!", firstName, lastName);
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    private JsonNode createApplication(String token, String companyName, String jobTitle) throws Exception {
        JobApplicationRequest request = new JobApplicationRequest(
                null, companyName, jobTitle, null, null, null, null, null, null, null);
        MvcResult result = mockMvc.perform(post("/api/v1/applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private InterviewStageRequest stageRequest(StageType type, String label, Instant scheduledAt) {
        return new InterviewStageRequest(type, label, scheduledAt, null,
                "https://meet.google.com/abc-defg-hij", null);
    }

    private UUID createStage(String token, UUID appId, InterviewStageRequest request) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/applications/{id}/stages", appId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();
        return UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
    }

    // ---------- create ----------

    @Nested
    @DisplayName("POST /applications/{id}/stages")
    class CreateTests {

        @Test
        @DisplayName("Creates a stage, returns 201 with application context, and persists it")
        void createStage_ReturnsCreatedAndPersists() throws Exception {
            InterviewStageRequest request = new InterviewStageRequest(
                    StageType.TECHNICAL, "System design", DEC_20, null,
                    "https://meet.google.com/abc-defg-hij", "Prepare caching questions");

            MvcResult result = mockMvc.perform(post("/api/v1/applications/{id}/stages", applicationId)
                            .header("Authorization", "Bearer " + userAToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.applicationId").value(applicationId.toString()))
                    .andExpect(jsonPath("$.jobTitle").value("Backend Engineer"))
                    .andExpect(jsonPath("$.companyName").value("Canva"))
                    .andExpect(jsonPath("$.stageType").value("TECHNICAL"))
                    .andExpect(jsonPath("$.status").value("SCHEDULED"))
                    .andReturn();

            UUID id = UUID.fromString(objectMapper.readTree(
                    result.getResponse().getContentAsString()).get("id").asText());

            InterviewStage saved = interviewStageRepository.findById(id).orElseThrow();
            assertThat(saved.getLabel()).isEqualTo("System design");
            assertThat(saved.getScheduledAt()).isEqualTo(DEC_20);
            assertThat(saved.getStatus()).isEqualTo(StageStatus.SCHEDULED);
            assertThat(saved.getFeedback()).isEqualTo("Prepare caching questions");
            assertThat(saved.getCreatedAt()).isNotNull();
        }
    }

    // ---------- read ----------

    @Nested
    @DisplayName("GET endpoints")
    class ReadTests {

        @Test
        @DisplayName("GET /interview-stages/{id} returns the owned stage")
        void getById_ReturnsStage() throws Exception {
            UUID id = createStage(userAToken, applicationId,
                    stageRequest(StageType.BEHAVIORAL, "Culture fit", DEC_20));

            mockMvc.perform(get(STAGES + "/{id}", id)
                            .header("Authorization", "Bearer " + userAToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id.toString()))
                    .andExpect(jsonPath("$.label").value("Culture fit"))
                    .andExpect(jsonPath("$.companyName").value("Canva"));
        }

        @Test
        @DisplayName("GET /applications/{id}/stages lists stages soonest first, undated last")
        void listByApplication_SortedByScheduledAt() throws Exception {
            // created out of order on purpose
            createStage(userAToken, applicationId, stageRequest(StageType.FINAL, "Final", DEC_23));
            createStage(userAToken, applicationId, stageRequest(StageType.OTHER, "Undated", null));
            createStage(userAToken, applicationId, stageRequest(StageType.TECHNICAL, "Technical", DEC_20));

            mockMvc.perform(get("/api/v1/applications/{id}/stages", applicationId)
                            .header("Authorization", "Bearer " + userAToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(3))
                    .andExpect(jsonPath("$[0].label").value("Technical"))
                    .andExpect(jsonPath("$[1].label").value("Final"))
                    .andExpect(jsonPath("$[2].label").value("Undated"));
        }

        @Test
        @DisplayName("GET /companies/{id}/stages pages stages across that company's applications")
        void listByCompany_IncludesAllApplicationsOfCompany() throws Exception {
            // second application at the same company (find-or-create reuses "Canva")
            JsonNode second = createApplication(userAToken, "Canva", "Platform Engineer");
            UUID secondAppId = UUID.fromString(second.get("id").asText());
            // an application at another company, which must not appear
            JsonNode other = createApplication(userAToken, "Stripe", "Backend Engineer");
            UUID otherAppId = UUID.fromString(other.get("id").asText());

            createStage(userAToken, applicationId, stageRequest(StageType.TECHNICAL, "Canva 1", DEC_20));
            createStage(userAToken, secondAppId, stageRequest(StageType.TECHNICAL, "Canva 2", DEC_23));
            createStage(userAToken, otherAppId, stageRequest(StageType.TECHNICAL, "Stripe 1", DEC_20));

            mockMvc.perform(get("/api/v1/companies/{id}/stages", companyId)
                            .header("Authorization", "Bearer " + userAToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(2))
                    .andExpect(jsonPath("$.content[0].label").value("Canva 1"))
                    .andExpect(jsonPath("$.content[1].label").value("Canva 2"));
        }

        @Test
        @DisplayName("GET /interview-stages returns all of the user's stages across applications")
        void listAll_ReturnsOnlyCurrentUsersStages() throws Exception {
            JsonNode bobApp = createApplication(userBToken, "Google", "SWE");
            UUID bobAppId = UUID.fromString(bobApp.get("id").asText());

            createStage(userAToken, applicationId, stageRequest(StageType.TECHNICAL, "Alice 1", DEC_20));
            createStage(userAToken, applicationId, stageRequest(StageType.FINAL, "Alice 2", DEC_23));
            createStage(userBToken, bobAppId, stageRequest(StageType.TECHNICAL, "Bob 1", DEC_20));

            mockMvc.perform(get(STAGES)
                            .header("Authorization", "Bearer " + userAToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(2))
                    .andExpect(jsonPath("$.content[0].label").value("Alice 1"))
                    .andExpect(jsonPath("$.content[1].label").value("Alice 2"));
        }

        @Test
        @DisplayName("GET /interview-stages?upcoming=true excludes past and undated stages")
        void listAll_UpcomingOnly() throws Exception {
            Instant past = Instant.now().minus(2, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
            Instant future = Instant.now().plus(2, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);

            createStage(userAToken, applicationId, stageRequest(StageType.RECRUITER_SCREEN, "Past", past));
            createStage(userAToken, applicationId, stageRequest(StageType.TECHNICAL, "Future", future));
            createStage(userAToken, applicationId, stageRequest(StageType.OTHER, "Undated", null));

            mockMvc.perform(get(STAGES)
                            .param("upcoming", "true")
                            .header("Authorization", "Bearer " + userAToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(1))
                    .andExpect(jsonPath("$.content[0].label").value("Future"));
        }
    }

    // ---------- update ----------

    @Nested
    @DisplayName("PUT /interview-stages/{id}")
    class UpdateTests {

        @Test
        @DisplayName("Updates every field and persists the change")
        void updateStage_PersistsChanges() throws Exception {
            UUID id = createStage(userAToken, applicationId,
                    stageRequest(StageType.TECHNICAL, "Technical", DEC_20));

            InterviewStageRequest update = new InterviewStageRequest(
                    StageType.FINAL, "Final with CTO", DEC_23, StageStatus.COMPLETED,
                    "https://zoom.us/j/123", "Went well, asked about scaling");

            mockMvc.perform(put(STAGES + "/{id}", id)
                            .header("Authorization", "Bearer " + userAToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(update)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.stageType").value("FINAL"))
                    .andExpect(jsonPath("$.status").value("COMPLETED"));

            InterviewStage reloaded = interviewStageRepository.findById(id).orElseThrow();
            assertThat(reloaded.getStageType()).isEqualTo(StageType.FINAL);
            assertThat(reloaded.getLabel()).isEqualTo("Final with CTO");
            assertThat(reloaded.getScheduledAt()).isEqualTo(DEC_23);
            assertThat(reloaded.getStatus()).isEqualTo(StageStatus.COMPLETED);
            assertThat(reloaded.getMeetingLink()).isEqualTo("https://zoom.us/j/123");
            assertThat(reloaded.getFeedback()).isEqualTo("Went well, asked about scaling");
        }
    }

    // ---------- delete ----------

    @Nested
    @DisplayName("DELETE /interview-stages/{id}")
    class DeleteTests {

        @Test
        @DisplayName("Deletes the stage and returns 204")
        void deleteStage_RemovesRow() throws Exception {
            UUID id = createStage(userAToken, applicationId,
                    stageRequest(StageType.TECHNICAL, "Technical", DEC_20));

            mockMvc.perform(delete(STAGES + "/{id}", id)
                            .header("Authorization", "Bearer " + userAToken))
                    .andExpect(status().isNoContent());

            assertThat(interviewStageRepository.existsById(id)).isFalse();
        }
    }
}