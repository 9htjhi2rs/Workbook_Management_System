package com.system.workbook.application.mapper;

import com.system.workbook.domain.model.Workbook;
import com.system.workbook.infrastructure.dto.WorkbookResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WorkbookMapper {
    @Mapping(target = "ownerEmail", source = "owner.email")
    @Mapping(target = "description", source = "description") // Mapped description
    // accessType will be set dynamically in the service layer based on user's actual access
    @Mapping(target = "accessType", ignore = true) 
    WorkbookResponse toResponse(Workbook workbook);
}