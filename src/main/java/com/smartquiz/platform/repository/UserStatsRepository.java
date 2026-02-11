package com.smartquiz.platform.repository;

import com.smartquiz.platform.domain.UserStats;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the UserStats entity.
 */
@Repository
public interface UserStatsRepository extends JpaRepository<UserStats, Long> {
    @Query("select userStats from UserStats userStats where userStats.user.login = ?#{authentication.name}")
    List<UserStats> findByUserIsCurrentUser();

    default Optional<UserStats> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<UserStats> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<UserStats> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select userStats from UserStats userStats left join fetch userStats.user left join fetch userStats.subject",
        countQuery = "select count(userStats) from UserStats userStats"
    )
    Page<UserStats> findAllWithToOneRelationships(Pageable pageable);

    @Query("select userStats from UserStats userStats left join fetch userStats.user left join fetch userStats.subject")
    List<UserStats> findAllWithToOneRelationships();

    @Query(
        "select userStats from UserStats userStats left join fetch userStats.user left join fetch userStats.subject where userStats.id =:id"
    )
    Optional<UserStats> findOneWithToOneRelationships(@Param("id") Long id);

    Optional<UserStats> findByUserIdAndSubjectId(Long userId, Long subjectId);
}
