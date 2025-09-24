package org.example.service;

import org.example.pojo.Draft;

import java.util.List;

public interface DraftService {
    void insertDraft(Draft draft);

    List<Draft> findByUserId(Long userId);

    void deleteDraft(Long draftId);

    Draft checkDraft(Long draftId);

    Long findCreatorIdByDraftId(Long draftId);
}
