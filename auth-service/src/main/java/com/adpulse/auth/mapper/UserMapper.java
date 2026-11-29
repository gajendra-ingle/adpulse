package com.adpulse.auth.mapper;

import com.adpulse.auth.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Mapper
public interface UserMapper {

    int insert(User user);

    Optional<User> findById(@Param("id") Long id);

    Optional<User> findByEmail(@Param("email") String email);

    boolean existsByEmail(@Param("email") String email);

    List<User> findPage(@Param("limit") int limit, @Param("offset") long offset);

    long countAll();

    int updateLastLogin(@Param("id") Long id, @Param("loginAt") OffsetDateTime loginAt);
}
