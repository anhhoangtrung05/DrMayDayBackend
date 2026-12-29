package com.example.drmayday.features.topology;

import com.example.drmayday.common.exception.AppException;
import com.example.drmayday.common.exception.ErrorCode;
import com.example.drmayday.features.topology.dto.CreateBranchRequest;
import com.example.drmayday.features.topology.dto.UpdateBranchRequest;
import com.example.drmayday.features.topology.service.BranchService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Concurrent requests must not give two branches the same name. These tests commit, because the lock only matters
 * across real transactions; they run on a localhost database only and remove their rows.
 */
@SpringBootTest
class BranchNameRaceIntegrationTest {

    private static final int REQUESTS = 6;

    @Autowired private BranchService branchService;
    @Autowired private JdbcTemplate jdbc;
    @Value("${spring.datasource.url}") private String datasourceUrl;

    private final ExecutorService pool = Executors.newFixedThreadPool(REQUESTS);
    private final String prefix = "Race " + UUID.randomUUID().toString().substring(0, 8);

    @BeforeEach
    void onlyLocalDatabase() {
        Assumptions.assumeTrue(datasourceUrl.contains("//localhost") || datasourceUrl.contains("//127.0.0.1"));
    }

    @AfterEach
    void cleanUp() throws InterruptedException {
        pool.shutdownNow();
        pool.awaitTermination(10, TimeUnit.SECONDS);
        jdbc.update("DELETE FROM chinhanh WHERE starts_with(ten_chi_nhanh, ?)", prefix);
    }

    @Test
    @DisplayName("[Unhappy Path] Nhiều request tạo cùng tên cùng lúc: chỉ một request thành công")
    void createBranch_concurrentSameName_createsOne() throws Exception {
        for (int round = 0; round < 5; round++) {
            String name = prefix + " tạo " + round;
            assertEquals(1, successes(i -> branchService.createBranch(create(name))));
            assertEquals(1, count(name));
        }
    }

    @Test
    @DisplayName("[Unhappy Path] Nhiều chi nhánh đổi sang cùng tên cùng lúc: chỉ một request thành công")
    void updateBranch_concurrentSameName_renamesOne() throws Exception {
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < REQUESTS; i++) {
            ids.add(branchService.createBranch(create(prefix + " cũ " + i)).getBranchId());
        }
        String name = prefix + " mới";
        assertEquals(1, successes(i -> {
            UpdateBranchRequest request = new UpdateBranchRequest();
            request.setBranchName(name);
            branchService.updateBranch(ids.get(i), request);
        }));
        assertEquals(1, count(name));
    }

    private interface Action {
        void run(int index);
    }

    /** Starts all requests together; every one that does not succeed must be a name conflict. */
    private int successes(Action action) throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        for (int i = 0; i < REQUESTS; i++) {
            int index = i;
            results.add(pool.submit(() -> {
                start.await();
                try {
                    action.run(index);
                    return true;
                } catch (AppException exception) {
                    assertEquals(ErrorCode.BRANCH_NAME_ALREADY_EXISTS, exception.getErrorCode());
                    return false;
                }
            }));
        }
        start.countDown();
        int succeeded = 0;
        for (Future<Boolean> result : results) {
            succeeded += result.get(30, TimeUnit.SECONDS) ? 1 : 0;
        }
        return succeeded;
    }

    private int count(String name) {
        return jdbc.queryForObject("SELECT count(*) FROM chinhanh WHERE ten_chi_nhanh = ?", Integer.class, name);
    }

    private static CreateBranchRequest create(String name) {
        CreateBranchRequest request = new CreateBranchRequest();
        request.setBranchName(name);
        request.setAddress("Hà Nội");
        return request;
    }
}
