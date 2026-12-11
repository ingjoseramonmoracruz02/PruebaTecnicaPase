package com.ramon.ordenes.services;

import com.ramon.commons.dto.order.OrderRequest;
import com.ramon.commons.dto.order.OrderResponse;
import com.ramon.commons.dto.order.OrderStatusRequest;
import com.ramon.commons.enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface OrderService {

    OrderResponse crear(OrderRequest request);

    OrderResponse obtenerPorId(UUID id);

    OrderResponse cambiarEstado(UUID id, OrderStatusRequest request);

    List<OrderResponse> listar(OrderStatus status, LocalDateTime desde, LocalDateTime hasta,
                               String origin, String destination);
}