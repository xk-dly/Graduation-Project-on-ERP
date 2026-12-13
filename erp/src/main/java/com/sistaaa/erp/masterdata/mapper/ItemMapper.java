package com.sistaaa.erp.masterdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sistaaa.erp.masterdata.entity.Item;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ItemMapper extends BaseMapper<Item> {

    @Select("SELECT * FROM items WHERE item_code = #{itemCode} LIMIT 1")
    Item selectByCodeIncludeDeleted(@Param("itemCode") String itemCode);

    @Update("UPDATE items SET is_deleted = 0 WHERE id = #{id}")
    int reviveById(@Param("id") Long id);
}
