package com.adpulse.auth.mapper;

import com.adpulse.auth.domain.RefreshToken;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.OffsetDateTime;
import java.util.Optional;

@Mapper
public interface RefreshTokenMapper {

    int insert(RefreshToken token);

    Optional<RefreshToken> findByTokenHash(@Param("tokenHash") String tokenHash);

    int revoke(@Param("id") Long id);

    int revokeAllForUser(@Param("userId") Long userId);

    int deleteExpiredBefore(@Param("before") OffsetDateTime before);
}
