package com.auction.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("item")
public class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String itemName;

    private String description;

    private String mainImage;

    private BigDecimal startPrice;

    private BigDecimal minIncrease;

    private BigDecimal buyNowPrice;

    private Integer auctionDuration;

    private Integer auctionStatus;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private BigDecimal currentPrice;

    private Long highestBidderId;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
