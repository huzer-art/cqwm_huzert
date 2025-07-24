package com.sky.mapper;

import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface SetmealdishMapper {

    /**
     * 查询对应的套餐内id
     */

    List<Long> getStemealIdsByDishId(List<Long> dishIds);


    void insertBatch(List<SetmealDish> setmealDishes);

    @Delete("delete from setmeal_dish where setmeal_id=#{stemealId}")
    void deleteBySetmealId(Long stemealId);

    @Update("update setmeal set status=#{status} where id=#{id}")
    void updateStatusById(Long id, Integer status);

    @Select("select * from setmeal_dish where setmeal_id=#{setmealId}")
    List<SetmealDish> getDishsBysetmealId(Long setmealId);
}
