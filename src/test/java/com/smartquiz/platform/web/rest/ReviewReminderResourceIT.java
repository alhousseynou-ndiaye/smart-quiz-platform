package com.smartquiz.platform.web.rest;

import static com.smartquiz.platform.domain.ReviewReminderAsserts.*;
import static com.smartquiz.platform.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartquiz.platform.IntegrationTest;
import com.smartquiz.platform.domain.ReviewReminder;
import com.smartquiz.platform.domain.enumeration.ReminderKind;
import com.smartquiz.platform.domain.enumeration.ReminderStatus;
import com.smartquiz.platform.repository.ReviewReminderRepository;
import com.smartquiz.platform.repository.UserRepository;
import com.smartquiz.platform.service.ReviewReminderService;
import com.smartquiz.platform.service.dto.ReviewReminderDTO;
import com.smartquiz.platform.service.mapper.ReviewReminderMapper;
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
 * Integration tests for the {@link ReviewReminderResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ReviewReminderResourceIT {

    private static final Instant DEFAULT_DUE_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_DUE_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final ReminderStatus DEFAULT_STATUS = ReminderStatus.PENDING;
    private static final ReminderStatus UPDATED_STATUS = ReminderStatus.DONE;

    private static final ReminderKind DEFAULT_KIND = ReminderKind.WEEK_1;
    private static final ReminderKind UPDATED_KIND = ReminderKind.WEEK_3;

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_DONE_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_DONE_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/review-reminders";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ReviewReminderRepository reviewReminderRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private ReviewReminderRepository reviewReminderRepositoryMock;

    @Autowired
    private ReviewReminderMapper reviewReminderMapper;

    @Mock
    private ReviewReminderService reviewReminderServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restReviewReminderMockMvc;

    private ReviewReminder reviewReminder;

    private ReviewReminder insertedReviewReminder;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ReviewReminder createEntity(EntityManager em) {
        ReviewReminder reviewReminder = new ReviewReminder()
            .dueAt(DEFAULT_DUE_AT)
            .status(DEFAULT_STATUS)
            .kind(DEFAULT_KIND)
            .createdAt(DEFAULT_CREATED_AT)
            .doneAt(DEFAULT_DONE_AT);
        return reviewReminder;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ReviewReminder createUpdatedEntity(EntityManager em) {
        ReviewReminder reviewReminder = new ReviewReminder()
            .dueAt(UPDATED_DUE_AT)
            .status(UPDATED_STATUS)
            .kind(UPDATED_KIND)
            .createdAt(UPDATED_CREATED_AT)
            .doneAt(UPDATED_DONE_AT);
        return reviewReminder;
    }

    @BeforeEach
    public void initTest() {
        reviewReminder = createEntity(em);
    }

    @AfterEach
    public void cleanup() {
        if (insertedReviewReminder != null) {
            reviewReminderRepository.delete(insertedReviewReminder);
            insertedReviewReminder = null;
        }
    }

    @Test
    @Transactional
    void createReviewReminder() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ReviewReminder
        ReviewReminderDTO reviewReminderDTO = reviewReminderMapper.toDto(reviewReminder);
        var returnedReviewReminderDTO = om.readValue(
            restReviewReminderMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reviewReminderDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ReviewReminderDTO.class
        );

        // Validate the ReviewReminder in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedReviewReminder = reviewReminderMapper.toEntity(returnedReviewReminderDTO);
        assertReviewReminderUpdatableFieldsEquals(returnedReviewReminder, getPersistedReviewReminder(returnedReviewReminder));

        insertedReviewReminder = returnedReviewReminder;
    }

    @Test
    @Transactional
    void createReviewReminderWithExistingId() throws Exception {
        // Create the ReviewReminder with an existing ID
        reviewReminder.setId(1L);
        ReviewReminderDTO reviewReminderDTO = reviewReminderMapper.toDto(reviewReminder);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restReviewReminderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reviewReminderDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ReviewReminder in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkDueAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reviewReminder.setDueAt(null);

        // Create the ReviewReminder, which fails.
        ReviewReminderDTO reviewReminderDTO = reviewReminderMapper.toDto(reviewReminder);

        restReviewReminderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reviewReminderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reviewReminder.setStatus(null);

        // Create the ReviewReminder, which fails.
        ReviewReminderDTO reviewReminderDTO = reviewReminderMapper.toDto(reviewReminder);

        restReviewReminderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reviewReminderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkKindIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reviewReminder.setKind(null);

        // Create the ReviewReminder, which fails.
        ReviewReminderDTO reviewReminderDTO = reviewReminderMapper.toDto(reviewReminder);

        restReviewReminderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reviewReminderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCreatedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reviewReminder.setCreatedAt(null);

        // Create the ReviewReminder, which fails.
        ReviewReminderDTO reviewReminderDTO = reviewReminderMapper.toDto(reviewReminder);

        restReviewReminderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reviewReminderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllReviewReminders() throws Exception {
        // Initialize the database
        insertedReviewReminder = reviewReminderRepository.saveAndFlush(reviewReminder);

        // Get all the reviewReminderList
        restReviewReminderMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(reviewReminder.getId().intValue())))
            .andExpect(jsonPath("$.[*].dueAt").value(hasItem(DEFAULT_DUE_AT.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].kind").value(hasItem(DEFAULT_KIND.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].doneAt").value(hasItem(DEFAULT_DONE_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllReviewRemindersWithEagerRelationshipsIsEnabled() throws Exception {
        when(reviewReminderServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restReviewReminderMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(reviewReminderServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllReviewRemindersWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(reviewReminderServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restReviewReminderMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(reviewReminderRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getReviewReminder() throws Exception {
        // Initialize the database
        insertedReviewReminder = reviewReminderRepository.saveAndFlush(reviewReminder);

        // Get the reviewReminder
        restReviewReminderMockMvc
            .perform(get(ENTITY_API_URL_ID, reviewReminder.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(reviewReminder.getId().intValue()))
            .andExpect(jsonPath("$.dueAt").value(DEFAULT_DUE_AT.toString()))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.kind").value(DEFAULT_KIND.toString()))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()))
            .andExpect(jsonPath("$.doneAt").value(DEFAULT_DONE_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingReviewReminder() throws Exception {
        // Get the reviewReminder
        restReviewReminderMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingReviewReminder() throws Exception {
        // Initialize the database
        insertedReviewReminder = reviewReminderRepository.saveAndFlush(reviewReminder);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the reviewReminder
        ReviewReminder updatedReviewReminder = reviewReminderRepository.findById(reviewReminder.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedReviewReminder are not directly saved in db
        em.detach(updatedReviewReminder);
        updatedReviewReminder
            .dueAt(UPDATED_DUE_AT)
            .status(UPDATED_STATUS)
            .kind(UPDATED_KIND)
            .createdAt(UPDATED_CREATED_AT)
            .doneAt(UPDATED_DONE_AT);
        ReviewReminderDTO reviewReminderDTO = reviewReminderMapper.toDto(updatedReviewReminder);

        restReviewReminderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, reviewReminderDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(reviewReminderDTO))
            )
            .andExpect(status().isOk());

        // Validate the ReviewReminder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedReviewReminderToMatchAllProperties(updatedReviewReminder);
    }

    @Test
    @Transactional
    void putNonExistingReviewReminder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reviewReminder.setId(longCount.incrementAndGet());

        // Create the ReviewReminder
        ReviewReminderDTO reviewReminderDTO = reviewReminderMapper.toDto(reviewReminder);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReviewReminderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, reviewReminderDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(reviewReminderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReviewReminder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchReviewReminder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reviewReminder.setId(longCount.incrementAndGet());

        // Create the ReviewReminder
        ReviewReminderDTO reviewReminderDTO = reviewReminderMapper.toDto(reviewReminder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReviewReminderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(reviewReminderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReviewReminder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamReviewReminder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reviewReminder.setId(longCount.incrementAndGet());

        // Create the ReviewReminder
        ReviewReminderDTO reviewReminderDTO = reviewReminderMapper.toDto(reviewReminder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReviewReminderMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reviewReminderDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ReviewReminder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateReviewReminderWithPatch() throws Exception {
        // Initialize the database
        insertedReviewReminder = reviewReminderRepository.saveAndFlush(reviewReminder);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the reviewReminder using partial update
        ReviewReminder partialUpdatedReviewReminder = new ReviewReminder();
        partialUpdatedReviewReminder.setId(reviewReminder.getId());

        partialUpdatedReviewReminder.status(UPDATED_STATUS).kind(UPDATED_KIND).doneAt(UPDATED_DONE_AT);

        restReviewReminderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReviewReminder.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedReviewReminder))
            )
            .andExpect(status().isOk());

        // Validate the ReviewReminder in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertReviewReminderUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedReviewReminder, reviewReminder),
            getPersistedReviewReminder(reviewReminder)
        );
    }

    @Test
    @Transactional
    void fullUpdateReviewReminderWithPatch() throws Exception {
        // Initialize the database
        insertedReviewReminder = reviewReminderRepository.saveAndFlush(reviewReminder);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the reviewReminder using partial update
        ReviewReminder partialUpdatedReviewReminder = new ReviewReminder();
        partialUpdatedReviewReminder.setId(reviewReminder.getId());

        partialUpdatedReviewReminder
            .dueAt(UPDATED_DUE_AT)
            .status(UPDATED_STATUS)
            .kind(UPDATED_KIND)
            .createdAt(UPDATED_CREATED_AT)
            .doneAt(UPDATED_DONE_AT);

        restReviewReminderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReviewReminder.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedReviewReminder))
            )
            .andExpect(status().isOk());

        // Validate the ReviewReminder in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertReviewReminderUpdatableFieldsEquals(partialUpdatedReviewReminder, getPersistedReviewReminder(partialUpdatedReviewReminder));
    }

    @Test
    @Transactional
    void patchNonExistingReviewReminder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reviewReminder.setId(longCount.incrementAndGet());

        // Create the ReviewReminder
        ReviewReminderDTO reviewReminderDTO = reviewReminderMapper.toDto(reviewReminder);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReviewReminderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, reviewReminderDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(reviewReminderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReviewReminder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchReviewReminder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reviewReminder.setId(longCount.incrementAndGet());

        // Create the ReviewReminder
        ReviewReminderDTO reviewReminderDTO = reviewReminderMapper.toDto(reviewReminder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReviewReminderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(reviewReminderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReviewReminder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamReviewReminder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reviewReminder.setId(longCount.incrementAndGet());

        // Create the ReviewReminder
        ReviewReminderDTO reviewReminderDTO = reviewReminderMapper.toDto(reviewReminder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReviewReminderMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(reviewReminderDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ReviewReminder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteReviewReminder() throws Exception {
        // Initialize the database
        insertedReviewReminder = reviewReminderRepository.saveAndFlush(reviewReminder);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the reviewReminder
        restReviewReminderMockMvc
            .perform(delete(ENTITY_API_URL_ID, reviewReminder.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return reviewReminderRepository.count();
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

    protected ReviewReminder getPersistedReviewReminder(ReviewReminder reviewReminder) {
        return reviewReminderRepository.findById(reviewReminder.getId()).orElseThrow();
    }

    protected void assertPersistedReviewReminderToMatchAllProperties(ReviewReminder expectedReviewReminder) {
        assertReviewReminderAllPropertiesEquals(expectedReviewReminder, getPersistedReviewReminder(expectedReviewReminder));
    }

    protected void assertPersistedReviewReminderToMatchUpdatableProperties(ReviewReminder expectedReviewReminder) {
        assertReviewReminderAllUpdatablePropertiesEquals(expectedReviewReminder, getPersistedReviewReminder(expectedReviewReminder));
    }
}
