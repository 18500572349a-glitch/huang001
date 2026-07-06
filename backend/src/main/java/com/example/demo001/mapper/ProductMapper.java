package com.example.demo001.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo001.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    // 复杂多表查询可在这里写SQL，或直接在Service用QueryWrapper
}