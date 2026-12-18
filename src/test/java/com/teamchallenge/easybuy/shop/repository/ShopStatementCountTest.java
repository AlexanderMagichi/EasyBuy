package com.teamchallenge.easybuy.shop.repository;

import com.teamchallenge.easybuy.shop.entity.*;
import com.teamchallenge.easybuy.user.entity.MembershipStatus;
import com.teamchallenge.easybuy.user.entity.StoreMembership;
import com.teamchallenge.easybuy.user.entity.StoreMembershipRole;
import com.teamchallenge.easybuy.user.entity.UserEntity;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@ActiveProfiles("test")
class ShopStatementCountTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private ShopRepository shopRepository;

    private Statistics statistics;
    private UserEntity seller;
    private UUID sellerId;

    @BeforeEach
    void setUp() {
        statistics = entityManager.getEntityManagerFactory()
                .unwrap(SessionFactory.class)
                .getStatistics();
        statistics.setStatisticsEnabled(true);

        seller = persistUser("seller");
        UserEntity moderator = persistUser("moderator");
        sellerId = seller.getId();

        for (int index = 0; index < 5; index++) {
            Shop shop = createShop(index, moderator);
            entityManager.persist(shop);
            entityManager.flush();

            StoreMembership membership = new StoreMembership();
            membership.setUser(seller);
            membership.setStoreId(shop.getShopId());
            membership.setRole(StoreMembershipRole.OWNER);
            membership.setStatus(MembershipStatus.ACTIVE);
            entityManager.persist(membership);
        }
        entityManager.flush();
    }

    @Test
    void shopFetchStatementsStayConstantForBothPagedQueries() {
        long oneShopPage = countPage(() -> shopRepository.findAll(PageRequest.of(0, 1)), 1);
        long fiveShopPage = countPage(() -> shopRepository.findAll(PageRequest.of(0, 5)), 5);
        assertEquals(oneShopPage, fiveShopPage);

        long oneMembershipPage = countPage(
                () -> shopRepository.findShopsByUserId(sellerId, PageRequest.of(0, 1)), 1);
        long fiveMembershipPage = countPage(
                () -> shopRepository.findShopsByUserId(sellerId, PageRequest.of(0, 5)), 5);
        assertEquals(oneMembershipPage, fiveMembershipPage);
    }

    private long countPage(Supplier<Page<Shop>> loadPage, int expectedRows) {
        entityManager.flush();
        entityManager.clear();
        statistics.clear();

        Page<Shop> shops = loadPage.get();
        assertEquals(expectedRows, shops.getContent().size());
        shops.forEach(this::touchFetchedAssociations);

        return statistics.getPrepareStatementCount();
    }

    private void touchFetchedAssociations(Shop shop) {
        shop.getSeller().getFirstName();
        shop.getModeratedByUser().getFirstName();
        shop.getShopContactInfo().getContactEmail();
        shop.getSeoSettings().getMetaTitle();
        shop.getShopBillingInfo().getStripeAccountId();
        shop.getShopTaxInfo().getTaxId();
        shop.getShopAnalytics().getTotalViews();
    }

    private UserEntity persistUser(String prefix) {
        UserEntity user = UserEntity.builder()
                .firstName(prefix)
                .lastName("Test")
                .email(prefix + "@example.test")
                .password("test")
                .build();
        entityManager.persist(user);
        entityManager.flush();
        return user;
    }

    private Shop createShop(int index, UserEntity moderator) {
        Shop shop = new Shop();
        shop.setShopName("Fetch shop " + index);
        shop.setShopDescription("Shop statement count fixture");
        shop.setShopStatus(Shop.ShopStatus.ACTIVE);
        shop.setSeller(seller);
        shop.setModeratedByUser(moderator);

        ShopContactInfo contactInfo = new ShopContactInfo();
        contactInfo.setContactEmail("shop" + index + "@example.test");
        shop.setShopContactInfo(contactInfo);

        ShopSeoSettings seoSettings = new ShopSeoSettings();
        seoSettings.setMetaTitle("Shop " + index);
        shop.setSeoSettings(seoSettings);

        ShopBillingInfo billingInfo = new ShopBillingInfo();
        billingInfo.setStripeAccountId("acct_test_" + index);
        shop.setShopBillingInfo(billingInfo);

        ShopTaxInfo taxInfo = new ShopTaxInfo();
        taxInfo.setTaxId("tax-" + index);
        taxInfo.setTaxpayerType(ShopTaxInfo.TaxpayerType.BUSINESS);
        taxInfo.setLegalName("Test Shop " + index);
        shop.setShopTaxInfo(taxInfo);

        shop.setShopAnalytics(new ShopAnalytics());
        return shop;
    }
}
