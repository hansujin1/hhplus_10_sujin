package io.hhplus.tdd.point;

import io.hhplus.tdd.database.PointHistoryTable;
import io.hhplus.tdd.database.UserPointTable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class PointServiceImpl implements PointService {

    private final UserPointTable userPointTable;

    private final PointHistoryTable pointHistoryTable;

    public PointServiceImpl(UserPointTable userPointTable, PointHistoryTable pointHistoryTable) {
        this.userPointTable = userPointTable;
        this.pointHistoryTable = pointHistoryTable;
    }

    /**
     * ID기반으로 현재 point 가져오기
     * @param userId
     * @return
     */
    @Override
    public UserPoint getUserPoint(long userId) {
        try{
            return userPointTable.selectById(userId);
        }catch (Exception e){
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * ID기반 포인트 목록 가져오기
     * @param userId
     * @return
     */
    @Override
    public List<PointHistory>  getUserPointHis(long userId) {
        return pointHistoryTable.selectAllByUserId(userId);
    }

    /**
     * 포인트 충전하는 로직
     * @param userId
     * @param amount
     * @return
     */
    @Override
    public UserPoint chargePoint(long userId, long amount) {
        try{

            // point Table에 데이터 넣기
            UserPoint userPoint = userPointTable.insertOrUpdate(userId,amount);

            //이력 테이블에 데이터 넣기
            PointHistory pointHistory = pointHistoryTable.insert(userId,amount,TransactionType.CHARGE,System.currentTimeMillis());

            return userPoint;

        }catch (Exception e){
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * 포인트 사용하는 로직
     * @param userId
     * @param amount
     * @return
     */
    @Override
    public UserPoint usePoint(long userId, long amount) {
        try{
            UserPoint userPoint = userPointTable.insertOrUpdate(userId,amount);

            //이력 테이블에 데이터 넣기
            PointHistory pointHistory = pointHistoryTable.insert(userId,amount,TransactionType.USE,System.currentTimeMillis());

            return userPoint;
            
        }catch (Exception e){
            throw new RuntimeException(e.getMessage());
        }
    }

}
