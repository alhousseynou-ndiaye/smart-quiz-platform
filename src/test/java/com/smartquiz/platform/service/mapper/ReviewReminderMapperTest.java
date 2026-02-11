package com.smartquiz.platform.service.mapper;

import static com.smartquiz.platform.domain.ReviewReminderAsserts.*;
import static com.smartquiz.platform.domain.ReviewReminderTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReviewReminderMapperTest {

    private ReviewReminderMapper reviewReminderMapper;

    @BeforeEach
    void setUp() {
        reviewReminderMapper = new ReviewReminderMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getReviewReminderSample1();
        var actual = reviewReminderMapper.toEntity(reviewReminderMapper.toDto(expected));
        assertReviewReminderAllPropertiesEquals(expected, actual);
    }
}
