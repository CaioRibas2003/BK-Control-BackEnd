package io.github.CaioRibas2003.bk_control.Service.Interfaces;
import io.github.CaioRibas2003.bk_control.DTO.Request.CountRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.CountResponseDTO;
import java.util.List;
public interface CountService {
 List<CountResponseDTO> list();
 CountResponseDTO find(Long id);
 CountResponseDTO create(CountRequestDTO dto,String email);
 CountResponseDTO update(Long id,CountRequestDTO dto);
}
