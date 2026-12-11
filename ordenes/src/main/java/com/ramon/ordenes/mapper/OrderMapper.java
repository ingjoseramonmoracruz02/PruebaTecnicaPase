package com.ramon.ordenes.mapper;

import com.ramon.commons.dto.order.OrderRequest;
import com.ramon.commons.dto.order.OrderResponse;
import com.ramon.commons.mapper.CommonMapper;
import com.ramon.ordenes.entities.Order;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper implements CommonMapper<OrderRequest, OrderResponse, Order> {

    @Override
    public Order requestAEntidad(OrderRequest request) {
        return request == null
                ? null
                : Order.builder()
                .origin(request.origin())
                .destination(request.destination())
                .build();
    }

    @Override
    public OrderResponse entidadAResponse(Order entidad) {
        return entidad == null
                ? null
                : new OrderResponse(
                entidad.getId(),
                entidad.getStatus(),
                entidad.getOrigin(),
                entidad.getDestination(),
                entidad.getCreatedAt(),
                entidad.getUpdatedAt());
    }
}