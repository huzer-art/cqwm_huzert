package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SetmealdishMapper {

    /**
     * 查询对应的套餐内id
     */

    List<Long> getStemealIdsByDishId(List<Long> dishIds);
}
