package com.smartquiz.platform.service.mapper;

import com.smartquiz.platform.domain.Subject;
import com.smartquiz.platform.service.dto.SubjectDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Subject} and its DTO {@link SubjectDTO}.
 */
@Mapper(componentModel = "spring")
public interface SubjectMapper extends EntityMapper<SubjectDTO, Subject> {}
