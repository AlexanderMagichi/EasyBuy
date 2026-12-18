package com.teamchallenge.easybuy.user.repository;

import com.teamchallenge.easybuy.user.entity.Authority;
import com.teamchallenge.easybuy.user.entity.UserEntity;
import com.teamchallenge.easybuy.user.entity.UserGrantedAuthority;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryAuthorityFetchTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByEmailLoadsAuthoritiesForAuthentication() {
        UserEntity user = UserEntity.builder()
                .firstName("Auth")
                .lastName("Test")
                .email("auth@example.test")
                .password("test")
                .build();
        user.addAuthority(UserGrantedAuthority.builder().authority(Authority.SELLER).build());
        entityManager.persistAndFlush(user);
        entityManager.clear();

        UserEntity loaded = userRepository.findByEmail("auth@example.test").orElseThrow();

        assertTrue(Persistence.getPersistenceUtil().isLoaded(loaded, "authorities"));
        assertEquals(1, loaded.getAuthorities().size());
        assertEquals("ROLE_SELLER", loaded.getAuthorities().iterator().next().getAuthority());
    }
}
