package com.vmp.bms.common.constant;

import java.math.BigDecimal;

public interface NumberConstant {
   
   // int
   int NUMBER_ZERO = 0;
   int NUMBER_ONE = 1;
   int NUMBER_TWO = 2;
   int NUMBER_THREE = 3;
   int NUMBER_FOUR = 4;
   int NUMBER_SIX = 6;
   int NUMBER_FIVE = 5;
   int NUMBER_SEVEN = 7;
   int NUMBER_EIGHT = 8;
   int NUMBER_TEN = 10;
   // 微信供应商 id
   int NUMBER_TWELVE = 12;
   int NUMBER_NINETEEN = 19;
   
   // long
   long L_NUMBER_ZERO = 0L;
   
   // 预售商品类型 常量值
   Long NUMBER_DAY_TIME = 24L;
   
   Long COMPARE_TIME = 9999L;
   
   Integer CHECK_VALUE = 147896325;
   //String
   String STRING_ZERO = "0";
   String STRING_ONE = "1";
   String STRING_TWO = "2";
   
   String STRING_ZERO_PRICE = "0.00";
   
   
   // 满减 类型
   String RANDOM_SUBTRACTION = "随机立减";
   
   // grpc success code
   String GRPC_SUCCESS_CODE = "00000";
   
   
   String ADDRESS_ERROR_CODE = "A0001";
   
   
   String CGD_ERROR_CODE = "A0002";
   
   // 库存不足 响应code
   String GRPC_UNDER_STOCK_CODE = "A0009";
   
   // grpc success code
   String GRPC_PAY_Y = "Y";
   // 否否否
   String GRPC_PAY_N = "N";
   
   
   BigDecimal B_NUMBER_HUNDRED = new BigDecimal("100");
   
   
}
