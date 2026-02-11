package com.smartquiz.platform.web.rest;

import com.smartquiz.platform.repository.ReviewReminderRepository;
import com.smartquiz.platform.service.ReviewReminderService;
import com.smartquiz.platform.service.dto.ReviewReminderDTO;
import com.smartquiz.platform.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.smartquiz.platform.domain.ReviewReminder}.
 */
@RestController
@RequestMapping("/api/review-reminders")
public class ReviewReminderResource {

    private static final Logger log = LoggerFactory.getLogger(ReviewReminderResource.class);

    private static final String ENTITY_NAME = "reviewReminder";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ReviewReminderService reviewReminderService;

    private final ReviewReminderRepository reviewReminderRepository;

    public ReviewReminderResource(ReviewReminderService reviewReminderService, ReviewReminderRepository reviewReminderRepository) {
        this.reviewReminderService = reviewReminderService;
        this.reviewReminderRepository = reviewReminderRepository;
    }

    /**
     * {@code POST  /review-reminders} : Create a new reviewReminder.
     *
     * @param reviewReminderDTO the reviewReminderDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new reviewReminderDTO, or with status {@code 400 (Bad Request)} if the reviewReminder has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ReviewReminderDTO> createReviewReminder(@Valid @RequestBody ReviewReminderDTO reviewReminderDTO)
        throws URISyntaxException {
        log.debug("REST request to save ReviewReminder : {}", reviewReminderDTO);
        if (reviewReminderDTO.getId() != null) {
            throw new BadRequestAlertException("A new reviewReminder cannot already have an ID", ENTITY_NAME, "idexists");
        }
        reviewReminderDTO = reviewReminderService.save(reviewReminderDTO);
        return ResponseEntity.created(new URI("/api/review-reminders/" + reviewReminderDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, reviewReminderDTO.getId().toString()))
            .body(reviewReminderDTO);
    }

    /**
     * {@code PUT  /review-reminders/:id} : Updates an existing reviewReminder.
     *
     * @param id the id of the reviewReminderDTO to save.
     * @param reviewReminderDTO the reviewReminderDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated reviewReminderDTO,
     * or with status {@code 400 (Bad Request)} if the reviewReminderDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the reviewReminderDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReviewReminderDTO> updateReviewReminder(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ReviewReminderDTO reviewReminderDTO
    ) throws URISyntaxException {
        log.debug("REST request to update ReviewReminder : {}, {}", id, reviewReminderDTO);
        if (reviewReminderDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, reviewReminderDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!reviewReminderRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        reviewReminderDTO = reviewReminderService.update(reviewReminderDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, reviewReminderDTO.getId().toString()))
            .body(reviewReminderDTO);
    }

    /**
     * {@code PATCH  /review-reminders/:id} : Partial updates given fields of an existing reviewReminder, field will ignore if it is null
     *
     * @param id the id of the reviewReminderDTO to save.
     * @param reviewReminderDTO the reviewReminderDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated reviewReminderDTO,
     * or with status {@code 400 (Bad Request)} if the reviewReminderDTO is not valid,
     * or with status {@code 404 (Not Found)} if the reviewReminderDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the reviewReminderDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ReviewReminderDTO> partialUpdateReviewReminder(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ReviewReminderDTO reviewReminderDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update ReviewReminder partially : {}, {}", id, reviewReminderDTO);
        if (reviewReminderDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, reviewReminderDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!reviewReminderRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ReviewReminderDTO> result = reviewReminderService.partialUpdate(reviewReminderDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, reviewReminderDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /review-reminders} : get all the reviewReminders.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of reviewReminders in body.
     */
    @GetMapping("")
    public ResponseEntity<List<ReviewReminderDTO>> getAllReviewReminders(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        log.debug("REST request to get a page of ReviewReminders");
        Page<ReviewReminderDTO> page;
        if (eagerload) {
            page = reviewReminderService.findAllWithEagerRelationships(pageable);
        } else {
            page = reviewReminderService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /review-reminders/:id} : get the "id" reviewReminder.
     *
     * @param id the id of the reviewReminderDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the reviewReminderDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReviewReminderDTO> getReviewReminder(@PathVariable("id") Long id) {
        log.debug("REST request to get ReviewReminder : {}", id);
        Optional<ReviewReminderDTO> reviewReminderDTO = reviewReminderService.findOne(id);
        return ResponseUtil.wrapOrNotFound(reviewReminderDTO);
    }

    /**
     * {@code DELETE  /review-reminders/:id} : delete the "id" reviewReminder.
     *
     * @param id the id of the reviewReminderDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReviewReminder(@PathVariable("id") Long id) {
        log.debug("REST request to delete ReviewReminder : {}", id);
        reviewReminderService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
