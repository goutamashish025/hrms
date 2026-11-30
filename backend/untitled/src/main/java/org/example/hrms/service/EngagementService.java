package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.EngagementDTOs.*;
import org.example.hrms.model.PulseSurvey;
import org.example.hrms.model.SurveyResponse;
import org.example.hrms.repository.PulseSurveyRepository;
import org.example.hrms.repository.SurveyResponseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EngagementService {

    private final PulseSurveyRepository surveyRepository;
    private final SurveyResponseRepository responseRepository;

    public List<PulseSurveyDTO> getActiveSurveys() {
        return surveyRepository.findByActiveTrueOrderByCreatedAtDesc().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void submitResponse(SubmitSurveyRequest req) {
        PulseSurvey survey = surveyRepository.findById(req.getSurveyId())
                .orElseThrow(() -> new RuntimeException("Survey not found: " + req.getSurveyId()));

        int rating = Math.min(10, Math.max(1, req.getRating() != null ? req.getRating() : 8));

        SurveyResponse response = SurveyResponse.builder()
                .survey(survey)
                .rating(rating)
                .comment(req.getComment())
                .department(req.getDepartment() != null ? req.getDepartment() : "Engineering")
                .build();

        responseRepository.save(response);
    }

    public EnpsAnalyticsDTO getEnpsAnalytics() {
        List<SurveyResponse> all = responseRepository.findAll();
        int total = all.size();

        if (total == 0) {
            return EnpsAnalyticsDTO.builder()
                    .totalResponses(0)
                    .promotersCount(0)
                    .passivesCount(0)
                    .detractorsCount(0)
                    .promoterPercentage(0.0)
                    .detractorPercentage(0.0)
                    .enpsScore(0)
                    .sentimentVerdict("HEALTHY")
                    .departmentBreakdown(new ArrayList<>())
                    .build();
        }

        int promoters = 0;
        int passives = 0;
        int detractors = 0;

        Map<String, List<SurveyResponse>> deptMap = new HashMap<>();

        for (SurveyResponse r : all) {
            int score = r.getRating();
            if (score >= 9) promoters++;
            else if (score >= 7) passives++;
            else detractors++;

            String dept = r.getDepartment() != null ? r.getDepartment() : "General";
            deptMap.computeIfAbsent(dept, k -> new ArrayList<>()).add(r);
        }

        double promPercent = Math.round((promoters * 100.0 / total) * 10.0) / 10.0;
        double detPercent = Math.round((detractors * 100.0 / total) * 10.0) / 10.0;
        int enpsScore = (int) Math.round(promPercent - detPercent);

        String verdict;
        if (enpsScore >= 50) verdict = "EXCELLENT";
        else if (enpsScore >= 20) verdict = "HEALTHY";
        else if (enpsScore >= 0) verdict = "NEEDS_ATTENTION";
        else verdict = "CRITICAL";

        List<DepartmentSentimentDTO> deptBreakdown = new ArrayList<>();
        for (Map.Entry<String, List<SurveyResponse>> entry : deptMap.entrySet()) {
            List<SurveyResponse> dResponses = entry.getValue();
            double avgRating = dResponses.stream().mapToInt(SurveyResponse::getRating).average().orElse(0.0);
            int dProm = (int) dResponses.stream().filter(r -> r.getRating() >= 9).count();
            int dDet = (int) dResponses.stream().filter(r -> r.getRating() <= 6).count();
            int dEnps = dResponses.size() > 0 ? (int) Math.round((dProm - dDet) * 100.0 / dResponses.size()) : 0;

            deptBreakdown.add(DepartmentSentimentDTO.builder()
                    .department(entry.getKey())
                    .averageRating(Math.round(avgRating * 10.0) / 10.0)
                    .responseCount(dResponses.size())
                    .departmentEnps(dEnps)
                    .build());
        }

        return EnpsAnalyticsDTO.builder()
                .totalResponses(total)
                .promotersCount(promoters)
                .passivesCount(passives)
                .detractorsCount(detractors)
                .promoterPercentage(promPercent)
                .detractorPercentage(detPercent)
                .enpsScore(enpsScore)
                .sentimentVerdict(verdict)
                .departmentBreakdown(deptBreakdown)
                .build();
    }

    @PostConstruct
    public void seedPulseSurveys() {
        if (surveyRepository.count() > 0) return;

        PulseSurvey s1 = PulseSurvey.builder()
                .title("Work-Life Balance & Hybrid Flexibility Q4")
                .question("How satisfied are you with our current hybrid working flexibility and work-life balance?")
                .category("WORK_LIFE")
                .active(true)
                .expiresAt(LocalDateTime.now().plusDays(20))
                .build();

        PulseSurvey s2 = PulseSurvey.builder()
                .title("Manager Support, 1-on-1s & Psychological Safety")
                .question("On a scale of 1-10, how well does your direct manager support your professional growth and listen to your concerns?")
                .category("MANAGER_SUPPORT")
                .active(true)
                .expiresAt(LocalDateTime.now().plusDays(25))
                .build();

        PulseSurvey s3 = PulseSurvey.builder()
                .title("Company Vision & Organizational Direction 2026")
                .question("How confident are you in the executive leadership's vision, culture, and market strategy for 2026?")
                .category("CULTURE")
                .active(true)
                .expiresAt(LocalDateTime.now().plusDays(30))
                .build();

        surveyRepository.saveAll(List.of(s1, s2, s3));

        // Seed 40 realistic responses across departments to calculate eNPS
        List<String> depts = List.of("Engineering", "Cloud", "Product", "Sales", "Customer Success");
        List<SurveyResponse> responses = new ArrayList<>();
        Random rand = new Random(42);

        for (int i = 0; i < 40; i++) {
            PulseSurvey s = (i % 3 == 0) ? s1 : (i % 3 == 1 ? s2 : s3);
            String d = depts.get(i % depts.size());
            int score = (i % 5 == 0) ? rand.nextInt(3) + 4 : (i % 4 == 0 ? rand.nextInt(2) + 7 : rand.nextInt(2) + 9);
            responses.add(SurveyResponse.builder()
                    .survey(s)
                    .rating(score)
                    .comment(score >= 9 ? "Great team culture and strong psychological safety." : "Could improve tooling and meeting load.")
                    .department(d)
                    .build());
        }

        responseRepository.saveAll(responses);
        log.info("Seeded initial Pulse Surveys and anonymous eNPS responses.");
    }

    private PulseSurveyDTO mapToDTO(PulseSurvey s) {
        List<SurveyResponse> resList = responseRepository.findBySurveyId(s.getId());
        double avg = resList.stream().mapToInt(SurveyResponse::getRating).average().orElse(0.0);

        return PulseSurveyDTO.builder()
                .id(s.getId())
                .title(s.getTitle())
                .question(s.getQuestion())
                .category(s.getCategory())
                .active(s.isActive())
                .responseCount(resList.size())
                .averageScore(Math.round(avg * 10.0) / 10.0)
                .expiresAt(s.getExpiresAt())
                .createdAt(s.getCreatedAt())
                .build();
    }
}
