package com.example.demo001.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo001.common.TradeStatus;
import com.example.demo001.entity.Category;
import com.example.demo001.entity.Product;
import com.example.demo001.entity.Review;
import com.example.demo001.entity.User;
import com.example.demo001.service.BrowseHistoryService;
import com.example.demo001.service.ProductService;
import com.example.demo001.service.ReviewService;
import com.example.demo001.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
public class ApiProductController {

    private static final int DEFAULT_PAGE_SIZE = 12;
    private static final int MAX_PRODUCT_IMAGES = 5;

    private final ProductService productService;
    private final ReviewService reviewService;
    private final UserService userService;
    private final BrowseHistoryService browseHistoryService;

    public ApiProductController(ProductService productService,
                                ReviewService reviewService,
                                UserService userService,
                                BrowseHistoryService browseHistoryService) {
        this.productService = productService;
        this.reviewService = reviewService;
        this.userService = userService;
        this.browseHistoryService = browseHistoryService;
    }

    @GetMapping
    public ApiResponse<ProductListResponse> list(@RequestParam(defaultValue = "1") Integer page,
                                                 @RequestParam(required = false) Integer categoryId,
                                                 @RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) BigDecimal minPrice,
                                                 @RequestParam(required = false) BigDecimal maxPrice,
                                                 @RequestParam(required = false) Integer condition,
                                                 @RequestParam(required = false) Integer tradeType,
                                                 @RequestParam(required = false) String sort) {
        int safePage = page == null || page < 1 ? 1 : page;
        Page<Product> result = productService.getProductList(
                safePage,
                DEFAULT_PAGE_SIZE,
                categoryId,
                keyword,
                minPrice,
                maxPrice,
                condition,
                tradeType,
                sort
        );
        List<Category> categories = productService.getAllCategories();
        Map<Integer, String> categoryNames = categoryMap(categories);

        List<ProductCardResponse> records = result.getRecords().stream()
                .map(product -> ProductCardResponse.from(product, categoryNames.get(product.getCategoryId())))
                .toList();

        ProductListResponse response = new ProductListResponse(
                new PageResponse<>(records, result.getTotal(), result.getCurrent(), result.getPages()),
                categories.stream().map(CategoryResponse::from).toList()
        );
        return ApiResponse.ok(response);
    }

    @GetMapping("/featured")
    public ApiResponse<FeaturedProductResponse> featured() {
        Map<Integer, String> categoryNames = categoryMap(productService.getAllCategories());
        List<ProductCardResponse> hot = productService.getHotProducts(8).stream()
                .map(product -> ProductCardResponse.from(product, categoryNames.get(product.getCategoryId())))
                .toList();
        List<ProductCardResponse> recommend = productService.getFeaturedRecommendProducts(8).stream()
                .map(product -> ProductCardResponse.from(product, categoryNames.get(product.getCategoryId())))
                .toList();
        if (hot.isEmpty()) {
            hot = productService.getLatestProducts(8).stream()
                    .map(product -> ProductCardResponse.from(product, categoryNames.get(product.getCategoryId())))
                    .toList();
        }
        if (recommend.isEmpty()) {
            recommend = productService.getLatestProducts(8).stream()
                    .map(product -> ProductCardResponse.from(product, categoryNames.get(product.getCategoryId())))
                    .toList();
        }
        return ApiResponse.ok(new FeaturedProductResponse(hot, recommend));
    }

    @GetMapping("/categories")
    public ApiResponse<List<CategoryResponse>> categories() {
        return ApiResponse.ok(productService.getAllCategories().stream().map(CategoryResponse::from).toList());
    }

    @GetMapping("/mine")
    public ResponseEntity<ApiResponse<List<ProductCardResponse>>> mine(HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        Map<Integer, String> categories = categoryMap(productService.getAllCategories());
        List<ProductCardResponse> products = productService.getProductsByUser(user.getId()).stream()
                .map(product -> ProductCardResponse.from(product, categories.get(product.getCategoryId())))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(products));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> detail(@PathVariable Long id, HttpSession session) {
        Product product = productService.getDetail(id);
        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("product not found"));
        }

        User user = ApiSessionSupport.currentUser(session);
        boolean isOwner = user != null && product.getUserId() != null && product.getUserId().equals(user.getId());
        if (product.getStatus() != TradeStatus.PRODUCT_ON_SALE && !isOwner) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error("product is not visible"));
        }
        if (user != null && !isOwner) {
            browseHistoryService.saveHistory(user.getId(), product.getId());
        }

        Map<Integer, String> categoryNames = categoryMap(productService.getAllCategories());
        List<ProductCardResponse> recommend = productService
                .getRecommendProducts(id, product.getCategoryId())
                .stream()
                .map(item -> ProductCardResponse.from(item, categoryNames.get(item.getCategoryId())))
                .toList();
        List<ProductReviewResponse> reviews = reviewService.getReviewsByProduct(id).stream()
                .map(this::reviewResponse)
                .toList();
        double sellerAverageRating = product.getUserId() == null
                ? 0.0
                : reviewService.getAverageRatingBySeller(product.getUserId());
        long sellerReviewCount = product.getUserId() == null
                ? 0
                : reviewService.countBySeller(product.getUserId());

        return ResponseEntity.ok(ApiResponse.ok(
                ProductDetailResponse.from(
                        product,
                        categoryNames.get(product.getCategoryId()),
                        recommend,
                        reviews,
                        sellerAverageRating,
                        sellerReviewCount
                )
        ));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ProductCardResponse>> create(@RequestParam String title,
                                                                   @RequestParam(required = false) String description,
                                                                   @RequestParam BigDecimal price,
                                                                   @RequestParam(required = false) BigDecimal originalPrice,
                                                                   @RequestParam Integer categoryId,
                                                                   @RequestParam(required = false) Integer condition,
                                                                   @RequestParam(required = false) Integer tradeType,
                                                                   @RequestParam(required = false) String place,
                                                                   @RequestParam(required = false) MultipartFile imageFile,
                                                                   @RequestParam(required = false) List<MultipartFile> imageFiles,
                                                                   HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        if (isBlank(title) || price == null || categoryId == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("title, price and categoryId are required"));
        }

        Product product = new Product();
        product.setUserId(user.getId());
        product.setTitle(title.trim());
        product.setDescription(trimToEmpty(description));
        product.setPrice(price);
        product.setOriginalPrice(originalPrice);
        product.setCategoryId(categoryId);
        product.setCondition(condition);
        product.setTradeType(tradeType);
        product.setPlace(trimToNull(place));
        product.setStatus(TradeStatus.PRODUCT_PENDING_AUDIT);
        product.setViewCount(0);
        product.setFavoriteCount(0);
        product.setCreateTime(LocalDateTime.now());

        try {
            product.setImageUrl(saveImages(imageFile, imageFiles));
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("image upload failed: " + e.getMessage()));
        }

        if (!productService.publishProduct(product)) {
            return ResponseEntity.badRequest().body(ApiResponse.error("product publish failed"));
        }

        String categoryName = categoryMap(productService.getAllCategories()).get(product.getCategoryId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("product submitted", ProductCardResponse.from(product, categoryName)));
    }

    @PostMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ProductCardResponse>> update(@PathVariable Long id,
                                                                   @RequestParam String title,
                                                                   @RequestParam(required = false) String description,
                                                                   @RequestParam BigDecimal price,
                                                                   @RequestParam(required = false) BigDecimal originalPrice,
                                                                   @RequestParam Integer categoryId,
                                                                   @RequestParam(required = false) Integer condition,
                                                                   @RequestParam(required = false) Integer tradeType,
                                                                   @RequestParam(required = false) String place,
                                                                   @RequestParam(required = false) MultipartFile imageFile,
                                                                   @RequestParam(required = false) List<MultipartFile> imageFiles,
                                                                   HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }

        Product product = productService.getDetail(id);
        if (!isOwner(product, user)) {
            return ApiSessionSupport.forbidden("only owner can update product");
        }
        if (isBlank(title) || price == null || categoryId == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("title, price and categoryId are required"));
        }

        product.setTitle(title.trim());
        product.setDescription(trimToEmpty(description));
        product.setPrice(price);
        product.setOriginalPrice(originalPrice);
        product.setCategoryId(categoryId);
        product.setCondition(condition);
        product.setTradeType(tradeType);
        product.setPlace(trimToNull(place));
        product.setStatus(TradeStatus.PRODUCT_PENDING_AUDIT);

        try {
            String imageUrl = saveImages(imageFile, imageFiles);
            if (imageUrl != null) {
                product.setImageUrl(imageUrl);
            }
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("image upload failed: " + e.getMessage()));
        }

        if (!productService.updateProduct(product)) {
            return ResponseEntity.badRequest().body(ApiResponse.error("product update failed"));
        }

        String categoryName = categoryMap(productService.getAllCategories()).get(product.getCategoryId());
        return ResponseEntity.ok(ApiResponse.ok("product updated", ProductCardResponse.from(product, categoryName)));
    }

    @PostMapping("/{id}/off-shelf")
    public ResponseEntity<ApiResponse<Void>> offShelf(@PathVariable Long id, HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        Product product = productService.getDetail(id);
        if (!isOwner(product, user)) {
            return ApiSessionSupport.forbidden("only owner can off-shelf product");
        }
        productService.updateProductStatus(id, TradeStatus.PRODUCT_OFF_SHELF);
        return ResponseEntity.ok(ApiResponse.ok("product off-shelf success", null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id, HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        Product product = productService.getDetail(id);
        if (!isOwner(product, user)) {
            return ApiSessionSupport.forbidden("only owner can delete product");
        }
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.ok("product deleted", null));
    }

    private boolean isOwner(Product product, User user) {
        return product != null && user != null && product.getUserId().equals(user.getId());
    }

    private String saveImages(MultipartFile imageFile, List<MultipartFile> imageFiles) throws IOException {
        List<MultipartFile> files = new ArrayList<>();
        if (imageFiles != null) {
            imageFiles.stream()
                    .filter(file -> file != null && !file.isEmpty())
                    .forEach(files::add);
        }
        if (files.isEmpty() && imageFile != null && !imageFile.isEmpty()) {
            files.add(imageFile);
        }
        if (files.isEmpty()) {
            return null;
        }
        if (files.size() > MAX_PRODUCT_IMAGES) {
            throw new IOException("only " + MAX_PRODUCT_IMAGES + " product images are allowed");
        }

        List<String> savedPaths = new ArrayList<>();
        for (MultipartFile file : files) {
            savedPaths.add(saveImage(file));
        }
        return String.join(",", savedPaths);
    }

    private String saveImage(MultipartFile imageFile) throws IOException {
        if (imageFile == null || imageFile.isEmpty()) {
            return null;
        }
        String contentType = imageFile.getContentType();
        if (contentType != null && !contentType.startsWith("image/")) {
            throw new IOException("only image files are allowed");
        }

        File uploadDir = new File(System.getProperty("user.dir"), "uploads");
        if (!uploadDir.exists() && !uploadDir.mkdirs()) {
            throw new IOException("cannot create upload directory");
        }

        String fileName = UUID.randomUUID().toString().replace("-", "") + extensionOf(imageFile.getOriginalFilename());
        imageFile.transferTo(new File(uploadDir, fileName));
        return "/uploads/" + fileName;
    }

    private String extensionOf(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            return "";
        }
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        if (extension.length() > 12 || !extension.matches("\\.[a-z0-9]+")) {
            return "";
        }
        return extension;
    }

    private static List<String> splitImageUrls(String imageUrl) {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            return List.of();
        }
        return Arrays.stream(imageUrl.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }

    private static String firstImageUrl(String imageUrl) {
        List<String> imageUrls = splitImageUrls(imageUrl);
        return imageUrls.isEmpty() ? null : imageUrls.get(0);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String trimToNull(String value) {
        if (isBlank(value)) {
            return null;
        }
        return value.trim();
    }

    private String trimToEmpty(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }

    private Map<Integer, String> categoryMap(List<Category> categories) {
        return categories.stream().collect(Collectors.toMap(Category::getId, Category::getName));
    }

    private ProductReviewResponse reviewResponse(Review review) {
        User buyer = userService.getUserById(review.getBuyerId());
        String buyerName = buyer == null ? "校园用户" : buyer.getUsername();
        return ProductReviewResponse.from(review, buyerName);
    }

    public record ProductListResponse(
            PageResponse<ProductCardResponse> page,
            List<CategoryResponse> categories
    ) {
    }

    public record FeaturedProductResponse(
            List<ProductCardResponse> hot,
            List<ProductCardResponse> recommend
    ) {
    }

    public record ProductCardResponse(
            Long id,
            String title,
            BigDecimal price,
            BigDecimal originalPrice,
            String imageUrl,
            List<String> imageUrls,
            String place,
            Integer status,
            Integer viewCount,
            Integer categoryId,
            String categoryName,
            Boolean hotFlag,
            Boolean recommendFlag,
            LocalDateTime createTime
    ) {
        public static ProductCardResponse from(Product product, String categoryName) {
            return new ProductCardResponse(
                    product.getId(),
                    product.getTitle(),
                    product.getPrice(),
                    product.getOriginalPrice(),
                    firstImageUrl(product.getImageUrl()),
                    splitImageUrls(product.getImageUrl()),
                    product.getPlace(),
                    product.getStatus(),
                    product.getViewCount(),
                    product.getCategoryId(),
                    categoryName,
                    product.getHotFlag(),
                    product.getRecommendFlag(),
                    product.getCreateTime()
            );
        }
    }

    public record ProductDetailResponse(
            Long id,
            String title,
            String description,
            BigDecimal price,
            BigDecimal originalPrice,
            String imageUrl,
            List<String> imageUrls,
            String place,
            Integer condition,
            Integer tradeType,
            Integer status,
            Integer viewCount,
            Integer categoryId,
            String categoryName,
            LocalDateTime createTime,
            SellerResponse seller,
            List<ProductReviewResponse> reviews,
            List<ProductCardResponse> recommend
    ) {
        public static ProductDetailResponse from(Product product,
                                                 String categoryName,
                                                 List<ProductCardResponse> recommend) {
            return from(product, categoryName, recommend, List.of(), 0.0, 0);
        }

        public static ProductDetailResponse from(Product product,
                                                 String categoryName,
                                                 List<ProductCardResponse> recommend,
                                                 List<ProductReviewResponse> reviews,
                                                 double sellerAverageRating,
                                                 long sellerReviewCount) {
            return new ProductDetailResponse(
                    product.getId(),
                    product.getTitle(),
                    product.getDescription(),
                    product.getPrice(),
                    product.getOriginalPrice(),
                    firstImageUrl(product.getImageUrl()),
                    splitImageUrls(product.getImageUrl()),
                    product.getPlace(),
                    product.getCondition(),
                    product.getTradeType(),
                    product.getStatus(),
                    product.getViewCount(),
                    product.getCategoryId(),
                    categoryName,
                    product.getCreateTime(),
                    SellerResponse.from(product.getUser(), sellerAverageRating, sellerReviewCount),
                    reviews,
                    recommend
            );
        }
    }

    public record SellerResponse(
            Long id,
            String username,
            String avatar,
            String college,
            String dormitory,
            Double averageRating,
            Long reviewCount
    ) {
        public static SellerResponse from(User user) {
            return from(user, 0.0, 0);
        }

        public static SellerResponse from(User user, double averageRating, long reviewCount) {
            if (user == null) {
                return null;
            }
            return new SellerResponse(
                    user.getId(),
                    user.getUsername(),
                    user.getAvatar(),
                    user.getCollege(),
                    user.getDormitory(),
                    averageRating,
                    reviewCount
            );
        }
    }

    public record ProductReviewResponse(
            Long id,
            Long orderId,
            Long productId,
            Long buyerId,
            String buyerName,
            Integer rating,
            String content,
            LocalDateTime createTime
    ) {
        public static ProductReviewResponse from(Review review, String buyerName) {
            return new ProductReviewResponse(
                    review.getId(),
                    review.getOrderId(),
                    review.getProductId(),
                    review.getBuyerId(),
                    buyerName,
                    review.getRating(),
                    review.getContent(),
                    review.getCreateTime()
            );
        }
    }

    public record CategoryResponse(Integer id, String name) {
        public static CategoryResponse from(Category category) {
            return new CategoryResponse(category.getId(), category.getName());
        }
    }
}
