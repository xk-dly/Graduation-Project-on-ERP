package com.sistaaa.erp.sales.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.finance.entity.CostRate;
import com.sistaaa.erp.finance.mapper.CostRateMapper;
import com.sistaaa.erp.masterdata.entity.Bom;
import com.sistaaa.erp.masterdata.entity.BomItem;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.ProcessRoute;
import com.sistaaa.erp.masterdata.mapper.BomItemMapper;
import com.sistaaa.erp.masterdata.mapper.MasterBomMapper;
import com.sistaaa.erp.masterdata.mapper.ProcessRouteMapper;
import com.sistaaa.erp.masterdata.service.ItemService;
import com.sistaaa.erp.sales.dto.EstimateItemDTO;
import com.sistaaa.erp.sales.dto.SalesEstimateDTO;
import com.sistaaa.erp.sales.service.SalesEstimateService;
import com.sistaaa.erp.sales.vo.SalesEstimateLineVO;
import com.sistaaa.erp.sales.vo.SalesEstimateVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 销售订单预估成本：单层 BOM 材料展开 + 工艺路线标准工时人工。
 * 结果仅返回给前端展示，不落库。
 */
@Service
public class SalesEstimateServiceImpl implements SalesEstimateService {

    private static final BigDecimal DEFAULT_HOUR_RATE = new BigDecimal("35");

    private final ItemService itemService;
    private final MasterBomMapper bomMapper;
    private final BomItemMapper bomItemMapper;
    private final ProcessRouteMapper processRouteMapper;
    private final CostRateMapper costRateMapper;

    public SalesEstimateServiceImpl(ItemService itemService,
                                    MasterBomMapper bomMapper,
                                    BomItemMapper bomItemMapper,
                                    ProcessRouteMapper processRouteMapper,
                                    CostRateMapper costRateMapper) {
        this.itemService = itemService;
        this.bomMapper = bomMapper;
        this.bomItemMapper = bomItemMapper;
        this.processRouteMapper = processRouteMapper;
        this.costRateMapper = costRateMapper;
    }

    @Override
    public SalesEstimateVO estimate(SalesEstimateDTO dto) {
        LocalDate today = LocalDate.now();
        BigDecimal hourRate = resolveHourRate(today);
        SalesEstimateVO result = new SalesEstimateVO();
        BigDecimal revenueTotal = BigDecimal.ZERO;
        BigDecimal materialTotal = BigDecimal.ZERO;
        BigDecimal laborTotal = BigDecimal.ZERO;
        List<SalesEstimateLineVO> lines = new ArrayList<>();

        for (EstimateItemDTO line : dto.getItems()) {
            Item item = itemService.getById(line.getItemId());
            if (item == null) {
                throw new ServiceException("物料不存在: " + line.getItemId());
            }
            BigDecimal quantity = line.getQuantity();
            BigDecimal unitPrice = line.getUnitPrice();
            BigDecimal revenue = unitPrice.multiply(quantity).setScale(2, RoundingMode.HALF_UP);
            BigDecimal materialCost = BigDecimal.ZERO;
            BigDecimal laborCost = BigDecimal.ZERO;
            String bomCode = null;
            boolean hasBom = false;
            String note;

            Bom bom = bomMapper.selectOne(new QueryWrapper<Bom>()
                    .eq("parent_item_id", line.getItemId())
                    .eq("status", 1)
                    .and(w -> w.isNull("effective_date").or().le("effective_date", today))
                    .and(w -> w.isNull("expire_date").or().ge("expire_date", today))
                    .orderByDesc("id")
                    .last("LIMIT 1"));
            if (bom != null) {
                hasBom = true;
                bomCode = bom.getBomCode();
                BigDecimal output = bom.getOutputQty() == null
                        || bom.getOutputQty().compareTo(BigDecimal.ZERO) <= 0
                        ? BigDecimal.ONE : bom.getOutputQty();
                BigDecimal factor = quantity.divide(output, 6, RoundingMode.HALF_UP);
                List<BomItem> bomItems = bomItemMapper.selectList(new QueryWrapper<BomItem>()
                        .eq("bom_id", bom.getId()));
                materialCost = materialCost.add(materialCost(bomItems, factor));
                BigDecimal routeHours = processRouteMapper.selectList(new QueryWrapper<ProcessRoute>()
                                .eq("item_id", line.getItemId()))
                        .stream()
                        .map(row -> row.getStandardHours() == null ? BigDecimal.ZERO : row.getStandardHours())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                laborCost = routeHours.multiply(quantity).multiply(hourRate);
                note = "按 BOM " + bomCode + " 单层展开，人工按工艺路线标准工时估算";
            } else {
                BigDecimal fallback = item.getCostPrice() != null ? item.getCostPrice()
                        : (item.getPurchasePrice() == null ? BigDecimal.ZERO : item.getPurchasePrice());
                materialCost = fallback.multiply(quantity);
                note = "无 BOM，按物料成本价估算";
            }
            materialCost = materialCost.setScale(2, RoundingMode.HALF_UP);
            laborCost = laborCost.setScale(2, RoundingMode.HALF_UP);
            BigDecimal estimatedCost = materialCost.add(laborCost);
            BigDecimal grossProfit = revenue.subtract(estimatedCost);
            BigDecimal margin = revenue.compareTo(BigDecimal.ZERO) > 0
                    ? grossProfit.multiply(BigDecimal.valueOf(100))
                    .divide(revenue, 2, RoundingMode.HALF_UP)
                    : (estimatedCost.compareTo(BigDecimal.ZERO) > 0
                    ? new BigDecimal("-100.00") : BigDecimal.ZERO);

            SalesEstimateLineVO lineVO = new SalesEstimateLineVO();
            lineVO.setItemId(item.getId());
            lineVO.setItemCode(item.getItemCode());
            lineVO.setItemName(item.getItemName());
            lineVO.setUnit(item.getUnit());
            lineVO.setQuantity(quantity);
            lineVO.setUnitPrice(unitPrice);
            lineVO.setRevenue(revenue);
            lineVO.setMaterialCost(materialCost);
            lineVO.setLaborCost(laborCost);
            lineVO.setEstimatedCost(estimatedCost);
            lineVO.setGrossProfit(grossProfit);
            lineVO.setGrossMarginRate(margin);
            lineVO.setBomCode(bomCode);
            lineVO.setHasBom(hasBom);
            lineVO.setNote(note);
            lines.add(lineVO);

            revenueTotal = revenueTotal.add(revenue);
            materialTotal = materialTotal.add(materialCost);
            laborTotal = laborTotal.add(laborCost);
        }

        BigDecimal costTotal = materialTotal.add(laborTotal);
        BigDecimal profitTotal = revenueTotal.subtract(costTotal);
        result.setRevenue(revenueTotal);
        result.setMaterialCost(materialTotal);
        result.setLaborCost(laborTotal);
        result.setEstimatedCost(costTotal);
        result.setGrossProfit(profitTotal);
        result.setGrossMarginRate(revenueTotal.compareTo(BigDecimal.ZERO) > 0
                ? profitTotal.multiply(BigDecimal.valueOf(100))
                .divide(revenueTotal, 2, RoundingMode.HALF_UP)
                : (costTotal.compareTo(BigDecimal.ZERO) > 0
                ? new BigDecimal("-100.00") : BigDecimal.ZERO));
        result.setLines(lines);
        return result;
    }

    private BigDecimal materialCost(List<BomItem> bomItems, BigDecimal factor) {
        if (bomItems.isEmpty()) {
            return BigDecimal.ZERO;
        }
        Set<Long> childIds = bomItems.stream().map(BomItem::getChildItemId)
                .collect(Collectors.toSet());
        Map<Long, Item> children = itemService.listByIds(childIds).stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));
        BigDecimal total = BigDecimal.ZERO;
        for (BomItem bomItem : bomItems) {
            Item child = children.get(bomItem.getChildItemId());
            BigDecimal childCost = child == null ? BigDecimal.ZERO
                    : (child.getCostPrice() != null ? child.getCostPrice()
                    : (child.getPurchasePrice() == null ? BigDecimal.ZERO : child.getPurchasePrice()));
            BigDecimal useQty = bomItem.getQuantity().multiply(factor);
            if (bomItem.getLossRate() != null) {
                useQty = useQty.multiply(BigDecimal.ONE.add(
                        bomItem.getLossRate().divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP)));
            }
            total = total.add(childCost.multiply(useQty));
        }
        return total;
    }

    private BigDecimal resolveHourRate(LocalDate today) {
        CostRate rate = costRateMapper.selectOne(new QueryWrapper<CostRate>()
                .eq("rate_type", 1)
                .eq("status", 1)
                .le("effective_date", today)
                .and(w -> w.isNull("expire_date").or().ge("expire_date", today))
                .orderByDesc("effective_date")
                .last("LIMIT 1"));
        return rate == null || rate.getRateValue() == null
                ? DEFAULT_HOUR_RATE : rate.getRateValue();
    }
}
