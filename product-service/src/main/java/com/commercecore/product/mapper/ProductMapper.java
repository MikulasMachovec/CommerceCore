package com.commercecore.product.mapper;

import com.commercecore.product.dto.CreateProductRequest;
import com.commercecore.product.dto.ProductResponse;
import com.commercecore.product.entity.ProductEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring" )
public interface ProductMapper {

    // 1. Convert CreateProductRequest into ProductEntity
    //    Ignore fields managed by the server:
    //    - id
    //    - currency
    //    - status
    //    - createdAt
    //    - updatedAt
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "currency", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    ProductEntity toEntity(CreateProductRequest request);

    // Map entity to response DTO
    ProductResponse toResponse(ProductEntity entity);

}
