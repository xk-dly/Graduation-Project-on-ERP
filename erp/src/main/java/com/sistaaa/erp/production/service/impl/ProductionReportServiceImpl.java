package com.sistaaa.erp.production.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.hr.entity.Position;
import com.sistaaa.erp.hr.service.PositionService;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Process;
import com.sistaaa.erp.masterdata.service.CodingRuleService;
import com.sistaaa.erp.production.dto.ProductionQueryDTO;
import com.sistaaa.erp.production.dto.ReportDTO;
import com.sistaaa.erp.production.entity.ProductionEquipment;
import com.sistaaa.erp.production.entity.ProductionReport;
import com.sistaaa.erp.production.entity.WorkOrder;
import com.sistaaa.erp.production.mapper.ProductionReportMapper;
import com.sistaaa.erp.production.mapper.WorkOrderMapper;
import com.sistaaa.erp.production.service.ProductionReportService;
import com.sistaaa.erp.production.service.ProductionSupport;
import com.sistaaa.erp.production.vo.ProductionReportVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProductionReportServiceImpl extends ServiceImpl<ProductionReportMapper, ProductionReport>
        implements ProductionReportService {

    private final WorkOrderMapper workOrderMapper;
    private final PositionService positionService;
    private final CodingRuleService codingRuleService;
    private final ProductionSupport support;

    public ProductionReportServiceImpl(WorkOrderMapper workOrderMapper,
                                       PositionService positionService,
                                       CodingRuleService codingRuleService,
                                       ProductionSupport support) {
        this.workOrderMapper = workOrderMapper;
        this.positionService = positionService;
        this.codingRuleService = codingRuleService;
        this.support = support;
    }

    @Override
    public PageResult<ProductionReportVO> pageReports(ProductionQueryDTO query) {
        QueryWrapper<ProductionReport> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like("report_no", query.getKeyword().trim());
        }
        if (query.getWorkOrderId() != null) {
            wrapper.eq("work_order_id", query.getWorkOrderId());
        }
        if (query.getEmployeeId() != null) {
            wrapper.eq("employee_id", query.getEmployeeId());
        }
        if (query.getProcessId() != null) {
            wrapper.eq("process_id", query.getProcessId());
        }
        if (query.getEquipmentId() != null) {
            wrapper.eq("equipment_id", query.getEquipmentId());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("report_date", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("report_date", query.getEndDate());
        }
        wrapper.orderByDesc("id");
        Page<ProductionReport> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<ProductionReport> rows = result.getRecords();
        Map<Long, WorkOrder> orders = loadOrders(rows.stream()
                .map(ProductionReport::getWorkOrderId).collect(Collectors.toSet()));
        Map<Long, Item> products = support.items(orders.values().stream()
                .map(WorkOrder::getProductId).toList());
        Map<Long, Process> processes = support.processes(rows.stream()
                .map(ProductionReport::getProcessId).toList());
        Map<Long, Employee> employees = support.employees(rows.stream()
                .map(ProductionReport::getEmployeeId).toList());
        Map<Long, ProductionEquipment> equipments = support.equipments(rows.stream()
                .map(ProductionReport::getEquipmentId).toList());
        List<ProductionReportVO> list = rows.stream()
                .map(row -> toVO(row, orders, products, processes, employees, equipments))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public ProductionReportVO getReport(Long id) {
        ProductionReport row = getById(id);
        if (row == null) {
            throw new ServiceException("报工记录不存在");
        }
        WorkOrder order = workOrderMapper.selectById(row.getWorkOrderId());
        Map<Long, WorkOrder> orders = order == null ? Collections.emptyMap() : Map.of(order.getId(), order);
        Map<Long, Item> products = order == null ? Collections.emptyMap()
                : support.items(List.of(order.getProductId()));
        return toVO(row, orders, products,
                support.processes(List.of(row.getProcessId())),
                support.employees(List.of(row.getEmployeeId())),
                support.equipments(List.of(row.getEquipmentId() == null ? 0L : row.getEquipmentId())));
    }

    @Override
    @Transactional
    public ProductionReportVO createReport(ReportDTO dto) {
        ProductionReport report = new ProductionReport();
        String no = dto.getReportNo();
        if (!StringUtils.hasText(no)) {
            no = codingRuleService.generateCode("production_reports");
        }
        if (count(new QueryWrapper<ProductionReport>().eq("report_no", no)) > 0) {
            throw new ServiceException("报工单号已存在");
        }
        report.setRecordId(RecordIdGenerator.generate("production_reports", no));
        report.setReportNo(no);
        apply(report, dto);
        save(report);
        touchWorkOrder(report.getWorkOrderId(), report.getReportDate());
        return getReport(report.getId());
    }

    @Override
    @Transactional
    public ProductionReportVO updateReport(Long id, ReportDTO dto) {
        ProductionReport report = getById(id);
        if (report == null) {
            throw new ServiceException("报工记录不存在");
        }
        if (StringUtils.hasText(dto.getReportNo()) && !dto.getReportNo().equals(report.getReportNo())
                && count(new QueryWrapper<ProductionReport>().eq("report_no", dto.getReportNo())) > 0) {
            throw new ServiceException("报工单号已存在");
        }
        if (StringUtils.hasText(dto.getReportNo())) {
            report.setReportNo(dto.getReportNo());
        }
        apply(report, dto);
        updateById(report);
        return getReport(id);
    }

    @Override
    @Transactional
    public void deleteReport(Long id) {
        ProductionReport report = getById(id);
        if (report == null) {
            throw new ServiceException("报工记录不存在");
        }
        removeById(id);
    }

    private void apply(ProductionReport report, ReportDTO dto) {
        WorkOrder order = workOrderMapper.selectById(dto.getWorkOrderId());
        if (order == null) {
            throw new ServiceException("生产工单不存在");
        }
        if (order.getStatus() != 1 && order.getStatus() != 2) {
            throw new ServiceException("只有已下达或生产中的工单可以报工");
        }
        support.requireProcess(dto.getProcessId());
        Employee employee = support.requireEmployee(dto.getEmployeeId());
        if (dto.getEquipmentId() != null) {
            support.requireEquipment(dto.getEquipmentId());
        }
        BigDecimal good = dto.getGoodQuantity() == null ? BigDecimal.ZERO : dto.getGoodQuantity();
        BigDecimal bad = dto.getBadQuantity() == null ? BigDecimal.ZERO : dto.getBadQuantity();
        if (good.compareTo(BigDecimal.ZERO) < 0 || bad.compareTo(BigDecimal.ZERO) < 0) {
            throw new ServiceException("报工数量不能为负数");
        }
        BigDecimal hours = dto.getWorkHours() == null ? BigDecimal.ZERO : dto.getWorkHours();
        BigDecimal rate = dto.getHourRate();
        if (rate == null && employee.getPositionId() != null) {
            Position position = positionService.getById(employee.getPositionId());
            if (position != null) {
                rate = position.getBaseHourRate();
            }
        }
        if (rate == null) {
            rate = BigDecimal.ZERO;
        }
        report.setWorkOrderId(dto.getWorkOrderId());
        report.setProcessId(dto.getProcessId());
        report.setEmployeeId(dto.getEmployeeId());
        report.setEquipmentId(dto.getEquipmentId());
        report.setReportDate(dto.getReportDate() == null ? LocalDate.now() : dto.getReportDate());
        report.setGoodQuantity(good);
        report.setBadQuantity(bad);
        report.setWorkHours(hours);
        report.setHourRate(rate);
        report.setLaborCost(hours.multiply(rate).setScale(2, RoundingMode.HALF_UP));
        report.setRemark(dto.getRemark());
    }

    private void touchWorkOrder(Long workOrderId, LocalDate reportDate) {
        WorkOrder order = workOrderMapper.selectById(workOrderId);
        if (order == null) {
            return;
        }
        boolean changed = false;
        if (order.getStatus() == 1) {
            order.setStatus(2);
            changed = true;
        }
        if (order.getActualStartDate() == null) {
            order.setActualStartDate(reportDate == null ? LocalDate.now() : reportDate);
            changed = true;
        }
        if (changed) {
            workOrderMapper.updateById(order);
        }
    }

    private Map<Long, WorkOrder> loadOrders(Set<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return workOrderMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(WorkOrder::getId, java.util.function.Function.identity()));
    }

    private ProductionReportVO toVO(ProductionReport row,
                                    Map<Long, WorkOrder> orders,
                                    Map<Long, Item> products,
                                    Map<Long, Process> processes,
                                    Map<Long, Employee> employees,
                                    Map<Long, ProductionEquipment> equipments) {
        ProductionReportVO vo = new ProductionReportVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setReportNo(row.getReportNo());
        vo.setWorkOrderId(row.getWorkOrderId());
        WorkOrder order = orders.get(row.getWorkOrderId());
        if (order != null) {
            vo.setOrderNo(order.getOrderNo());
            Item product = products.get(order.getProductId());
            vo.setProductName(product == null ? null : product.getItemName());
        }
        vo.setProcessId(row.getProcessId());
        Process process = processes.get(row.getProcessId());
        vo.setProcessName(process == null ? null : process.getProcessName());
        vo.setEmployeeId(row.getEmployeeId());
        Employee employee = employees.get(row.getEmployeeId());
        if (employee != null) {
            vo.setEmployeeNo(employee.getEmployeeNo());
            vo.setEmployeeName(employee.getName());
        }
        vo.setEquipmentId(row.getEquipmentId());
        ProductionEquipment equipment = row.getEquipmentId() == null ? null : equipments.get(row.getEquipmentId());
        vo.setEquipmentName(equipment == null ? null : equipment.getEquipmentName());
        vo.setReportDate(row.getReportDate());
        vo.setGoodQuantity(row.getGoodQuantity());
        vo.setBadQuantity(row.getBadQuantity());
        vo.setWorkHours(row.getWorkHours());
        vo.setHourRate(row.getHourRate());
        vo.setLaborCost(row.getLaborCost());
        vo.setRemark(row.getRemark());
        vo.setCreatedAt(row.getCreatedAt());
        return vo;
    }
}
