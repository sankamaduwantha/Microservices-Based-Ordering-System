package org.example.orderdepartment.service;

import org.example.inventorydepartment.dto.Dto;
import org.example.orderdepartment.common.ErrorOrderResponse;
import org.example.orderdepartment.common.SuccessOrderResponse;
import org.example.orderdepartment.common.WebClientResponse;
import org.example.orderdepartment.dto.OrderDto;
import org.example.orderdepartment.model.OrderModel;
import org.example.orderdepartment.repo.OrderRepo;
import org.example.productdepartment.dto.ProductDto;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Service
@Transactional
public class OrderService {

    private final WebClient inventoryWebClient;
    private final WebClient productWebClient;



    @Autowired
    private OrderRepo orderRepo;

    @Autowired
    private ModelMapper modelMapper;

    public OrderService( WebClient inventoryWebClient, WebClient productWebClient,OrderRepo orderRepo,ModelMapper modelMapper) {
        this.inventoryWebClient = inventoryWebClient;
        this.productWebClient = productWebClient;
        this.orderRepo=orderRepo;
        this.modelMapper=modelMapper;

    }


    public List<OrderDto> getAllOrders(){
        List<OrderModel> orderList = orderRepo.findAll();
        return modelMapper.map(orderList,new TypeToken<List<OrderDto>>(){}.getType());
    }

    public OrderDto getOrderById(Integer orderId){
        OrderModel order = orderRepo.orderfindbyId(orderId);
        return modelMapper.map(order, OrderDto.class);
    }

    public WebClientResponse saveOrder(OrderDto dto){

        Integer itemId = dto.getItemId();

        try {
            Dto inventoryDto=inventoryWebClient.get()
                    .uri(uriBuilder -> uriBuilder.path("item/{itemId}").build(itemId))
                    .retrieve()
                    .bodyToMono(Dto.class)
                    .block();
            assert inventoryDto != null;

            Integer productId = inventoryDto.getProductId();

            ProductDto productDto=productWebClient.get()
                    .uri(uriBuilder -> uriBuilder.path("product/{productId}").build(productId))
                    .retrieve()
                    .bodyToMono(ProductDto.class)
                    .block();


            if(inventoryDto.getQuantity()>0){

                assert productDto != null;
                if(productDto.getForSale() == 1){
                    orderRepo.save(modelMapper.map(dto, OrderModel.class));
                }else{
                   return new ErrorOrderResponse("Item not for sale");
                }
                return new SuccessOrderResponse(dto);
            }else {
                return new ErrorOrderResponse("item not available");
            }

        } catch (Exception e) {
            e.printStackTrace();

        }
        return null;

    }

    public OrderDto updateOrder(OrderDto dto){
        orderRepo.save(modelMapper.map(dto, OrderModel.class));
        return dto;
    }


    public String deleteOrder(Integer orderId) {
        orderRepo.deleteById(orderId);
        return "order deleted";
    }


}
