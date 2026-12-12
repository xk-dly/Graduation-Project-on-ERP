package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.Bom;
import com.sistaaa.erp.entity.Items;
import com.sistaaa.erp.entity.ProductionEquipment;
import com.sistaaa.erp.mapper.BomMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IBomService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.service.IItemsService;
import com.sistaaa.erp.service.IProductionEquipmentService;
import com.sistaaa.erp.service.assembler.Assembler;
import com.sistaaa.erp.vo.BomItemsVo;
import com.sistaaa.erp.vo.BomVO;
import com.sistaaa.erp.vo.itemPE;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * <p>
 * BOM 表（父件与子件的关系） 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class BomServiceImpl extends ServiceImpl<BomMapper, Bom> implements IBomService {

    @Autowired
    private BomMapper bomMapper;
    @Autowired
    private IItemsService itemsService;
    @Autowired
    private IProductionEquipmentService productionEquipmentService;

    private Assembler assembler;


    @Override
    public List<Bom> findAll() {
        return list();
    }

    @Override
    public List<BomItemsVo> getAll() {
//        return bomMapper.selectBomDetail();
        List<BomItemsVo> bomItemsVoList = new ArrayList<>();
        List<Bom> bom = findAll();
//        List<Bom> bom = findAll().stream()
//                .sorted(Comparator.comparing(Bom::getParentItemId))  //排序比较器，加reversed倒序
//                .toList();  //返回新的列表
//        bom.forEach(System.out::println);

        Map<Integer, List<Bom>> map = new HashMap<>();
        for (Bom b : bom) {
            map.computeIfAbsent(b.getParentItemId(), k -> new ArrayList<>()).add(b);    // 按照parentId分类
        }
        map.forEach((k, v) -> {
            System.out.println(k);
            System.out.println(v);
            System.out.println("````````````````");
            // 添加主表
//            assembler.toBomItemsVo(v);

            // 添加子表


        });




        return bomItemsVoList;
    }

    @Override
    public boolean addBom(Bom bom) {
        return save(bom);
    }

    @Override
    public boolean updateBom(Bom bom) {
        if (bom.getBomId() == null || bom.getBomId().toString().trim().isEmpty()) {
            throw new ServiceException("BOM ID不能为空");
        }
        return updateById(bom);
    }

    @Override
    public boolean deleteBom(Integer id) {
        return removeById(id);
    }

}
