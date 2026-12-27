package io.hypersistence.utils.spring.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.Repository;

/**
 * Opt-in repository interface that exposes {@link Slice}-based pagination without
 * issuing an extra {@code COUNT(*)} query.
 * <p>
 * Pairs cleanly with {@link BaseJpaRepository} and {@link BaseJpaRepositoryImpl}
 * without altering existing {@code findAll(Pageable)} contracts that return {@code Page}.
 *
 * @param <T>  entity type
 * @param <ID> entity identifier type
 */
@NoRepositoryBean
public interface SlicingBaseJpaRepository<T, ID> extends Repository<T, ID> {

    /**
     * Returns a {@link Slice} of entities meeting the paging restriction provided
     * in {@code pageable}, executing only a single {@code SELECT} statement
     * (no {@code COUNT(*)} query).
     *
     * @param pageable paging and sorting information (must not be {@code null})
     * @return slice of entities
     */
    Slice<T> findAllSlice(Pageable pageable);

    /**
     * Returns a {@link Slice} of entities matching the given {@link Specification}
     * and {@link Pageable}, executing only a single {@code SELECT} statement
     * (no {@code COUNT(*)} query).
     *
     * @param spec     specification to filter by (may be {@code null} for no filter)
     * @param pageable paging and sorting information (must not be {@code null})
     * @return slice of entities
     */
    Slice<T> findAllSlice(Specification<T> spec, Pageable pageable);
}
