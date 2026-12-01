package com.avernet.setsapi.history;

import com.avernet.setsapi.config.GenericMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface HistoryMapper extends GenericMapper<History, HistoryEntity> {
    @Mapping(target = "workout", ignore = true)
    History toDto(HistoryEntity entity);
}
