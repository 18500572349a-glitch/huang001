package com.example.demo001.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo001.entity.Category;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}