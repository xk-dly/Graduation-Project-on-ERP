package com.sistaaa.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sistaaa.erp.entity.SalesOrders;
import com.sistaaa.erp.vo.soiVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 销售订单表 Mapper 接口
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Mapper
public interface SalesOrdersMapper extends BaseMapper<SalesOrders> {

    @Select("""
            SELECT
                c.customer_id as customerId,
                c.customer_name as companyName,
                c.customer_code as customerCode,
                c.contact_person as customerName,
                c.phone as customerPhone,
                so.order_id as orderId,
                soi.so_item_id as orderItemId,
                so.order_no as orderNo,
                so.order_date as orderDate,
                so.expected_date as expectedDate,
                so.total_amount as totalAmount,
                emp.employee_id as salesEmployeeId,
                emp.name as salesEmployeeName,
                CASE so.status
                    WHEN 0 THEN '待确认'
                    WHEN 1 THEN '待发货'
                    WHEN 2 THEN '已发货'
                    WHEN 3 THEN '已完成'
                    WHEN 4 THEN '已取消'
                    ELSE '未知状态'
                    END AS orderStatus,
                so.remark as soRemark,
                i.item_id as productId,
                i.item_name as productName,
                soi.unit_price as unitPrice,
                soi.quantity as quantity,
                soi.amount as subtotalAmount,
                soi.shipped_quantity as shippedQuantity,
                soi.remark as remark
            FROM
                sales_orders so
                LEFT JOIN customers c ON so.customer_id = c.customer_id
                LEFT JOIN so_items soi ON so.order_id = soi.order_id
                LEFT JOIN employees emp ON so.operator_id = emp.employee_id
                LEFT JOIN items i ON soi.item_id = i.item_id
    """)
    List<soiVO> getSalesOrdersItems();
}
