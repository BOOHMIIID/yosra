package com.example.evaliaproject.repository;
import com.example.evaliaproject.entity.AttemptAnswer;
import com.example.evaliaproject.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AttemptAnswerRepository extends JpaRepository<AttemptAnswer, String>{
}
