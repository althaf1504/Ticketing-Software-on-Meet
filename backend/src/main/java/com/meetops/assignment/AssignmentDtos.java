package com.meetops.assignment;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
public final class AssignmentDtos {
    private AssignmentDtos() {}
    public record CreateAssignmentRequest(
        @NotNull UUID organizationId, UUID sourceMeetingId, @NotNull UUID assignedByMemberId,
        @NotBlank @Size(max=240) String title, @NotBlank String description,
        @NotNull String priority, Instant startAt, @NotNull Instant dueAt,
        String expectedOutput, @NotEmpty List<@NotNull UUID> employeeMemberIds
    ) {}
    public record AssignmentCreated(UUID id, String status, String title, Instant dueAt, int recipientCount) {}
    public record AssignmentView(UUID id, UUID organizationId, UUID sourceMeetingId, UUID assignedByMemberId,
        String title, String description, String priority, String status, Instant startAt, Instant dueAt,
        String expectedOutput, Instant createdAt) {}
}