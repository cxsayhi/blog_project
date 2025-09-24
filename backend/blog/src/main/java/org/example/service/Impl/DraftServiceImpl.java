package org.example.service.Impl;

import org.example.mapper.DraftMapper;
import org.example.pojo.Draft;
import org.example.service.DraftService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DraftServiceImpl implements DraftService {
    @Autowired
    private DraftMapper draftMapper;

    @Override
    public void insertDraft(Draft draft) {
        draftMapper.insertDraft(draft);
    }

    @Override
    public List<Draft> findByUserId(Long userId) {
        List<Draft> drafts = draftMapper.findByUserId(userId);
        return drafts;
    }

    @Override
    public void deleteDraft(Long draftId) {
        draftMapper.deleteDraft(draftId);
    }

    @Override
    public Draft checkDraft(Long draftId) {
        Draft draft = draftMapper.findDraftById(draftId);
        return draft;
    }

    @Override
    public Long findCreatorIdByDraftId(Long draftId) {
        Long creatorId = draftMapper.findCreatorIdByDraftId(draftId);
        return creatorId;
    }
}
