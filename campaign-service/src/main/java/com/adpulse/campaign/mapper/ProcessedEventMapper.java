package com.adpulse.campaign.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.OffsetDateTime;


@Mapper
public interface ProcessedEventMapper {

    @Insert("INSERT INTO processed_events (event_id) VALUES (#{eventId}::uuid) ON CONFLICT (event_id) DO NOTHING")
    int markProcessed(@Param("eventId") String eventId);

    @Delete("DELETE FROM processed_events WHERE processed_at < #{before}")
    int deleteOlderThan(@Param("before") OffsetDateTime before);
}
