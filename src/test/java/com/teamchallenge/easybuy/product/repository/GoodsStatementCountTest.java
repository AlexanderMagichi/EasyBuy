package com.teamchallenge.easybuy.product.repository;

import com.teamchallenge.easybuy.product.entity.Goods;
import com.teamchallenge.easybuy.product.entity.GoodsImage;
import com.teamchallenge.easybuy.product.entity.category.Category;
import com.teamchallenge.easybuy.shop.entity.Shop;
import com.teamchallenge.easybuy.user.entity.UserEntity;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@ActiveProfiles("test")
class GoodsStatementCountTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private GoodsRepository goodsRepository;

    private Statistics statistics;
    private UUID shopId;
    private UUID categoryId;

    @BeforeEach
    void setUp() {
        statistics = entityManager.getEntityManagerFactory()
                .unwrap(SessionFactory.class)
                .getStatistics();
        statistics.setStatisticsEnabled(true);

        UserEntity seller = UserEntity.builder()
                .firstName("Seller")
                .lastName("Test")
                .email("seller@example.test")
                .password("test")
                .build();
        entityManager.persist(seller);

        Shop shop = new Shop();
        shop.setShopName("Goods test shop");
        shop.setShopDescription("Goods statement count fixture");
        shop.setShopStatus(Shop.ShopStatus.ACTIVE);
        shop.setSeller(seller);
        entityManager.persist(shop);

        Category category = new Category();
        category.setName("Goods statement count category");
        entityManager.persist(category);
        entityManager.flush();

        shopId = shop.getShopId();
        categoryId = category.getId();
    }

    @Test
    void additionalImageStatementsDoNotGrowWithGoodsCount() {
        persistGoods(1, 0);
        long oneRowStatements = countGoodsAndImages(1);

        persistGoods(4, 1);
        long fiveRowStatements = countGoodsAndImages(5);

        assertEquals(oneRowStatements, fiveRowStatements);
    }

    private long countGoodsAndImages(int expectedGoods) {
        entityManager.flush();
        entityManager.clear();
        statistics.clear();

        List<Goods> goods = goodsRepository.findAll();
        assertEquals(expectedGoods, goods.size());
        goods.forEach(item -> assertEquals(1, item.getAdditionalImages().size()));

        return statistics.getPrepareStatementCount();
    }

    private void persistGoods(int count, int startIndex) {
        for (int index = startIndex; index < startIndex + count; index++) {
            Goods goods = new Goods();
            goods.setArt("BATCH-" + index);
            goods.setName("Batch product " + index);
            goods.setDescription("Batch test product");
            goods.setPrice(BigDecimal.ONE);
            goods.setMainImageUrl("https://example.test/product-" + index + ".jpg");
            goods.setStock(1);
            goods.setShop(entityManager.getReference(Shop.class, shopId));
            goods.setCategory(entityManager.getReference(Category.class, categoryId));
            goods.setGoodsStatus(Goods.GoodsStatus.ACTIVE);
            goods.setDiscountStatus(Goods.DiscountStatus.NONE);

            GoodsImage image = new GoodsImage();
            image.setImageUrl("https://example.test/product-" + index + "-extra.jpg");
            image.setGoods(goods);
            goods.setAdditionalImages(new ArrayList<>(List.of(image)));
            entityManager.persist(goods);
        }
    }
}
