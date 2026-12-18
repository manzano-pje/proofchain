package com.proofchain.business.courseClass.interfaces.dto.response;

import java.time.Instant;

public record RecentCourseClassReturn(
        Long id,
        String name,
        String instructor,
        Instant startIn,
        Instant finishIn
) {
}
