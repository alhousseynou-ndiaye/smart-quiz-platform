package com.smartquiz.platform.service;

import com.smartquiz.platform.domain.QuestionType;
import com.smartquiz.platform.repository.QuestionTypeRepository;
import com.smartquiz.platform.service.dto.QuestionTypeDTO;
import com.smartquiz.platform.service.mapper.QuestionTypeMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.smartquiz.platform.domain.QuestionType}.
 */
@Service
@Transactional
public class QuestionTypeService {

    private static final Logger log = LoggerFactory.getLogger(QuestionTypeService.class);

    private final QuestionTypeRepository questionTypeRepository;

    private final QuestionTypeMapper questionTypeMapper;

    public QuestionTypeService(QuestionTypeRepository questionTypeRepository, QuestionTypeMapper questionTypeMapper) {
        this.questionTypeRepository = questionTypeRepository;
        this.questionTypeMapper = questionTypeMapper;
    }

    /**
     * Save a questionType.
     *
     * @param questionTypeDTO the entity to save.
     * @return the persisted entity.
     */
    public QuestionTypeDTO save(QuestionTypeDTO questionTypeDTO) {
        log.debug("Request to save QuestionType : {}", questionTypeDTO);
        QuestionType questionType = questionTypeMapper.toEntity(questionTypeDTO);
        questionType = questionTypeRepository.save(questionType);
        return questionTypeMapper.toDto(questionType);
    }

    /**
     * Update a questionType.
     *
     * @param questionTypeDTO the entity to save.
     * @return the persisted entity.
     */
    public QuestionTypeDTO update(QuestionTypeDTO questionTypeDTO) {
        log.debug("Request to update QuestionType : {}", questionTypeDTO);
        QuestionType questionType = questionTypeMapper.toEntity(questionTypeDTO);
        questionType = questionTypeRepository.save(questionType);
        return questionTypeMapper.toDto(questionType);
    }

    /**
     * Partially update a questionType.
     *
     * @param questionTypeDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<QuestionTypeDTO> partialUpdate(QuestionTypeDTO questionTypeDTO) {
        log.debug("Request to partially update QuestionType : {}", questionTypeDTO);

        return questionTypeRepository
            .findById(questionTypeDTO.getId())
            .map(existingQuestionType -> {
                questionTypeMapper.partialUpdate(existingQuestionType, questionTypeDTO);

                return existingQuestionType;
            })
            .map(questionTypeRepository::save)
            .map(questionTypeMapper::toDto);
    }

    /**
     * Get all the questionTypes.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<QuestionTypeDTO> findAll() {
        log.debug("Request to get all QuestionTypes");
        return questionTypeRepository.findAll().stream().map(questionTypeMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one questionType by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<QuestionTypeDTO> findOne(Long id) {
        log.debug("Request to get QuestionType : {}", id);
        return questionTypeRepository.findById(id).map(questionTypeMapper::toDto);
    }

    /**
     * Delete the questionType by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete QuestionType : {}", id);
        questionTypeRepository.deleteById(id);
    }
}
