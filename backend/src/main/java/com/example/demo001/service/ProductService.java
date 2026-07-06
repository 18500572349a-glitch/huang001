package com.example.demo001.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo001.entity.Category;
import com.example.demo001.entity.Product;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {

    Page<Product> getProductList(int page, int size);

    boolean publishProduct(Product product);

    Product getDetail(Long id);

    /** 获取最新上架商品，按发布时间倒序。 */
    List<Product> getLatestProducts(int limit);

    /** 获取热门商品，按浏览量倒序。 */
    List<Product> getHotProducts(int limit);

    /** 获取管理员设置的推荐商品。 */
    List<Product> getFeaturedRecommendProducts(int limit);

    Page<Product> getProductList(int page, int size, Integer categoryId, String keyword);

    Page<Product> getProductList(int page,
                                 int size,
                                 Integer categoryId,
                                 String keyword,
                                 BigDecimal minPrice,
                                 BigDecimal maxPrice,
                                 Integer condition,
                                 Integer tradeType,
                                 String sort);

    List<Category> getAllCategories();

    List<Product> getRecommendProducts(Long productId, Integer categoryId);

    long countByUser(Long userId);

    long countSoldByUser(Long userId);

    List<Product> getProductsByUser(Long userId);

    List<Product> getOnSaleProductsByUser(Long userId, int limit);

    boolean updateProductStatus(Long id, Integer status);

    boolean deleteProduct(Long id);

    boolean updateProduct(Product product);

    boolean updateFeaturedFlags(Long id, Boolean hotFlag, Boolean recommendFlag);

    long countByStatus(Integer status);
}
