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
}
