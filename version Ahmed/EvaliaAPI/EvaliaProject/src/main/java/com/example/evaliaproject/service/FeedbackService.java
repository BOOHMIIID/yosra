package com.example.evaliaproject.service;
import com.example.evaliaproject.dto.MyFeedbackItemDto;
import com.example.evaliaproject.dto.PanelistRewardItemDto;
import com.example.evaliaproject.dto.PanelistRewardsDto;
import com.example.evaliaproject.entity.typeRecompenses;
import java.math.BigDecimal;
import java.util.HashMap;
import com.example.evaliaproject.dto.FeedbackStatsDto;
import com.example.evaliaproject.dto.OwnerFeedbackItemDto;
import com.example.evaliaproject.entity.Feedback;

import com.example.evaliaproject.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;

import com.example.evaliaproject.entity.Announce;
import com.example.evaliaproject.entity.Feedback;
import com.example.evaliaproject.entity.User;
import com.example.evaliaproject.repository.AnnouncementRepository;
import com.example.evaliaproject.repository.FeedbackRepository;
import com.example.evaliaproject.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.access.AccessDeniedException;
import java.nio.file.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Service
@RequiredArgsConstructor

public class FeedbackService implements IFeedbackSevice{
    @Autowired
    private  FeedbackRepository feedbackRepository;
    @Autowired
    private  AnnouncementRepository announcementRepository;
    @Autowired
    private  UserRepository userRepository;

    @Transactional
    public Feedback createFeedback(
            String announcementId,
            Long panelistId,
            String comment,
            Integer rating
    ) {
        if (rating != null && (rating < 1 || rating > 5)) {
            throw new IllegalArgumentException("Le rating doit être entre 1 et 5.");
        }

        User panelist = userRepository.findById(panelistId)
                .orElseThrow(() -> new IllegalArgumentException("Paneliste introuvable: " + panelistId));

        Announce announce = announcementRepository.findById(announcementId)
                .orElseThrow(() -> new IllegalArgumentException("Annonce introuvable: " + announcementId));

        var existing = feedbackRepository.findOneByAnnouncementAndPanelist(announcementId, panelistId);
        if (existing.isPresent()) {
            var f = existing.get();
            f.setComment(comment);
            f.setRating(rating);
            return feedbackRepository.save(f);
        }

        Feedback fb = Feedback.builder()
                .announcement(announce)
                .panelist(panelist)
                .comment(comment)
                .rating(rating)
                // on n'utilise pas imageName ni formDataJson ici
                .build();

        return feedbackRepository.save(fb);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OwnerFeedbackItemDto> listForOwner(String announcementId, String ownerEmail) {
        ensureOwnership(announcementId, ownerEmail);
        return feedbackRepository.ownerList(announcementId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Feedback> findMine(String announcementId, Long panelistId) {
        return feedbackRepository.findMine(announcementId, panelistId);
    }
//    @Override
//    @Transactional
//    public Feedback updateMyFeedback(String announcementId, Long panelistId, Integer rating, String comment) {
//        Feedback f = feedbackRepository.findMine(announcementId, panelistId)
//                .orElseThrow(() -> new IllegalArgumentException("Aucun feedback à mettre à jour pour cette annonce."));
//        if (rating != null && (rating < 1 || rating > 5)) {
//            throw new IllegalArgumentException("Le rating doit être entre 1 et 5.");
//        }
//        f.setRating(rating);
//        f.setComment(comment);
//        return feedbackRepository.save(f);
//    }

    @Override
    @Transactional(readOnly = true)
    public List<Feedback> listByAnnouncement(String announcementId) {
        return feedbackRepository.findByAnnouncement_IdAnnouncement(announcementId);
    }

    public Announce ensureOwnership(String annId, String ownerEmail) {
        Announce a = announcementRepository.findById(annId)
                .orElseThrow(() -> new IllegalArgumentException("Annonce introuvable: " + annId));
        if (a.getUser() == null || a.getUser().getEmail() == null ||
                !a.getUser().getEmail().equalsIgnoreCase(ownerEmail)) {
            throw new AccessDeniedException("Vous n’êtes pas propriétaire de cette annonce.");
        }
        return a;
    }



    @Override
    @Transactional(readOnly = true)
    public FeedbackStatsDto statsForAnnouncement(String announcementId) {
        long total = feedbackRepository.countByAnnouncement_IdAnnouncement(announcementId);
        Double avg = feedbackRepository.averageRating(announcementId);
        long s1 = feedbackRepository.countByAnnouncement_IdAnnouncementAndRating(announcementId, 1);
        long s2 = feedbackRepository.countByAnnouncement_IdAnnouncementAndRating(announcementId, 2);
        long s3 = feedbackRepository.countByAnnouncement_IdAnnouncementAndRating(announcementId, 3);
        long s4 = feedbackRepository.countByAnnouncement_IdAnnouncementAndRating(announcementId, 4);
        long s5 = feedbackRepository.countByAnnouncement_IdAnnouncementAndRating(announcementId, 5);

        return new FeedbackStatsDto(total, avg == null ? 0.0 : avg, s1, s2, s3, s4, s5);
    }
    @Transactional(readOnly = true)
    public List<MyFeedbackItemDto> listMine(Long panelistId) {
        return feedbackRepository.findAllMine(panelistId);
    }

    @Transactional(readOnly = true)
    public PanelistRewardsDto rewardsFor(Long panelistId) {
        var items = feedbackRepository.rewardsForPanelist(panelistId);
        var totals = new HashMap<typeRecompenses, BigDecimal>();
        for (var it : items) {
            totals.merge(it.getRewardType(),
                    it.getAmount() == null ? BigDecimal.ZERO : it.getAmount(),
                    BigDecimal::add);
        }
        return new PanelistRewardsDto(items, totals);
    }
}