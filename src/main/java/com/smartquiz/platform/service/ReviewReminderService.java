package com.smartquiz.platform.service;

import com.smartquiz.platform.domain.ReviewReminder;
import com.smartquiz.platform.repository.ReviewReminderRepository;
import com.smartquiz.platform.service.dto.ReviewReminderDTO;
import com.smartquiz.platform.service.mapper.ReviewReminderMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.smartquiz.platform.domain.ReviewReminder}.
 */
@Service
@Transactional
public class ReviewReminderService {

    private static final Logger log = LoggerFactory.getLogger(ReviewReminderService.class);

    private final ReviewReminderRepository reviewReminderRepository;

    private final ReviewReminderMapper reviewReminderMapper;

    public ReviewReminderService(ReviewReminderRepository reviewReminderRepository, ReviewReminderMapper reviewReminderMapper) {
        this.reviewReminderRepository = reviewReminderRepository;
        this.reviewReminderMapper = reviewReminderMapper;
    }

    /**
     * Save a reviewReminder.
     *
     * @param reviewReminderDTO the entity to save.
     * @return the persisted entity.
     */
    public ReviewReminderDTO save(ReviewReminderDTO reviewReminderDTO) {
        log.debug("Request to save ReviewReminder : {}", reviewReminderDTO);
        ReviewReminder reviewReminder = reviewReminderMapper.toEntity(reviewReminderDTO);
        reviewReminder = reviewReminderRepository.save(reviewReminder);
        return reviewReminderMapper.toDto(reviewReminder);
    }

    /**
     * Update a reviewReminder.
     *
     * @param reviewReminderDTO the entity to save.
     * @return the persisted entity.
     */
    public ReviewReminderDTO update(ReviewReminderDTO reviewReminderDTO) {
        log.debug("Request to update ReviewReminder : {}", reviewReminderDTO);
        ReviewReminder reviewReminder = reviewReminderMapper.toEntity(reviewReminderDTO);
        reviewReminder = reviewReminderRepository.save(reviewReminder);
        return reviewReminderMapper.toDto(reviewReminder);
    }

    /**
     * Partially update a reviewReminder.
     *
     * @param reviewReminderDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ReviewReminderDTO> partialUpdate(ReviewReminderDTO reviewReminderDTO) {
        log.debug("Request to partially update ReviewReminder : {}", reviewReminderDTO);

        return reviewReminderRepository
            .findById(reviewReminderDTO.getId())
            .map(existingReviewReminder -> {
                reviewReminderMapper.partialUpdate(existingReviewReminder, reviewReminderDTO);

                return existingReviewReminder;
            })
            .map(reviewReminderRepository::save)
            .map(reviewReminderMapper::toDto);
    }

    /**
     * Get all the reviewReminders.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ReviewReminderDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ReviewReminders");
        return reviewReminderRepository.findAll(pageable).map(reviewReminderMapper::toDto);
    }

    /**
     * Get all the reviewReminders with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<ReviewReminderDTO> findAllWithEagerRelationships(Pageable pageable) {
        return reviewReminderRepository.findAllWithEagerRelationships(pageable).map(reviewReminderMapper::toDto);
    }

    /**
     * Get one reviewReminder by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ReviewReminderDTO> findOne(Long id) {
        log.debug("Request to get ReviewReminder : {}", id);
        return reviewReminderRepository.findOneWithEagerRelationships(id).map(reviewReminderMapper::toDto);
    }

    /**
     * Delete the reviewReminder by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete ReviewReminder : {}", id);
        reviewReminderRepository.deleteById(id);
    }
}
