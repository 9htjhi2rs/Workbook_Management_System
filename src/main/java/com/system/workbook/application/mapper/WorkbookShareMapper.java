package com.system.workbook.application.mapper;

import com.system.workbook.domain.model.WorkbookShare;
import com.system.workbook.infrastructure.dto.WorkbookShareResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WorkbookShareMapper {
    @Mapping(target = "workbookId", source = "workbook.id")
    @Mapping(target = "sharedWithEmail", source = "sharedWith.email")
    WorkbookShareResponse toResponse(WorkbookShare workbookShare);
}
