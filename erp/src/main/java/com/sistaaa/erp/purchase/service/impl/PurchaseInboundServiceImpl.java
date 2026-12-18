package com.sistaaa.erp.purchase.service.impl;

import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.inventory.service.InboundService;
import com.sistaaa.erp.inventory.vo.InboundOrderVO;
import com.sistaaa.erp.purchase.dto.OrderInboundDTO;
import com.sistaaa.erp.purchase.dto.OrderInboundItemDTO;
import com.sistaaa.erp.purchase.dto.ReceiptDTO;
import com.sistaaa.erp.purchase.dto.ReceiptItemDTO;
import com.sistaaa.erp.purchase.service.GoodsReceiptService;
import com.sistaaa.erp.purchase.service.PurchaseInboundService;
import com.sistaaa.erp.purchase.service.PurchaseOrderService;
import com.sistaaa.erp.purchase.vo.GoodsReceiptVO;
import com.sistaaa.erp.purchase.vo.PoItemVO;
import com.sistaaa.erp.purchase.vo.PurchaseOrderVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PurchaseInboundServiceImpl implements PurchaseInboundService {

    private final PurchaseOrderService purchaseOrderService;
    private final GoodsReceiptService goodsReceiptService;
    private final InboundService inboundService;

    public PurchaseInboundServiceImpl(PurchaseOrderService purchaseOrderService,
                                      GoodsReceiptService goodsReceiptService,
                                      InboundService inboundService) {
        this.purchaseOrderService = purchaseOrderService;
        this.goodsReceiptService = goodsReceiptService;
        this.inboundService = inboundService;
    }

    @Override
    @Transactional
    public InboundOrderVO inboundOrder(Long orderId, OrderInboundDTO dto) {
        PurchaseOrderVO order = purchaseOrderService.getOrder(orderId);
        if (order.getStatus() == null || (order.getStatus() != 1 && order.getStatus() != 2)) {
            throw new ServiceException("只有已确认或部分到货的采购订单可以入库");
        }
        Map<Long, PoItemVO> itemMap = (order.getItems() == null ? List.<PoItemVO>of() : order.getItems())
                .stream().collect(Collectors.toMap(PoItemVO::getId, Function.identity(), (a, b) -> a));

        List<ReceiptItemDTO> receiptItems = new ArrayList<>();
        int validCount = 0;
        for (OrderInboundItemDTO dtoItem : dto.getItems()) {
            if (dtoItem.getQuantity() == null || dtoItem.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            PoItemVO poItem = itemMap.get(dtoItem.getPoItemId());
            if (poItem == null) {
                throw new ServiceException("采购明细不属于该采购订单");
            }
            BigDecimal quantity = poItem.getQuantity() == null ? BigDecimal.ZERO : poItem.getQuantity();
            BigDecimal received = poItem.getReceivedQuantity() == null
                    ? BigDecimal.ZERO : poItem.getReceivedQuantity();
            BigDecimal remain = quantity.subtract(received);
            if (remain.compareTo(BigDecimal.ZERO) < 0) {
                remain = BigDecimal.ZERO;
            }
            if (dtoItem.getQuantity().compareTo(remain) > 0) {
                throw new ServiceException("入库数量超过剩余未入库数量：" + poItem.getItemName()
                        + "，剩余 " + remain.stripTrailingZeros().toPlainString());
            }
            ReceiptItemDTO receiptItem = new ReceiptItemDTO();
            receiptItem.setPoItemId(poItem.getId());
            receiptItem.setItemId(poItem.getItemId());
            receiptItem.setReceivedQty(dtoItem.getQuantity());
            receiptItem.setQualifiedQty(dtoItem.getQuantity());
            receiptItem.setRejectedQty(BigDecimal.ZERO);
            receiptItem.setRemark(dtoItem.getRemark());
            receiptItems.add(receiptItem);
            validCount++;
        }
        if (validCount == 0) {
            throw new ServiceException("至少需要一条本次入库数量大于 0 的明细");
        }

        LocalDate date = dto.getInboundDate() == null ? LocalDate.now() : dto.getInboundDate();
        ReceiptDTO receiptDTO = new ReceiptDTO();
        receiptDTO.setOrderId(orderId);
        receiptDTO.setWarehouseId(dto.getWarehouseId());
        receiptDTO.setReceiptDate(date);
        receiptDTO.setReceiverId(dto.getReceiverId());
        receiptDTO.setDeptId(order.getDeptId());
        receiptDTO.setRemark(dto.getRemark() == null || dto.getRemark().isBlank()
                ? "采购订单 " + order.getOrderNo() + " 快捷入库" : dto.getRemark());
        receiptDTO.setItems(receiptItems);

        GoodsReceiptVO receipt = goodsReceiptService.createReceipt(receiptDTO);
        goodsReceiptService.completeReceipt(receipt.getId());
        return inboundService.createFromReceipt(receipt.getId());
    }
}
