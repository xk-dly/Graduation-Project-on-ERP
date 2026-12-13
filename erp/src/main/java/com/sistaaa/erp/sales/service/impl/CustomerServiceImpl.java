package com.sistaaa.erp.sales.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.sales.dto.CustomerDTO;
import com.sistaaa.erp.sales.dto.SalesQueryDTO;
import com.sistaaa.erp.sales.entity.Customer;
import com.sistaaa.erp.sales.mapper.CustomerMapper;
import com.sistaaa.erp.sales.service.CustomerService;
import com.sistaaa.erp.sales.vo.CustomerVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer>
        implements CustomerService {

    @Override
    public PageResult<CustomerVO> pageCustomers(SalesQueryDTO query) {
        QueryWrapper<Customer> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like("customer_code", query.getKeyword().trim())
                    .or().like("customer_name", query.getKeyword().trim())
                    .or().like("contact_person", query.getKeyword().trim()));
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        wrapper.orderByDesc("id");
        Page<Customer> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<CustomerVO> list = result.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public CustomerVO createCustomer(CustomerDTO dto) {
        if (count(new QueryWrapper<Customer>().eq("customer_code", dto.getCustomerCode())) > 0) {
            throw new ServiceException("客户编码已存在");
        }
        Customer customer = new Customer();
        customer.setRecordId(RecordIdGenerator.generate("customers", dto.getCustomerCode()));
        apply(customer, dto);
        save(customer);
        return toVO(customer);
    }

    @Override
    @Transactional
    public CustomerVO updateCustomer(Long id, CustomerDTO dto) {
        Customer customer = getById(id);
        if (customer == null) {
            throw new ServiceException("客户不存在");
        }
        if (!customer.getCustomerCode().equals(dto.getCustomerCode())
                && count(new QueryWrapper<Customer>().eq("customer_code", dto.getCustomerCode())) > 0) {
            throw new ServiceException("客户编码已存在");
        }
        apply(customer, dto);
        updateById(customer);
        return toVO(customer);
    }

    @Override
    @Transactional
    public void deleteCustomer(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("客户不存在");
        }
        removeById(id);
    }

    private void apply(Customer customer, CustomerDTO dto) {
        customer.setCustomerCode(dto.getCustomerCode());
        customer.setCustomerName(dto.getCustomerName());
        customer.setContactPerson(dto.getContactPerson());
        customer.setPhone(dto.getPhone());
        customer.setEmail(dto.getEmail());
        customer.setAddress(dto.getAddress());
        customer.setCreditLimit(dto.getCreditLimit() == null ? BigDecimal.ZERO : dto.getCreditLimit());
        customer.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        customer.setRemark(dto.getRemark());
    }

    private CustomerVO toVO(Customer customer) {
        CustomerVO vo = new CustomerVO();
        vo.setId(customer.getId());
        vo.setRecordId(customer.getRecordId());
        vo.setCustomerCode(customer.getCustomerCode());
        vo.setCustomerName(customer.getCustomerName());
        vo.setContactPerson(customer.getContactPerson());
        vo.setPhone(customer.getPhone());
        vo.setEmail(customer.getEmail());
        vo.setAddress(customer.getAddress());
        vo.setCreditLimit(customer.getCreditLimit());
        vo.setStatus(customer.getStatus());
        vo.setRemark(customer.getRemark());
        return vo;
    }
}
