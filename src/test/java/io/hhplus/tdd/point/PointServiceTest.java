package io.hhplus.tdd.point;

import io.hhplus.tdd.ErrorCode;
import io.hhplus.tdd.PointException;
import io.hhplus.tdd.database.PointHistoryTable;
import io.hhplus.tdd.database.UserPointTable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PointServiceTest {

    @InjectMocks
    private PointService pointService;

    @Mock
    private UserPointTable userPointTable;

    @Mock
    private PointHistoryTable pointHistoryTable;

    @Test
    void 포인트조회_성공() {
        long userId = 1L;
        UserPoint userPoint = UserPoint.empty(userId);
        when(userPointTable.selectById(userId)).thenReturn(userPoint);

        UserPoint result = pointService.getUserPoint(userId);

        assertEquals(userPoint, result);
        verify(userPointTable, times(1)).selectById(userId);
    }

    @Test
    void 포인트조회_실패_없는유저() {
        //given
        long userId = 999L;
        when(userPointTable.selectById(userId)).thenReturn(null);

        //when
        PointException exception = assertThrows(PointException.class,
                () -> pointService.getUserPoint(userId));

        //then
        assertEquals(ErrorCode.USER_NOT_FOUND, exception.getErrorCode());
        assertEquals(ErrorCode.USER_NOT_FOUND.getMessage(), exception.getMessage());
        verify(userPointTable, times(1)).selectById(userId);
        verifyNoMoreInteractions(userPointTable, pointHistoryTable);
    }

    @Test
    void 내역조회_성공() {
        long userId = 1L;
        when(userPointTable.selectById(userId)).thenReturn(UserPoint.empty(userId));

        PointHistory pointHistory = new PointHistory(1L, userId, 100L, TransactionType.CHARGE, System.currentTimeMillis());
        when(pointHistoryTable.selectAllByUserId(userId)).thenReturn(List.of(pointHistory));

        List<PointHistory> result = pointService.getUserPointHistories(userId);

        assertEquals(Collections.singletonList(pointHistory), result);
        verify(userPointTable, times(1)).selectById(userId);
        verify(pointHistoryTable, times(1)).selectAllByUserId(userId);
        verifyNoMoreInteractions(userPointTable, pointHistoryTable);
    }

    @Test
    void 내역조회_실패_없는유저() {
        long userId = 999L;
        when(userPointTable.selectById(userId)).thenReturn(null);

        PointException ex = assertThrows(PointException.class,
                () -> pointService.getUserPointHistories(userId));

        assertEquals(ErrorCode.USER_NOT_FOUND, ex.getErrorCode());
        assertEquals(ErrorCode.USER_NOT_FOUND.getMessage(), ex.getMessage());
        verify(userPointTable, times(1)).selectById(userId);
        verifyNoMoreInteractions(userPointTable);
    }

    @Test
    void 포인트충전_성공() {
        long userId = 1L;
        long amount = 10000L;
        when(userPointTable.selectById(userId)).thenReturn(UserPoint.empty(userId));
        when(userPointTable.insertOrUpdate(userId, amount)).thenReturn(new UserPoint(userId, amount, System.currentTimeMillis()));

        UserPoint result = pointService.chargeUserPoint(userId, amount);

        assertEquals(userId, result.id());
        assertEquals(amount, result.point());
        verify(userPointTable, times(1)).insertOrUpdate(userId, amount);
        verify(pointHistoryTable, times(1)).insert(eq(userId), eq(amount), eq(TransactionType.CHARGE), anyLong());
        verifyNoMoreInteractions(userPointTable, pointHistoryTable);
    }

    @Test
    void 포인트충전_누적반영() {
        long userId = 1L;
        long amount = 10000L;
        long addAmount = 50000L;
        long sumAmount = amount + addAmount;
        when(userPointTable.selectById(userId)).thenReturn(new UserPoint(userId, amount, System.currentTimeMillis()));
        when(userPointTable.insertOrUpdate(userId, sumAmount)).thenReturn(new UserPoint(userId, sumAmount, System.currentTimeMillis()));

        UserPoint result = pointService.chargeUserPoint(userId, addAmount);

        assertEquals(userId, result.id());
        assertEquals(sumAmount, result.point());
        verify(userPointTable, times(1)).insertOrUpdate(userId, sumAmount);
        verify(pointHistoryTable, times(1)).insert(eq(userId), eq(addAmount), eq(TransactionType.CHARGE), anyLong());
        verifyNoMoreInteractions(userPointTable, pointHistoryTable);
    }

    @Test
    void 포인트충전_실패_없는유저() {
        long userId = 999L;
        long amount = 10000L;
        when(userPointTable.selectById(userId)).thenReturn(null);

        PointException ex = assertThrows(PointException.class,
                () -> pointService.chargeUserPoint(userId, amount));

        assertEquals(ErrorCode.USER_NOT_FOUND, ex.getErrorCode());
        assertEquals(ErrorCode.USER_NOT_FOUND.getMessage(), ex.getMessage());
        verify(userPointTable, times(1)).selectById(userId);
        verifyNoMoreInteractions(userPointTable, pointHistoryTable);
    }

    @Test
    void 포인트충전_실패_충전금액오류() {
        long userId = 1L;
        long amount = -10000L;
        when(userPointTable.selectById(userId)).thenReturn(new UserPoint(userId, 0L, System.currentTimeMillis()));

        PointException ex = assertThrows(PointException.class,
                () -> pointService.chargeUserPoint(userId, amount));

        assertEquals(ErrorCode.INVALID_AMOUNT, ex.getErrorCode());
        assertEquals(ErrorCode.INVALID_AMOUNT.getMessage(), ex.getMessage());
        verifyNoMoreInteractions(userPointTable, pointHistoryTable);
    }

    @Test
    void 포인트사용_성공() {
        long userId = 1L;
        long amount = 20000L;
        long useAmount = 10000L;
        when(userPointTable.selectById(userId)).thenReturn(new UserPoint(userId, amount, System.currentTimeMillis()));
        when(userPointTable.insertOrUpdate(userId, amount - useAmount)).thenReturn(new UserPoint(userId, amount - useAmount, System.currentTimeMillis()));

        UserPoint result = pointService.useUserPoint(userId, useAmount);

        assertEquals(userId, result.id());
        assertEquals(amount - useAmount, result.point());
        verify(userPointTable, times(1)).insertOrUpdate(userId, amount - useAmount);
        verify(pointHistoryTable, times(1)).insert(eq(userId), eq(useAmount), eq(TransactionType.USE), anyLong());
        verifyNoMoreInteractions(userPointTable, pointHistoryTable);
    }

    @Test
    void 포인트사용_실패_없는유저() {
        long userId = 999L;
        long useAmount = 10000L;
        when(userPointTable.selectById(userId)).thenReturn(null);

        PointException ex = assertThrows(PointException.class,
                () -> pointService.useUserPoint(userId, useAmount));

        assertEquals(ErrorCode.USER_NOT_FOUND, ex.getErrorCode());
        assertEquals(ErrorCode.USER_NOT_FOUND.getMessage(), ex.getMessage());
        verify(userPointTable, times(1)).selectById(userId);
        verifyNoMoreInteractions(userPointTable, pointHistoryTable);
    }

    @Test
    void 포인트사용_실패_유효하지않은금액() {
        long userId = 1L;
        long amount = 20000L;
        long useAmount = -10000L;
        when(userPointTable.selectById(userId)).thenReturn(new UserPoint(userId, amount, System.currentTimeMillis()));

        PointException ex = assertThrows(PointException.class,
                () -> pointService.useUserPoint(userId, useAmount));

        assertEquals(ErrorCode.INVALID_AMOUNT, ex.getErrorCode());
        assertEquals(ErrorCode.INVALID_AMOUNT.getMessage(), ex.getMessage());
        verify(userPointTable, times(1)).selectById(userId);
        verifyNoMoreInteractions(userPointTable, pointHistoryTable);
    }

    @Test
    void 포인트사용_실패_사용가능금액없음() {
        long userId = 1L;
        long amount = 0L;
        long useAmount = 10000L;
        when(userPointTable.selectById(userId)).thenReturn(new UserPoint(userId, amount, System.currentTimeMillis()));

        PointException ex = assertThrows(PointException.class,
                () -> pointService.useUserPoint(userId, useAmount));

        assertEquals(ErrorCode.INSUFFICIENT_POINT, ex.getErrorCode());
        assertEquals(ErrorCode.INSUFFICIENT_POINT.getMessage(), ex.getMessage());
        verify(userPointTable, times(1)).selectById(userId);
        verifyNoMoreInteractions(userPointTable, pointHistoryTable);
    }
}