package com.sistaaa.erp.sales.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.sales.dto.CustomerDTO;
import com.sistaaa.erp.sales.dto.SalesQueryDTO;
import com.sistaaa.erp.sales.entity.Customer;
import com.sistaaa.erp.sales.vo.CustomerVO;

public interface CustomerService extends IService<Customer> {

    PageResult<CustomerVO> pageCustomers(SalesQueryDTO query);

    CustomerVO createCustomer(CustomerDTO dto);

    CustomerVO updateCustomer(Long id, CustomerDTO dto);

    void deleteCustomer(Long id);
}
