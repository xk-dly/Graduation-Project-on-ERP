package com.sistaaa.erp.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Supplier;
import com.sistaaa.erp.masterdata.service.ItemService;
import com.sistaaa.erp.masterdata.service.SupplierService;
import com.sistaaa.erp.purchase.dto.PurchaseQueryDTO;
import com.sistaaa.erp.purchase.dto.SupplierPriceDTO;
import com.sistaaa.erp.purchase.entity.PurchaseOrder;
import com.sistaaa.erp.purchase.entity.SupplierPrice;
import com.sistaaa.erp.purchase.mapper.PurchaseOrderMapper;
import com.sistaaa.erp.purchase.mapper.SupplierPriceMapper;
import com.sistaaa.erp.purchase.service.SupplierPriceService;
import com.sistaaa.erp.purchase.vo.SupplierCompareVO;
import com.sistaaa.erp.purchase.vo.SupplierPriceVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SupplierPriceServiceImpl extends ServiceImpl<SupplierPriceMapper, SupplierPrice>
        implements SupplierPriceService {

    private static final String[] SOURCE_TEXT = {"", "采购订单", "手工录入"};

    private final SupplierService supplierService;
    private final ItemService itemService;
    private final PurchaseOrderMapper orderMapper;

    public SupplierPriceServiceImpl(SupplierService supplierService,
                                    ItemService itemService,
                                    PurchaseOrderMapper orderMapper) {
        this.supplierService = supplierService;
        this.itemService = itemService;
        this.orderMapper = orderMapper;
    }

    @Override
    public PageResult<SupplierPriceVO> pagePrices(PurchaseQueryDTO query) {
        QueryWrapper<SupplierPrice> wrapper = new QueryWrapper<>();
        if (query.getSupplierId() != null) {
            wrapper.eq("supplier_id", query.getSupplierId());
        }
        if (query.getItemId() != null) {
            wrapper.eq("item_id", query.getItemId());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like("remark", query.getKeyword().trim());
        }
        wrapper.orderByDesc("effective_date").orderByDesc("id");
        Page<SupplierPrice> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<SupplierPrice> records = result.getRecords();
        List<SupplierPriceVO> list = toVOList(records);
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public List<SupplierPriceVO> history(Long supplierId, Long itemId) {
        if (supplierId == null || itemId == null) {
            throw new ServiceException("请选择供应商和物料");
        }
        List<SupplierPrice> rows = list(new QueryWrapper<SupplierPrice>()
                .eq("supplier_id", supplierId)
                .eq("item_id", itemId)
                .orderByDesc("effective_date")
                .orderByDesc("id"));
        return toVOList(rows);
    }

    @Override
    public List<SupplierCompareVO> compare(Long itemId) {
        if (itemId == null) {
            throw new ServiceException("请选择物料");
        }
        List<SupplierPrice> rows = list(new QueryWrapper<SupplierPrice>()
                .eq("item_id", itemId)
                .orderByDesc("effective_date").orderByDesc("id"));
        Map<Long, SupplierPrice> latest = new java.util.LinkedHashMap<>();
        for (SupplierPrice row : rows) {
            latest.putIfAbsent(row.getSupplierId(), row);
        }
        List<SupplierCompareVO> result = new ArrayList<>();
        for (SupplierPrice row : latest.values()) {
            SupplierCompareVO vo = new SupplierCompareVO();
            vo.setSupplierId(row.getSupplierId());
            Supplier supplier = supplierService.getById(row.getSupplierId());
            vo.setSupplierName(supplier == null ? null : supplier.getSupplierName());
            vo.setPrice(row.getPrice());
            vo.setCurrency(row.getCurrency());
            vo.setEffectiveDate(row.getEffectiveDate());
            vo.setLowest(false);
            result.add(vo);
        }
        result.sort(Comparator.comparing(SupplierCompareVO::getPrice,
                Comparator.nullsLast(Comparator.naturalOrder())));
        if (!result.isEmpty()) {
            result.get(0).setLowest(true);
        }
        return result;
    }

    @Override
    @Transactional
    public SupplierPriceVO createPrice(SupplierPriceDTO dto) {
        if (supplierService.getById(dto.getSupplierId()) == null) {
            throw new ServiceException("供应商不存在");
        }
        if (itemService.getById(dto.getItemId()) == null) {
            throw new ServiceException("物料不存在");
        }
        SupplierPrice price = new SupplierPrice();
        price.setRecordId(RecordIdGenerator.generate("supplier_prices",
                dto.getSupplierId() + "|" + dto.getItemId()));
        price.setSourceType(2);
        apply(price, dto);
        save(price);
        return toVO(price, Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap());
    }

    @Override
    @Transactional
    public SupplierPriceVO updatePrice(Long id, SupplierPriceDTO dto) {
        SupplierPrice price = getById(id);
        if (price == null) {
            throw new ServiceException("历史价格不存在");
        }
        if (supplierService.getById(dto.getSupplierId()) == null) {
            throw new ServiceException("供应商不存在");
        }
        if (itemService.getById(dto.getItemId()) == null) {
            throw new ServiceException("物料不存在");
        }
        price.setSupplierId(dto.getSupplierId());
        price.setItemId(dto.getItemId());
        apply(price, dto);
        updateById(price);
        return toVO(price, Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap());
    }

    @Override
    @Transactional
    public void deletePrice(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("历史价格不存在");
        }
        removeById(id);
    }

    private void apply(SupplierPrice price, SupplierPriceDTO dto) {
        price.setSupplierId(dto.getSupplierId());
        price.setItemId(dto.getItemId());
        price.setPrice(dto.getPrice());
        price.setCurrency(StringUtils.hasText(dto.getCurrency()) ? dto.getCurrency() : "CNY");
        price.setEffectiveDate(dto.getEffectiveDate() == null ? LocalDate.now() : dto.getEffectiveDate());
        price.setExpireDate(dto.getExpireDate());
        price.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        price.setRemark(dto.getRemark());
    }

    private List<SupplierPriceVO> toVOList(List<SupplierPrice> rows) {
        Set<Long> supplierIds = rows.stream().map(SupplierPrice::getSupplierId)
                .filter(id -> id != null).collect(Collectors.toSet());
        Set<Long> itemIds = rows.stream().map(SupplierPrice::getItemId)
                .filter(id -> id != null).collect(Collectors.toSet());
        Set<Long> orderIds = rows.stream().map(SupplierPrice::getOrderId)
                .filter(id -> id != null).collect(Collectors.toSet());
        Map<Long, Supplier> suppliers = supplierIds.isEmpty() ? Collections.emptyMap()
                : supplierService.listByIds(supplierIds).stream()
                .collect(Collectors.toMap(Supplier::getId, Function.identity()));
        Map<Long, Item> items = itemIds.isEmpty() ? Collections.emptyMap()
                : itemService.listByIds(itemIds).stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));
        Map<Long, PurchaseOrder> orders = orderIds.isEmpty() ? Collections.emptyMap()
                : orderMapper.selectBatchIds(orderIds).stream()
                .collect(Collectors.toMap(PurchaseOrder::getId, Function.identity()));
        return rows.stream().map(row -> toVO(row, suppliers, items, orders)).toList();
    }

    private SupplierPriceVO toVO(SupplierPrice row,
                                 Map<Long, Supplier> suppliers,
                                 Map<Long, Item> items,
                                 Map<Long, PurchaseOrder> orders) {
        SupplierPriceVO vo = new SupplierPriceVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setSupplierId(row.getSupplierId());
        Supplier supplier = suppliers.get(row.getSupplierId());
        vo.setSupplierName(supplier == null ? null : supplier.getSupplierName());
        vo.setItemId(row.getItemId());
        Item item = items.get(row.getItemId());
        if (item != null) {
            vo.setItemCode(item.getItemCode());
            vo.setItemName(item.getItemName());
            vo.setUnit(item.getUnit());
        }
        vo.setPrice(row.getPrice());
        vo.setCurrency(row.getCurrency());
        vo.setEffectiveDate(row.getEffectiveDate());
        vo.setExpireDate(row.getExpireDate());
        vo.setSourceType(row.getSourceType());
        vo.setSourceTypeText(sourceText(row.getSourceType()));
        vo.setOrderId(row.getOrderId());
        PurchaseOrder order = row.getOrderId() == null ? null : orders.get(row.getOrderId());
        vo.setOrderNo(order == null ? null : order.getOrderNo());
        vo.setStatus(row.getStatus());
        vo.setRemark(row.getRemark());
        vo.setCreatedAt(row.getCreatedAt());
        return vo;
    }

    private String sourceText(Integer sourceType) {
        if (sourceType == null || sourceType < 0 || sourceType >= SOURCE_TEXT.length) {
            return "-";
        }
        return SOURCE_TEXT[sourceType];
    }
}
