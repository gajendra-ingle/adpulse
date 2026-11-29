package com.adpulse.campaign.mapper;

import com.adpulse.campaign.domain.OutboxEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.OffsetDateTime;
import java.util.List;

@Mapper
public interface OutboxMapper {

    int insert(OutboxEvent event);

    List<OutboxEvent> lockNextBatch(@Param("batchSize") int batchSize, @Param("maxAttempts") int maxAttempts);

    int markPublished(@Param("id") String id);

    int markFailed(@Param("id") String id, @Param("error") String error);

    int deletePublishedBefore(@Param("before") OffsetDateTime before);
}
