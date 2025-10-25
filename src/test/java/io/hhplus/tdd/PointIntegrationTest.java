package io.hhplus.tdd;

import io.hhplus.tdd.point.PointController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("point 통합 테스트 작성")
/**
 *  통합테스트는 controller부터해서 service data까지 확인해야함
 */
public class PointIntegrationTest {

    private static final Logger log = LoggerFactory.getLogger(PointIntegrationTest.class);
    @Autowired
    MockMvc mockMvc;

    @BeforeEach
    void seed() throws Exception {
        //초기 잔액은 1600
        mockMvc.perform(MockMvcRequestBuilders.patch("/point/{id}/charge", 3651)
                .contentType(MediaType.APPLICATION_JSON)
                .content(String.valueOf(1000L)))
                .andExpect(status().isOk());

        mockMvc.perform(MockMvcRequestBuilders.patch("/point/{id}/charge", 3651)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.valueOf(600L)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("사용자 포인트 값 테스트")
    void getUserPoint() throws Exception {
        mockMvc.perform(
                MockMvcRequestBuilders.get("/point/{id}",3651))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3651))
                .andExpect(jsonPath("$.point").value(0));
    }

    @Test
    @DisplayName("포인트 충전하는 테스트")
    void chargePoint() throws Exception {
        mockMvc.perform(
                MockMvcRequestBuilders.patch("/point/{id}/charge",3651)
                                        .contentType(MediaType.APPLICATION_JSON) //Json형태로 넘긴다
                                        .content(String.valueOf(1200L)))//충전금액 파라미터
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.id").value(3651))
                        .andExpect(jsonPath("$.point").value(1200))
                         ;

    }

    @Test
    @DisplayName("포인트 이력 가져오는 태스트")
    void getPointHis() throws Exception {
        mockMvc.perform(
                MockMvcRequestBuilders.get("/point/{id}/histories",3651))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(3651))
                .andExpect(jsonPath("$[0].amount").value(1000))
                .andExpect(jsonPath("$[1].amount").value(600));
    }

    @Test
    @DisplayName("포인트 사용하는 테스트")
    void usePoint() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.patch("/point/{id}/use",3651)
                                            .contentType(MediaType.APPLICATION_JSON)
                                            .content(String.valueOf(500L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3651))
                .andExpect(jsonPath("$.point").value(1100));

    }

    @Test
    @DisplayName("동시성 테스트 -> 누적")
    void concurrentCharge() throws Exception {
        final int threads = 2; //thread 테스트는 2번 진행
        final long perAmount = 500L;
        final long expectedIncrease = threads * perAmount; // 1000

        ExecutorService pool = Executors.newFixedThreadPool(threads);//threas 개수 만큼 pool 잡기
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done  = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                ready.countDown();
                try {

                    start.await();
                    mockMvc.perform(MockMvcRequestBuilders.patch("/point/{id}/charge", 3651)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(String.valueOf(perAmount)))
                               .andExpect(status().isOk());

                } catch (Exception e) {
                    log.error(e.getMessage(), e);
                } finally {
                    done.countDown();
                }
            });
        }

        ready.await(3, TimeUnit.SECONDS); // 전 thread 준비 (최대 3초)
        start.countDown(); //thread 실행
        done.await(20, TimeUnit.SECONDS);
        pool.shutdown();

        // seed(1600) + 동시 충전(1000) = 2600 기대
        long point = 1600+ expectedIncrease;
        mockMvc.perform(MockMvcRequestBuilders.get("/point/{id}", 3651))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3651))
                .andExpect(jsonPath("$.point").value(point));
    }
}
