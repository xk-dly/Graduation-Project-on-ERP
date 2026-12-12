package com.sistaaa.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sistaaa.erp.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 实时库存表 Mapper 接口
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {

}
