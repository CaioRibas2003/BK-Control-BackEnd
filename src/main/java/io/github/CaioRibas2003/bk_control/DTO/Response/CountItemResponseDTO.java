package io.github.CaioRibas2003.bk_control.DTO.Response;
import java.time.LocalDate;
public record CountItemResponseDTO(Long id,Long productId,String productName,String barcode,boolean productActive,LocalDate expirationDate,int storeQuantity,int coldRoomQuantity) {}
