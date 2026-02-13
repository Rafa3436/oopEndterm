package asikOOP.transport.management.system.controller;

import asikOOP.transport.management.system.Transport;
import asikOOP.transport.management.system.TransportRepo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transports")
public class TransportGetController {

    private final TransportRepo repo;

    public TransportGetController(TransportRepo repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Transport> getAll(
            @RequestParam(required = false) String model,
            @RequestParam(defaultValue = "all") String type,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String dir
    ) {
        return repo.findAllFiltered(model, type, sort, dir);
    }




    @GetMapping("/{id}")
    public ResponseEntity<Transport> getById(@PathVariable long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
