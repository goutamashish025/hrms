package org.example.hrms.service;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.AtsPipelineDTOs.*;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.CandidateInterview;
import org.example.hrms.model.JobCandidate;
import org.example.hrms.model.JobOpening;
import org.example.hrms.model.User;
import org.example.hrms.repository.CandidateInterviewRepository;
import org.example.hrms.repository.JobCandidateRepository;
import org.example.hrms.repository.JobOpeningRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AtsPipelineService {

    private final CandidateInterviewRepository interviewRepository;
    private final JobCandidateRepository candidateRepository;
    private final JobOpeningRepository openingRepository;
    private final UserRepository userRepository;

    @Transactional
    public List<PipelineCandidateDTO> getPipeline(Long openingId) {
        List<CandidateInterview> list = interviewRepository.findAll();

        if (list.isEmpty()) {
            list = seedDefaultPipeline();
        }

        if (openingId != null) {
            list = list.stream().filter(i -> i.getJobOpening().getId().equals(openingId)).collect(Collectors.toList());
        }

        return list.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public PipelineCandidateDTO submitScorecard(SubmitScorecardRequestDTO dto, User interviewer) {
        CandidateInterview interview = interviewRepository.findById(dto.getInterviewId())
                .orElseThrow(() -> new ResourceNotFoundException("Interview record not found"));

        double tech = dto.getTechnicalScore() != null ? dto.getTechnicalScore() : 4.0;
        double ps = dto.getProblemSolvingScore() != null ? dto.getProblemSolvingScore() : 4.0;
        double comm = dto.getCommunicationScore() != null ? dto.getCommunicationScore() : 4.0;

        interview.setTechnicalScore(tech);
        interview.setProblemSolvingScore(ps);
        interview.setCommunicationScore(comm);
        interview.setRecommendation(dto.getRecommendation());
        interview.setInterviewerFeedback(dto.getInterviewerFeedback());
        interview.setStatus("COMPLETED");
        interview.setCompletedAt(LocalDateTime.now());
        interview.setInterviewer(interviewer);

        return toDTO(interviewRepository.save(interview));
    }

    @Transactional
    public PipelineCandidateDTO advanceStage(Long interviewId, String nextStage) {
        CandidateInterview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview record not found"));

        interview.setStage(nextStage);
        interview.setStatus("SCHEDULED");
        interview.setScheduledAt(LocalDateTime.now().plusDays(2));

        return toDTO(interviewRepository.save(interview));
    }

    @Transactional(readOnly = true)
    public PipelineSummaryDTO getPipelineSummary() {
        List<CandidateInterview> all = interviewRepository.findAll();

        int ps = (int) all.stream().filter(i -> "PHONE_SCREEN".equals(i.getStage())).count();
        int t1 = (int) all.stream().filter(i -> "TECH_ROUND_1".equals(i.getStage())).count();
        int sd = (int) all.stream().filter(i -> "SYSTEM_DESIGN".equals(i.getStage())).count();
        int lf = (int) all.stream().filter(i -> "LEADERSHIP_FIT".equals(i.getStage())).count();
        int of = (int) all.stream().filter(i -> "OFFER_STAGE".equals(i.getStage())).count();

        return PipelineSummaryDTO.builder()
                .phoneScreenCount(ps)
                .techRound1Count(t1)
                .systemDesignCount(sd)
                .leadershipFitCount(lf)
                .offerStageCount(of)
                .totalInPipeline(all.size())
                .build();
    }

    private List<CandidateInterview> seedDefaultPipeline() {
        List<JobCandidate> candidates = candidateRepository.findAll();
        List<JobOpening> openings = openingRepository.findAll();

        if (candidates.isEmpty() || openings.isEmpty()) return new ArrayList<>();

        JobOpening opening = openings.get(0);
        List<CandidateInterview> seeded = new ArrayList<>();

        String[] stages = {"PHONE_SCREEN", "TECH_ROUND_1", "SYSTEM_DESIGN", "LEADERSHIP_FIT", "OFFER_STAGE"};
        int[] matchScores = {94, 91, 88, 96, 95};

        for (int i = 0; i < Math.min(candidates.size(), 5); i++) {
            JobCandidate c = candidates.get(i);
            String stage = stages[i % stages.length];

            seeded.add(CandidateInterview.builder()
                    .candidate(c)
                    .jobOpening(opening)
                    .stage(stage)
                    .scheduledAt(LocalDateTime.now().plusDays(i + 1))
                    .status("SCHEDULED")
                    .matchScore(matchScores[i])
                    .technicalScore(4.5)
                    .problemSolvingScore(4.0)
                    .communicationScore(4.5)
                    .recommendation("HIRE")
                    .interviewerFeedback("Strong algorithmic depth and clean concurrency design patterns.")
                    .build());
        }

        return interviewRepository.saveAll(seeded);
    }

    private PipelineCandidateDTO toDTO(CandidateInterview i) {
        Double overall = null;
        if (i.getTechnicalScore() != null && i.getProblemSolvingScore() != null && i.getCommunicationScore() != null) {
            overall = Math.round(((i.getTechnicalScore() + i.getProblemSolvingScore() + i.getCommunicationScore()) / 3.0) * 10.0) / 10.0;
        }

        String interviewerName = i.getInterviewer() != null
                ? i.getInterviewer().getFirstName() + " " + i.getInterviewer().getLastName()
                : "Assigned Senior Engineer";

        return PipelineCandidateDTO.builder()
                .interviewId(i.getId())
                .candidateId(i.getCandidate().getId())
                .candidateName(i.getCandidate().getCandidateName())
                .candidateEmail(i.getCandidate().getEmail())
                .candidatePhone(i.getCandidate().getPhone())
                .openingId(i.getJobOpening().getId())
                .openingTitle(i.getJobOpening().getTitle())
                .department(i.getJobOpening().getDepartment())
                .stage(i.getStage())
                .matchScore(i.getMatchScore())
                .interviewerName(interviewerName)
                .scheduledAt(i.getScheduledAt())
                .status(i.getStatus())
                .overallScore(overall)
                .recommendation(i.getRecommendation())
                .interviewerFeedback(i.getInterviewerFeedback())
                .build();
    }
}
