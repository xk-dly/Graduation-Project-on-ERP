package com.sistaaa.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sistaaa.erp.entity.Bom;
import com.sistaaa.erp.vo.BomItemsVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * BOM 表（父件与子件的关系） Mapper 接口
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Mapper
public interface BomMapper extends BaseMapper<Bom> {

    // 直接把你的 SQL 放这里！！！
    @Select("""
            SELECT
              b.bom_id AS bomId,
              b.parent_item_id AS parentItemId,
              b.child_item_id AS childItemId,
              b.pe_id AS peId,
              p.item_name AS productName,
              p.item_code AS productCode,
              p.class AS productClass,
              p.specification AS productSpecification,
              c.item_name AS materialName,
              c.item_code AS materialCode,
              c.class AS materialClass,
              c.specification AS materialSpecification,
              b.quantity AS quantity,
              c.unit AS quantityUnit,
              b.output AS output,
              p.unit AS outputUnit,
              pe.equipment_name as equipmentName,
              b.version AS version,
              b.is_active AS isActive
            FROM bom b
            -- 左连接：父项（成品）
            LEFT JOIN items p
              ON b.parent_item_id = p.item_id
            -- 左连接：子项（材料）
            LEFT JOIN items c
              ON b.child_item_id = c.item_id
            -- 连接 工艺制程
            LEFT JOIN production_equipment pe
              ON b.pe_id = pe.equipment_id
            -- 排序
            ORDER BY b.parent_item_id, b.bom_id;
            """)
    List<BomItemsVo> selectBomDetail();
}
