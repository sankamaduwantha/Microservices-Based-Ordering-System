package org.example.orderdepartment.common;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.Getter;
import org.example.orderdepartment.dto.OrderDto;

@Getter
public class SuccessOrderResponse implements WebClientResponse{
    @JsonUnwrapped
    private final OrderDto order;

    public SuccessOrderResponse(OrderDto order) {
        this.order = order;
    }
}
