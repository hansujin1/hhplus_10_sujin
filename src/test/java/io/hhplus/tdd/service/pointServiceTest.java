package io.hhplus.tdd.service;

import io.hhplus.tdd.database.PointHistoryTable;
import io.hhplus.tdd.database.UserPointTable;
import io.hhplus.tdd.point.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@WebMvcTest(MockitoExtension.class)
@DisplayName("Point관련 test service")
public class pointServiceTest {

    /*
    service단에서 필요한 테스트는??
    --> 정상적으로 데이터가 반환되는가??를 테스트를 해야한다?
     */

    @Mock
    private UserPointTable userPointTable;
    @Mock
    private PointHistoryTable pointHistoryTable;
    //InjectMocks은 interface에 못 사용함
    //구현체에 사용해야함
    @InjectMocks
    private PointServiceImpl pointService;
    
    @Test
    @DisplayName("point 정상 조회 테스트")
    void getPoint() throws Exception{
        //ID를 넣으면 해당 데이터가 반환된다
        //실제 호출
        //정상적으로 반환되었는 지 테스트
        UserPoint resultData = new UserPoint(1004L,1250L,System.currentTimeMillis());
        when(pointService.getUserPoint(1004L)).thenReturn(resultData);

        UserPoint userPoint = pointService.getUserPoint(1004L); // 호출하기

        //System.currentTimeMillis()으로 하게 되면 현재 time으로 찍혀서 다른 시간으로 인식해서 실패함
        assertThat(userPoint).isEqualTo(resultData);
    }

    @Test
    @DisplayName("point 이력 조회하기")
    void getPointHistory() throws Exception{

        List<PointHistory> resultData = new ArrayList<>();
        resultData.add(new PointHistory(001L, 1004L, 1000L, TransactionType.CHARGE, System.currentTimeMillis()));
        resultData.add(new PointHistory(002L, 1004L, 5000L, TransactionType.CHARGE, System.currentTimeMillis()));
        resultData.add(new PointHistory(003L, 1004L, 2000L, TransactionType.USE, System.currentTimeMillis()));

        when(pointService.getUserPointHis(1004L)).thenReturn(resultData);

        List<PointHistory> pointHistories = pointService.getUserPointHis(1004L);

        assertThat(pointHistories).size().isEqualTo(3);

        //입력한 모든 데이터 확인
        for (int i = 0; i < pointHistories.size(); i++) {

            PointHistory returnData = pointHistories.get(i);
            PointHistory expected = resultData.get(i);

            assertThat(returnData.id()).isEqualTo(expected.id());
            assertThat(returnData.userId()).isEqualTo(expected.userId());
            assertThat(returnData.amount()).isEqualTo(expected.amount());
            assertThat(returnData.type()).isEqualTo(expected.type()); //여기는 왜 toString을 안해도 되는 거지...????
        }

    }

    @Test
    @DisplayName("포인트 충전하기")
    void chargePoint() throws Exception{
        UserPoint resultData = new UserPoint(1004L,1750L,System.currentTimeMillis());
        PointHistory history = new PointHistory(004L, 1004L, 500L, TransactionType.CHARGE, System.currentTimeMillis());

        //DB에 각각 작업하는 거 필요
        when(userPointTable.insertOrUpdate(1004L, 500L)).thenReturn(resultData);
        when(pointHistoryTable.insert(1004L, 500L, TransactionType.CHARGE, System.currentTimeMillis())).thenReturn(history);


        UserPoint chargePoint = pointService.usePoint(1004L,500L);

        assertThat(chargePoint).isEqualTo(resultData);

    }

    @Test
    @DisplayName("포인트 사용하기")
    void usePoint() throws Exception{
        UserPoint resultData = new UserPoint(1004L,200L,System.currentTimeMillis());
        PointHistory history = new PointHistory(005L, 1004L, 200L, TransactionType.USE, System.currentTimeMillis());

        when(userPointTable.insertOrUpdate(1004L, 1550L)).thenReturn(resultData);
        when(pointHistoryTable.insert(1004L, 1550L, TransactionType.USE, System.currentTimeMillis())).thenReturn(history);

        UserPoint usePoint = pointService.usePoint(1004L,1550L);

        assertThat(usePoint).isEqualTo(resultData);

    }
}
