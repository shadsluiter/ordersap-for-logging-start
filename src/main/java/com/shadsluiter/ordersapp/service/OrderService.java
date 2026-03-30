package com.shadsluiter.ordersapp.service;

import com.shadsluiter.ordersapp.data.OrdersDAO;
import com.shadsluiter.ordersapp.exceptions.InvalidInputException;
import com.shadsluiter.ordersapp.exceptions.ResourceNotFoundException;
import com.shadsluiter.ordersapp.models.OrderEntity;
import com.shadsluiter.ordersapp.models.OrderModel;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrdersDAO orderRepository;

    public OrderService(OrdersDAO orderRepository) {
        this.orderRepository = orderRepository;
    }

    private OrderModel convertToModel(OrderEntity orderEntity) {
        OrderModel orderModel = new OrderModel();
        orderModel.setId(String.valueOf(orderEntity.getId()));
        orderModel.setDate(orderEntity.getDate());
        orderModel.setCustomerid(String.valueOf(orderEntity.getCustomerid()));
        orderModel.setNotes(orderEntity.getNotes());
        return orderModel;
    }

    private OrderEntity convertToEntity(OrderModel orderModel) {
        OrderEntity orderEntity = new OrderEntity();

        if (orderModel.getId() != null && !orderModel.getId().isBlank()) {
            orderEntity.setId(parseId(orderModel.getId(), "order id"));
        }

        orderEntity.setDate(orderModel.getDate());
        orderEntity.setCustomerid(parseId(orderModel.getCustomerid(), "customer id"));
        orderEntity.setNotes(orderModel.getNotes());
        return orderEntity;
    }

    private Long parseId(String value, String fieldName) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Invalid " + fieldName + ": " + value);
        }
    }

    public List<OrderModel> findAll() {
        List<OrderEntity> orderEntities = orderRepository.findAll();
        List<OrderModel> orderModels = new ArrayList<>();

        for (OrderEntity orderEntity : orderEntities) {
            orderModels.add(convertToModel(orderEntity));
        }

        return orderModels;
    }

    public List<OrderModel> findBySearchTerm(String searchTerm) {
        List<OrderEntity> orderEntities = orderRepository.findBySearch(searchTerm);
        List<OrderModel> orderModels = new ArrayList<>();

        for (OrderEntity orderEntity : orderEntities) {
            orderModels.add(convertToModel(orderEntity));
        }

        return orderModels;
    }

    public List<OrderModel> findByCustomerid(String customerid) {
        Long customerId = parseId(customerid, "customer id");
        List<OrderEntity> orderEntities = orderRepository.findByCustomerId(customerId);
        List<OrderModel> orderModels = new ArrayList<>();

        for (OrderEntity orderEntity : orderEntities) {
            orderModels.add(convertToModel(orderEntity));
        }

        return orderModels;
    }

    public void save(OrderModel order) {
        OrderEntity orderEntity = convertToEntity(order);
        orderRepository.save(orderEntity);
    }

    public void delete(String id) {
        Long orderId = parseId(id, "order id");

        if (orderRepository.findById(orderId) == null) {
            throw new ResourceNotFoundException("Order not found with id " + id);
        }

        orderRepository.delete(orderId);
    }

    public void updateOrder(String id, OrderModel order) {
        Long orderId = parseId(id, "order id");

        if (orderRepository.findById(orderId) == null) {
            throw new ResourceNotFoundException("Order not found with id " + id);
        }

        OrderEntity orderEntity = convertToEntity(order);
        orderEntity.setId(orderId);
        orderRepository.update(orderEntity);
    }

    public OrderModel findById(String id) {
        Long orderId = parseId(id, "order id");
        OrderEntity orderEntity = orderRepository.findById(orderId);

        if (orderEntity == null) {
            throw new ResourceNotFoundException("Order not found with id " + id);
        }

        return convertToModel(orderEntity);
    }
}