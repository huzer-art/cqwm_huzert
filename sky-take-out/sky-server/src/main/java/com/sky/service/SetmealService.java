package com.sky.service;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.vo.SetmealVO;

import java.util.List;

public interface SetmealService {
    PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO);

    void addSetmeal(SetmealDTO setmealDTO);

    SetmealVO getSetmeal(Long id);

    void deleteById(List<Long> ids);

    SetmealDTO updateSetmeal(SetmealDTO setmealDTO);

    void updateStatusById(Long id, Integer status);
}
