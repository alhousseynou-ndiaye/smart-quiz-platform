package com.smartquiz.platform.web.rest;

import static com.smartquiz.platform.domain.UserStatsAsserts.*;
import static com.smartquiz.platform.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartquiz.platform.IntegrationTest;
import com.smartquiz.platform.domain.UserStats;
import com.smartquiz.platform.repository.UserRepository;
import com.smartquiz.platform.repository.UserStatsRepository;
import com.smartquiz.platform.service.UserStatsService;
import com.smartquiz.platform.service.dto.UserStatsDTO;
import com.smartquiz.platform.service.mapper.UserStatsMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link UserStatsResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class UserStatsResourceIT {

    private static final Integer DEFAULT_CURRENT_DIFFICULTY = 1;
    private static final Integer UPDATED_CURRENT_DIFFICULTY = 2;

    private static final Integer DEFAULT_TOTAL_ANSWERED = 0;
    private static final Integer UPDATED_TOTAL_ANSWERED = 1;

    private static final Integer DEFAULT_TOTAL_CORRECT = 0;
    private static final Integer UPDATED_TOTAL_CORRECT = 1;

    private static final Integer DEFAULT_STREAK_DAYS = 0;
    private static final Integer UPDATED_STREAK_DAYS = 1;

    private static final Instant DEFAULT_LAST_ACTIVE_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LAST_ACTIVE_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/user-stats";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private UserStatsRepository userStatsRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private UserStatsRepository userStatsRepositoryMock;

    @Autowired
    private UserStatsMapper userStatsMapper;

    @Mock
    private UserStatsService userStatsServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restUserStatsMockMvc;

    private UserStats userStats;

    private UserStats insertedUserStats;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserStats createEntity(EntityManager em) {
        UserStats userStats = new UserStats()
            .currentDifficulty(DEFAULT_CURRENT_DIFFICULTY)
            .totalAnswered(DEFAULT_TOTAL_ANSWERED)
            .totalCorrect(DEFAULT_TOTAL_CORRECT)
            .streakDays(DEFAULT_STREAK_DAYS)
            .lastActiveAt(DEFAULT_LAST_ACTIVE_AT);
        return userStats;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserStats createUpdatedEntity(EntityManager em) {
        UserStats userStats = new UserStats()
            .currentDifficulty(UPDATED_CURRENT_DIFFICULTY)
            .totalAnswered(UPDATED_TOTAL_ANSWERED)
            .totalCorrect(UPDATED_TOTAL_CORRECT)
            .streakDays(UPDATED_STREAK_DAYS)
            .lastActiveAt(UPDATED_LAST_ACTIVE_AT);
        return userStats;
    }

    @BeforeEach
    public void initTest() {
        userStats = createEntity(em);
    }

    @AfterEach
    public void cleanup() {
        if (insertedUserStats != null) {
            userStatsRepository.delete(insertedUserStats);
            insertedUserStats = null;
        }
    }

    @Test
    @Transactional
    void createUserStats() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the UserStats
        UserStatsDTO userStatsDTO = userStatsMapper.toDto(userStats);
        var returnedUserStatsDTO = om.readValue(
            restUserStatsMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userStatsDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            UserStatsDTO.class
        );

        // Validate the UserStats in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedUserStats = userStatsMapper.toEntity(returnedUserStatsDTO);
        assertUserStatsUpdatableFieldsEquals(returnedUserStats, getPersistedUserStats(returnedUserStats));

        insertedUserStats = returnedUserStats;
    }

    @Test
    @Transactional
    void createUserStatsWithExistingId() throws Exception {
        // Create the UserStats with an existing ID
        userStats.setId(1L);
        UserStatsDTO userStatsDTO = userStatsMapper.toDto(userStats);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restUserStatsMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userStatsDTO)))
            .andExpect(status().isBadRequest());

        // Validate the UserStats in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCurrentDifficultyIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        userStats.setCurrentDifficulty(null);

        // Create the UserStats, which fails.
        UserStatsDTO userStatsDTO = userStatsMapper.toDto(userStats);

        restUserStatsMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userStatsDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTotalAnsweredIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        userStats.setTotalAnswered(null);

        // Create the UserStats, which fails.
        UserStatsDTO userStatsDTO = userStatsMapper.toDto(userStats);

        restUserStatsMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userStatsDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTotalCorrectIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        userStats.setTotalCorrect(null);

        // Create the UserStats, which fails.
        UserStatsDTO userStatsDTO = userStatsMapper.toDto(userStats);

        restUserStatsMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userStatsDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStreakDaysIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        userStats.setStreakDays(null);

        // Create the UserStats, which fails.
        UserStatsDTO userStatsDTO = userStatsMapper.toDto(userStats);

        restUserStatsMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userStatsDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllUserStats() throws Exception {
        // Initialize the database
        insertedUserStats = userStatsRepository.saveAndFlush(userStats);

        // Get all the userStatsList
        restUserStatsMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(userStats.getId().intValue())))
            .andExpect(jsonPath("$.[*].currentDifficulty").value(hasItem(DEFAULT_CURRENT_DIFFICULTY)))
            .andExpect(jsonPath("$.[*].totalAnswered").value(hasItem(DEFAULT_TOTAL_ANSWERED)))
            .andExpect(jsonPath("$.[*].totalCorrect").value(hasItem(DEFAULT_TOTAL_CORRECT)))
            .andExpect(jsonPath("$.[*].streakDays").value(hasItem(DEFAULT_STREAK_DAYS)))
            .andExpect(jsonPath("$.[*].lastActiveAt").value(hasItem(DEFAULT_LAST_ACTIVE_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllUserStatsWithEagerRelationshipsIsEnabled() throws Exception {
        when(userStatsServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restUserStatsMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(userStatsServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllUserStatsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(userStatsServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restUserStatsMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(userStatsRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getUserStats() throws Exception {
        // Initialize the database
        insertedUserStats = userStatsRepository.saveAndFlush(userStats);

        // Get the userStats
        restUserStatsMockMvc
            .perform(get(ENTITY_API_URL_ID, userStats.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(userStats.getId().intValue()))
            .andExpect(jsonPath("$.currentDifficulty").value(DEFAULT_CURRENT_DIFFICULTY))
            .andExpect(jsonPath("$.totalAnswered").value(DEFAULT_TOTAL_ANSWERED))
            .andExpect(jsonPath("$.totalCorrect").value(DEFAULT_TOTAL_CORRECT))
            .andExpect(jsonPath("$.streakDays").value(DEFAULT_STREAK_DAYS))
            .andExpect(jsonPath("$.lastActiveAt").value(DEFAULT_LAST_ACTIVE_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingUserStats() throws Exception {
        // Get the userStats
        restUserStatsMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingUserStats() throws Exception {
        // Initialize the database
        insertedUserStats = userStatsRepository.saveAndFlush(userStats);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userStats
        UserStats updatedUserStats = userStatsRepository.findById(userStats.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedUserStats are not directly saved in db
        em.detach(updatedUserStats);
        updatedUserStats
            .currentDifficulty(UPDATED_CURRENT_DIFFICULTY)
            .totalAnswered(UPDATED_TOTAL_ANSWERED)
            .totalCorrect(UPDATED_TOTAL_CORRECT)
            .streakDays(UPDATED_STREAK_DAYS)
            .lastActiveAt(UPDATED_LAST_ACTIVE_AT);
        UserStatsDTO userStatsDTO = userStatsMapper.toDto(updatedUserStats);

        restUserStatsMockMvc
            .perform(
                put(ENTITY_API_URL_ID, userStatsDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(userStatsDTO))
            )
            .andExpect(status().isOk());

        // Validate the UserStats in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedUserStatsToMatchAllProperties(updatedUserStats);
    }

    @Test
    @Transactional
    void putNonExistingUserStats() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userStats.setId(longCount.incrementAndGet());

        // Create the UserStats
        UserStatsDTO userStatsDTO = userStatsMapper.toDto(userStats);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUserStatsMockMvc
            .perform(
                put(ENTITY_API_URL_ID, userStatsDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(userStatsDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserStats in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchUserStats() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userStats.setId(longCount.incrementAndGet());

        // Create the UserStats
        UserStatsDTO userStatsDTO = userStatsMapper.toDto(userStats);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserStatsMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(userStatsDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserStats in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamUserStats() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userStats.setId(longCount.incrementAndGet());

        // Create the UserStats
        UserStatsDTO userStatsDTO = userStatsMapper.toDto(userStats);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserStatsMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userStatsDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the UserStats in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateUserStatsWithPatch() throws Exception {
        // Initialize the database
        insertedUserStats = userStatsRepository.saveAndFlush(userStats);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userStats using partial update
        UserStats partialUpdatedUserStats = new UserStats();
        partialUpdatedUserStats.setId(userStats.getId());

        partialUpdatedUserStats.currentDifficulty(UPDATED_CURRENT_DIFFICULTY).lastActiveAt(UPDATED_LAST_ACTIVE_AT);

        restUserStatsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUserStats.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedUserStats))
            )
            .andExpect(status().isOk());

        // Validate the UserStats in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertUserStatsUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedUserStats, userStats),
            getPersistedUserStats(userStats)
        );
    }

    @Test
    @Transactional
    void fullUpdateUserStatsWithPatch() throws Exception {
        // Initialize the database
        insertedUserStats = userStatsRepository.saveAndFlush(userStats);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userStats using partial update
        UserStats partialUpdatedUserStats = new UserStats();
        partialUpdatedUserStats.setId(userStats.getId());

        partialUpdatedUserStats
            .currentDifficulty(UPDATED_CURRENT_DIFFICULTY)
            .totalAnswered(UPDATED_TOTAL_ANSWERED)
            .totalCorrect(UPDATED_TOTAL_CORRECT)
            .streakDays(UPDATED_STREAK_DAYS)
            .lastActiveAt(UPDATED_LAST_ACTIVE_AT);

        restUserStatsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUserStats.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedUserStats))
            )
            .andExpect(status().isOk());

        // Validate the UserStats in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertUserStatsUpdatableFieldsEquals(partialUpdatedUserStats, getPersistedUserStats(partialUpdatedUserStats));
    }

    @Test
    @Transactional
    void patchNonExistingUserStats() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userStats.setId(longCount.incrementAndGet());

        // Create the UserStats
        UserStatsDTO userStatsDTO = userStatsMapper.toDto(userStats);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUserStatsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, userStatsDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(userStatsDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserStats in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchUserStats() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userStats.setId(longCount.incrementAndGet());

        // Create the UserStats
        UserStatsDTO userStatsDTO = userStatsMapper.toDto(userStats);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserStatsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(userStatsDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserStats in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamUserStats() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userStats.setId(longCount.incrementAndGet());

        // Create the UserStats
        UserStatsDTO userStatsDTO = userStatsMapper.toDto(userStats);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserStatsMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(userStatsDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the UserStats in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteUserStats() throws Exception {
        // Initialize the database
        insertedUserStats = userStatsRepository.saveAndFlush(userStats);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the userStats
        restUserStatsMockMvc
            .perform(delete(ENTITY_API_URL_ID, userStats.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return userStatsRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected UserStats getPersistedUserStats(UserStats userStats) {
        return userStatsRepository.findById(userStats.getId()).orElseThrow();
    }

    protected void assertPersistedUserStatsToMatchAllProperties(UserStats expectedUserStats) {
        assertUserStatsAllPropertiesEquals(expectedUserStats, getPersistedUserStats(expectedUserStats));
    }

    protected void assertPersistedUserStatsToMatchUpdatableProperties(UserStats expectedUserStats) {
        assertUserStatsAllUpdatablePropertiesEquals(expectedUserStats, getPersistedUserStats(expectedUserStats));
    }
}
