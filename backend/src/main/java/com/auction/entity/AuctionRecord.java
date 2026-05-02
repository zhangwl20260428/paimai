package com.auction.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("auction_record")
public class AuctionRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long itemId;

    private Long userId;

    private BigDecimal bidPrice;

    private LocalDateTime bidTime;

    private Integer isHighest;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
