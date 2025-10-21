package io.hhplus.tdd.point;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface PointService {

    UserPoint getUserPoint(long userId);

    List<PointHistory> getUserPointHis(long id);

    UserPoint chargePoint(long id, long amount);

    UserPoint usePoint(long id, long amount);
}
