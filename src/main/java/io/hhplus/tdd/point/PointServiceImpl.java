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

    private static final long MIN_AMOUNT = 500L;              // 최소 충전
    private static final long MAX_CHARGE_AMOUNT = 100_000L;   // 1회 최대 충전 금액
    private static final long MAX_POINT_BALANCE = 300_000L; // 최대 포인트 잔고
    private static final long MAX_USE_AMOUNT = 100_000L;      // 1회 최대 사용 금액
    private static final long MIN_USE_AMOUNT = 500L;      // 1회 최소 사용 금액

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
            //정책
            //최소 충전가능한 금액 - 500
            //최대 충전가능한 금액 - 100,000
            //최대 보유가능한 금액 - 300,000
            
            //충전금액 validate 계산
            chargeValidateCheck(amount);
            
            //현재 잔고액 가져오기
            UserPoint currentPoint = userPointTable.selectById(userId);

            //최대 보유가능한 금액 확인
            long point = currentPoint.point() + amount;
            if(point > MAX_POINT_BALANCE){
                throw new IllegalArgumentException(String.format("최대 보유가능한 포인트는 %d원 입니다.", MAX_POINT_BALANCE));
            }

            // point Table에 데이터 넣기
            UserPoint userPoint = userPointTable.insertOrUpdate(userId,point);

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
            //사용 금액 validate
            useValidateCheck(amount);
            
            //현재 잔고 내에서 사용가능한지 확인필요
            //현재 잔고액 가져오기
            UserPoint currentPoint = userPointTable.selectById(userId);

            if(currentPoint.point() < amount){
                throw new IllegalArgumentException(
                        String.format("포인트가 부족합니다 현재 포인트 :  %d",currentPoint.point()));
            }

            //현재 액으로 수정
            long point = currentPoint.point() - amount;
            UserPoint userPoint = userPointTable.insertOrUpdate(userId,point);

            //이력 테이블에 데이터 넣기
            PointHistory pointHistory = pointHistoryTable.insert(userId,amount,TransactionType.USE,System.currentTimeMillis());

            return userPoint;
            
        }catch (Exception e){
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * 시용 시, 충전금액 validate
     * @param amount
     */
    private void useValidateCheck(long amount) {
        //최소 사용금액 check
        if(amount < MIN_USE_AMOUNT){
            throw new IllegalArgumentException(String.format("사용 금액은 최소 %d원 이상이어야 합니다", MIN_USE_AMOUNT));
        }

        //최대 사용 가능 금액 check
        if(amount > MAX_USE_AMOUNT ){
            throw new IllegalArgumentException(String.format("사용 금액은 최대 %d원 이상이어야 합니다", MAX_USE_AMOUNT));
        }
    }

    /**
     * 충전 시, 충전금액 validate
     * @param amount
     */
    private void chargeValidateCheck(long amount) {
        //최소금액 check
        if(amount < MIN_AMOUNT){
            throw new IllegalArgumentException(String.format("충전 금액은 최소 %d원 이상이어야 합니다", MIN_AMOUNT));
        }

        //최대 충건 가능 금액 check
        if(amount > MAX_CHARGE_AMOUNT ){
            throw new IllegalArgumentException(String.format("충전 금액은 최대 %d원 이상이어야 합니다", MAX_CHARGE_AMOUNT));
        }
    }

}
