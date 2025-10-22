package io.hhplus.tdd.controller;

import io.hhplus.tdd.point.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PointController.class)
@DisplayName("point관련된 Test controller")
public class PointControllerTest {

    //테스트용 라이브러리로 HTTP 요청을 작성하고 컨트롤러의 응답을 검증
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PointService pointService;


    @Test
    @DisplayName("potin 조회 테스트")
    void getUserPoint() throws Exception{
        
        //L을 붙이면 해당 파라미터를 Long으로 이해함
        when(pointService.getUserPoint(3651L)).thenReturn(new UserPoint(3651L,4000L,System.currentTimeMillis()));
        //해당 ID로 요청 했을 시, 응답이 있는 지 확인 필요
        mockMvc.perform(
                MockMvcRequestBuilders.get("/point/{id}",3651)) //호출하는 부분
                .andExpect(status().isOk()) // 응답 확인 -> 200이면 성공
                .andExpect(jsonPath("$.id").value(3651)) // 반환된 ID가 3651이면 성공
                .andExpect(jsonPath("$.point").value(4000));// 반환된 point가 4000 이면 성공

        verify(pointService, times(1)).getUserPoint(3651L);
    }


    @Test
    @DisplayName("point 이력 조회 테스트")
    void getPointHisByUserID() throws Exception{

        //AI를 참고해서 해당 Data 형성
        List<PointHistory> pointHisList = new ArrayList<>();
        pointHisList.add(new PointHistory(001L, 3651L, 1000L, TransactionType.CHARGE, System.currentTimeMillis()));
        pointHisList.add(new PointHistory(002L, 3651L, 5000L, TransactionType.CHARGE, System.currentTimeMillis()));
        pointHisList.add(new PointHistory(003L, 3651L, 2000L, TransactionType.USE, System.currentTimeMillis()));
        when(pointService.getUserPointHis(3651L)).thenReturn(pointHisList);
        
        
        mockMvc.perform(
                MockMvcRequestBuilders.get("/point/{id}/histories",3651))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(3651)) //0번째의 데이터 확인
                .andExpect(jsonPath("$[0].amount").value(1000))
                .andExpect(jsonPath("$[0].type").value(TransactionType.CHARGE.toString()));
        //Type을 string으로 변환해야지만 일치하다고 인식하네..? 왜지....?

        //AI 참고
        //메소드가 정말 호출이 되었는 지 체크
        verify(pointService,times(1)).getUserPointHis(3651L);
    }

    @Test
    @DisplayName("point 충전하는 로직 테스트")
    void chargePoint() throws Exception{

        when(pointService.chargePoint(3651L,5000L)).thenReturn(new UserPoint(3651L,9000L,System.currentTimeMillis()));

        mockMvc.perform(
                MockMvcRequestBuilders.patch("/point/{id}/charge",3651)
                                      .contentType(MediaType.APPLICATION_JSON) //Json형태로 넘긴다
                                      .content(String.valueOf(5000L))) //충전금액 파라미터
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3651))
                .andExpect(jsonPath("$.point").value(9000));

        verify(pointService,times(1)).chargePoint(3651L,5000L);
    }

    @Test
    @DisplayName("포인트 사용 테스트")
    void usePoint() throws Exception{

        when(pointService.usePoint(3651L,2000L)).thenReturn(new UserPoint(3651L,7000L,System.currentTimeMillis()));

        mockMvc.perform(MockMvcRequestBuilders.patch("/point/{id}/use",3651)
                                                        .contentType(MediaType.APPLICATION_JSON)
                                                        .content(String.valueOf(2000L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3651))
                .andExpect(jsonPath("$.point").value(7000));

        verify(pointService,times(1)).usePoint(3651L,2000L);
    }


}
