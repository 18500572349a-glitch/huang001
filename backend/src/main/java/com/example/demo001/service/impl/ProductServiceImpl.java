package com.example.demo001.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo001.common.TradeStatus;
import com.example.demo001.entity.Category;
import com.example.demo001.entity.Product;
import com.example.demo001.entity.User;
import com.example.demo001.mapper.CategoryMapper;
import com.example.demo001.mapper.ProductMapper;
import com.example.demo001.mapper.UserMapper;
import com.example.demo001.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private ProductMapper productMapper;

    @Override
    public Page<Product> getProductList(int page, int size) {
        Page<Product> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, TradeStatus.PRODUCT_ON_SALE)
                .orderByDesc(Product::getCreateTime);
        return productMapper.selectPage(pageObj, wrapper);
    }

    @Override
    public boolean publishProduct(Product product) {
        // 新发布商品先进入待审核，管理员审核通过后才会出现在前台。
        product.setStatus(TradeStatus.PRODUCT_PENDING_AUDIT);
        product.setViewCount(0);
        product.setHotFlag(false);
        product.setRecommendFlag(false);
        return productMapper.insert(product) > 0;
    }

    @Override
    public Product getDetail(Long id) {
        // 进入详情页时增加浏览量，便于热门商品排序。
        productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, id)
                .setSql("view_count = view_count + 1"));

        Product product = productMapper.selectById(id);
        if (product != null && product.getUserId() != null) {
            User user = userMapper.selectById(product.getUserId());
            product.setUser(user);
        }
        return product;
    }

    @Override
    public List<Product> getLatestProducts(int limit) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, TradeStatus.PRODUCT_ON_SALE)
                .orderByDesc(Product::getCreateTime)
                .last("LIMIT " + limit);
        return productMapper.selectList(wrapper);
    }

    @Override
    public List<Product> getHotProducts(int limit) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, TradeStatus.PRODUCT_ON_SALE)
                .eq(Product::getHotFlag, true)
                .orderByDesc(Product::getViewCount)
                .orderByDesc(Product::getCreateTime)
                .last("LIMIT " + limit);
        return productMapper.selectList(wrapper);
    }

    @Override
    public List<Product> getFeaturedRecommendProducts(int limit) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, TradeStatus.PRODUCT_ON_SALE)
                .eq(Product::getRecommendFlag, true)
                .orderByDesc(Product::getCreateTime)
                .last("LIMIT " + limit);
        return productMapper.selectList(wrapper);
    }

    @Override
    public Page<Product> getProductList(int page, int size, Integer categoryId, String keyword) {
        return getProductList(page, size, categoryId, keyword, null, null, null, null, null);
    }

    @Override
    public Page<Product> getProductList(int page,
                                        int size,
                                        Integer categoryId,
                                        String keyword,
                                        BigDecimal minPrice,
                                        BigDecimal maxPrice,
                                        Integer condition,
                                        Integer tradeType,
                                        String sort) {
        Page<Product> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, TradeStatus.PRODUCT_ON_SALE);
        if (categoryId != null && categoryId > 0) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            String text = keyword.trim();
            wrapper.and(item -> item.like(Product::getTitle, text).or().like(Product::getDescription, text));
        }
        if (minPrice != null) {
            wrapper.ge(Product::getPrice, minPrice);
        }
        if (maxPrice != null) {
            wrapper.le(Product::getPrice, maxPrice);
        }
        if (condition != null && condition > 0) {
            wrapper.eq(Product::getCondition, condition);
        }
        if (tradeType != null && tradeType > 0) {
            wrapper.eq(Product::getTradeType, tradeType);
        }
        if ("hot".equals(sort)) {
            wrapper.orderByDesc(Product::getViewCount).orderByDesc(Product::getFavoriteCount);
        } else if ("cheap".equals(sort)) {
            wrapper.orderByAsc(Product::getPrice);
        } else if ("expensive".equals(sort)) {
            wrapper.orderByDesc(Product::getPrice);
        } else if ("recommend".equals(sort)) {
            wrapper.orderByDesc(Product::getRecommendFlag).orderByDesc(Product::getFavoriteCount);
        }
        wrapper.orderByDesc(Product::getCreateTime);
        return productMapper.selectPage(pageObj, wrapper);
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryMapper.selectList(null);
    }

    @Override
    public List<Product> getRecommendProducts(Long productId, Integer categoryId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, TradeStatus.PRODUCT_ON_SALE)
                .eq(Product::getCategoryId, categoryId)
                .ne(Product::getId, productId)
                .orderByDesc(Product::getViewCount)
                .last("LIMIT 4");
        return productMapper.selectList(wrapper);
    }

    @Override
    public long countByUser(Long userId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getUserId, userId)
                .eq(Product::getStatus, TradeStatus.PRODUCT_ON_SALE);
        return productMapper.selectCount(wrapper);
    }

    @Override
    public long countSoldByUser(Long userId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getUserId, userId)
                .eq(Product::getStatus, TradeStatus.PRODUCT_SOLD);
        return productMapper.selectCount(wrapper);
    }

    @Override
    public List<Product> getProductsByUser(Long userId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getUserId, userId)
                .orderByDesc(Product::getCreateTime);
        return productMapper.selectList(wrapper);
    }

    @Override
    public List<Product> getOnSaleProductsByUser(Long userId, int limit) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getUserId, userId)
                .eq(Product::getStatus, TradeStatus.PRODUCT_ON_SALE)
                .orderByDesc(Product::getCreateTime)
                .last("LIMIT " + Math.max(1, limit));
        return productMapper.selectList(wrapper);
    }

    @Override
    public boolean updateProductStatus(Long productId, Integer status) {
        Product product = new Product();
        product.setId(productId);
        product.setStatus(status);
        return productMapper.updateById(product) > 0;
    }

    @Override
    public boolean deleteProduct(Long id) {
        return productMapper.deleteById(id) > 0;
    }

    @Override
    public boolean updateProduct(Product product) {
        return productMapper.updateById(product) > 0;
    }

    @Override
    public boolean updateFeaturedFlags(Long id, Boolean hotFlag, Boolean recommendFlag) {
        LambdaUpdateWrapper<Product> wrapper = new LambdaUpdateWrapper<Product>().eq(Product::getId, id);
        if (hotFlag != null) {
            wrapper.set(Product::getHotFlag, hotFlag);
        }
        if (recommendFlag != null) {
            wrapper.set(Product::getRecommendFlag, recommendFlag);
        }
        return productMapper.update(null, wrapper) > 0;
    }

    @Override
    public long countByStatus(Integer status) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, status);
        return productMapper.selectCount(wrapper);
    }
}
