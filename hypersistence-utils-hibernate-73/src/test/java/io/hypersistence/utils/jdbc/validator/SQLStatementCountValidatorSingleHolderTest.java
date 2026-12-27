package io.hypersistence.utils.jdbc.validator;

import net.ttddyy.dsproxy.QueryCount;
import net.ttddyy.dsproxy.listener.SingleQueryCountHolder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SQLStatementCountValidatorSingleHolderTest {

    @Test
    public void testAggregatesCountsAcrossThreadsAndDataSources() throws InterruptedException {
        SingleQueryCountHolder holder = new SingleQueryCountHolder();
        holder.setPopulateQueryCountHolder(false);

        Thread worker1 = new Thread(() -> {
            QueryCount ds1 = holder.getOrCreateQueryCount("ds1");
            ds1.setSelect(2);
            ds1.setInsert(1);
            ds1.setTotal(3);
        });
        Thread worker2 = new Thread(() -> {
            QueryCount ds2 = holder.getOrCreateQueryCount("ds2");
            ds2.setSelect(1);
            ds2.setUpdate(3);
            ds2.setDelete(1);
            ds2.setTotal(5);
        });

        worker1.start();
        worker2.start();
        worker1.join();
        worker2.join();

        SQLStatementCountValidator.assertSelectCount(3, holder);
        SQLStatementCountValidator.assertInsertCount(1, holder);
        SQLStatementCountValidator.assertUpdateCount(3, holder);
        SQLStatementCountValidator.assertDeleteCount(1, holder);
        SQLStatementCountValidator.assertTotalCount(8, holder);

        SQLStatementCountValidator.reset(holder);
        SQLStatementCountValidator.assertTotalCount(0, holder);
    }

    @Test
    public void testMismatchThrowsWithExpectedAndRecordedCounts() {
        SingleQueryCountHolder holder = new SingleQueryCountHolder();
        holder.setPopulateQueryCountHolder(false);
        holder.getOrCreateQueryCount("ds").setSelect(2);

        try {
            SQLStatementCountValidator.assertSelectCount(1, holder);
            throw new AssertionError("Expected SQLStatementCountMismatchException");
        } catch (SQLStatementCountMismatchException expected) {
            assertEquals(1L, expected.getExpected());
            assertEquals(2L, expected.getRecorded());
        }
    }

    @Test(expected = NullPointerException.class)
    public void testNullHolderIsRejected() {
        SQLStatementCountValidator.assertSelectCount(0, null);
    }
}
