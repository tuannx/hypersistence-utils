package io.hypersistence.utils.jdbc.validator;

import net.ttddyy.dsproxy.QueryCount;
import net.ttddyy.dsproxy.QueryCountHolder;
import net.ttddyy.dsproxy.listener.SingleQueryCountHolder;

import java.util.Objects;

/**
 * SQLStatementCountValidator - Validates recorded statements count.
 *
 * First you execute some operations against your database and then you check how many statements were executed.
 * This is a useful tool against the "N+1" problem or suboptimal DML statements.
 *
 * <p>
 * For more details about how to use it, check out <a href="https://vladmihalcea.com/how-to-detect-the-n-plus-one-query-problem-during-testing/">this article</a> on <a href="https://vladmihalcea.com/">vladmihalcea.com</a>.
 *
 * @author Vlad Mihalcea
 * @since 3.0.2
 */
public class SQLStatementCountValidator {

    private SQLStatementCountValidator() {}

    /**
     * Reset the statement recorder
     */
    public static void reset() {
        QueryCountHolder.clear();
    }

    /**
     * Reset the provided cross-thread {@link SingleQueryCountHolder}.
     *
     * @param queryCountHolder shared query count holder
     */
    public static void reset(SingleQueryCountHolder queryCountHolder) {
        requireHolder(queryCountHolder).clear();
    }

    /**
     * Assert select statement count
     *
     * @param expectedCount expected select statement count
     */
    public static void assertSelectCount(int expectedCount) {
        StatementType.SELECT.validate(expectedCount);
    }

    /**
     * Assert select statement count against a shared {@link SingleQueryCountHolder}.
     *
     * @param expectedCount    expected select statement count
     * @param queryCountHolder shared query count holder
     */
    public static void assertSelectCount(int expectedCount, SingleQueryCountHolder queryCountHolder) {
        StatementType.SELECT.validate(expectedCount, grandTotal(queryCountHolder));
    }

    /**
     * Assert insert statement count
     *
     * @param expectedCount expected insert statement count
     */
    public static void assertInsertCount(int expectedCount) {
        StatementType.INSERT.validate(expectedCount);
    }

    /**
     * Assert insert statement count against a shared {@link SingleQueryCountHolder}.
     *
     * @param expectedCount    expected insert statement count
     * @param queryCountHolder shared query count holder
     */
    public static void assertInsertCount(int expectedCount, SingleQueryCountHolder queryCountHolder) {
        StatementType.INSERT.validate(expectedCount, grandTotal(queryCountHolder));
    }

    /**
     * Assert update statement count
     *
     * @param expectedCount expected update statement count
     */
    public static void assertUpdateCount(int expectedCount) {
        StatementType.UPDATE.validate(expectedCount);
    }

    /**
     * Assert update statement count against a shared {@link SingleQueryCountHolder}.
     *
     * @param expectedCount    expected update statement count
     * @param queryCountHolder shared query count holder
     */
    public static void assertUpdateCount(int expectedCount, SingleQueryCountHolder queryCountHolder) {
        StatementType.UPDATE.validate(expectedCount, grandTotal(queryCountHolder));
    }

    /**
     * Assert delete statement count
     *
     * @param expectedCount expected delete statement count
     */
    public static void assertDeleteCount(int expectedCount) {
        StatementType.DELETE.validate(expectedCount);
    }

    /**
     * Assert delete statement count against a shared {@link SingleQueryCountHolder}.
     *
     * @param expectedCount    expected delete statement count
     * @param queryCountHolder shared query count holder
     */
    public static void assertDeleteCount(int expectedCount, SingleQueryCountHolder queryCountHolder) {
        StatementType.DELETE.validate(expectedCount, grandTotal(queryCountHolder));
    }

    /**
     * Assert the total statement count
     *
     * @param expectedCount expected total statement count
     */
    public static void assertTotalCount(int expectedCount) {
        StatementType.TOTAL.validate(expectedCount);
    }

    /**
     * Assert the total statement count against a shared {@link SingleQueryCountHolder}.
     *
     * @param expectedCount    expected total statement count
     * @param queryCountHolder shared query count holder
     */
    public static void assertTotalCount(int expectedCount, SingleQueryCountHolder queryCountHolder) {
        StatementType.TOTAL.validate(expectedCount, grandTotal(queryCountHolder));
    }

    private static SingleQueryCountHolder requireHolder(SingleQueryCountHolder queryCountHolder) {
        return Objects.requireNonNull(queryCountHolder, "SingleQueryCountHolder must not be null");
    }

    private static QueryCount grandTotal(SingleQueryCountHolder queryCountHolder) {
        QueryCount total = new QueryCount();
        for (QueryCount queryCount : requireHolder(queryCountHolder).getQueryCountMap().values()) {
            total.setSelect(total.getSelect() + queryCount.getSelect());
            total.setInsert(total.getInsert() + queryCount.getInsert());
            total.setUpdate(total.getUpdate() + queryCount.getUpdate());
            total.setDelete(total.getDelete() + queryCount.getDelete());
            total.setTotal(total.getTotal() + queryCount.getTotal());
        }
        return total;
    }
}
