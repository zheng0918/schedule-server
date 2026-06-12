package com.schedule.dto;

import com.schedule.dto.ai.AiItem;
import com.schedule.dto.ai.AiRange;

import java.util.List;

public record AiApplyRequest(AiRange affectedRange, List<AiItem> items) {
}
