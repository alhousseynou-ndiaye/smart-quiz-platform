package com.smartquiz.platform.service.mapper;

import com.smartquiz.platform.domain.QuestionType;
import com.smartquiz.platform.service.dto.QuestionTypeDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link QuestionType} and its DTO {@link QuestionTypeDTO}.
 */
@Mapper(componentModel = "spring")
public interface QuestionTypeMapper extends EntityMapper<QuestionTypeDTO, QuestionType> {}
