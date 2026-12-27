package io.hypersistence.utils.spring.repo.slice;

import io.hypersistence.utils.jdbc.validator.SQLStatementCountValidator;
import io.hypersistence.utils.spring.domain.Post;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.stream.LongStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = SpringDataJPASlicingConfiguration.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class SpringDataJPASlicingTest {

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    private PostSliceRepository postRepository;

    @Test
    public void testFindAllSliceAvoidsCountQuery() {
        transactionTemplate.execute((TransactionCallback<Void>) status -> {
            postRepository.persistAllAndFlush(
                LongStream.rangeClosed(1, 5)
                    .mapToObj(i -> new Post()
                        .setId(i)
                        .setTitle("Post " + i)
                        .setSlug("post-" + i))
                    .toList()
            );
            return null;
        });

        SQLStatementCountValidator.reset();
        Slice<Post> first = postRepository.findAllSlice(PageRequest.of(0, 2, Sort.by("id").ascending()));
        SQLStatementCountValidator.assertSelectCount(1);
        assertEquals(2, first.getContent().size());
        assertTrue(first.hasNext());
        assertEquals(List.of(1L, 2L), first.getContent().stream().map(Post::getId).toList());

        SQLStatementCountValidator.reset();
        Slice<Post> last = postRepository.findAllSlice(PageRequest.of(2, 2, Sort.by("id").ascending()));
        SQLStatementCountValidator.assertSelectCount(1);
        assertEquals(1, last.getContent().size());
        assertFalse(last.hasNext());
        assertEquals(List.of(5L), last.getContent().stream().map(Post::getId).toList());

        Specification<Post> evenIds = (root, query, cb) ->
            cb.equal(cb.mod(root.get("id").as(Integer.class), 2), 0);

        SQLStatementCountValidator.reset();
        Slice<Post> filtered = postRepository.findAllSlice(evenIds, PageRequest.of(0, 1, Sort.by("id").ascending()));
        SQLStatementCountValidator.assertSelectCount(1);
        assertEquals(1, filtered.getContent().size());
        assertTrue(filtered.hasNext());
        assertEquals(Long.valueOf(2L), filtered.getContent().get(0).getId());

        SQLStatementCountValidator.reset();
        Slice<Post> unpaged = postRepository.findAllSlice(Pageable.unpaged(Sort.by("id").ascending()));
        SQLStatementCountValidator.assertSelectCount(1);
        assertEquals(5, unpaged.getContent().size());
        assertFalse(unpaged.hasNext());
    }
}
