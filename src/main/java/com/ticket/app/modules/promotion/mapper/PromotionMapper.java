package com.ticket.app.modules.promotion.mapper;

import com.ticket.app.modules.promotion.api.response.PromotionDto;
import com.ticket.app.modules.promotion.model.Promotion;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface PromotionMapper {

    PromotionDto toDto(Promotion promotion);

}
