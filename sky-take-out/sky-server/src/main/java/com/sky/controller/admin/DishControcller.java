package com.sky.controller.admin;


import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜品相关接口
 */
@Slf4j
@RestController
@RequestMapping("/admin/dish")
@Api(tags ="菜品相关接口")
public class DishControcller {

    @Autowired
    private DishService dishService;
    /*@Autowired
    private DishPageQueryDTO dishPageQueryDTO;*/
    @Autowired//修改菜品信息时同步修改缓存
    private RedisTemplate redisTemplate;

    //新增菜品
    @ApiOperation("新增菜品")
    @PostMapping
    public Result saveDish(@RequestBody DishDTO dishDTO) {
        log.info("新增菜品：{}",dishDTO);

        dishService.saveWithFlavor(dishDTO);
        //清理缓存数据
        String key = "dish_" + dishDTO.getCategoryId();
        cleanCache(key);

        return Result.success();
    }


    /**
     * 分页查询
     */
    @GetMapping("/page")
    @ApiOperation("菜品分页查询")
    public Result<PageResult> pageDish(DishPageQueryDTO dishPageQueryDTO) {

        PageResult pageResult=dishService.pageQuery(dishPageQueryDTO);

        return Result.success(pageResult);
    }


    /**
     * 删除菜品
     */
    @ApiOperation("删除菜品")
    @DeleteMapping
    public Result deleteDish(@RequestParam List<Long> ids) {// huzer
        log.info("dishIds:{}",ids);
        dishService.dishDelete(ids);

        //批量删除难处理，直接将所有dish_删除
        cleanCache("*dish_*");
        return Result.success();
    }

    /**
     * 修改菜单表单映射
     *
     */
    @GetMapping("/{id}")
    @ApiOperation("查询单个菜品")
    public Result getDishById(@PathVariable Long id) {
        log.info("根据id查询：{}",id);
        DishVO dishVO= dishService.getDishById(id);
        return Result.success(dishVO);
    }




    /**
     * 菜品停售、起售
     */
    @PostMapping("/status/{status}")
    @ApiOperation("菜品停售、起售")
    public Result updateDish(@PathVariable Integer status,Long id) {
        dishService.updateStatus(status,id);
        cleanCache("*dish_*");
        return Result.success();
    }

    /**
     * 修改菜品信息
     */
    @PutMapping
    @ApiOperation("修改菜品信息")
    public Result updateDish(@RequestBody DishDTO dishDTO) {
        dishService.update(dishDTO);
        //修改菜品分类操作难处理，直接将所有dish_删除
        cleanCache("*dish_*");
        return Result.success();
    }


    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    public Result<List<Dish>> list(Long categoryId){
        List<Dish> list = dishService.list(categoryId);
        return Result.success(list);
    }

    private void cleanCache(String pattern){
        redisTemplate.delete(redisTemplate.keys(pattern) );
    }
}
