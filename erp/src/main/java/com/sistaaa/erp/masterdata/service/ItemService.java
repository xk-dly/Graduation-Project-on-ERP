package com.sistaaa.erp.masterdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.masterdata.dto.ItemDTO;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.vo.ImportResultVO;
import com.sistaaa.erp.masterdata.vo.ItemVO;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ItemService extends IService<Item> {

    PageResult<ItemVO> pageItems(PageQueryDTO query);

    ItemVO getItem(Long id);

    ItemVO createItem(ItemDTO dto);

    ItemVO updateItem(Long id, ItemDTO dto);

    void deleteItem(Long id);

    void batchDelete(List<Long> ids);

    void batchStatus(List<Long> ids, Integer status);

    void downloadTemplate(HttpServletResponse response) throws IOException;

    ImportResultVO importItems(MultipartFile file, Long operatorId);
}
