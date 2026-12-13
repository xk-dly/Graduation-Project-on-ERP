package com.sistaaa.erp.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.SupplierDTO;
import com.sistaaa.erp.masterdata.entity.Supplier;
import com.sistaaa.erp.masterdata.mapper.SupplierMapper;
import com.sistaaa.erp.masterdata.service.SupplierService;
import com.sistaaa.erp.masterdata.vo.SupplierVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, Supplier> implements SupplierService {

    @Override
    public PageResult<SupplierVO> pageSuppliers(PageQueryDTO query) {
        QueryWrapper<Supplier> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like("supplier_code", keyword)
                    .or().like("supplier_name", keyword)
                    .or().like("contact_person", keyword));
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        wrapper.orderByDesc("id");
        Page<Supplier> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<SupplierVO> list = result.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public SupplierVO createSupplier(SupplierDTO dto) {
        if (count(new QueryWrapper<Supplier>().eq("supplier_code", dto.getSupplierCode())) > 0) {
            throw new ServiceException("供应商编码已存在");
        }
        Supplier supplier = new Supplier();
        supplier.setRecordId(RecordIdGenerator.generate("suppliers", dto.getSupplierCode()));
        apply(supplier, dto);
        save(supplier);
        return toVO(supplier);
    }

    @Override
    @Transactional
    public SupplierVO updateSupplier(Long id, SupplierDTO dto) {
        Supplier supplier = getById(id);
        if (supplier == null) {
            throw new ServiceException("供应商不存在");
        }
        if (!supplier.getSupplierCode().equals(dto.getSupplierCode())
                && count(new QueryWrapper<Supplier>().eq("supplier_code", dto.getSupplierCode())) > 0) {
            throw new ServiceException("供应商编码已存在");
        }
        apply(supplier, dto);
        updateById(supplier);
        return toVO(supplier);
    }

    @Override
    @Transactional
    public void deleteSupplier(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("供应商不存在");
        }
        removeById(id);
    }

    private void apply(Supplier supplier, SupplierDTO dto) {
        supplier.setSupplierCode(dto.getSupplierCode());
        supplier.setSupplierName(dto.getSupplierName());
        supplier.setContactPerson(dto.getContactPerson());
        supplier.setPhone(dto.getPhone());
        supplier.setEmail(dto.getEmail());
        supplier.setAddress(dto.getAddress());
        supplier.setPaymentTerms(dto.getPaymentTerms());
        supplier.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        supplier.setRemark(dto.getRemark());
    }

    private SupplierVO toVO(Supplier supplier) {
        SupplierVO vo = new SupplierVO();
        vo.setId(supplier.getId());
        vo.setRecordId(supplier.getRecordId());
        vo.setSupplierCode(supplier.getSupplierCode());
        vo.setSupplierName(supplier.getSupplierName());
        vo.setContactPerson(supplier.getContactPerson());
        vo.setPhone(supplier.getPhone());
        vo.setEmail(supplier.getEmail());
        vo.setAddress(supplier.getAddress());
        vo.setPaymentTerms(supplier.getPaymentTerms());
        vo.setStatus(supplier.getStatus());
        vo.setRemark(supplier.getRemark());
        return vo;
    }
}
