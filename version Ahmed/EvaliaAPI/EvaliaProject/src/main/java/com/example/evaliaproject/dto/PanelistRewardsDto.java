package com.example.evaliaproject.dto;
import com.example.evaliaproject.entity.typeRecompenses;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
public class PanelistRewardsDto {
    private List<PanelistRewardItemDto> items;
    private Map<typeRecompenses, BigDecimal> totals;

    public PanelistRewardsDto() {}
    public PanelistRewardsDto(List<PanelistRewardItemDto> items, Map<typeRecompenses, BigDecimal> totals) {
        this.items = items; this.totals = totals;
    }

}