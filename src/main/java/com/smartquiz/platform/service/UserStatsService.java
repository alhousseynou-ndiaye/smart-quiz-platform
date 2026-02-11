package com.smartquiz.platform.service;

import com.smartquiz.platform.domain.UserStats;
import com.smartquiz.platform.repository.UserStatsRepository;
import com.smartquiz.platform.service.dto.UserStatsDTO;
import com.smartquiz.platform.service.mapper.UserStatsMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.smartquiz.platform.domain.UserStats}.
 */
@Service
@Transactional
public class UserStatsService {

    private static final Logger log = LoggerFactory.getLogger(UserStatsService.class);

    private final UserStatsRepository userStatsRepository;

    private final UserStatsMapper userStatsMapper;

    public UserStatsService(UserStatsRepository userStatsRepository, UserStatsMapper userStatsMapper) {
        this.userStatsRepository = userStatsRepository;
        this.userStatsMapper = userStatsMapper;
    }

    /**
     * Save a userStats.
     *
     * @param userStatsDTO the entity to save.
     * @return the persisted entity.
     */
    public UserStatsDTO save(UserStatsDTO userStatsDTO) {
        log.debug("Request to save UserStats : {}", userStatsDTO);
        UserStats userStats = userStatsMapper.toEntity(userStatsDTO);
        userStats = userStatsRepository.save(userStats);
        return userStatsMapper.toDto(userStats);
    }

    /**
     * Update a userStats.
     *
     * @param userStatsDTO the entity to save.
     * @return the persisted entity.
     */
    public UserStatsDTO update(UserStatsDTO userStatsDTO) {
        log.debug("Request to update UserStats : {}", userStatsDTO);
        UserStats userStats = userStatsMapper.toEntity(userStatsDTO);
        userStats = userStatsRepository.save(userStats);
        return userStatsMapper.toDto(userStats);
    }

    /**
     * Partially update a userStats.
     *
     * @param userStatsDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<UserStatsDTO> partialUpdate(UserStatsDTO userStatsDTO) {
        log.debug("Request to partially update UserStats : {}", userStatsDTO);

        return userStatsRepository
            .findById(userStatsDTO.getId())
            .map(existingUserStats -> {
                userStatsMapper.partialUpdate(existingUserStats, userStatsDTO);

                return existingUserStats;
            })
            .map(userStatsRepository::save)
            .map(userStatsMapper::toDto);
    }

    /**
     * Get all the userStats.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<UserStatsDTO> findAll() {
        log.debug("Request to get all UserStats");
        return userStatsRepository.findAll().stream().map(userStatsMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the userStats with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<UserStatsDTO> findAllWithEagerRelationships(Pageable pageable) {
        return userStatsRepository.findAllWithEagerRelationships(pageable).map(userStatsMapper::toDto);
    }

    /**
     * Get one userStats by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<UserStatsDTO> findOne(Long id) {
        log.debug("Request to get UserStats : {}", id);
        return userStatsRepository.findOneWithEagerRelationships(id).map(userStatsMapper::toDto);
    }

    /**
     * Delete the userStats by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete UserStats : {}", id);
        userStatsRepository.deleteById(id);
    }
}
