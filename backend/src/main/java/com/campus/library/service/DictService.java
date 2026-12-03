package com.campus.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.library.common.BizException;
import com.campus.library.entity.SysDict;
import com.campus.library.mapper.SysDictMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 数据字典服务：借期、续借次数、罚金规则等参数集中在此读取，
 * 修改配置无需重新编译代码。
 */
@Service
public class DictService {

    private final SysDictMapper dictMapper;

    public DictService(SysDictMapper dictMapper) {
        this.dictMapper = dictMapper;
    }

    public List<SysDict> listByType(String dictType) {
        return dictMapper.selectList(new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getDictType, dictType)
                .orderByAsc(SysDict::getSortNo));
    }

    public List<SysDict> listAll() {
        return dictMapper.selectList(new LambdaQueryWrapper<SysDict>()
                .orderByAsc(SysDict::getDictType)
                .orderByAsc(SysDict::getSortNo));
    }

    public String getValue(String dictType, String label, String defaultValue) {
        SysDict dict = dictMapper.selectOne(new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getDictType, dictType)
                .eq(SysDict::getDictLabel, label)
                .last("limit 1"));
        if (dict == null || dict.getDictValue() == null || dict.getDictValue().isBlank()) {
            return defaultValue;
        }
        return dict.getDictValue().trim();
    }

    public int getInt(String dictType, String label, int defaultValue) {
        try {
            return Integer.parseInt(getValue(dictType, label, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public BigDecimal getDecimal(String dictType, String label, BigDecimal defaultValue) {
        try {
            return new BigDecimal(getValue(dictType, label, defaultValue.toPlainString()));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public void save(SysDict dict) {
        validate(dict, null);
        dictMapper.insert(dict);
    }

    public void update(SysDict dict) {
        if (dict.getId() == null) {
            throw new BizException("字典项 id 不能为空");
        }
        validate(dict, dict.getId());
        dictMapper.updateById(dict);
    }

    public void delete(Long id) {
        dictMapper.deleteById(id);
    }

    private void validate(SysDict dict, Long excludeId) {
        if (dict.getDictType() == null || dict.getDictType().isBlank()
                || dict.getDictLabel() == null || dict.getDictLabel().isBlank()
                || dict.getDictValue() == null || dict.getDictValue().isBlank()) {
            throw new BizException("字典类型、标签、值均不能为空");
        }
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getDictType, dict.getDictType())
                .eq(SysDict::getDictValue, dict.getDictValue());
        if (excludeId != null) {
            wrapper.ne(SysDict::getId, excludeId);
        }
        if (dictMapper.selectCount(wrapper) > 0) {
            throw new BizException("同一字典类型下已存在相同的值");
        }
    }
}
