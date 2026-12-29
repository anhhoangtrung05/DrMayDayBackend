package com.example.drmayday.repository;

import com.example.drmayday.common.util.LikePatternUtils;
import com.example.drmayday.entity.Branch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BranchRepository extends JpaRepository<Branch, Long> {
    Optional<Branch> findFirstByOrderByBranchIdAsc();

    /**
     * Makes transactions that set a branch name run one at a time, until each commits or rolls back. The table has
     * no UNIQUE on the name, so without this, concurrent requests all pass the duplicate check. Call it before the check.
     */
    @Query(value = "SELECT 1 FROM pg_advisory_xact_lock(hashtext('chinhanh.ten_chi_nhanh'))", nativeQuery = true)
    Integer lockBranchNames();

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndBranchIdNot(String name, Long branchId);

    default Page<Branch> searchBranches(Boolean active, String keyword, Pageable pageable) {
        String pattern = LikePatternUtils.toLowerContainsPattern(keyword);
        if (pattern == null) {
            return findBranchesWithoutKeyword(active, pageable);
        }
        return findBranchesByKeyword(active, pattern, pageable);
    }

    @Query("""
            SELECT b FROM Branch b
            WHERE (:active IS NULL OR b.active = :active)
            """)
    Page<Branch> findBranchesWithoutKeyword(
            @Param("active") Boolean active,
            Pageable pageable);

    @Query("""
            SELECT b FROM Branch b
            WHERE (:active IS NULL OR b.active = :active)
              AND (LOWER(b.name) LIKE :keywordPattern ESCAPE '\\'
                   OR LOWER(b.address) LIKE :keywordPattern ESCAPE '\\')
            """)
    Page<Branch> findBranchesByKeyword(
            @Param("active") Boolean active,
            @Param("keywordPattern") String keywordPattern,
            Pageable pageable);
}
