package org.example.orderdepartment.controller;

import com.base.base.dto.OrderEventDTO;
import org.example.orderdepartment.common.WebClientResponse;
import org.example.orderdepartment.dto.OrderDto;
import org.example.orderdepartment.kafka.OrderProducer;
import org.example.orderdepartment.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping(value = "api/v1")

public class OrderController {
    @Autowired
    private OrderService orderService;

    @Autowired

    private OrderProducer orderProducer;

    @GetMapping("/getallorders")
    public List<OrderDto> getorder(){
        return orderService.getAllOrders();
    }

    @GetMapping(value ="/order/{orderId}")
    public OrderDto getOrderById(@PathVariable Integer orderId){
        return orderService.getOrderById(orderId);
    }

    @PostMapping(value = "/saveOrder")
    public WebClientResponse saveOrder(@RequestBody OrderDto dto){
        OrderEventDTO orderEventDTO = new OrderEventDTO();
        orderEventDTO.setMessage("order is commited");
        orderEventDTO.setStatus("pending");
        orderProducer.sendMessage(orderEventDTO);

        return orderService.saveOrder(dto);
    }

    @PutMapping(value = "/updateOrder")
    public OrderDto updateItems(@RequestBody OrderDto dto){
        return orderService.updateOrder(dto);
    }

    @DeleteMapping("/deleteorder/{orderId}")
    public String deleteOrder(@PathVariable Integer orderId) {
        return orderService.deleteOrder(orderId);
    }


}