package com.sistaaa.erp.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.masterdata.dto.ItemDTO;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.entity.Bom;
import com.sistaaa.erp.masterdata.entity.BomItem;
import com.sistaaa.erp.masterdata.entity.ImportBatch;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.ItemCategory;
import com.sistaaa.erp.masterdata.entity.ProcessRoute;
import com.sistaaa.erp.masterdata.mapper.BomItemMapper;
import com.sistaaa.erp.masterdata.mapper.ImportBatchMapper;
import com.sistaaa.erp.masterdata.mapper.ItemCategoryMapper;
import com.sistaaa.erp.masterdata.mapper.ItemMapper;
import com.sistaaa.erp.masterdata.mapper.MasterBomMapper;
import com.sistaaa.erp.masterdata.mapper.ProcessRouteMapper;
import com.sistaaa.erp.masterdata.service.ItemService;
import com.sistaaa.erp.masterdata.vo.ImportResultVO;
import com.sistaaa.erp.masterdata.vo.ItemVO;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ItemServiceImpl extends ServiceImpl<ItemMapper, Item> implements ItemService {

    private static final String[] TEMPLATE_HEADERS = {
            "物料编码", "物料名称", "分类编码", "物料类型", "规格型号",
            "单位", "参考采购价", "参考销售价", "安全库存", "状态"
    };

    private final ItemCategoryMapper categoryMapper;
    private final MasterBomMapper bomMapper;
    private final BomItemMapper bomItemMapper;
    private final ProcessRouteMapper processRouteMapper;
    private final ImportBatchMapper importBatchMapper;

    public ItemServiceImpl(ItemCategoryMapper categoryMapper,
                           MasterBomMapper bomMapper,
                           BomItemMapper bomItemMapper,
                           ProcessRouteMapper processRouteMapper,
                           ImportBatchMapper importBatchMapper) {
        this.categoryMapper = categoryMapper;
        this.bomMapper = bomMapper;
        this.bomItemMapper = bomItemMapper;
        this.processRouteMapper = processRouteMapper;
        this.importBatchMapper = importBatchMapper;
    }

    @Override
    public PageResult<ItemVO> pageItems(PageQueryDTO query) {
        QueryWrapper<Item> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like("item_code", keyword).or().like("item_name", keyword));
        }
        if (query.getCategoryId() != null) {
            wrapper.eq("category_id", query.getCategoryId());
        }
        if (query.getItemType() != null) {
            wrapper.eq("item_type", query.getItemType());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        wrapper.orderByDesc("id");
        Page<Item> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        Map<Long, String> categoryNames = categoryNameMap();
        List<ItemVO> list = result.getRecords().stream()
                .map(item -> toVO(item, categoryNames.get(item.getCategoryId())))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public ItemVO getItem(Long id) {
        Item item = getById(id);
        if (item == null) {
            throw new ServiceException("物料不存在");
        }
        return toVO(item, categoryName(item.getCategoryId()));
    }

    @Override
    @Transactional
    public ItemVO createItem(ItemDTO dto) {
        Item existing = baseMapper.selectByCodeIncludeDeleted(dto.getItemCode());
        if (existing != null && (existing.getIsDeleted() == null || existing.getIsDeleted() == 0)) {
            throw new ServiceException("物料编码已存在");
        }
        checkCategory(dto.getCategoryId());
        Item item;
        if (existing != null) {
            baseMapper.reviveById(existing.getId());
            item = getById(existing.getId());
        } else {
            item = new Item();
            item.setRecordId(RecordIdGenerator.generate("items", dto.getItemCode()));
        }
        apply(item, dto);
        if (existing != null) {
            updateById(item);
        } else {
            save(item);
        }
        return toVO(item, categoryName(item.getCategoryId()));
    }

    @Override
    @Transactional
    public ItemVO updateItem(Long id, ItemDTO dto) {
        Item item = getById(id);
        if (item == null) {
            throw new ServiceException("物料不存在");
        }
        if (!item.getItemCode().equals(dto.getItemCode())) {
            Item existing = baseMapper.selectByCodeIncludeDeleted(dto.getItemCode());
            if (existing != null && !existing.getId().equals(id)) {
                throw new ServiceException("物料编码已存在");
            }
        }
        checkCategory(dto.getCategoryId());
        apply(item, dto);
        updateById(item);
        return toVO(item, categoryName(item.getCategoryId()));
    }

    @Override
    @Transactional
    public void deleteItem(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("物料不存在");
        }
        if (bomMapper.selectCount(new QueryWrapper<Bom>().eq("parent_item_id", id)) > 0
                || bomItemMapper.selectCount(new QueryWrapper<BomItem>().eq("child_item_id", id)) > 0) {
            throw new ServiceException("物料已被 BOM 引用，不能删除");
        }
        if (processRouteMapper.selectCount(new QueryWrapper<ProcessRoute>().eq("item_id", id)) > 0) {
            throw new ServiceException("物料已被工艺路线引用，不能删除");
        }
        removeById(id);
    }

    @Override
    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new ServiceException("请选择要删除的物料");
        }
        for (Long id : ids) {
            deleteItem(id);
        }
    }

    @Override
    @Transactional
    public void batchStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            throw new ServiceException("请选择物料");
        }
        int value = status != null && status == 0 ? 0 : 1;
        for (Long id : ids) {
            Item item = getById(id);
            if (item == null) {
                continue;
            }
            item.setStatus(value);
            updateById(item);
        }
    }

    @Override
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("物料导入");
            Row header = sheet.createRow(0);
            for (int i = 0; i < TEMPLATE_HEADERS.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(TEMPLATE_HEADERS[i]);
            }
            int[] widths = {18, 24, 14, 14, 24, 10, 14, 14, 14, 10};
            for (int i = 0; i < widths.length; i++) {
                sheet.setColumnWidth(i, widths[i] * 256);
            }
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            String fileName = URLEncoder.encode("items-import-template.xlsx", StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);
            try (OutputStream output = response.getOutputStream()) {
                workbook.write(output);
            }
        }
    }

    @Override
    @Transactional
    public ImportResultVO importItems(MultipartFile file, Long operatorId) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("请上传 Excel 文件");
        }
        List<String> errors = new ArrayList<>();
        int total = 0;
        int success = 0;
        int fail = 0;
        try (InputStream input = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(input)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null || sheet.getLastRowNum() < 1) {
                throw new ServiceException("Excel 没有数据行");
            }
            DataFormatter formatter = new DataFormatter();
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (isBlankRow(row, formatter)) {
                    continue;
                }
                total++;
                try {
                    importRow(row, formatter);
                    success++;
                } catch (Exception e) {
                    fail++;
                    errors.add("第 " + (rowIndex + 1) + " 行：" + safeMessage(e));
                }
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("解析 Excel 失败：" + e.getMessage());
        }

        String batchNo = "IMP" + System.currentTimeMillis();
        ImportBatch batch = new ImportBatch();
        batch.setRecordId(RecordIdGenerator.generate("import_batches", batchNo));
        batch.setBatchNo(batchNo);
        batch.setModule("items");
        batch.setFileName(file.getOriginalFilename());
        batch.setTemplateType("item");
        batch.setTotalRows(total);
        batch.setSuccessRows(success);
        batch.setFailRows(fail);
        batch.setStatus(fail == 0 ? 1 : success == 0 ? 3 : 2);
        batch.setErrorDetail(errorsJson(errors));
        batch.setOperatorId(operatorId);
        batch.setCreatedAt(LocalDateTime.now());
        batch.setUpdatedAt(LocalDateTime.now());
        importBatchMapper.insert(batch);

        ImportResultVO result = new ImportResultVO();
        result.setBatchNo(batchNo);
        result.setTotal(total);
        result.setSuccess(success);
        result.setFail(fail);
        result.setErrors(errors);
        return result;
    }

    private void importRow(Row row, DataFormatter formatter) {
        String code = cell(row, 0, formatter);
        String name = cell(row, 1, formatter);
        String categoryCode = cell(row, 2, formatter);
        String typeText = cell(row, 3, formatter);
        String specification = cell(row, 4, formatter);
        String unit = cell(row, 5, formatter);
        String purchasePrice = cell(row, 6, formatter);
        String salePrice = cell(row, 7, formatter);
        String safetyStock = cell(row, 8, formatter);
        String statusText = cell(row, 9, formatter);

        if (!StringUtils.hasText(code)) {
            throw new ServiceException("物料编码不能为空");
        }
        if (!StringUtils.hasText(name)) {
            throw new ServiceException("物料名称不能为空");
        }
        if (!StringUtils.hasText(unit)) {
            throw new ServiceException("计量单位不能为空");
        }
        Long categoryId = null;
        if (StringUtils.hasText(categoryCode)) {
            ItemCategory category = categoryMapper.selectOne(new QueryWrapper<ItemCategory>()
                    .eq("category_code", categoryCode).last("LIMIT 1"));
            if (category == null) {
                throw new ServiceException("分类编码不存在：" + categoryCode);
            }
            categoryId = category.getId();
        }
        Item item = baseMapper.selectByCodeIncludeDeleted(code);
        boolean create = item == null;
        if (create) {
            item = new Item();
            item.setRecordId(RecordIdGenerator.generate("items", code));
        } else if (item.getIsDeleted() != null && item.getIsDeleted() == 1) {
            baseMapper.reviveById(item.getId());
            item.setIsDeleted(0);
        }
        item.setItemCode(code);
        item.setItemName(name);
        item.setCategoryId(categoryId);
        item.setItemType(parseItemType(typeText));
        item.setSpecification(specification);
        item.setUnit(unit);
        item.setPurchasePrice(parseDecimal(purchasePrice, "参考采购价"));
        item.setSalePrice(parseDecimal(salePrice, "参考销售价"));
        item.setCostPrice(item.getPurchasePrice());
        item.setSafetyStock(parseDecimal(safetyStock, "安全库存"));
        item.setStatus(parseStatus(statusText));
        if (create) {
            save(item);
        } else {
            updateById(item);
        }
    }

    private int parseItemType(String text) {
        if (!StringUtils.hasText(text)) {
            return 1;
        }
        String value = text.trim();
        return switch (value) {
            case "1", "原材料", "raw" -> 1;
            case "2", "半成品", "semi" -> 2;
            case "3", "成品", "finished" -> 3;
            case "4", "包装材料", "pack" -> 4;
            case "5", "其他", "other" -> 5;
            default -> throw new ServiceException("物料类型不正确：" + text);
        };
    }

    private int parseStatus(String text) {
        if (!StringUtils.hasText(text)) {
            return 1;
        }
        String value = text.trim();
        return switch (value) {
            case "1", "启用", "正常" -> 1;
            case "0", "停用", "禁用" -> 0;
            default -> throw new ServiceException("状态不正确：" + text);
        };
    }

    private BigDecimal parseDecimal(String text, String label) {
        if (!StringUtils.hasText(text)) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            throw new ServiceException(label + "格式不正确：" + text);
        }
    }

    private boolean isBlankRow(Row row, DataFormatter formatter) {
        if (row == null) {
            return true;
        }
        for (int i = 0; i < TEMPLATE_HEADERS.length; i++) {
            if (StringUtils.hasText(cell(row, i, formatter))) {
                return false;
            }
        }
        return true;
    }

    private String cell(Row row, int index, DataFormatter formatter) {
        if (row == null) {
            return "";
        }
        Cell cell = row.getCell(index);
        return cell == null ? "" : formatter.formatCellValue(cell).trim();
    }

    private String errorsJson(List<String> errors) {
        if (errors.isEmpty()) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < errors.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append('"').append(escapeJson(errors.get(i))).append('"');
        }
        return sb.append(']').toString();
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }

    private String safeMessage(Throwable error) {
        String message = error.getMessage();
        if (!StringUtils.hasText(message)) {
            message = error.getClass().getSimpleName();
        }
        message = message.replaceAll("[\\r\\n\\t]+", " ").trim();
        return message.length() > 200 ? message.substring(0, 200) : message;
    }

    private void apply(Item item, ItemDTO dto) {
        item.setItemCode(dto.getItemCode());
        item.setItemName(dto.getItemName());
        item.setCategoryId(dto.getCategoryId());
        item.setItemType(dto.getItemType());
        item.setSpecification(dto.getSpecification());
        item.setUnit(dto.getUnit());
        item.setPurchasePrice(dto.getPurchasePrice() == null ? BigDecimal.ZERO : dto.getPurchasePrice());
        item.setSalePrice(dto.getSalePrice() == null ? BigDecimal.ZERO : dto.getSalePrice());
        item.setCostPrice(dto.getCostPrice() == null ? item.getPurchasePrice() : dto.getCostPrice());
        item.setSafetyStock(dto.getSafetyStock() == null ? BigDecimal.ZERO : dto.getSafetyStock());
        item.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        item.setRemark(dto.getRemark());
    }

    private void checkCategory(Long categoryId) {
        if (categoryId != null && categoryMapper.selectById(categoryId) == null) {
            throw new ServiceException("物料分类不存在");
        }
    }

    private Map<Long, String> categoryNameMap() {
        Map<Long, String> map = new HashMap<>();
        categoryMapper.selectList(null).forEach(category -> map.put(category.getId(), category.getCategoryName()));
        return map;
    }

    private String categoryName(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        ItemCategory category = categoryMapper.selectById(categoryId);
        return category == null ? null : category.getCategoryName();
    }

    private ItemVO toVO(Item item, String categoryName) {
        ItemVO vo = new ItemVO();
        vo.setId(item.getId());
        vo.setRecordId(item.getRecordId());
        vo.setItemCode(item.getItemCode());
        vo.setItemName(item.getItemName());
        vo.setCategoryId(item.getCategoryId());
        vo.setCategoryName(categoryName);
        vo.setItemType(item.getItemType());
        vo.setSpecification(item.getSpecification());
        vo.setUnit(item.getUnit());
        vo.setPurchasePrice(item.getPurchasePrice());
        vo.setSalePrice(item.getSalePrice());
        vo.setCostPrice(item.getCostPrice());
        vo.setSafetyStock(item.getSafetyStock());
        vo.setStatus(item.getStatus());
        vo.setRemark(item.getRemark());
        vo.setCreatedAt(item.getCreatedAt());
        return vo;
    }
}
