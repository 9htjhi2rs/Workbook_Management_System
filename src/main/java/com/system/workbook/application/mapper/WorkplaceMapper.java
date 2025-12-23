package com.system.workbook.application.mapper;

import com.system.workbook.domain.model.Workplace;
import com.system.workbook.infrastructure.dto.WorkplaceResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WorkplaceMapper {
    @Mapping(target = "workbookId", source = "workbook.id")
    WorkplaceResponse toResponse(Workplace workplace);
}