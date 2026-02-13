package com.smartquiz.platform.repository;

import com.smartquiz.platform.domain.ReviewReminder;
import com.smartquiz.platform.domain.enumeration.ReminderStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ReviewReminder entity.
 */
@Repository
public interface ReviewReminderRepository extends JpaRepository<ReviewReminder, Long> {
    @Query("select reviewReminder from ReviewReminder reviewReminder where reviewReminder.user.login = ?#{authentication.name}")
    List<ReviewReminder> findByUserIsCurrentUser();

    default Optional<ReviewReminder> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<ReviewReminder> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<ReviewReminder> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select reviewReminder from ReviewReminder reviewReminder left join fetch reviewReminder.user left join fetch reviewReminder.question",
        countQuery = "select count(reviewReminder) from ReviewReminder reviewReminder"
    )
    Page<ReviewReminder> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select reviewReminder from ReviewReminder reviewReminder left join fetch reviewReminder.user left join fetch reviewReminder.question"
    )
    List<ReviewReminder> findAllWithToOneRelationships();

    @Query(
        "select reviewReminder from ReviewReminder reviewReminder left join fetch reviewReminder.user left join fetch reviewReminder.question where reviewReminder.id =:id"
    )
    Optional<ReviewReminder> findOneWithToOneRelationships(@Param("id") Long id);

    Optional<ReviewReminder> findFirstByUserIdAndStatusAndDueAtLessThanEqualOrderByDueAtAsc(
        Long userId,
        ReminderStatus status,
        Instant now
    );

    List<ReviewReminder> findAllByUserIdAndQuestionIdAndStatus(Long userId, Long questionId, ReminderStatus status);
}
