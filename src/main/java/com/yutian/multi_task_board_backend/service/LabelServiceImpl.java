package com.yutian.multi_task_board_backend.service;

import com.yutian.multi_task_board_backend.dao.LabelRepository;
import com.yutian.multi_task_board_backend.entity.Label;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LabelServiceImpl implements LabelService {

    private final LabelRepository labelRepository;

    public LabelServiceImpl(LabelRepository labelRespository){
        this.labelRepository=labelRespository;
    }

    @Override
    public List<Label> getAllLabels() {
        return labelRepository.findAll();
    }

    @Override
    public boolean existsByType(String type) {
        return labelRepository.existsByType(type);
    }
}
