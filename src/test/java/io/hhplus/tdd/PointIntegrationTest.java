package io.hhplus.tdd;

import io.hhplus.tdd.point.PointController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("point 통합 테스트 작성")
/**
 *  통합테스트는 controller부터해서 service data까지 확인해야함
 */
public class PointIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @BeforeEach
    void seed() throws Exception {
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
}
