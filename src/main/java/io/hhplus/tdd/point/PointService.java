package io.hhplus.tdd.point;

import io.hhplus.tdd.ErrorCode;
import io.hhplus.tdd.PointException;
import io.hhplus.tdd.database.UserPointTable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PointService {

    private final UserPointTable userPointTable;

    //유저 포인트 조회
    public UserPoint getUserPoint(Long userId){
        UserPoint userPoint = userPointTable.selectById(userId);
        if(userPoint == null){
            throw new PointException(ErrorCode.USER_NOT_FOUND);
        }
        return userPoint;
    }
}
