package com.sistaaa.erp.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.hr.service.EmployeeService;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.service.CodingRuleService;
import com.sistaaa.erp.masterdata.service.ItemService;
import com.sistaaa.erp.purchase.dto.AuditDTO;
import com.sistaaa.erp.purchase.dto.OrderDTO;
import com.sistaaa.erp.purchase.dto.OrderItemDTO;
import com.sistaaa.erp.purchase.dto.PurchaseQueryDTO;
import com.sistaaa.erp.purchase.dto.RequisitionConvertDTO;
import com.sistaaa.erp.purchase.dto.RequisitionDTO;
import com.sistaaa.erp.purchase.dto.RequisitionItemDTO;
import com.sistaaa.erp.purchase.entity.PurchaseOrder;
import com.sistaaa.erp.purchase.entity.PurchaseRequisition;
import com.sistaaa.erp.purchase.entity.PurchaseRequisitionItem;
import com.sistaaa.erp.purchase.mapper.PurchaseOrderMapper;
import com.sistaaa.erp.purchase.mapper.PurchaseRequisitionItemMapper;
import com.sistaaa.erp.purchase.mapper.PurchaseRequisitionMapper;
import com.sistaaa.erp.purchase.service.PurchaseOrderService;
import com.sistaaa.erp.purchase.service.PurchaseRequisitionService;
import com.sistaaa.erp.purchase.vo.PurchaseOrderVO;
import com.sistaaa.erp.purchase.vo.RequisitionItemVO;
import com.sistaaa.erp.purchase.vo.RequisitionVO;
import com.sistaaa.erp.security.LoginUser;
import com.sistaaa.erp.security.LoginUserContext;
import com.sistaaa.erp.system.entity.SysDept;
import com.sistaaa.erp.system.entity.SysUser;
import com.sistaaa.erp.system.service.SysDeptService;
import com.sistaaa.erp.system.service.SysUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PurchaseRequisitionServiceImpl
        extends ServiceImpl<PurchaseRequisitionMapper, PurchaseRequisition>
        implements PurchaseRequisitionService {

    private static final String[] STATUS_TEXT = {"草稿", "待审批", "已审批", "已拒绝", "已转订单", "已取消"};

    private final PurchaseRequisitionItemMapper itemMapper;
    private final PurchaseOrderMapper orderMapper;
    private final CodingRuleService codingRuleService;
    private final ItemService itemService;
    private final EmployeeService employeeService;
    private final SysDeptService deptService;
    private final SysUserService userService;
    private final PurchaseOrderService purchaseOrderService;

    public PurchaseRequisitionServiceImpl(PurchaseRequisitionItemMapper itemMapper,
                                          PurchaseOrderMapper orderMapper,
                                          CodingRuleService codingRuleService,
                                          ItemService itemService,
                                          EmployeeService employeeService,
                                          SysDeptService deptService,
                                          SysUserService userService,
                                          PurchaseOrderService purchaseOrderService) {
        this.itemMapper = itemMapper;
        this.orderMapper = orderMapper;
        this.codingRuleService = codingRuleService;
        this.itemService = itemService;
        this.employeeService = employeeService;
        this.deptService = deptService;
        this.userService = userService;
        this.purchaseOrderService = purchaseOrderService;
    }

    @Override
    public PageResult<RequisitionVO> pageRequisitions(PurchaseQueryDTO query) {
        QueryWrapper<PurchaseRequisition> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like("requisition_no", query.getKeyword().trim());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        if (query.getDeptId() != null) {
            wrapper.eq("dept_id", query.getDeptId());
        }
        if (query.getApplicantId() != null) {
            wrapper.eq("applicant_id", query.getApplicantId());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("apply_date", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("apply_date", query.getEndDate());
        }
        wrapper.orderByDesc("id");
        Page<PurchaseRequisition> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);

        List<PurchaseRequisition> records = result.getRecords();
        Map<Long, List<PurchaseRequisitionItem>> itemMap = loadItems(records.stream()
                .map(PurchaseRequisition::getId).collect(Collectors.toSet()));
        Map<Long, Item> items = loadItemMap(itemMap.values().stream()
                .flatMap(Collection::stream).map(PurchaseRequisitionItem::getItemId).collect(Collectors.toSet()));
        Map<Long, Employee> employees = loadEmployeeMap(records);
        Map<Long, SysDept> depts = loadDeptMap(records);
        Map<Long, SysUser> users = loadUserMap(records);

        List<RequisitionVO> list = records.stream()
                .map(row -> toVO(row, itemMap.getOrDefault(row.getId(), List.of()), items, employees, depts, users))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public RequisitionVO getRequisition(Long id) {
        PurchaseRequisition requisition = getById(id);
        if (requisition == null) {
            throw new ServiceException("采购申请不存在");
        }
        List<PurchaseRequisitionItem> items = itemMapper.selectList(new QueryWrapper<PurchaseRequisitionItem>()
                .eq("requisition_id", id).orderByAsc("id"));
        Map<Long, Item> itemMap = loadItemMap(items.stream()
                .map(PurchaseRequisitionItem::getItemId).collect(Collectors.toSet()));
        return toVO(requisition, items, itemMap, loadEmployeeMap(List.of(requisition)),
                loadDeptMap(List.of(requisition)), loadUserMap(List.of(requisition)));
    }

    @Override
    @Transactional
    public RequisitionVO createRequisition(RequisitionDTO dto) {
        PurchaseRequisition requisition = new PurchaseRequisition();
        requisition.setRecordId(RecordIdGenerator.generate("purchase_requisitions",
                dto.getRequisitionNo() == null ? "" : dto.getRequisitionNo()));
        apply(requisition, dto, true);
        requisition.setStatus(0);
        save(requisition);
        saveItems(requisition.getId(), dto.getItems());
        return getRequisition(requisition.getId());
    }

    @Override
    @Transactional
    public RequisitionVO updateRequisition(Long id, RequisitionDTO dto) {
        PurchaseRequisition requisition = getById(id);
        if (requisition == null) {
            throw new ServiceException("采购申请不存在");
        }
        if (requisition.getStatus() != 0 && requisition.getStatus() != 3) {
            throw new ServiceException("只有草稿或被拒绝的采购申请可以修改");
        }
        apply(requisition, dto, false);
        updateById(requisition);
        itemMapper.delete(new QueryWrapper<PurchaseRequisitionItem>().eq("requisition_id", id));
        saveItems(id, dto.getItems());
        return getRequisition(id);
    }

    @Override
    @Transactional
    public void deleteRequisition(Long id) {
        PurchaseRequisition requisition = getById(id);
        if (requisition == null) {
            throw new ServiceException("采购申请不存在");
        }
        if (requisition.getStatus() != 0 && requisition.getStatus() != 3 && requisition.getStatus() != 5) {
            throw new ServiceException("只有草稿、已拒绝或已取消的采购申请可以删除");
        }
        long orderCount = orderMapper.selectCount(new QueryWrapper<PurchaseOrder>().eq("requisition_id", id));
        if (orderCount > 0) {
            throw new ServiceException("该采购申请已生成采购订单，不能删除");
        }
        itemMapper.delete(new QueryWrapper<PurchaseRequisitionItem>().eq("requisition_id", id));
        removeById(id);
    }

    @Override
    @Transactional
    public RequisitionVO submitRequisition(Long id) {
        PurchaseRequisition requisition = getById(id);
        if (requisition == null) {
            throw new ServiceException("采购申请不存在");
        }
        if (requisition.getStatus() != 0 && requisition.getStatus() != 3) {
            throw new ServiceException("只有草稿或被拒绝的采购申请可以提交审批");
        }
        requisition.setStatus(1);
        updateById(requisition);
        return getRequisition(id);
    }

    @Override
    @Transactional
    public RequisitionVO auditRequisition(Long id, AuditDTO dto) {
        PurchaseRequisition requisition = getById(id);
        if (requisition == null) {
            throw new ServiceException("采购申请不存在");
        }
        if (requisition.getStatus() != 1) {
            throw new ServiceException("只有待审批的采购申请可以审批");
        }
        LoginUser user = LoginUserContext.getOrThrow();
        requisition.setStatus(Boolean.TRUE.equals(dto.getApproved()) ? 2 : 3);
        requisition.setAuditedBy(user.getUserId());
        requisition.setAuditedAt(LocalDateTime.now());
        requisition.setAuditRemark(dto.getRemark());
        updateById(requisition);
        if (Boolean.TRUE.equals(dto.getApproved()) && Boolean.TRUE.equals(dto.getCreateOrder())) {
            if (dto.getSupplierId() == null) {
                throw new ServiceException("转采购订单时请选择供应商");
            }
            RequisitionConvertDTO convert = new RequisitionConvertDTO();
            convert.setSupplierId(dto.getSupplierId());
            convert.setRemark("审批通过并转采购订单");
            convertToOrder(id, convert);
        }
        return getRequisition(id);
    }

    @Override
    @Transactional
    public PurchaseOrderVO convertToOrder(Long id, RequisitionConvertDTO dto) {
        PurchaseRequisition requisition = getById(id);
        if (requisition == null) {
            throw new ServiceException("采购申请不存在");
        }
        if (requisition.getStatus() != 2) {
            throw new ServiceException("只有已审批的采购申请可以转采购订单");
        }
        long exists = orderMapper.selectCount(new QueryWrapper<PurchaseOrder>()
                .eq("requisition_id", id));
        if (exists > 0) {
            throw new ServiceException("该采购申请已生成采购订单");
        }
        List<PurchaseRequisitionItem> rows = itemMapper.selectList(new QueryWrapper<PurchaseRequisitionItem>()
                .eq("requisition_id", id).orderByAsc("id"));
        if (rows.isEmpty()) {
            throw new ServiceException("采购申请没有明细，无法转订单");
        }
        OrderDTO order = new OrderDTO();
        order.setSupplierId(dto.getSupplierId());
        order.setRequisitionId(id);
        order.setOrderDate(dto.getOrderDate() == null ? LocalDate.now() : dto.getOrderDate());
        order.setExpectedDate(dto.getExpectedDate());
        order.setDeptId(requisition.getDeptId());
        order.setRemark(StringUtils.hasText(dto.getRemark()) ? dto.getRemark()
                : "由采购申请 " + requisition.getRequisitionNo() + " 生成");
        List<OrderItemDTO> items = new ArrayList<>();
        for (PurchaseRequisitionItem row : rows) {
            OrderItemDTO item = new OrderItemDTO();
            item.setItemId(row.getItemId());
            item.setQuantity(row.getQuantity());
            item.setUnitPrice(row.getEstimatedPrice() == null ? BigDecimal.ZERO : row.getEstimatedPrice());
            items.add(item);
        }
        order.setItems(items);
        return purchaseOrderService.createOrder(order);
    }

    private void apply(PurchaseRequisition requisition, RequisitionDTO dto, boolean create) {
        String no = dto.getRequisitionNo();
        if (!StringUtils.hasText(no)) {
            no = codingRuleService.generateCode("purchase_requisitions");
        }
        if (create || !no.equals(requisition.getRequisitionNo())) {
            long exists = count(new QueryWrapper<PurchaseRequisition>().eq("requisition_no", no));
            if (exists > 0) {
                throw new ServiceException("采购申请单号已存在");
            }
        }
        LoginUser user = LoginUserContext.getOrThrow();
        requisition.setRequisitionNo(no);
        requisition.setDeptId(dto.getDeptId() == null ? user.getDeptId() : dto.getDeptId());
        requisition.setApplicantId(dto.getApplicantId() == null ? user.getEmployeeId() : dto.getApplicantId());
        requisition.setApplyDate(dto.getApplyDate() == null ? LocalDate.now() : dto.getApplyDate());
        requisition.setRequiredDate(dto.getRequiredDate());
        requisition.setRemark(dto.getRemark());
    }

    private void saveItems(Long requisitionId, List<RequisitionItemDTO> items) {
        for (RequisitionItemDTO dto : items) {
            Item item = itemService.getById(dto.getItemId());
            if (item == null) {
                throw new ServiceException("物料不存在: " + dto.getItemId());
            }
            PurchaseRequisitionItem row = new PurchaseRequisitionItem();
            row.setRecordId(RecordIdGenerator.generate("purchase_requisition_items",
                    item.getItemCode() + "|" + requisitionId));
            row.setRequisitionId(requisitionId);
            row.setItemId(dto.getItemId());
            row.setQuantity(dto.getQuantity());
            BigDecimal price = dto.getEstimatedPrice() == null ? BigDecimal.ZERO : dto.getEstimatedPrice();
            row.setEstimatedPrice(price);
            row.setAmount(price.multiply(dto.getQuantity()).setScale(2, RoundingMode.HALF_UP));
            row.setPurpose(dto.getPurpose());
            row.setRemark(dto.getRemark());
            itemMapper.insert(row);
        }
    }

    private Map<Long, List<PurchaseRequisitionItem>> loadItems(Set<Long> requisitionIds) {
        if (requisitionIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return itemMapper.selectList(new QueryWrapper<PurchaseRequisitionItem>()
                        .in("requisition_id", requisitionIds).orderByAsc("id"))
                .stream().collect(Collectors.groupingBy(PurchaseRequisitionItem::getRequisitionId));
    }

    private Map<Long, Item> loadItemMap(Set<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return itemService.listByIds(ids).stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));
    }

    private Map<Long, Employee> loadEmployeeMap(Collection<PurchaseRequisition> rows) {
        Set<Long> ids = rows.stream().map(PurchaseRequisition::getApplicantId)
                .filter(id -> id != null).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return employeeService.listByIds(ids).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
    }

    private Map<Long, SysDept> loadDeptMap(Collection<PurchaseRequisition> rows) {
        Set<Long> ids = rows.stream().map(PurchaseRequisition::getDeptId)
                .filter(id -> id != null).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return deptService.listByIds(ids).stream()
                .collect(Collectors.toMap(SysDept::getId, Function.identity()));
    }

    private Map<Long, SysUser> loadUserMap(Collection<PurchaseRequisition> rows) {
        Set<Long> ids = rows.stream().map(PurchaseRequisition::getAuditedBy)
                .filter(id -> id != null).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return userService.listByIds(ids).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
    }

    private RequisitionVO toVO(PurchaseRequisition row,
                               List<PurchaseRequisitionItem> items,
                               Map<Long, Item> itemMap,
                               Map<Long, Employee> employees,
                               Map<Long, SysDept> depts,
                               Map<Long, SysUser> users) {
        RequisitionVO vo = new RequisitionVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setRequisitionNo(row.getRequisitionNo());
        vo.setDeptId(row.getDeptId());
        SysDept dept = row.getDeptId() == null ? null : depts.get(row.getDeptId());
        vo.setDeptName(dept == null ? null : dept.getDeptName());
        vo.setApplicantId(row.getApplicantId());
        Employee applicant = row.getApplicantId() == null ? null : employees.get(row.getApplicantId());
        vo.setApplicantName(applicant == null ? null : applicant.getName());
        vo.setApplyDate(row.getApplyDate());
        vo.setRequiredDate(row.getRequiredDate());
        vo.setStatus(row.getStatus());
        vo.setStatusText(statusText(row.getStatus()));
        vo.setAuditedBy(row.getAuditedBy());
        SysUser auditor = row.getAuditedBy() == null ? null : users.get(row.getAuditedBy());
        vo.setAuditedByName(auditor == null ? null : auditor.getRealName());
        vo.setAuditedAt(row.getAuditedAt());
        vo.setAuditRemark(row.getAuditRemark());
        vo.setRemark(row.getRemark());
        vo.setCreatedAt(row.getCreatedAt());
        vo.setItemCount(items.size());

        BigDecimal total = BigDecimal.ZERO;
        List<RequisitionItemVO> itemVOs = new ArrayList<>();
        for (PurchaseRequisitionItem item : items) {
            RequisitionItemVO itemVO = new RequisitionItemVO();
            itemVO.setId(item.getId());
            itemVO.setRecordId(item.getRecordId());
            itemVO.setItemId(item.getItemId());
            Item master = itemMap.get(item.getItemId());
            if (master != null) {
                itemVO.setItemCode(master.getItemCode());
                itemVO.setItemName(master.getItemName());
                itemVO.setUnit(master.getUnit());
            }
            itemVO.setQuantity(item.getQuantity());
            itemVO.setEstimatedPrice(item.getEstimatedPrice());
            itemVO.setAmount(item.getAmount());
            itemVO.setPurpose(item.getPurpose());
            itemVO.setRemark(item.getRemark());
            itemVOs.add(itemVO);
            if (item.getAmount() != null) {
                total = total.add(item.getAmount());
            }
        }
        vo.setTotalAmount(total);
        vo.setItems(itemVOs);
        return vo;
    }

    private String statusText(Integer status) {
        if (status == null || status < 0 || status >= STATUS_TEXT.length) {
            return "-";
        }
        return STATUS_TEXT[status];
    }
}
