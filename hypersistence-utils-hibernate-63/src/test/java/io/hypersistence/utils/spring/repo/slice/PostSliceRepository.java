package io.hypersistence.utils.spring.repo.slice;

import io.hypersistence.utils.spring.domain.Post;
import io.hypersistence.utils.spring.repository.BaseJpaRepository;
import io.hypersistence.utils.spring.repository.SlicingBaseJpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PostSliceRepository extends BaseJpaRepository<Post, Long>, SlicingBaseJpaRepository<Post, Long> {
}
