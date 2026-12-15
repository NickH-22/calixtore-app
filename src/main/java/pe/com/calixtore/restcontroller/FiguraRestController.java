package pe.com.calixtore.restcontroller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import pe.com.calixtore.dto.FiguraDto;
import pe.com.calixtore.service.FiguraService;

@RestController
@RequestMapping("/api/figuras")
public class FiguraRestController {

    private final FiguraService service;

    public FiguraRestController(FiguraService service) {
        this.service = service;
    }

    @GetMapping
    public List<FiguraDto.Response> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public FiguraDto.Response findById(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<FiguraDto.Response> create(
        @Valid @RequestBody FiguraDto.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.create(request));
    }

    @PutMapping("/{id}")
    public FiguraDto.Response update(
        @PathVariable Integer id,
        @Valid @RequestBody FiguraDto.Request request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/disable")
    public FiguraDto.Response disable(@PathVariable Integer id) {
        return service.disable(id);
    }

    @PatchMapping("/{id}/enable")
    public FiguraDto.Response enable(@PathVariable Integer id) {
        return service.enable(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
