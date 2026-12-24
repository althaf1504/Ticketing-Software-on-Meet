package com.meetops.assignment;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
@RestController
@RequestMapping("/api/v1/assignments")
public class AssignmentController {
    private final AssignmentService service;
    public AssignmentController(AssignmentService service) { this.service = service; }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentDtos.AssignmentCreated create(@Valid @RequestBody AssignmentDtos.CreateAssignmentRequest request) { return service.create(request); }
    @GetMapping
    public List<AssignmentDtos.AssignmentView> list(@RequestParam UUID organizationId) { return service.list(organizationId); }
}