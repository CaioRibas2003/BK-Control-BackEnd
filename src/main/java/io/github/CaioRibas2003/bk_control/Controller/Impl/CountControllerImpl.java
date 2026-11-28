package io.github.CaioRibas2003.bk_control.Controller.Impl;
import io.github.CaioRibas2003.bk_control.Controller.Interfaces.CountController;
import io.github.CaioRibas2003.bk_control.DTO.Request.CountRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.CountResponseDTO;
import io.github.CaioRibas2003.bk_control.Service.Interfaces.CountService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import java.net.URI;
import java.security.Principal;
import java.util.List;
@RestController public class CountControllerImpl implements CountController {
 private final CountService service;
 public CountControllerImpl(CountService service) {this.service=service;}
 public ResponseEntity<List<CountResponseDTO>> list(){return ResponseEntity.ok(service.list());}
 public ResponseEntity<CountResponseDTO> find(Long id){return ResponseEntity.ok(service.find(id));}
 public ResponseEntity<CountResponseDTO> create(CountRequestDTO dto,Principal principal){var c=service.create(dto,principal.getName());return ResponseEntity.created(URI.create("/counts/"+c.id())).body(c);}
 public ResponseEntity<CountResponseDTO> update(Long id,CountRequestDTO dto){return ResponseEntity.ok(service.update(id,dto));}
}
