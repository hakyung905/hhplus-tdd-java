package io.hhplus.tdd.point;

import io.hhplus.tdd.ErrorCode;
import io.hhplus.tdd.PointException;
import io.hhplus.tdd.database.PointHistoryTable;
import io.hhplus.tdd.database.UserPointTable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PointService {

    private final UserPointTable userPointTable;
    private final PointHistoryTable pointHistoryTable;

    //유저 포인트 조회
    public UserPoint getUserPoint(Long userId){
        UserPoint userPoint = userPointTable.selectById(userId);
        if(userPoint == null){
            throw new PointException(ErrorCode.USER_NOT_FOUND);
        }
        return userPoint;
    }

    //유저 포인트 내역 조회
    public List<PointHistory> getUserPointHistories(Long userId){
        //사용자 존재 유무 확인
        getUserPoint(userId);

        //포인트 내역 조회
        List<PointHistory> pointHistories = pointHistoryTable.selectAllByUserId(userId);
        return pointHistories;
    }

    //유저 포인트 충전
    public UserPoint chargeUserPoint(Long id, Long amount){
        //사용자 존재 유무 확인
        UserPoint userPoint = getUserPoint(id);

        //충전 금액이 유효한지 확인
        if(amount <= 0){
            throw new PointException(ErrorCode.INVALID_AMOUNT);
        }

        //포인트 충전
        long myPoint= userPoint.point() + amount;
        userPoint = userPointTable.insertOrUpdate(id, myPoint);
        pointHistoryTable.insert(id, amount, TransactionType.CHARGE, System.currentTimeMillis());

        return userPoint;
    }

    //유저 포인트 사용
    public UserPoint useUserPoint(Long id, Long amount){
        //사용자 존재 유무 확인
        UserPoint userPoint = getUserPoint(id);

        //사용 금액이 유효한지 확인
        if(amount <= 0){
            throw new PointException(ErrorCode.INVALID_AMOUNT);
        }

        //사용 가능한 금액이 있는지 확인
        long myPoint = userPoint.point() - amount;
        if(myPoint <= 0) {
            throw new PointException(ErrorCode.INSUFFICIENT_POINT);
        }

        //포인트 사용
        userPoint = userPointTable.insertOrUpdate(id, myPoint);
        pointHistoryTable.insert(id, amount, TransactionType.USE, System.currentTimeMillis());

        return userPoint;
    }
}
