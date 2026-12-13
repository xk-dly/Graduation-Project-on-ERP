package com.sistaaa.erp.finance.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface SalesRefMapper {

    @Select("SELECT id, order_no AS orderNo, customer_id AS customerId, total_amount AS totalAmount, status "
            + "FROM sales_orders ORDER BY id DESC")
    List<Map<String, Object>> salesOrders();

    @Select("SELECT id, customer_code AS customerCode, customer_name AS customerName "
            + "FROM customers WHERE is_deleted = 0 ORDER BY id")
    List<Map<String, Object>> customers();

    @Select("SELECT id, order_no AS orderNo, customer_id AS customerId, total_amount AS totalAmount, status "
            + "FROM sales_orders WHERE id = #{id}")
    Map<String, Object> salesOrder(@Param("id") Long id);
}
