package com.dlm.points.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dlm.points.entity.DriverPointsAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 积分账户 Mapper。
 */
@Mapper
public interface DriverPointsAccountMapper extends BaseMapper<DriverPointsAccount> {

    /**
     * 按司机 ID 查询积分账户。
     *
     * @param driverId 司机 ID
     * @return 积分账户
     */
    @Select("SELECT * FROM dlm_driver_points_account WHERE driver_id = #{driverId} AND del_flag = 0 LIMIT 1")
    DriverPointsAccount selectByDriverId(@Param("driverId") Long driverId);

    /**
     * 原子增加司机总积分。
     *
     * @param driverId 司机 ID
     * @param points 增加积分
     * @param changeTimestamp 变更时间戳
     * @return 受影响行数
     */
    @Update("UPDATE dlm_driver_points_account " +
            "SET total_points = total_points + #{points}, " +
            "last_change_time = NOW(), " +
            "last_change_timestamp = #{changeTimestamp}, " +
            "update_time = NOW() " +
            "WHERE driver_id = #{driverId} AND del_flag = 0")
    int addPoints(@Param("driverId") Long driverId,
                  @Param("points") Integer points,
                  @Param("changeTimestamp") Long changeTimestamp);

    /**
     * 原子冻结司机可用积分。
     *
     * @param driverId 司机 ID
     * @param points 冻结积分
     * @param changeTimestamp 变更时间戳
     * @return 受影响行数
     */
    @Update("UPDATE dlm_driver_points_account " +
            "SET freeze_points = freeze_points + #{points}, " +
            "last_change_time = NOW(), " +
            "last_change_timestamp = #{changeTimestamp}, " +
            "update_time = NOW() " +
            "WHERE driver_id = #{driverId} " +
            "AND del_flag = 0 " +
            "AND (total_points - freeze_points) >= #{points}")
    int freezeAvailablePoints(@Param("driverId") Long driverId,
                              @Param("points") Integer points,
                              @Param("changeTimestamp") Long changeTimestamp);

    /**
     * 原子释放冻结积分。
     *
     * @param driverId 司机 ID
     * @param points 释放积分
     * @param changeTimestamp 变更时间戳
     * @return 受影响行数
     */
    @Update("UPDATE dlm_driver_points_account " +
            "SET freeze_points = freeze_points - #{points}, " +
            "last_change_time = NOW(), " +
            "last_change_timestamp = #{changeTimestamp}, " +
            "update_time = NOW() " +
            "WHERE driver_id = #{driverId} " +
            "AND del_flag = 0 " +
            "AND freeze_points >= #{points}")
    int releaseFreezePoints(@Param("driverId") Long driverId,
                            @Param("points") Integer points,
                            @Param("changeTimestamp") Long changeTimestamp);

    /**
     * 从冻结积分中确认扣减。
     *
     * @param driverId 司机 ID
     * @param points 确认扣减积分
     * @param changeTimestamp 变更时间戳
     * @return 受影响行数
     */
    @Update("UPDATE dlm_driver_points_account " +
            "SET total_points = total_points - #{points}, " +
            "freeze_points = freeze_points - #{points}, " +
            "last_change_time = NOW(), " +
            "last_change_timestamp = #{changeTimestamp}, " +
            "update_time = NOW() " +
            "WHERE driver_id = #{driverId} " +
            "AND del_flag = 0 " +
            "AND freeze_points >= #{points} " +
            "AND total_points >= #{points}")
    int confirmFrozenPoints(@Param("driverId") Long driverId,
                            @Param("points") Integer points,
                            @Param("changeTimestamp") Long changeTimestamp);

    /**
     * 原子扣减司机可用积分。
     *
     * @param driverId 司机 ID
     * @param points 扣减积分
     * @param changeTimestamp 变更时间戳
     * @return 受影响行数
     */
    @Update("UPDATE dlm_driver_points_account " +
            "SET total_points = total_points - #{points}, " +
            "last_change_time = NOW(), " +
            "last_change_timestamp = #{changeTimestamp}, " +
            "update_time = NOW() " +
            "WHERE driver_id = #{driverId} " +
            "AND del_flag = 0 " +
            "AND (total_points - freeze_points) >= #{points}")
    int deductAvailablePoints(@Param("driverId") Long driverId,
                              @Param("points") Integer points,
                              @Param("changeTimestamp") Long changeTimestamp);
}
