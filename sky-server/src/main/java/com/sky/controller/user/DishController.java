package com.sky.controller.user;

import com.sky.constant.StatusConstant;
import com.sky.entity.Dish;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@RestController("userDishController")
@RequestMapping("/user/dish")
@Slf4j
@Api(tags = "C端-菜品浏览接口")
public class DishController {

    @Autowired
    private DishService dishService;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    //随机数生成器，用于设置缓存的随机过期时间（解决缓存雪崩）
    private static final Random random = new Random();

    /**
     * 根据分类id查询菜品
     *
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    public Result<List<DishVO>> list(Long categoryId) {
        //构建redis中缓存key
        String key = "dish_" + categoryId;

        //1.查询缓存 缓存为空也返回，防止缓存穿透
        List<DishVO> list = (List<DishVO>) redisTemplate.opsForValue().get(key);
        if (list != null) {
            return Result.success(list);
        }

        //2.缓存未命中，使用redisson创建分布式锁防止缓存击穿
        String lockKey = "lock:dish_" + categoryId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            //尝试获取分布式锁，最多等待5秒，锁自动释放时间10秒
            boolean isLocked = lock.tryLock(5, 10, TimeUnit.SECONDS);

            //3.获取锁失败,其他线程正在查询数据库,短暂等待后再次擦查询缓存
            if (!isLocked) {
                Thread.sleep(100);
                list = (List<DishVO>) redisTemplate.opsForValue().get(key);
                return Result.success(list);
            }

            //4.获取锁成功,直接从数据库查询
            try {
                //双重检查,防止重复查询数据库
                list = (List<DishVO>) redisTemplate.opsForValue().get(key);
                if (list != null) {
                    return Result.success(list);
                }
                //查询数据库
                Dish dish = new Dish();
                dish.setCategoryId(categoryId);
                dish.setStatus(StatusConstant.ENABLE);
                list = dishService.listWithFlavor(dish);

                //更新缓存
                //如果数据库中也没有数据,缓存空列表,解决缓存穿透，并设置较短过期时间,避免一直占用redis内存
                if (list == null || list.isEmpty()) {
                    redisTemplate.opsForValue().set(key, new ArrayList<>(), 5, TimeUnit.MINUTES);
                } else {
                    //如果数据库有数据
                    //则缓存真实数据,并设置随机过期时间,解决缓存雪崩
                    int expireTime = 30 + random.nextInt(10);
                    redisTemplate.opsForValue().set(key, list, expireTime, TimeUnit.MINUTES);
                }

                return Result.success(list);
            } finally {
                //释放锁
                lock.unlock();
            }
        } catch (InterruptedException e) {
            log.error("获取分布式锁异常", e);
            //先恢复线程的中断状态
            Thread.currentThread().interrupt();
            //异常情况直接查数据库
            Dish dish = new Dish();
            dish.setCategoryId(categoryId);
            dish.setStatus(StatusConstant.ENABLE);
            list = dishService.listWithFlavor(dish);
            return Result.success(list);
        }
    }
}
