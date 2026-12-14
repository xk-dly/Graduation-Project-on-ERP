package com.sistaaa.erp.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.masterdata.dto.BomDTO;
import com.sistaaa.erp.masterdata.dto.BomItemDTO;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.entity.Bom;
import com.sistaaa.erp.masterdata.entity.BomItem;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Process;
import com.sistaaa.erp.masterdata.mapper.BomItemMapper;
import com.sistaaa.erp.masterdata.mapper.ItemMapper;
import com.sistaaa.erp.masterdata.mapper.MasterBomMapper;
import com.sistaaa.erp.masterdata.mapper.ProcessMapper;
import com.sistaaa.erp.masterdata.service.BomService;
import com.sistaaa.erp.masterdata.vo.BomItemVO;
import com.sistaaa.erp.masterdata.vo.BomVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service("masterdataBomServiceImpl")
public class BomServiceImpl extends ServiceImpl<MasterBomMapper, Bom> implements BomService {

    private final BomItemMapper bomItemMapper;
    private final ItemMapper itemMapper;
    private final ProcessMapper processMapper;

    public BomServiceImpl(BomItemMapper bomItemMapper,
                          ItemMapper itemMapper,
                          ProcessMapper processMapper) {
        this.bomItemMapper = bomItemMapper;
        this.itemMapper = itemMapper;
        this.processMapper = processMapper;
    }

    @Override
    public PageResult<BomVO> pageBoms(PageQueryDTO query) {
        QueryWrapper<Bom> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            List<Long> itemIds = itemMapper.selectList(new QueryWrapper<Item>()
                            .like("item_code", keyword).or().like("item_name", keyword))
                    .stream().map(Item::getId).toList();
            wrapper.and(w -> {
                w.like("bom_code", keyword);
                if (!itemIds.isEmpty()) {
                    w.or().in("parent_item_id", itemIds);
                }
            });
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        wrapper.orderByDesc("id");
        Page<Bom> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        Map<Long, Item> itemMap = itemMap(result.getRecords().stream()
                .map(Bom::getParentItemId).toList());
        List<BomVO> list = result.getRecords().stream()
                .map(bom -> toVO(bom, itemMap.get(bom.getParentItemId()), null))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public BomVO getBom(Long id) {
        Bom bom = getById(id);
        if (bom == null) {
            throw new ServiceException("BOM 不存在");
        }
        Item parent = itemMapper.selectById(bom.getParentItemId());
        List<BomItem> items = bomItemMapper.selectList(new QueryWrapper<BomItem>()
                .eq("bom_id", id).orderByAsc("sort_order", "id"));
        Map<Long, Item> itemMap = itemMap(items.stream().map(BomItem::getChildItemId).toList());
        Map<Long, Process> processMap = processMap(items.stream().map(BomItem::getProcessId).toList());
        List<BomItemVO> itemVOs = items.stream()
                .map(item -> toItemVO(item, itemMap.get(item.getChildItemId()), processMap.get(item.getProcessId())))
                .toList();
        return toVO(bom, parent, itemVOs);
    }

    @Override
    @Transactional
    public BomVO createBom(BomDTO dto) {
        if (count(new QueryWrapper<Bom>().eq("bom_code", dto.getBomCode())) > 0) {
            throw new ServiceException("BOM 编码已存在");
        }
        checkBomVersion(null, dto);
        Item parent = checkParentItem(dto.getParentItemId());
        Bom bom = new Bom();
        bom.setRecordId(RecordIdGenerator.generate("bom", dto.getBomCode()));
        apply(bom, dto);
        save(bom);
        replaceItems(bom.getId(), dto.getItems());
        return getBom(bom.getId());
    }

    @Override
    @Transactional
    public BomVO updateBom(Long id, BomDTO dto) {
        Bom bom = getById(id);
        if (bom == null) {
            throw new ServiceException("BOM 不存在");
        }
        if (!bom.getBomCode().equals(dto.getBomCode())
                && count(new QueryWrapper<Bom>().eq("bom_code", dto.getBomCode())) > 0) {
            throw new ServiceException("BOM 编码已存在");
        }
        checkBomVersion(id, dto);
        checkParentItem(dto.getParentItemId());
        apply(bom, dto);
        updateById(bom);
        replaceItems(id, dto.getItems());
        return getBom(id);
    }

    @Override
    @Transactional
    public void deleteBom(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("BOM 不存在");
        }
        bomItemMapper.delete(new QueryWrapper<BomItem>().eq("bom_id", id));
        removeById(id);
    }

    @Override
    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new ServiceException("请选择要删除的 BOM");
        }
        for (Long id : ids) {
            deleteBom(id);
        }
    }

    private void checkBomVersion(Long id, BomDTO dto) {
        QueryWrapper<Bom> wrapper = new QueryWrapper<Bom>()
                .eq("parent_item_id", dto.getParentItemId())
                .eq("version", dto.getVersion() == null ? "1.0" : dto.getVersion());
        if (id != null) {
            wrapper.ne("id", id);
        }
        if (count(wrapper) > 0) {
            throw new ServiceException("该产品同一版本 BOM 已存在");
        }
    }

    private Item checkParentItem(Long parentItemId) {
        Item item = itemMapper.selectById(parentItemId);
        if (item == null) {
            throw new ServiceException("父件物料不存在");
        }
        return item;
    }

    private void replaceItems(Long bomId, List<BomItemDTO> items) {
        bomItemMapper.delete(new QueryWrapper<BomItem>().eq("bom_id", bomId));
        if (items == null || items.isEmpty()) {
            throw new ServiceException("BOM 至少需要一个子件");
        }
        Set<Long> childIds = new HashSet<>();
        int sort = 0;
        for (BomItemDTO dto : items) {
            if (!childIds.add(dto.getChildItemId())) {
                throw new ServiceException("子件重复：" + dto.getChildItemId());
            }
            if (itemMapper.selectById(dto.getChildItemId()) == null) {
                throw new ServiceException("子件物料不存在：" + dto.getChildItemId());
            }
            if (dto.getProcessId() != null && processMapper.selectById(dto.getProcessId()) == null) {
                throw new ServiceException("工序不存在：" + dto.getProcessId());
            }
            BomItem item = new BomItem();
            item.setBomId(bomId);
            item.setChildItemId(dto.getChildItemId());
            item.setQuantity(dto.getQuantity());
            item.setLossRate(dto.getLossRate() == null ? BigDecimal.ZERO : dto.getLossRate());
            item.setProcessId(dto.getProcessId());
            item.setSortOrder(dto.getSortOrder() == null ? sort++ : dto.getSortOrder());
            item.setRemark(dto.getRemark());
            bomItemMapper.insert(item);
        }
    }

    private void apply(Bom bom, BomDTO dto) {
        bom.setBomCode(dto.getBomCode());
        bom.setParentItemId(dto.getParentItemId());
        bom.setVersion(dto.getVersion() == null ? "1.0" : dto.getVersion());
        bom.setOutputQty(dto.getOutputQty() == null ? BigDecimal.ONE : dto.getOutputQty());
        bom.setOutputUnit(dto.getOutputUnit());
        bom.setStatus(dto.getStatus() == null ? 0 : dto.getStatus());
        bom.setEffectiveDate(dto.getEffectiveDate());
        bom.setExpireDate(dto.getExpireDate());
        bom.setRemark(dto.getRemark());
    }

    private Map<Long, Item> itemMap(List<Long> ids) {
        Map<Long, Item> map = new HashMap<>();
        List<Long> distinct = ids.stream().filter(java.util.Objects::nonNull).distinct().toList();
        if (!distinct.isEmpty()) {
            itemMapper.selectBatchIds(distinct).forEach(item -> map.put(item.getId(), item));
        }
        return map;
    }

    private Map<Long, Process> processMap(List<Long> ids) {
        Map<Long, Process> map = new HashMap<>();
        List<Long> distinct = ids.stream().filter(java.util.Objects::nonNull).distinct().toList();
        if (!distinct.isEmpty()) {
            processMapper.selectBatchIds(distinct).forEach(process -> map.put(process.getId(), process));
        }
        return map;
    }

    private BomVO toVO(Bom bom, Item parent, List<BomItemVO> items) {
        BomVO vo = new BomVO();
        vo.setId(bom.getId());
        vo.setRecordId(bom.getRecordId());
        vo.setBomCode(bom.getBomCode());
        vo.setParentItemId(bom.getParentItemId());
        if (parent != null) {
            vo.setParentItemCode(parent.getItemCode());
            vo.setParentItemName(parent.getItemName());
        }
        vo.setVersion(bom.getVersion());
        vo.setOutputQty(bom.getOutputQty());
        vo.setOutputUnit(bom.getOutputUnit());
        vo.setStatus(bom.getStatus());
        vo.setEffectiveDate(bom.getEffectiveDate());
        vo.setExpireDate(bom.getExpireDate());
        vo.setRemark(bom.getRemark());
        vo.setCreatedAt(bom.getCreatedAt());
        vo.setItems(items);
        return vo;
    }

    private BomItemVO toItemVO(BomItem item, Item child, Process process) {
        BomItemVO vo = new BomItemVO();
        vo.setId(item.getId());
        vo.setChildItemId(item.getChildItemId());
        if (child != null) {
            vo.setChildItemCode(child.getItemCode());
            vo.setChildItemName(child.getItemName());
            vo.setUnit(child.getUnit());
        }
        vo.setQuantity(item.getQuantity());
        vo.setLossRate(item.getLossRate());
        vo.setProcessId(item.getProcessId());
        if (process != null) {
            vo.setProcessName(process.getProcessName());
        }
        vo.setSortOrder(item.getSortOrder());
        vo.setRemark(item.getRemark());
        return vo;
    }
}
