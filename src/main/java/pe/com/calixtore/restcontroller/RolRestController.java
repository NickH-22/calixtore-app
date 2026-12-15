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
import pe.com.calixtore.dto.RolDto;
import pe.com.calixtore.service.RolService;

@RestController
@RequestMapping("/api/roles")
public class RolRestController {

    private final RolService service;

    public RolRestController(RolService service) {
        this.service = service;
    }

    @GetMapping
    public List<RolDto.Response> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public RolDto.Response findById(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<RolDto.Response> create(
        @Valid @RequestBody RolDto.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.create(request));
    }

    @PutMapping("/{id}")
    public RolDto.Response update(
        @PathVariable Integer id,
        @Valid @RequestBody RolDto.Request request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/disable")
    public RolDto.Response disable(@PathVariable Integer id) {
        return service.disable(id);
    }

    @PatchMapping("/{id}/enable")
    public RolDto.Response enable(@PathVariable Integer id) {
        return service.enable(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
