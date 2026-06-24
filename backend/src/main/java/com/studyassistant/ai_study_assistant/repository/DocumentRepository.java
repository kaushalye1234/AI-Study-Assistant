package com.studyassistant.ai_study_assistant.repository;

import com.studyassistant.ai_study_assistant.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
}