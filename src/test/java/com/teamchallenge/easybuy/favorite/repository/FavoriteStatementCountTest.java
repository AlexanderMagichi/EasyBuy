package com.teamchallenge.easybuy.favorite.repository;

import com.teamchallenge.easybuy.favorite.entity.FavoriteItemEntity;
import com.teamchallenge.easybuy.favorite.entity.FavoriteListEntity;
import com.teamchallenge.easybuy.product.entity.Goods;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@ActiveProfiles("test")
class FavoriteStatementCountTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private FavoriteRepository favoriteRepository;

    private Statistics statistics;

    @BeforeEach
    void setUp() {
        statistics = entityManager.getEntityManagerFactory()
                .unwrap(SessionFactory.class)
                .getStatistics();
        statistics.setStatisticsEnabled(true);

        UserEntity seller = UserEntity.builder()
                .firstName("Seller")
                .lastName("Test")
                .email("favorite-seller@example.test")
                .password("test")
                .build();
        entityManager.persist(seller);

        Shop shop = new Shop();
        shop.setShopName("Favorite test shop");
        shop.setShopDescription("Favorite statement count fixture");
        shop.setShopStatus(Shop.ShopStatus.ACTIVE);
        shop.setSeller(seller);
        entityManager.persist(shop);

        Category category = new Category();
        category.setName("Favorite statement count category");
        entityManager.persist(category);
        entityManager.flush();

        UUID shopId = shop.getShopId();
        UUID categoryId = category.getId();
        List<Goods> goods = new ArrayList<>();
        for (int index = 0; index < 6; index++) {
            Goods item = new Goods();
            item.setArt("FAVORITE-" + index);
            item.setName("Favorite product " + index);
            item.setDescription("Favorite test product");
            item.setPrice(BigDecimal.ONE);
            item.setMainImageUrl("https://example.test/favorite-" + index + ".jpg");
            item.setStock(1);
            item.setShop(entityManager.getReference(Shop.class, shopId));
            item.setCategory(entityManager.getReference(Category.class, categoryId));
            item.setGoodsStatus(Goods.GoodsStatus.ACTIVE);
            item.setDiscountStatus(Goods.DiscountStatus.NONE);
            entityManager.persist(item);
            goods.add(item);
        }

        UUID oneItemUserId = UUID.randomUUID();
        UUID fiveItemsUserId = UUID.randomUUID();
        FavoriteListEntity oneItemList = createFavoriteList(oneItemUserId);
        FavoriteListEntity fiveItemList = createFavoriteList(fiveItemsUserId);
        entityManager.flush();

        persistFavoriteItem(oneItemList, goods.get(0));
        for (int index = 1; index < goods.size(); index++) {
            persistFavoriteItem(fiveItemList, goods.get(index));
        }
        entityManager.flush();

        this.oneItemUserId = oneItemUserId;
        this.fiveItemsUserId = fiveItemsUserId;
    }

    private UUID oneItemUserId;
    private UUID fiveItemsUserId;

    @Test
    void favoriteGoodsStatementsStayConstantForOneAndFiveItems() {
        long oneItemStatements = countFavoriteGoods(oneItemUserId, 1);
        long fiveItemStatements = countFavoriteGoods(fiveItemsUserId, 5);
        assertEquals(oneItemStatements, fiveItemStatements);
    }

    private long countFavoriteGoods(UUID userId, int expectedItems) {
        entityManager.flush();
        entityManager.clear();
        statistics.clear();

        FavoriteListEntity favoriteList = favoriteRepository.findByUserId(userId).orElseThrow();
        assertEquals(expectedItems, favoriteList.getFavoriteItems().size());
        favoriteList.getFavoriteItems().forEach(item ->
                assertTrue(item.getGoods().getName().startsWith("Favorite product ")));

        return statistics.getPrepareStatementCount();
    }

    private FavoriteListEntity createFavoriteList(UUID userId) {
        FavoriteListEntity favoriteList = new FavoriteListEntity();
        favoriteList.setUserId(userId);
        entityManager.persist(favoriteList);
        return favoriteList;
    }

    private void persistFavoriteItem(FavoriteListEntity favoriteList, Goods goods) {
        FavoriteItemEntity item = new FavoriteItemEntity();
        item.setFavoriteListEntity(favoriteList);
        item.setGoods(goods);
        entityManager.persist(item);
    }
}
