package com.schedule.vo;

import com.schedule.dto.ai.AiConflict;
import com.schedule.dto.ai.AiItem;
import com.schedule.dto.ai.AiRange;

import java.util.List;

public record AiParseVO(AiRange affectedRange, List<AiItem> items, List<AiConflict> conflicts) {
}
