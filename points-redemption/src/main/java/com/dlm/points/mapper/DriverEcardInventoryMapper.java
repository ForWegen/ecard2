package com.dlm.points.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dlm.points.entity.DriverEcardInventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface DriverEcardInventoryMapper extends BaseMapper<DriverEcardInventory> {

    /**
     * 使用悲观锁查询可分配电子卡。
     *
     * @param ecardType 电子卡类型
     * @param amount 面值
     * @param limit 查询数量
     * @return 被锁定的电子卡列表
     */
    @Select({
            "<script>",
            "SELECT * FROM dlm_driver_ecard_inventory",
            "WHERE status = 1",
            "AND del_flag = 0",
            "<if test='ecardType != null'>",
            "AND type = #{ecardType}",
            "</if>",
            "<if test='amount != null'>",
            "AND amount = #{amount}",
            "</if>",
            "ORDER BY id ASC",
            "LIMIT #{limit}",
            "FOR UPDATE SKIP LOCKED",
            "</script>"
    })
    List<DriverEcardInventory> selectAvailableCardsForUpdate(@Param("ecardType") Integer ecardType,
                                                             @Param("amount") BigDecimal amount,
                                                             @Param("limit") Integer limit);
}
