package com.example.evaliaproject.repository;

import com.example.evaliaproject.entity.Campagne;
import com.example.evaliaproject.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizRepository extends JpaRepository<Quiz,String> {
    List<Quiz> findByAnnouncementIdAnnouncement(String idAnnouncement);
}
