package com.dlm.points.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dlm.points.entity.DriverPointsBalance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DriverPointsBalanceMapper extends BaseMapper<DriverPointsBalance> {

    /**
     * 使用悲观锁查询司机当前可消费积分余额。
     *
     * @param driverId 司机 ID
     * @return 已锁定的可消费余额列表
     */
    @Select("SELECT * FROM dlm_driver_points_balance " +
            "WHERE driver_id = #{driverId} " +
            "AND del_flag = 0 " +
            "AND status = 1 " +
            "AND remain_points > 0 " +
            "AND (expire_time IS NULL OR expire_time > NOW()) " +
            "ORDER BY CASE WHEN expire_time IS NULL THEN 1 ELSE 0 END ASC, expire_time ASC, id ASC " +
            "FOR UPDATE")
    List<DriverPointsBalance> selectConsumableBalancesForUpdate(@Param("driverId") Long driverId);

    /**
     * 使用悲观锁查询当前应过期的积分余额。
     *
     * @return 已锁定的过期余额列表
     */
    @Select("SELECT * FROM dlm_driver_points_balance " +
            "WHERE del_flag = 0 " +
            "AND status = 1 " +
            "AND expire_time IS NOT NULL " +
            "AND expire_time <= NOW() " +
            "AND remain_points > 0 " +
            "ORDER BY id ASC " +
            "FOR UPDATE SKIP LOCKED")
    List<DriverPointsBalance> selectExpiredBalancesForUpdate();
}
